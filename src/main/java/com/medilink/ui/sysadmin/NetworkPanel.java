package com.medilink.ui.sysadmin;

import com.medilink.dao.EnterpriseDAO;
import com.medilink.dao.NetworkDAO;
import com.medilink.model.Network;
import com.medilink.model.enterprise.Enterprise;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.CrudTablePanel;
import com.medilink.ui.components.FormDialog;
import com.medilink.util.ValidationException;
import com.medilink.util.Validator;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Create, view, rename and delete networks. */
public class NetworkPanel extends CrudTablePanel<Network> {

    private final NetworkDAO networkDAO = new NetworkDAO();
    private Map<Integer, Long> enterpriseCounts = Map.of();

    public NetworkPanel(UserSession session) {
        super(session, "Networks", "Regional groups that enterprises belong to.",
                "ID", "Name", "Enterprises", "Created");
        addButton.setText("Add network");
    }

    @Override
    protected List<Network> loadItems() {
        enterpriseCounts = new EnterpriseDAO().findAll().stream()
                .collect(Collectors.groupingBy(Enterprise::getNetworkId, Collectors.counting()));
        return networkDAO.findAll();
    }

    @Override
    protected Object[] toRow(Network n) {
        return new Object[]{n.getId(), n.getName(), enterpriseCounts.getOrDefault(n.getId(), 0L),
                UIUtil.format(n.getCreatedAt())};
    }

    @Override
    protected boolean showEditor(Network existing) {
        FormDialog dialog = new FormDialog(this, existing == null ? "Add network" : "Rename network");
        JTextField name = dialog.addField("Network name", new JTextField(existing == null ? "" : existing.getName()));
        return dialog.open(() -> {
            String value = Validator.requireMaxLength(name.getText(), "Network name", 100);
            if (existing == null) {
                networkDAO.create(new Network(value));
            } else {
                existing.setName(value);
                networkDAO.update(existing);
            }
        });
    }

    @Override
    protected void deleteItem(Network n) {
        long count = enterpriseCounts.getOrDefault(n.getId(), 0L);
        if (count > 0) {
            throw new ValidationException("This network still has " + count
                    + " enterprise(s). Delete or move them first.");
        }
        networkDAO.delete(n.getId());
    }

    @Override
    protected String describe(Network n) { return "the network \"" + n.getName() + "\""; }
}
