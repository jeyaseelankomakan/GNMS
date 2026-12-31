package gnms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Sign-in and creation of the first administrator. */
final class Accounts {

    private Accounts() {
    }

    static boolean hasUsers() throws SQLException {
        try (Connection con = DB.getConnection();
                PreparedStatement pst = con.prepareStatement("SELECT 1 FROM users LIMIT 1");
                ResultSet rs = pst.executeQuery()) {
            return rs.next();
        }
    }

    /** Starts the session when username, password and role all match. */
    static boolean signIn(String username, String password, Session.Role role) throws SQLException {
        try (Connection con = DB.getConnection();
                PreparedStatement pst = con.prepareStatement(
                        "SELECT user_id, password, role FROM users WHERE username = ?")) {
            pst.setString(1, username);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String stored = rs.getString("password");
                    if (role.name().equalsIgnoreCase(rs.getString("role")) && Passwords.matches(password, stored)) {
                        int id = rs.getInt("user_id");
                        if (!Passwords.isHashed(stored)) {
                            replaceWithHash(con, id, password);
                        }
                        Session.start(id, role);
                        return true;
                    }
                }
            }
            return false;
        }
    }

    /** Upgrades an old plain-text password. If it cannot be saved, the user can still sign in. */
    private static void replaceWithHash(Connection con, int userId, String password) {
        try (PreparedStatement pst = con.prepareStatement("UPDATE users SET password = ? WHERE user_id = ?")) {
            pst.setString(1, Passwords.hash(password));
            pst.setInt(2, userId);
            pst.executeUpdate();
        } catch (SQLException e) {
            DbErrors.log(e);
        }
    }

    static void createFirstAdmin(String username, String password, String fullname, String email)
            throws SQLException {
        try (Connection con = DB.getConnection();
                PreparedStatement pst = con.prepareStatement("INSERT INTO users"
                        + " (user_id, username, password, fullname, email, role) VALUES (1, ?, ?, ?, ?, 'admin')")) {
            pst.setString(1, username);
            pst.setString(2, Passwords.hash(password));
            pst.setString(3, fullname);
            pst.setString(4, email);
            pst.executeUpdate();
        }
    }
}
