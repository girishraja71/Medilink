package com.medilink.service;

import com.medilink.dao.EnterpriseDAO;
import com.medilink.dao.MedicineDAO;
import com.medilink.dao.OrganizationDAO;
import com.medilink.dao.PharmacyStockDAO;
import com.medilink.dao.WarehouseStockDAO;
import com.medilink.dao.WorkRequestDAO;
import com.medilink.db.DBConnection;
import com.medilink.model.Medicine;
import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;
import com.medilink.model.enums.Status;
import com.medilink.model.organization.Organization;
import com.medilink.model.workrequest.WorkRequest;
import com.medilink.model.workrequest.WorkRequestFactory;
import com.medilink.ui.UserSession;
import com.medilink.util.ValidationException;

import java.util.List;

/**
 * The restocking workflow between the pharmacy and the supplier.
 *
 *   1. Purchase Approval      Pharmacist      -> Pharmacy Admin   (internal)
 *   2. Restock Order          Pharmacy Admin  -> Supplier Admin   (cross-enterprise)
 *   3. Fulfillment            Supplier Admin  -> Warehouse Staff  (internal)
 *   4. Delivery Confirmation  Warehouse Staff -> Pharmacist       (cross-enterprise)
 *
 * Every step that changes more than one row runs in a transaction, so stock
 * and request statuses can never get out of sync.
 */
public class WorkflowService {

    private final WorkRequestDAO requests = new WorkRequestDAO();
    private final OrganizationDAO organizations = new OrganizationDAO();
    private final MedicineDAO medicines = new MedicineDAO();
    private final PharmacyStockDAO pharmacyStock = new PharmacyStockDAO();
    private final WarehouseStockDAO warehouseStock = new WarehouseStockDAO();

    // ------------------------------------------------------------ step 1

    /** Pharmacist asks their Pharmacy Admin to approve a purchase. */
    public WorkRequest requestRestock(UserSession session, int medicineId, int quantity, String message) {
        requireRole(session, RoleType.PHARMACIST);
        if (quantity <= 0) throw new ValidationException("Quantity must be greater than zero.");
        Organization management = organizationOf(session.getEnterprise().getId(), OrganizationType.MANAGEMENT);
        Medicine medicine = medicines.findById(medicineId)
                .orElseThrow(() -> new ValidationException("That medicine no longer exists."));

        boolean alreadyOpen = requests.findByReceiverOrg(management.getId()).stream()
                .anyMatch(r -> r.getType() == RequestType.PURCHASE_APPROVAL
                        && r.getMedicineId() == medicineId && r.isOpen());
        if (alreadyOpen) {
            throw new ValidationException("There is already an open restock request for "
                    + medicine.getName() + ". Wait for the Pharmacy Admin to decide on it.");
        }

        WorkRequest request = WorkRequestFactory.create(RequestType.PURCHASE_APPROVAL);
        request.setSenderId(session.getUser().getId());
        request.setReceiverOrgId(management.getId());
        request.setMedicineId(medicineId);
        request.setQuantity(quantity);
        request.setMessage(blankToNull(message));
        return requests.create(request);
    }

    /** Pharmacy Admin approves and the order goes straight to the medicine's supplier. */
    public void approvePurchase(UserSession session, WorkRequest selected, String note) {
        WorkRequest purchase = reloadForReceiver(session, selected, RequestType.PURCHASE_APPROVAL);
        Medicine medicine = medicines.findById(purchase.getMedicineId())
                .orElseThrow(() -> new ValidationException("That medicine no longer exists."));
        Organization orderDesk = organizationOf(medicine.getSupplierEnterpriseId(), OrganizationType.ORDER_DESK);

        DBConnection.getInstance().inTransaction(conn -> {
            requests.updateStatus(purchase, Status.APPROVED, session.getUser().getId(), blankToNull(note));
            WorkRequest order = WorkRequestFactory.create(RequestType.RESTOCK_ORDER);
            order.setSenderId(session.getUser().getId());
            order.setReceiverOrgId(orderDesk.getId());
            order.setMedicineId(purchase.getMedicineId());
            order.setQuantity(purchase.getQuantity());
            order.setMessage("Order from " + session.getEnterprise().getName());
            order.setParentRequestId(purchase.getId());
            requests.create(order);
            return null;
        });
    }

    public void rejectPurchase(UserSession session, WorkRequest selected, String reason) {
        WorkRequest purchase = reloadForReceiver(session, selected, RequestType.PURCHASE_APPROVAL);
        requests.updateStatus(purchase, Status.REJECTED, session.getUser().getId(), requireReason(reason));
    }

    // ------------------------------------------------------------ step 2

    /** Supplier Admin accepts the order and hands it to their warehouse. */
    public void acceptOrder(UserSession session, WorkRequest selected, String note) {
        WorkRequest order = reloadForReceiver(session, selected, RequestType.RESTOCK_ORDER);
        Organization warehouse = organizationOf(session.getEnterprise().getId(), OrganizationType.WAREHOUSE);
        String pharmacy = pharmacyName(order);

        DBConnection.getInstance().inTransaction(conn -> {
            requests.updateStatus(order, Status.APPROVED, session.getUser().getId(), blankToNull(note));
            WorkRequest fulfillment = WorkRequestFactory.create(RequestType.FULFILLMENT);
            fulfillment.setSenderId(session.getUser().getId());
            fulfillment.setReceiverOrgId(warehouse.getId());
            fulfillment.setMedicineId(order.getMedicineId());
            fulfillment.setQuantity(order.getQuantity());
            fulfillment.setMessage("Pack and ship to " + pharmacy);
            fulfillment.setParentRequestId(order.getId());
            requests.create(fulfillment);
            return null;
        });
    }

    public void rejectOrder(UserSession session, WorkRequest selected, String reason) {
        WorkRequest order = reloadForReceiver(session, selected, RequestType.RESTOCK_ORDER);
        if (order.getStatus() != Status.PENDING) {
            throw new IllegalStateException("This order was already accepted and is with the warehouse.");
        }
        requests.updateStatus(order, Status.REJECTED, session.getUser().getId(), requireReason(reason));
    }

    // ------------------------------------------------------------ step 3

    public void startPacking(UserSession session, WorkRequest selected, String note) {
        WorkRequest fulfillment = reloadForReceiver(session, selected, RequestType.FULFILLMENT);
        requests.updateStatus(fulfillment, Status.IN_PROGRESS, session.getUser().getId(), blankToNull(note));
    }

    /** Warehouse ships: stock leaves the warehouse and the pharmacy is asked to confirm receipt. */
    public void ship(UserSession session, WorkRequest selected, String note) {
        WorkRequest fulfillment = reloadForReceiver(session, selected, RequestType.FULFILLMENT);
        int pharmacyId = pharmacyEnterpriseId(fulfillment);
        Organization dispensary = organizationOf(pharmacyId, OrganizationType.DISPENSARY);
        int supplierId = session.getEnterprise().getId();

        DBConnection.getInstance().inTransaction(conn -> {
            warehouseStock.adjustQuantity(supplierId, fulfillment.getMedicineId(), -fulfillment.getQuantity());
            requests.updateStatus(fulfillment, Status.SHIPPED, session.getUser().getId(), blankToNull(note));
            WorkRequest delivery = WorkRequestFactory.create(RequestType.DELIVERY_CONFIRMATION);
            delivery.setSenderId(session.getUser().getId());
            delivery.setReceiverOrgId(dispensary.getId());
            delivery.setMedicineId(fulfillment.getMedicineId());
            delivery.setQuantity(fulfillment.getQuantity());
            delivery.setMessage("Shipped by " + session.getEnterprise().getName());
            delivery.setParentRequestId(fulfillment.getId());
            requests.create(delivery);
            return null;
        });
    }

    /** Warehouse can't fill the order (e.g. out of stock): the whole order is closed. */
    public void rejectFulfillment(UserSession session, WorkRequest selected, String reason) {
        WorkRequest fulfillment = reloadForReceiver(session, selected, RequestType.FULFILLMENT);
        if (fulfillment.getStatus() == Status.SHIPPED) {
            throw new IllegalStateException("This order has already shipped. The pharmacy can refuse it if there's a problem.");
        }
        String why = requireReason(reason);
        int userId = session.getUser().getId();
        DBConnection.getInstance().inTransaction(conn -> {
            requests.updateStatus(fulfillment, Status.REJECTED, userId, why);
            closeParent(fulfillment, Status.REJECTED, userId, "Warehouse could not fill the order: " + why);
            return null;
        });
    }

    // ------------------------------------------------------------ step 4

    /** Pharmacist confirms receipt: stock arrives in the pharmacy and every step completes. */
    public void confirmDelivery(UserSession session, WorkRequest selected, String note) {
        WorkRequest delivery = reloadForReceiver(session, selected, RequestType.DELIVERY_CONFIRMATION);
        int userId = session.getUser().getId();
        int pharmacyId = session.getEnterprise().getId();

        DBConnection.getInstance().inTransaction(conn -> {
            pharmacyStock.adjustQuantity(pharmacyId, delivery.getMedicineId(), delivery.getQuantity());
            requests.updateStatus(delivery, Status.COMPLETED, userId, blankToNull(note));
            WorkRequest fulfillment = closeParent(delivery, Status.COMPLETED, userId, "Received by the pharmacy");
            if (fulfillment != null) closeParent(fulfillment, Status.COMPLETED, userId, "Delivered");
            return null;
        });
    }

    /** Pharmacist refuses the delivery: goods go back to the warehouse and the order is closed. */
    public void refuseDelivery(UserSession session, WorkRequest selected, String reason) {
        WorkRequest delivery = reloadForReceiver(session, selected, RequestType.DELIVERY_CONFIRMATION);
        String why = requireReason(reason);
        int userId = session.getUser().getId();

        DBConnection.getInstance().inTransaction(conn -> {
            requests.updateStatus(delivery, Status.REJECTED, userId, why);
            WorkRequest fulfillment = closeParent(delivery, Status.REJECTED, userId, "Delivery refused: " + why);
            if (fulfillment != null) {
                int supplierId = organizations.findById(fulfillment.getReceiverOrgId())
                        .map(Organization::getEnterpriseId)
                        .orElseThrow(() -> new ValidationException("The supplier's warehouse no longer exists."));
                warehouseStock.adjustQuantity(supplierId, fulfillment.getMedicineId(), fulfillment.getQuantity());
                closeParent(fulfillment, Status.REJECTED, userId, "Delivery refused: " + why);
            }
            return null;
        });
    }

    // ------------------------------------------------------------ helpers

    /**
     * Always works on the latest saved copy, and only if the request is
     * addressed to the user's own department.
     */
    private WorkRequest reloadForReceiver(UserSession session, WorkRequest selected, RequestType expected) {
        WorkRequest fresh = requests.findById(selected.getId())
                .orElseThrow(() -> new ValidationException("This request no longer exists. Click Refresh."));
        if (fresh.getType() != expected) {
            throw new IllegalStateException("This action doesn't apply to a " + fresh.getType().getDisplayName() + ".");
        }
        if (session.getOrganization() == null || fresh.getReceiverOrgId() != session.getOrganization().getId()) {
            throw new IllegalStateException("This request isn't addressed to your department.");
        }
        return fresh;
    }

    /** Moves the previous step to a final status if it can still move there; returns it. */
    private WorkRequest closeParent(WorkRequest child, Status status, int userId, String note) {
        if (child.getParentRequestId() == null) return null;
        WorkRequest parent = requests.findById(child.getParentRequestId()).orElse(null);
        if (parent != null && parent.canTransitionTo(status)) {
            requests.updateStatus(parent, status, userId, note);
        }
        return parent;
    }

    /** The pharmacy that started the chain: the first step is addressed to its Management. */
    private int pharmacyEnterpriseId(WorkRequest anyStep) {
        List<WorkRequest> chain = requests.findChain(anyStep.getId());
        if (chain.isEmpty()) throw new ValidationException("Could not find the start of this order.");
        return organizations.findById(chain.get(0).getReceiverOrgId())
                .map(Organization::getEnterpriseId)
                .orElseThrow(() -> new ValidationException("The pharmacy for this order no longer exists."));
    }

    private String pharmacyName(WorkRequest anyStep) {
        int id = pharmacyEnterpriseId(anyStep);
        return new EnterpriseDAO().findById(id).map(e -> e.getName()).orElse("the pharmacy");
    }

    private Organization organizationOf(int enterpriseId, OrganizationType type) {
        return organizations.findByEnterpriseAndType(enterpriseId, type)
                .orElseThrow(() -> new ValidationException("The " + type.getDisplayName()
                        + " department for this enterprise is missing."));
    }

    private static void requireRole(UserSession session, RoleType role) {
        if (session.getUser().getRoleType() != role || session.getEnterprise() == null) {
            throw new IllegalStateException("Only a " + role.getDisplayName() + " can do this.");
        }
    }

    private static String requireReason(String reason) {
        if (reason == null || reason.isBlank()) throw new ValidationException("Please give a reason.");
        return reason.trim();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
