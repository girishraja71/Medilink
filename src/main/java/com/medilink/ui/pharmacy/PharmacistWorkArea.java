package com.medilink.ui.pharmacy;

import com.medilink.dao.PharmacyStockDAO;
import com.medilink.dao.WorkRequestDAO;
import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;
import com.medilink.service.WorkflowService;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.SidebarWorkArea;
import com.medilink.ui.components.StockChartPanel;
import com.medilink.ui.workflow.InboxPanel;
import com.medilink.ui.workflow.RequestListPanel;

/** Pharmacist: keeps the shelf stocked, requests restocks and confirms deliveries. */
public class PharmacistWorkArea extends SidebarWorkArea {

    public PharmacistWorkArea(UserSession session) {
        super(session);
        WorkflowService workflow = new WorkflowService();

        InboxPanel deliveries = new InboxPanel(session, "Deliveries",
                "Shipments from the supplier. Confirm receipt to add them to your stock.",
                RequestType.DELIVERY_CONFIRMATION);
        deliveries.addAction("Report a problem", Status.REJECTED, true,
                "The goods go back to the supplier's warehouse and the order is closed.",
                (r, note) -> workflow.refuseDelivery(session, r, note));
        deliveries.addAction("Confirm receipt", Status.COMPLETED, false,
                "The quantity is added to your pharmacy stock.",
                (r, note) -> workflow.confirmDelivery(session, r, note));

        addPage("Stock", new PharmacyStockPanel(session));
        addPage("Deliveries", deliveries);
        addPage("My requests", new RequestListPanel(session, "My requests",
                "Restock requests you've sent. Open one to follow it through every step.",
                () -> new WorkRequestDAO().findBySender(session.getUser().getId())));
        addPage("Stock chart", new StockChartPanel("Stock chart",
                "Quantity on the shelf compared with each medicine's reorder level.",
                () -> new PharmacyStockDAO().findByEnterprise(session.getEnterprise().getId())));
        start();
    }
}
