package gnms;

import java.awt.Component;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/** Turns database errors into messages an office user can act on. */
final class DbErrors {

    private static final Logger LOG = Logger.getLogger(DbErrors.class.getName());

    private DbErrors() {
    }

    static String describe(SQLException e) {
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (state.startsWith("08")) {
            return "Cannot connect to the database. Check that MySQL is running.";
        }
        return switch (e.getErrorCode()) {
            case 1045, 1044 -> "The database refused the login. Check config.properties.";
            case 1049 -> "The GNMS database does not exist. Import database/schema.sql first.";
            case 1062 -> "This ID or value already exists. Please use a different one.";
            case 1451 -> "This record is used by other records, so it cannot be deleted or changed.";
            case 1452 -> "A linked ID or NIC does not exist. Check the Citizen, User, GN or NIC value.";
            case 1048 -> "A required field is empty: " + e.getMessage();
            case 1406 -> "A value is too long: " + e.getMessage();
            default -> "Database error: " + e.getMessage();
        };
    }

    static String log(SQLException e) {
        LOG.log(Level.SEVERE, "Database operation failed", e);
        return describe(e);
    }

    static void show(Component parent, SQLException e) {
        JOptionPane.showMessageDialog(parent, log(e), "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
