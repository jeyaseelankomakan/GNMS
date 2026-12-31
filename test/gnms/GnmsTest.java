package gnms;

import com.toedter.calendar.JDateChooser;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/**
 * Self-contained tests, no extra libraries needed.
 * Rules only:       java gnms.GnmsTest
 * With a database:  java -Dgnms.config=test.properties gnms.GnmsTest db
 * The database must be a NEW, EMPTY import of database/schema.sql, never the real one.
 */
public class GnmsTest {

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        rules();
        passwords();
        if (args.length > 0 && args[0].equals("db")) {
            if (Accounts.hasUsers()) {
                throw new IllegalStateException("Refusing to run: this database already contains users.");
            }
            UITheme.applyGlobal();
            SwingUtilities.invokeAndWait(() -> {
                try {
                    database();
                } catch (Exception e) {
                    failed++;
                    e.printStackTrace();
                }
            });
        }
        System.out.println(passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("FAILED: " + name);
        }
    }

    private static void ok(String name, String problem) {
        check(name + " -> " + problem, problem == null);
    }

    private static void rejected(String name, String problem, String expected) {
        check(name + " -> " + problem, problem != null && problem.contains(expected));
    }

    // ── Rules ────────────────────────────────────────────────────────────────

    private static void rules() {
        ok("old NIC", Validator.nic("912345678V"));
        ok("new NIC", Validator.nic("200012345678"));
        rejected("letters as NIC", Validator.nic("abcdefghij"), "digits");
        rejected("11-digit NIC", Validator.nic("20001234567"), "digits");
        ok("Tamil name", Validator.name("\u0B95\u0BC1\u0BAE\u0BBE\u0BB0\u0BCD"));
        ok("Sinhala name", Validator.name("\u0DC1\u0DCA\u200D\u0DBB\u0DD3"));
        ok("name with initials", Validator.name("K. O'Brien-Silva"));
        rejected("digits in name", Validator.name("Kumar1"), "letters");
        ok("real address", Validator.text("No. 12/A, Main St"));
        rejected("symbols only", Validator.text("---"), "letters or numbers");
        rejected("short password", Validator.password("1234567"), "at least");

        LocalDate today = LocalDate.now();
        ok("today is not the future", Validator.notFuture(today));
        rejected("tomorrow", Validator.notFuture(today.plusDays(1)), "future");

        Map<String, Object> row = new HashMap<>();
        row.put("distribution_date", today);
        row.put("status", "pending");
        ok("welfare today", Validator.welfare(row, true));
        row.put("distribution_date", today.minusDays(1));
        rejected("new pending welfare yesterday", Validator.welfare(row, true), "before today");
        ok("update old welfare", Validator.welfare(row, false));

        row.put("activity_date", today.plusDays(9));
        row.put("status", "planned");
        ok("planned future activity", Validator.community(row, true));
        row.put("status", "completed");
        rejected("completed future activity", Validator.community(row, true), "future");

        row.put("issue_date", today.minusDays(30));
        row.put("validity_period", today.plusDays(30));
        rejected("new certificate with old date", Validator.certificate(row, true), "today");
        ok("update old certificate", Validator.certificate(row, false));
    }

    private static void passwords() {
        String hash = Passwords.hash("correct horse");
        check("hash hides password", !hash.contains("correct"));
        check("hash matches", Passwords.matches("correct horse", hash));
        check("wrong password", !Passwords.matches("wrong horse", hash));
        check("same password, new salt", !hash.equals(Passwords.hash("correct horse")));
        check("old plain-text password", Passwords.matches("secret", "secret"));
        check("hash is not a password", !Passwords.matches(hash, hash));
        check("damaged hash", !Passwords.matches("x", "pbkdf2$abc$def$ghi"));
    }

    // ── Screens against a real database ──────────────────────────────────────

    private static void database() throws Exception {
        Accounts.createFirstAdmin("admin", "admin-password", "Admin", "admin@example.com");
        check("wrong password refused", !Accounts.signIn("admin", "nope", Session.Role.ADMIN));
        check("wrong role refused", !Accounts.signIn("admin", "admin-password", Session.Role.CLERK));
        check("admin signs in", Accounts.signIn("admin", "admin-password", Session.Role.ADMIN));

        user users = new user();
        fill(users, "user", "officer", "pass", "officer-pass", "name", "Officer", "mail", "o@example.com");
        rejected("role not selected", form(users).insertRecord(), "Role must be selected");
        fill(users, "urole", "gn_officer");
        ok("add user, automatic ID", form(users).insertRecord());
        fill(users, "id", "2", "user", "second");
        rejected("duplicate ID", form(users).insertRecord(), "already exists");
        check("password stored as hash", Passwords.isHashed(value("SELECT password FROM users WHERE user_id=2")));
        check("no password column on screen", ((JTable) get(users, "table")).getColumnCount() == 5);
        select(users, 1);
        fill(users, "name", "Officer Two");
        ok("update user, empty password", form(users).updateRecord());
        check("password kept", Accounts.signIn("officer", "officer-pass", Session.Role.GN_OFFICER));
        Accounts.signIn("admin", "admin-password", Session.Role.ADMIN);
        select(users, 0);
        fill(users, "urole", "clerk");
        rejected("admin cannot demote own account", form(users).updateRecord(), "must keep the admin role");
        ((JTable) get(users, "table")).setRowSelectionInterval(1, 1);
        check("form follows the arrow keys", text(users, "id").equals("2"));
        select(users, 0);
        rejected("delete own account", form(users).deleteRecord(), "cannot be deleted");

        run("INSERT INTO users VALUES (3,'old','plain-pass','Old Clerk','c@example.com','clerk')");
        GN gn = new GN();
        fill(gn, "code", "NW/12", "name", "Town", "uid", "2");
        ok("add GN", form(gn).insertRecord());
        check("GN created_by is the signed-in user", value("SELECT created_by FROM gn").equals("1"));
        check("GN user_id is the typed one", value("SELECT user_id FROM gn").equals("2"));
        select(gn, 0);
        check("GN row click keeps both fields apart", text(gn, "by").equals("1") && text(gn, "uid").equals("2"));
        clerk clerks = new clerk();
        fill(clerks, "nam", "Old Clerk", "use", "3", "ass", "1");
        ok("add clerk", form(clerks).insertRecord());

        check("plain-text user signs in", Accounts.signIn("old", "plain-pass", Session.Role.CLERK));
        check("plain text replaced", Passwords.isHashed(value("SELECT password FROM users WHERE user_id=3")));
        clerkScreens();
        Accounts.signIn("officer", "officer-pass", Session.Role.GN_OFFICER);
        officerScreens();
    }

    private static void clerkScreens() throws Exception {
        citizenmanage citizens = new citizenmanage();
        check("clerk has no UPDATE", !((JButton) get(citizens, "update")).isVisible());
        check("clerk has no DELETE", !((JButton) get(citizens, "delete")).isVisible());
        fill(citizens, "iden", "912345678V", "user", "\u0B95\u0BC1\u0BAE\u0BBE\u0BB0\u0BCD", "ad", "No. 12/A, Main St",
                "gen", "Male", "mar", "Single", "occ", "Farmer");
        rejected("no date of birth", form(citizens).insertRecord(), "Date of Birth must be selected");
        fill(citizens, "cal", LocalDate.of(1991, 5, 1));
        ok("clerk adds citizen without email and head", form(citizens).insertRecord());
        check("Tamil name stored", value("SELECT fullname FROM citizens").startsWith("\u0B95\u0BC1"));
        check("date stored exactly", value("SELECT dob FROM citizens").equals("1991-05-01"));
        select(citizens, 0);
        rejected("clerk cannot update", form(citizens).updateRecord(), "permission");
        rejected("clerk cannot delete", form(citizens).deleteRecord(), "permission");
        for (Class<?> screen : new Class<?>[]{Home_Page_GN.class, Home_Page_Admin.class, user.class, citizen_select.class,
            family_select.class, citizensearch.class, Ceritificates.class, search.class}) {
            boolean refused = false;
            try {
                screen.getDeclaredConstructor().newInstance();
            } catch (java.lang.reflect.InvocationTargetException e) {
                refused = e.getCause() instanceof SecurityException;
            }
            check("clerk refused at " + screen.getSimpleName(), refused);
        }
    }

    private static void officerScreens() throws Exception {
        LocalDate today = LocalDate.now();
        run("INSERT INTO citizens VALUES (2,'200012345678','Second','Town',NULL,NULL,'2000-01-01',"
                + "'Female','Single','Teacher',1,1,'2026-01-01')");

        citizenmanage citizens = new citizenmanage();
        rejected("update, nothing selected", form(citizens).updateRecord(), "select a record");
        rejected("delete, nothing selected", form(citizens).deleteRecord(), "select a record");
        select(citizens, 0);
        ok("empty columns can be clicked and saved", form(citizens).updateRecord());
        fill(citizens, "fam", "0");
        ok("old family head 0 is saved as empty", form(citizens).updateRecord());
        check("family head empty", value("SELECT family_head_id FROM citizens WHERE citizen_id=1") == null);
        JDateChooser birth = (JDateChooser) get(citizens, "cal");
        ((JTextComponent) birth.getDateEditor().getUiComponent()).setText("rubbish");
        rejected("invalid typed date", form(citizens).updateRecord(), "must be selected");
        select(citizens, 0);
        gnms.Field.money("x", (JTextComponent) get(citizens, "occ")).show(12345678.5d);
        check("large DOUBLE amount", text(citizens, "occ").equals("12345678.5"));
        select(citizens, 0);
        rejected("add while a record is selected", form(citizens).insertRecord(), "CLEAR");

        Disaster disasters = new Disaster();
        fill(disasters, "type", "flood", "occ", today, "loc", "Zone 4", "sev", "high", "sta", "ongoing");
        ok("add disaster, optional numbers empty", form(disasters).insertRecord());
        select(disasters, 0);
        fill(disasters, "sta", "resolved");
        ok("update disaster", form(disasters).updateRecord());
        check("disaster updated", value("SELECT status FROM disasters").equals("resolved"));

        run("INSERT INTO certificate VALUES (1,1,'birth','2020-02-03','job','A0','2030-01-01','active')");
        Ceritificates certificates = new Ceritificates();
        select(certificates, 0);
        fill(certificates, "sta", "cancelled");
        ok("cancel an old certificate", form(certificates).updateRecord());
        check("old issue date kept", value("SELECT issue_date FROM certificate").equals("2020-02-03"));

        Walfare welfare = new Walfare();
        fill(welfare, "cit", "1", "type", "samurdhi", "amo", "-5", "dat", today, "sta", "pending");
        rejected("negative amount", form(welfare).insertRecord(), "negative");
        fill(welfare, "amo", "1e9");
        rejected("exponent as amount", form(welfare).insertRecord(), "must be an amount");
        fill(welfare, "amo", "1,500.50", "cit", "99");
        rejected("unknown citizen", form(welfare).insertRecord(), "does not exist");
        fill(welfare, "cit", "1");
        ok("welfare for today", form(welfare).insertRecord());

        Law_manage law = new Law_manage();
        fill(law, "type", "theft", "dat", today, "loc", "Town", "dis", "2 bikes stolen.", "com", "1", "acc", "1",
                "stat", "reported");
        rejected("same person", form(law).insertRecord(), "cannot be the same");
        fill(law, "acc", "2");
        ok("add incident", form(law).insertRecord());

        community activities = new community();
        fill(activities, "name", "Camp", "type", "meeting", "act", today.plusDays(9), "loc", "Hall", "par", "0",
                "sta", "planned");
        ok("planned activity", form(activities).insertRecord());
        proprety_management property = new proprety_management();
        fill(property, "own", "1", "pro", "vacant", "ad", "12/A", "reg", today, "cur", "100", "sta", "legal");
        ok("add property", form(property).insertRecord());
        familymanage families = new familymanage();
        fill(families, "head", "1", "ad", "12/A", "mem", "4", "in", "0");
        ok("add family", form(families).insertRecord());
        voter voters = new voter();
        fill(voters, "c", "912345678V", "e", "Jaffna", "r", today, "s", "Active");
        ok("add voter", form(voters).insertRecord());
        select(voters, 0);
        ok("delete voter", form(voters).deleteRecord());
        ok("add voter again", insertVoter(voters, today));
        select(citizens, 0);
        rejected("delete citizen in use", form(citizens).deleteRecord(), "used by other records");

        search global = new search();
        check("search by NIC", global.showCitizen("91234-5678 v"));
        check("search by ID", global.showCitizen("2"));
        javax.swing.JTabbedPane tabs = (javax.swing.JTabbedPane) get(global, "tabs");
        check("family found through its head: " + tabs.getTitleAt(1), tabs.getTitleAt(1).equals("Family (1)"));
        check("unknown citizen", !global.showCitizen("77"));

        try (Connection con = DB.getConnection()) {
            JTable table = new JTable();
            for (Entity entity : Entity.values()) {
                for (Entity.Column column : entity.columns) {
                    Tables.search(con, table, entity, column, column.numeric() ? "1" : "a%_!");
                }
            }
            check("every search field works", true);
            check("text search", Tables.search(con, table, Entity.CITIZENS, Entity.CITIZENS.columns.get(1), "9123") == 1);
            check("date search", Tables.search(con, table, Entity.CITIZENS, Entity.CITIZENS.columns.get(6), "1991-05") == 1);
        }
        for (Class<?> screen : new Class<?>[]{Home_Page_GN.class, citizensearch.class, communitysearch.class,
            Disaster_Search.class, familysearch.class, Law_manage_search.class, proprety_search.class,
            voter_search.class, Walfare_search.class, Ceritificates_search.class, Notepad.class}) {
            screen.getDeclaredConstructor().newInstance();
        }
        check("every search screen opens", true);
    }

    private static String insertVoter(voter voters, LocalDate date) throws Exception {
        form(voters).clear();
        fill(voters, "c", "912345678V", "e", "Jaffna", "r", date, "s", "Active");
        return form(voters).insertRecord();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private static Object get(JFrame screen, String name) throws Exception {
        Field field = screen.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(screen);
    }

    private static CrudForm form(JFrame screen) throws Exception {
        return (CrudForm) get(screen, "form");
    }

    private static String text(JFrame screen, String name) throws Exception {
        return ((JTextComponent) get(screen, name)).getText();
    }

    private static void fill(JFrame screen, Object... namesAndValues) throws Exception {
        for (int i = 0; i < namesAndValues.length; i += 2) {
            Object value = namesAndValues[i + 1];
            switch (get(screen, (String) namesAndValues[i])) {
                case JComboBox<?> box -> box.setSelectedItem(value);
                case JDateChooser chooser -> chooser.setDate(
                        Date.from(((LocalDate) value).atStartOfDay(ZoneId.systemDefault()).toInstant()));
                case JTextComponent input -> input.setText((String) value);
                default -> throw new IllegalArgumentException("Cannot fill " + namesAndValues[i]);
            }
        }
    }

    /** Reloads the table and clicks a row. */
    private static void select(JFrame screen, int row) throws Exception {
        form(screen).load();
        ((JTable) get(screen, "table")).setRowSelectionInterval(row, row);
        form(screen).rowClicked();
    }

    private static void run(String sql) throws Exception {
        try (Connection con = DB.getConnection(); Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    private static String value(String sql) throws Exception {
        try (Connection con = DB.getConnection(); Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getString(1);
        }
    }
}
