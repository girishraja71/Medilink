package com.medilink.ui.sysadmin;

import com.medilink.dao.EnterpriseDAO;
import com.medilink.dao.OrganizationDAO;
import com.medilink.dao.UserDAO;
import com.medilink.db.DBConnection;
import com.medilink.model.UserAccount;
import com.medilink.model.enums.EnterpriseType;
import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RoleType;
import com.medilink.model.enterprise.Enterprise;
import com.medilink.model.organization.Organization;
import com.medilink.model.role.RoleFactory;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;
import com.medilink.ui.components.CrudTablePanel;
import com.medilink.ui.components.FormDialog;
import com.medilink.util.PasswordUtil;
import com.medilink.util.ValidationException;
import com.medilink.util.Validator;

import javax.swing.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** The System Admin creates and manages one or more admins for each enterprise. */
public class EnterpriseAdminPanel extends CrudTablePanel<UserAccount> {

    private static final RoleType[] ADMIN_ROLES = {RoleType.PHARMACY_ADMIN, RoleType.SUPPLIER_ADMIN};

    private final UserDAO userDAO = new UserDAO();
    private Map<Integer, String> enterpriseNames = Map.of();

    public EnterpriseAdminPanel(UserSession session) {
        super(session, "Enterprise admins", "People who manage each pharmacy or supplier.",
                "ID", "Full name", "Username", "Role", "Enterprise", "Email", "Status");
        addButton.setText("Add admin");
    }

    @Override
    protected List<UserAccount> loadItems() {
        enterpriseNames = new EnterpriseDAO().findAll().stream()
                .collect(Collectors.toMap(Enterprise::getId, Enterprise::getName));
        return userDAO.findAll().stream()
                .filter(u -> u.getRoleType() == RoleType.PHARMACY_ADMIN || u.getRoleType() == RoleType.SUPPLIER_ADMIN)
                .collect(Collectors.toList());
    }

    @Override
    protected Object[] toRow(UserAccount u) {
        String enterprise = u.getEnterpriseId() == null ? "" : enterpriseNames.getOrDefault(u.getEnterpriseId(), "");
        return new Object[]{u.getId(), u.getFullName(), u.getUsername(), u.getRole(), enterprise,
                UIUtil.orEmpty(u.getEmail()), u.isActive() ? "Active" : "Disabled"};
    }

    @Override
    protected boolean showEditor(UserAccount existing) {
        List<Enterprise> allEnterprises = new EnterpriseDAO().findAll();
        if (allEnterprises.isEmpty()) throw new ValidationException("Create an enterprise first.");

        FormDialog dialog = new FormDialog(this, existing == null ? "Add enterprise admin" : "Edit enterprise admin");
        JTextField fullName = dialog.addField("Full name", new JTextField(existing == null ? "" : existing.getFullName()));
        JTextField username = dialog.addField("Username", new JTextField(existing == null ? "" : existing.getUsername()));
        JTextField email = dialog.addField("Email", new JTextField(existing == null ? "" : UIUtil.orEmpty(existing.getEmail())));
        JComboBox<RoleType> role = dialog.addField("Role", new JComboBox<>(ADMIN_ROLES));
        JComboBox<Enterprise> enterprise = dialog.addField("Enterprise", new JComboBox<>());
        JPasswordField password = dialog.addField("Password", new JPasswordField());
        JCheckBox active = dialog.addField("Status", new JCheckBox("Account is active", existing == null || existing.isActive()));
        active.setOpaque(false);

        // Only offer enterprises that match the chosen role
        Runnable fillEnterprises = () -> {
            EnterpriseType wanted = role.getSelectedItem() == RoleType.PHARMACY_ADMIN
                    ? EnterpriseType.PHARMACY : EnterpriseType.SUPPLIER;
            enterprise.removeAllItems();
            allEnterprises.stream().filter(e -> e.getType() == wanted).forEach(enterprise::addItem);
        };
        role.addActionListener(e -> fillEnterprises.run());

        if (existing != null) {
            role.setSelectedItem(existing.getRoleType());
            fillEnterprises.run();
            for (int i = 0; i < enterprise.getItemCount(); i++) {
                if (existing.getEnterpriseId() != null && enterprise.getItemAt(i).getId() == existing.getEnterpriseId()) {
                    enterprise.setSelectedIndex(i);
                }
            }
            dialog.addNote("Leave the password blank to keep the current one.");
        } else {
            fillEnterprises.run();
            dialog.addNote("Passwords need at least 6 characters.");
        }

        return dialog.open(() -> {
            String name = Validator.requireMaxLength(fullName.getText(), "Full name", 100);
            String user = Validator.username(username.getText());
            String mail = Validator.optionalEmail(email.getText());
            RoleType roleType = (RoleType) role.getSelectedItem();
            Enterprise ent = (Enterprise) enterprise.getSelectedItem();
            if (ent == null) {
                throw new ValidationException("There is no " + (roleType == RoleType.PHARMACY_ADMIN ? "pharmacy" : "supplier")
                        + " yet. Create one under Enterprises first.");
            }
            OrganizationType orgType = roleType == RoleType.PHARMACY_ADMIN
                    ? OrganizationType.MANAGEMENT : OrganizationType.ORDER_DESK;
            Organization org = new OrganizationDAO().findByEnterpriseAndType(ent.getId(), orgType)
                    .orElseThrow(() -> new ValidationException(ent.getName() + " has no "
                            + orgType.getDisplayName() + " organization."));

            boolean usernameChanged = existing == null || !existing.getUsername().equalsIgnoreCase(user);
            if (usernameChanged && userDAO.usernameExists(user)) {
                throw new ValidationException("The username \"" + user + "\" is already taken.");
            }
            String rawPassword = new String(password.getPassword());

            if (existing == null) {
                UserAccount u = new UserAccount();
                u.setFullName(name);
                u.setUsername(user);
                u.setEmail(mail);
                u.setRole(RoleFactory.create(roleType));
                u.setOrganizationId(org.getId());
                u.setActive(active.isSelected());
                u.setPasswordHash(PasswordUtil.hash(Validator.password(rawPassword)));
                userDAO.create(u);
            } else {
                if (!rawPassword.isEmpty()) Validator.password(rawPassword);
                existing.setFullName(name);
                existing.setUsername(user);
                existing.setEmail(mail);
                existing.setRole(RoleFactory.create(roleType));
                existing.setOrganizationId(org.getId());
                existing.setActive(active.isSelected());
                DBConnection.getInstance().inTransaction(conn -> {
                    userDAO.update(existing);
                    if (!rawPassword.isEmpty()) userDAO.updatePassword(existing.getId(), rawPassword);
                    return null;
                });
            }
        });
    }

    @Override
    protected void deleteItem(UserAccount u) {
        userDAO.delete(u.getId());
    }

    @Override
    protected String describe(UserAccount u) { return "the account of " + u.getFullName() + " (" + u.getUsername() + ")"; }
}
