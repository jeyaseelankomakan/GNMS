package gnms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.Timer;

/** Parts shared by the three home pages. */
final class Dashboard {

    private static final int CLOCK_INTERVAL_MS = 1000;
    private static final int PREVIEW_COLUMNS = 4;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH);

    private Dashboard() {
    }

    /** Shows the time every second and stops when the window closes. */
    static Timer startClock(JFrame owner, JLabel label) {
        Timer timer = new Timer(CLOCK_INTERVAL_MS, event -> label.setText(LocalTime.now().format(CLOCK)));
        timer.setInitialDelay(0);
        owner.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent event) {
                timer.stop();
            }
        });
        timer.start();
        return timer;
    }

    static void showCount(Connection con, JLabel label, Entity entity) throws SQLException {
        try (PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM " + entity.table);
                ResultSet rs = pst.executeQuery()) {
            rs.next();
            label.setText(String.valueOf(rs.getInt(1)));
        }
    }

    /** Lists the records with only their first few columns visible. */
    static void preview(Connection con, JTable table, Entity entity) throws SQLException {
        Tables.fill(con, table, entity, "");
        while (table.getColumnCount() > PREVIEW_COLUMNS) {
            table.removeColumn(table.getColumnModel().getColumn(PREVIEW_COLUMNS));
        }
        UITheme.fitColumns(table);
    }
}
