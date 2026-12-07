package com.medilink.ui.workflow;

import com.medilink.dao.WorkRequestDAO;
import com.medilink.model.enums.RequestType;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A department's inbox for one type of work request. Work areas add the
 * actions (Approve, Ship, ...); each button is enabled only when the
 * selected request is allowed to move to that status.
 */
public class InboxPanel extends CrudTablePanel<WorkRequest> {

    /** What happens when an action button is confirmed. */
    @FunctionalInterface
    public interface WorkflowAction {
        void run(WorkRequest request, String note) throws Exception;
    }

    private record ActionButton(JButton button, Status target, Set<Status> onlyFrom) { }

    private final RequestType type;
    private final List<ActionButton> actions = new ArrayList<>();
    private final JButton historyButton = Theme.secondaryButton("View history");

    public InboxPanel(UserSession session, String title, String subtitle, RequestType type) {
        super(session, title, subtitle, "ID", "Request", "Medicine", "Qty", "From", "Status", "Message", "Received");
        this.type = type;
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

    /**
     * Adds an action. The button is enabled only if the selected request can
     * move to {@code target}. A note is asked for first (required if
     * {@code reasonRequired}).
     */
    public void addAction(String label, Status target, boolean reasonRequired, String prompt, WorkflowAction action) {
        addAction(label, target, reasonRequired, prompt, action, null);
    }

    /** Same as above, but only offered while the request is in one of {@code onlyFrom}. */
    public void addAction(String label, Status target, boolean reasonRequired, String prompt,
                          WorkflowAction action, Set<Status> onlyFrom) {
        JButton button = target == Status.REJECTED ? Theme.dangerButton(label)
                : (reasonRequired ? Theme.secondaryButton(label) : Theme.primaryButton(label));
        button.setEnabled(false);
        button.addActionListener(e -> {
            WorkRequest selected = getSelected();
            if (selected == null) return;
            String note = NoteDialog.ask(this, label, label, prompt, reasonRequired);
            if (note == null) return;   // cancelled
            UIUtil.run(this, () -> {
                action.run(selected, note);
                refresh();
            });
        });
        actions.add(new ActionButton(button, target, onlyFrom));
        addActionButton(button);
    }

    @Override
    protected List<WorkRequest> loadItems() {
        if (session.getOrganization() == null) return List.of();
        return new WorkRequestDAO().findByReceiverOrg(session.getOrganization().getId()).stream()
                .filter(r -> r.getType() == type)
                .collect(Collectors.toList());
    }

    @Override
    protected Object[] toRow(WorkRequest r) {
        return new Object[]{r.getId(), r.getType().getDisplayName(), r.getMedicineName(), r.getQuantity(),
                r.getSenderName(), r.getStatus(), UIUtil.orEmpty(r.getMessage()), UIUtil.format(r.getCreatedAt())};
    }

    @Override
    protected void onSelectionChanged(WorkRequest selected) {
        for (ActionButton a : actions) {
            a.button().setEnabled(selected != null && selected.canTransitionTo(a.target())
                    && (a.onlyFrom() == null || a.onlyFrom().contains(selected.getStatus())));
        }
        historyButton.setEnabled(selected != null);
    }

    private void openHistory() {
        WorkRequest selected = getSelected();
        if (selected != null) UIUtil.run(this, () -> new OrderHistoryDialog(this, selected).setVisible(true));
    }

    @Override
    protected boolean showEditor(WorkRequest existing) { return false; }   // inboxes are not edited directly

    @Override
    protected void deleteItem(WorkRequest item) {
        throw new IllegalStateException("Work requests are kept as a permanent record.");
    }
}
