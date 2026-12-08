package com.medilink.ui.supplier;

import com.medilink.dao.WarehouseStockDAO;
import com.medilink.dao.WorkRequestDAO;
import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.RoleType;
import com.medilink.model.enums.Status;
import com.medilink.service.WorkflowService;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.SidebarWorkArea;
import com.medilink.ui.components.StaffPanel;
import com.medilink.ui.components.StockChartPanel;
import com.medilink.ui.workflow.InboxPanel;
import com.medilink.ui.workflow.RequestListPanel;

import java.util.Set;

/** Supplier Admin: accepts pharmacy orders, runs the catalog and manages warehouse staff. */
public class SupplierAdminWorkArea extends SidebarWorkArea {

    public SupplierAdminWorkArea(UserSession session) {
        super(session);
        WorkflowService workflow = new WorkflowService();

        InboxPanel orders = new InboxPanel(session, "Incoming orders",
                "Restock orders from pharmacies. Accepting sends the job to your warehouse.",
                RequestType.RESTOCK_ORDER);
        orders.addAction("Reject", Status.REJECTED, true,
                "The pharmacy will see your reason in the order history.",
                (r, note) -> workflow.rejectOrder(session, r, note), Set.of(Status.PENDING));
        orders.addAction("Accept and send to warehouse", Status.APPROVED, false,
                "A fulfillment job is created for your warehouse staff.",
                (r, note) -> workflow.acceptOrder(session, r, note));

        addPage("Incoming orders", orders);
        addPage("Catalog", new CatalogPanel(session));
        addPage("Order tracker", new RequestListPanel(session, "Order tracker",
                "Every request your company has sent or received, newest first.",
                () -> new WorkRequestDAO().findInvolvingEnterprise(session.getEnterprise().getId())));
        addPage("Warehouse staff", new StaffPanel(session, "Warehouse staff",
                "People who pack and ship orders.", OrganizationType.WAREHOUSE, RoleType.WAREHOUSE_STAFF));
        addPage("Warehouse chart", new StockChartPanel("Warehouse chart",
                "Units in the warehouse compared with each medicine's reorder level.",
                () -> new WarehouseStockDAO().findByEnterprise(session.getEnterprise().getId())));
        start();
    }
}
