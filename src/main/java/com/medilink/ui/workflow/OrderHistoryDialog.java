package com.medilink.ui.workflow;

import com.medilink.dao.WorkRequestDAO;
import com.medilink.model.enums.Status;
import com.medilink.model.workrequest.WorkRequest;
import com.medilink.ui.Theme;
import com.medilink.ui.UIUtil;
import com.medilink.ui.components.StatusRenderer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Shows every step of one order, from the pharmacist's request to delivery. */
public class OrderHistoryDialog extends JDialog {

    public OrderHistoryDialog(Component parent, WorkRequest anyStep) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), "Order history",
                ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        List<WorkRequest> chain = new WorkRequestDAO().findChain(anyStep.getId());

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.CARD);
        root.setBorder(new EmptyBorder(20, 24, 16, 24));

        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(UIUtil.orEmpty(anyStep.getMedicineName()) + "  x" + anyStep.getQuantity());
        title.setFont(Theme.font(Font.BOLD, 18f));
        title.setForeground(Theme.INK);
        head.add(title);
        head.add(Box.createVerticalStrut(4));
        head.add(Theme.muted(chain.size() + (chain.size() == 1 ? " step" : " steps") + " so far"));
        root.add(head, BorderLayout.NORTH);

        JPanel steps = new JPanel();
        steps.setOpaque(false);
        steps.setLayout(new BoxLayout(steps, BoxLayout.Y_AXIS));
        for (int i = 0; i < chain.size(); i++) {
            steps.add(stepPanel(i + 1, chain.get(i), i == chain.size() - 1));
        }
        JScrollPane scroll = new JScrollPane(steps);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        JButton close = Theme.primaryButton("Close");
        close.addActionListener(e -> dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        south.setOpaque(false);
        south.add(close);
        root.add(south, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(close);
        setSize(560, Math.min(640, 200 + chain.size() * 120));
        setLocationRelativeTo(getOwner());
    }

    private JPanel stepPanel(int number, WorkRequest r, boolean last) {
        Color color = StatusRenderer.colorFor(r.getStatus());

        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);

        // Timeline: a coloured dot with a line down to the next step
        JPanel rail = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (!last) {
                    g2.setColor(Theme.BORDER);
                    g2.fillRect(9, 20, 2, getHeight() - 20);
                }
                g2.setColor(color);
                g2.fillOval(2, 4, 16, 16);
                g2.dispose();
            }
        };
        rail.setOpaque(false);
        rail.setPreferredSize(new Dimension(20, 10));
        row.add(rail, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBorder(new EmptyBorder(0, 0, 18, 0));

        JLabel heading = new JLabel("<html><b>Step " + number + ": " + UIUtil.html(r.getType().getDisplayName())
                + "</b>&nbsp;&nbsp;<font color='" + hex(color) + "'>" + r.getStatus().getDisplayName() + "</font>"
                + (r.isCrossEnterprise() ? "&nbsp;&nbsp;<font color='#5E6B67'>(between enterprises)</font>" : "")
                + "</html>");
        heading.setFont(Theme.font(Font.PLAIN, 14f));
        text.add(heading);
        text.add(Box.createVerticalStrut(4));
        text.add(Theme.muted("From " + UIUtil.orEmpty(r.getSenderName()) + " to " + UIUtil.orEmpty(r.getReceiverOrgName())));
        if (r.getMessage() != null) text.add(Theme.muted("Message: " + r.getMessage()));
        if (r.getResolverName() != null && r.getStatus() != Status.PENDING) {
            String by = r.getStatus().getDisplayName() + " by " + r.getResolverName();
            if (r.getResolutionNote() != null) by += ": " + r.getResolutionNote();
            text.add(Theme.muted(by));
        }
        text.add(Theme.muted("Sent " + UIUtil.format(r.getCreatedAt()) + ", last updated " + UIUtil.format(r.getUpdatedAt())));
        row.add(text, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }
}
