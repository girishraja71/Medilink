package com.medilink.ui.components;

import com.medilink.dao.OrganizationDAO;
import com.medilink.dao.UserDAO;
import com.medilink.db.DBConnection;
import com.medilink.model.UserAccount;
import com.medilink.model.enums.OrganizationType;
import com.medilink.model.enums.RoleType;
import com.medilink.model.organization.Organization;
import com.medilink.model.role.RoleFactory;
import com.medilink.ui.UIUtil;
import com.medilink.ui.UserSession;
import com.medilink.util.PasswordUtil;
import com.medilink.util.ValidationException;
import com.medilink.util.Validator;

import javax.swing.*;
import java.util.List;

/**
 * Lets an enterprise admin manage the staff of one department, e.g. the
 * Pharmacy Admin manages Pharmacists in the Dispensary.
 */
public class StaffPanel extends CrudTablePanel<UserAccount> {

    private final OrganizationType department;
    private final RoleType staffRole;
    private final UserDAO userDAO = new UserDAO();

    public StaffPanel(UserSession session, String title, String subtitle,
                      OrganizationType department, RoleType staffRole) {
        super(session, title, subtitle, "ID", "Full name", "Username", "Email", "Status");
        this.department = department;
        this.staffRole = staffRole;
        addButton.setText("Add " + staffRole.getDisplayName().toLowerCase());
    }

    private Organization departmentOrg() {
        return new OrganizationDAO().findByEnterpriseAndType(session.getEnterprise().getId(), department)
                .orElseThrow(() -> new ValidationException("The " + department.getDisplayName()
                        + " department is missing for " + session.getEnterprise().getName() + "."));
    }

    @Override
    protected List<UserAccount> loadItems() {
        return userDAO.findByOrganization(departmentOrg().getId());
    }

    @Override
    protected Object[] toRow(UserAccount u) {
        return new Object[]{u.getId(), u.getFullName(), u.getUsername(), UIUtil.orEmpty(u.getEmail()),
                u.isActive() ? "Active" : "Disabled"};
    }

    @Override
    protected boolean showEditor(UserAccount existing) {
        Organization org = departmentOrg();
        String noun = staffRole.getDisplayName().toLowerCase();
        FormDialog dialog = new FormDialog(this, existing == null ? "Add " + noun : "Edit " + noun);
        JTextField fullName = dialog.addField("Full name", new JTextField(existing == null ? "" : existing.getFullName()));
        JTextField username = dialog.addField("Username", new JTextField(existing == null ? "" : existing.getUsername()));
        JTextField email = dialog.addField("Email", new JTextField(existing == null ? "" : UIUtil.orEmpty(existing.getEmail())));
        JPasswordField password = dialog.addField("Password", new JPasswordField());
        JCheckBox active = dialog.addField("Status", new JCheckBox("Account is active", existing == null || existing.isActive()));
        active.setOpaque(false);
        dialog.addNote(existing == null
                ? "They'll work in " + org.getName() + ". Passwords need at least 6 characters."
                : "Leave the password blank to keep the current one.");

        return dialog.open(() -> {
            String name = Validator.requireMaxLength(fullName.getText(), "Full name", 100);
            String user = Validator.username(username.getText());
            String mail = Validator.optionalEmail(email.getText());
            boolean usernameChanged = existing == null || !existing.getUsername().equalsIgnoreCase(user);
            if (usernameChanged && userDAO.usernameExists(user)) {
                throw new ValidationException("The username \"" + user + "\" is already taken.");
            }
            String raw = new String(password.getPassword());

            if (existing == null) {
                UserAccount u = new UserAccount();
                u.setFullName(name);
                u.setUsername(user);
                u.setEmail(mail);
                u.setRole(RoleFactory.create(staffRole));
                u.setOrganizationId(org.getId());
                u.setActive(active.isSelected());
                u.setPasswordHash(PasswordUtil.hash(Validator.password(raw)));
                userDAO.create(u);
            } else {
                if (!raw.isEmpty()) Validator.password(raw);
                existing.setFullName(name);
                existing.setUsername(user);
                existing.setEmail(mail);
                existing.setActive(active.isSelected());
                DBConnection.getInstance().inTransaction(conn -> {
                    userDAO.update(existing);
                    if (!raw.isEmpty()) userDAO.updatePassword(existing.getId(), raw);
                    return null;
                });
            }
        });
    }

    @Override
    protected void deleteItem(UserAccount u) {
        if (u.getId() == session.getUser().getId()) {
            throw new ValidationException("You can't delete your own account.");
        }
        userDAO.delete(u.getId());
    }

    @Override
    protected String describe(UserAccount u) { return "the account of " + u.getFullName() + " (" + u.getUsername() + ")"; }
}
