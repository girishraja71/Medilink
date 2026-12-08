package com.medilink.ui.workflow;

import com.medilink.model.enums.Status;
import com.medilink.model.workrequest.WorkRequest;
import com.medilink.ui.Theme;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.CrudTablePanel;
import com.medilink.ui.components.StatusRenderer;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Supplier;

/** Read-only list of requests (e.g. "My requests" or the order tracker) with full history on demand. */
public class RequestListPanel extends CrudTablePanel<WorkRequest> {

    private final Supplier<List<WorkRequest>> loader;
    private final JButton historyButton = Theme.primaryButton("View history");

    public RequestListPanel(UserSession session, String title, String subtitle, Supplier<List<WorkRequest>> loader) {
        super(session, title, subtitle, "ID", "Step", "Medicine", "Qty", "From", "To", "Status", "Updated");
        this.loader = loader;
        setActionsVisible(false, false, false);
        getTable().setDefaultRenderer(Status.class, new StatusRenderer());

        historyButton.setEnabled(false);
        historyButton.addActionListener(e -> openHistory());
        addActionButton(historyButton);
        getTable().addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openHistory();
            }
        });
    }

    @Override
    protected List<WorkRequest> loadItems() { return loader.get(); }

    @Override
    protected Object[] toRow(WorkRequest r) {
        return new Object[]{r.getId(), r.getType().getDisplayName(), r.getMedicineName(), r.getQuantity(),
                r.getSenderName(), r.getReceiverOrgName(), r.getStatus(), UIUtil.format(r.getUpdatedAt())};
    }

    @Override
    protected void onSelectionChanged(WorkRequest selected) {
        historyButton.setEnabled(selected != null);
    }

    private void openHistory() {
        WorkRequest selected = getSelected();
        if (selected != null) UIUtil.run(this, () -> new OrderHistoryDialog(this, selected).setVisible(true));
    }

    @Override
    protected boolean showEditor(WorkRequest existing) { return false; }

    @Override
    protected void deleteItem(WorkRequest item) {
        throw new IllegalStateException("Work requests are kept as a permanent record.");
    }
}
