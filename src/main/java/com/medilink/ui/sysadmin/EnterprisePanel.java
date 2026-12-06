package com.medilink.ui.sysadmin;

import com.medilink.dao.EnterpriseDAO;
import com.medilink.dao.NetworkDAO;
import com.medilink.dao.OrganizationDAO;
import com.medilink.dao.UserDAO;
import com.medilink.db.DBConnection;
import com.medilink.model.Network;
import com.medilink.model.enums.EnterpriseType;
import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enterprise.Enterprise;
import com.medilink.model.enterprise.EnterpriseFactory;
import com.medilink.model.organization.Organization;
import com.medilink.model.organization.OrganizationFactory;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.CrudTablePanel;
import com.medilink.ui.components.FormDialog;
import com.medilink.util.ValidationException;
import com.medilink.util.Validator;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Create, view, edit and delete enterprises. Creating one also creates its
 * organizations (e.g. Dispensary + Management) in a single transaction.
 */
public class EnterprisePanel extends CrudTablePanel<Enterprise> {

    private final EnterpriseDAO enterpriseDAO = new EnterpriseDAO();
    private final OrganizationDAO organizationDAO = new OrganizationDAO();
    private Map<Integer, String> networkNames = Map.of();

    public EnterprisePanel(UserSession session) {
        super(session, "Enterprises", "Pharmacies and suppliers on the platform.",
                "ID", "Name", "Type", "Network", "Organizations");
        addButton.setText("Add enterprise");
    }

    @Override
    protected List<Enterprise> loadItems() {
        networkNames = new NetworkDAO().findAll().stream()
                .collect(Collectors.toMap(Network::getId, Network::getName));
        return enterpriseDAO.findAll();
    }

    @Override
    protected Object[] toRow(Enterprise e) {
        String orgs = organizationDAO.findByEnterprise(e.getId()).stream()
                .map(o -> o.getType().getDisplayName()).collect(Collectors.joining(", "));
        return new Object[]{e.getId(), e.getName(), e.getType(),
                networkNames.getOrDefault(e.getNetworkId(), ""), orgs};
    }

    @Override
    protected boolean showEditor(Enterprise existing) {
        List<Network> networks = new NetworkDAO().findAll();
        if (networks.isEmpty()) throw new ValidationException("Create a network first.");

        FormDialog dialog = new FormDialog(this, existing == null ? "Add enterprise" : "Edit enterprise");
        JTextField name = dialog.addField("Name", new JTextField(existing == null ? "" : existing.getName()));
        JComboBox<EnterpriseType> type = dialog.addField("Type", new JComboBox<>(EnterpriseType.values()));
        JComboBox<Network> network = dialog.addField("Network", new JComboBox<>(networks.toArray(new Network[0])));

        if (existing == null) {
            dialog.addNote("Its organizations are created automatically: Dispensary and Management "
                    + "for a pharmacy, Order Desk and Warehouse for a supplier.");
        } else {
            type.setSelectedItem(existing.getType());
            type.setEnabled(false);
            networks.stream().filter(n -> n.getId() == existing.getNetworkId()).findFirst()
                    .ifPresent(network::setSelectedItem);
            dialog.addNote("The type can't change after creation, because its organizations depend on it.");
        }

        return dialog.open(() -> {
            String value = Validator.requireMaxLength(name.getText(), "Name", 80);
            Network selectedNetwork = (Network) network.getSelectedItem();
            if (selectedNetwork == null) throw new ValidationException("Choose a network.");

            if (existing == null) {
                Enterprise e = EnterpriseFactory.create((EnterpriseType) type.getSelectedItem());
                e.setName(value);
                e.setNetworkId(selectedNetwork.getId());
                DBConnection.getInstance().inTransaction(conn -> {
                    enterpriseDAO.create(e);
                    for (OrganizationType orgType : e.getSupportedOrganizationTypes()) {
                        Organization o = OrganizationFactory.create(orgType);
                        o.setName(e.getName() + " " + orgType.getDisplayName());
                        o.setEnterpriseId(e.getId());
                        organizationDAO.create(o);
                    }
                    return null;
                });
            } else {
                existing.setName(value);
                existing.setNetworkId(selectedNetwork.getId());
                enterpriseDAO.update(existing);
            }
        });
    }

    @Override
    protected void deleteItem(Enterprise e) {
        int users = new UserDAO().findByEnterprise(e.getId()).size();
        if (users > 0) {
            throw new ValidationException(e.getName() + " still has " + users
                    + " user account(s). Remove them first.");
        }
        enterpriseDAO.delete(e.getId());
    }

    @Override
    protected String describe(Enterprise e) {
        return "the enterprise \"" + e.getName() + "\" and its organizations, catalog and stock";
    }
}
