package com.medilink.ui.pharmacy;

import com.medilink.dao.PharmacyStockDAO;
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

/** Pharmacy Admin: approves purchases, sends orders to suppliers and manages pharmacists. */
public class PharmacyAdminWorkArea extends SidebarWorkArea {

    public PharmacyAdminWorkArea(UserSession session) {
        super(session);
        WorkflowService workflow = new WorkflowService();

        InboxPanel approvals = new InboxPanel(session, "Purchase approvals",
                "Restock requests from your pharmacists. Approving sends the order to the supplier.",
                RequestType.PURCHASE_APPROVAL);
        approvals.addAction("Reject", Status.REJECTED, true,
                "The pharmacist will see your reason in the order history.",
                (r, note) -> workflow.rejectPurchase(session, r, note));
        approvals.addAction("Approve and order", Status.APPROVED, false,
                "A restock order is sent to the medicine's supplier.",
                (r, note) -> workflow.approvePurchase(session, r, note));

        addPage("Approvals", approvals);
        addPage("Order tracker", new RequestListPanel(session, "Order tracker",
                "Every request your pharmacy has sent or received, newest first.",
                () -> new WorkRequestDAO().findInvolvingEnterprise(session.getEnterprise().getId())));
        addPage("Pharmacists", new StaffPanel(session, "Pharmacists",
                "Staff who work in your dispensary.", OrganizationType.DISPENSARY, RoleType.PHARMACIST));
        addPage("Stock chart", new StockChartPanel("Stock chart",
                "Quantity on the shelf compared with each medicine's reorder level.",
                () -> new PharmacyStockDAO().findByEnterprise(session.getEnterprise().getId())));
        start();
    }
}
