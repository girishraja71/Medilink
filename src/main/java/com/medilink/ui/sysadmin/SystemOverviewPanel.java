package com.medilink.ui.sysadmin;

import com.medilink.dao.EnterpriseDAO;
import com.medilink.dao.NetworkDAO;
import com.medilink.dao.OrganizationDAO;
import com.medilink.dao.UserDAO;
import com.medilink.dao.WorkRequestDAO;
import com.medilink.model.Network;
import com.medilink.model.enums.RoleType;
import com.medilink.model.enterprise.Enterprise;
import com.medilink.model.workrequest.WorkRequest;
import com.medilink.ui.Theme;
import com.medilink.ui.components.Refreshable;
import com.medilink.ui.components.StatCard;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Read-only summary of the whole ecosystem. */
public class SystemOverviewPanel extends JPanel implements Refreshable {

    private final StatCard networks = new StatCard("Networks");
    private final StatCard enterprises = new StatCard("Enterprises");
    private final StatCard admins = new StatCard("Enterprise admins");
    private final StatCard openRequests = new StatCard("Open work requests");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Enterprise", "Type", "Network", "Organizations", "Users"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public SystemOverviewPanel() {
        super(new BorderLayout(0, 20));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.heading("Ecosystem overview"));
        titles.add(Box.createVerticalStrut(4));
        titles.add(Theme.muted("Every enterprise on the platform and how much work is in flight."));

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(networks);
        stats.add(enterprises);
        stats.add(admins);
        stats.add(openRequests);

        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(titles, BorderLayout.NORTH);
        top.add(stats, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(scroll, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        List<Network> allNetworks = new NetworkDAO().findAll();
        List<Enterprise> allEnterprises = new EnterpriseDAO().findAll();
        UserDAO userDAO = new UserDAO();
        OrganizationDAO orgDAO = new OrganizationDAO();

        networks.setValue(allNetworks.size());
        enterprises.setValue(allEnterprises.size());
        admins.setValue(userDAO.findAll().stream()
                .filter(u -> u.getRoleType().isAdmin() && u.getRoleType() != RoleType.SYSTEM_ADMIN)
                .count());
        openRequests.setValue(new WorkRequestDAO().findAll().stream().filter(WorkRequest::isOpen).count());

        Map<Integer, String> networkNames = allNetworks.stream()
                .collect(Collectors.toMap(Network::getId, Network::getName));
        model.setRowCount(0);
        for (Enterprise e : allEnterprises) {
            model.addRow(new Object[]{
                    e.getName(), e.getType(), networkNames.getOrDefault(e.getNetworkId(), ""),
                    orgDAO.findByEnterprise(e.getId()).size(), userDAO.findByEnterprise(e.getId()).size()});
        }
    }
}
