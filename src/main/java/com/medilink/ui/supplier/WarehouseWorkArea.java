package com.medilink.ui.supplier;

import com.medilink.dao.WarehouseStockDAO;
import com.medilink.model.enums.RequestType;
import com.medilink.model.enums.Status;
import com.medilink.service.WorkflowService;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.SidebarWorkArea;
import com.medilink.ui.components.StockChartPanel;
import com.medilink.ui.workflow.InboxPanel;

import java.util.Set;

/** Warehouse Staff: pack and ship accepted orders, keep the shelves counted. */
public class WarehouseWorkArea extends SidebarWorkArea {

    public WarehouseWorkArea(UserSession session) {
        super(session);
        WorkflowService workflow = new WorkflowService();

        InboxPanel queue = new InboxPanel(session, "Fulfillment queue",
                "Orders accepted by the Order Desk. Pack them, then ship to the pharmacy.",
                RequestType.FULFILLMENT);
        queue.addAction("Can't fill", Status.REJECTED, true,
                "The order is closed and the pharmacy sees your reason.",
                (r, note) -> workflow.rejectFulfillment(session, r, note),
                Set.of(Status.PENDING, Status.IN_PROGRESS));
        queue.addAction("Mark shipped", Status.SHIPPED, false,
                "Stock leaves the warehouse and the pharmacy is asked to confirm receipt.",
                (r, note) -> workflow.ship(session, r, note));
        queue.addAction("Start packing", Status.IN_PROGRESS, false,
                "Lets everyone see the order is being packed.",
                (r, note) -> workflow.startPacking(session, r, note));

        addPage("Fulfillment queue", queue);
        addPage("Warehouse stock", new WarehouseStockPanel(session));
        addPage("Warehouse chart", new StockChartPanel("Warehouse chart",
                "Units in the warehouse compared with each medicine's reorder level.",
                () -> new WarehouseStockDAO().findByEnterprise(session.getEnterprise().getId())));
        start();
    }
}
