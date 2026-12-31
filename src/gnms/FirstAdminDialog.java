package gnms;

import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Shown once, when the users table is still empty. */
final class FirstAdminDialog {

    private FirstAdminDialog() {
    }

    static void open(JFrame owner) throws SQLException {
        JTextField username = new JTextField(20);
        JTextField fullname = new JTextField(20);
        JTextField email = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 4));
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(new JLabel("Full Name"));
        form.add(fullname);
        form.add(new JLabel("Email"));
        form.add(email);
        form.add(new JLabel("Password (at least " + Passwords.MIN_LENGTH + " characters)"));
        form.add(password);

        while (JOptionPane.showConfirmDialog(owner, form, "Create the first administrator",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String problem = check(username.getText().trim(), fullname.getText().trim(),
                    email.getText().trim(), new String(password.getPassword()));
            if (problem == null) {
                Accounts.createFirstAdmin(username.getText().trim(), new String(password.getPassword()),
                        fullname.getText().trim(), email.getText().trim());
                JOptionPane.showMessageDialog(owner, "Administrator created. You can sign in now.");
                return;
            }
            JOptionPane.showMessageDialog(owner, problem, "Check the form", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static String check(String username, String fullname, String email, String password) {
        String[][] results = {
            {"Username", Validator.username(username)},
            {"Full Name", Validator.name(fullname)},
            {"Email", Validator.email(email)},
            {"Password", Validator.password(password)}};
        for (String[] result : results) {
            if (result[1] != null) {
                return result[0] + " " + result[1];
            }
        }
        return null;
    }
}
