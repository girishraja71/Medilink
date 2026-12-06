package com.medilink.ui;

import com.medilink.dao.DAOException;
import com.medilink.dao.UserDAO;
import com.medilink.model.UserAccount;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Optional;

/** First screen: sign in, then open the work area that matches the user's role. */
public class LoginFrame extends JFrame {

    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final JLabel errorLabel = new JLabel(" ");
    private final JButton signIn = Theme.primaryButton("Sign in");

    public LoginFrame() {
        super("MediLink - Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(880, 540);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(new BrandPanel());
        root.add(buildForm());
        setContentPane(root);

        getRootPane().setDefaultButton(signIn);
        signIn.addActionListener(e -> attemptLogin());
    }

    private JPanel buildForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.CARD);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(0, 24, 0, 24));

        JLabel title = Theme.heading("Sign in");
        title.setFont(Theme.font(Font.BOLD, 24f));
        form.add(left(title));
        form.add(Box.createVerticalStrut(6));
        form.add(left(Theme.muted("Use the account your administrator gave you.")));
        form.add(Box.createVerticalStrut(28));

        form.add(left(fieldLabel("Username")));
        form.add(Box.createVerticalStrut(6));
        form.add(left(sized(username)));
        form.add(Box.createVerticalStrut(16));
        form.add(left(fieldLabel("Password")));
        form.add(Box.createVerticalStrut(6));
        form.add(left(sized(password)));
        form.add(Box.createVerticalStrut(10));

        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.font(Font.PLAIN, 12.5f));
        form.add(left(errorLabel));
        form.add(Box.createVerticalStrut(14));

        signIn.setPreferredSize(new Dimension(320, 40));
        signIn.setMaximumSize(new Dimension(320, 40));
        form.add(left(signIn));

        outer.add(form);
        return outer;
    }

    private void attemptLogin() {
        String user = username.getText().trim();
        String pass = new String(password.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Enter your username and password.");
            return;
        }
        try {
            Optional<UserAccount> account = new UserDAO().authenticate(user, pass);
            if (account.isEmpty()) {
                errorLabel.setText("Incorrect username or password, or the account is disabled.");
                password.setText("");
                password.requestFocusInWindow();
                return;
            }
            UserSession session = UserSession.load(account.get());
            new MainFrame(session).setVisible(true);
            dispose();
        } catch (DAOException e) {
            errorLabel.setText("<html><body style='width:300px'>" + UIUtil.html(e.getMessage()) + "</body></html>");
        } catch (Exception e) {
            e.printStackTrace();
            UIUtil.showError(this, "Could not sign in: " + e.getMessage());
        }
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 13f));
        l.setForeground(Theme.INK);
        return l;
    }

    private static JComponent sized(JComponent c) {
        c.setPreferredSize(new Dimension(320, 38));
        c.setMaximumSize(new Dimension(320, 38));
        return c;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    /** Green left half with the product name and a large pharmacy cross. */
    private static class BrandPanel extends JPanel {
        BrandPanel() {
            setLayout(new BorderLayout());
            setBackground(Theme.PRIMARY);
            setBorder(new EmptyBorder(48, 44, 40, 44));

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            JLabel name = new JLabel("MediLink");
            name.setFont(Theme.font(Font.BOLD, 38f));
            name.setForeground(Color.WHITE);
            JLabel line = new JLabel("<html>Pharmacy restocking, from request<br>to shelf, in one place.</html>");
            line.setFont(Theme.font(Font.PLAIN, 16f));
            line.setForeground(new Color(0xD6E6DF));
            text.add(name);
            text.add(Box.createVerticalStrut(12));
            text.add(line);
            add(text, BorderLayout.NORTH);

            JLabel foot = new JLabel("Pharmacies and suppliers, working from the same orders.");
            foot.setFont(Theme.font(Font.PLAIN, 12f));
            foot.setForeground(new Color(0xA9C7BB));
            add(foot, BorderLayout.SOUTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 22));
            int size = Math.min(getWidth(), getHeight()) * 3 / 5;
            int arm = size / 3;
            int x = getWidth() - size + size / 6;
            int y = getHeight() - size + size / 8;
            g2.fill(new RoundRectangle2D.Float(x + arm, y, arm, size, 18, 18));
            g2.fill(new RoundRectangle2D.Float(x, y + arm, size, arm, 18, 18));
            g2.dispose();
        }
    }
}
