package gnms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.IntFunction;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.text.JTextComponent;

/** Shared ADD / UPDATE / DELETE / CLEAR behaviour of every management screen. */
final class CrudForm {

    private final JFrame owner;
    private final JTable table;
    private final Entity entity;
    private final List<Field> fields;
    private final Field key;
    private BiFunction<Map<String, Object>, Boolean, String> rowRule = (row, adding) -> null;
    private IntFunction<String> deleteRule = id -> null;
    /** Key of the record chosen in the table, or null while entering a new one. */
    private Integer selectedId;

    /** The first field must be the primary key. */
    CrudForm(JFrame owner, JTable table, Entity entity, Field... fields) {
        this.owner = owner;
        this.table = table;
        this.entity = entity;
        this.fields = List.of(fields);
        this.key = fields[0];
        // Also follows the arrow keys and dragging, so the form always shows the highlighted row.
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                rowClicked();
            }
        });
        key.input.setToolTipText("Leave empty to get the next number automatically");
    }

    /** Extra check that needs several fields; receives the values and whether this is an ADD. */
    CrudForm rowRule(BiFunction<Map<String, Object>, Boolean, String> rule) {
        rowRule = rule;
        return this;
    }

    CrudForm deleteRule(IntFunction<String> rule) {
        deleteRule = rule;
        return this;
    }

    /** Finishes the screen: hides buttons the user may not use, applies theme and layout, loads the data. */
    void start(JButton add, JButton update, JButton delete, JButton clear) {
        update.setVisible(Session.canEdit());
        delete.setVisible(Session.canEdit());
        UITheme.applyTo(owner);
        JButton[] buttons = Session.canEdit()
                ? new JButton[]{add, update, delete, clear} : new JButton[]{add, clear};
        ScreenLayout.management(owner, table, fields, this::label, buttons);
        clear();
        load();
    }

    void load() {
        try (Connection con = DB.getConnection()) {
            Tables.fill(con, table, entity, "");
        } catch (SQLException e) {
            DbErrors.show(owner, e);
        }
    }

    void clear() {
        selectedId = null;
        fields.forEach(field -> field.show(null));
        ((JTextComponent) key.input).setEditable(true);
        table.clearSelection();
    }

    void rowClicked() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return;
        }
        int row = table.convertRowIndexToModel(viewRow);
        for (Field field : fields) {
            int column = indexOf(field.column);
            field.show(column < 0 ? null : table.getModel().getValueAt(row, column));
        }
        selectedId = ((Number) table.getModel().getValueAt(row, 0)).intValue();
        ((JTextComponent) key.input).setEditable(false);
    }

    private int indexOf(String column) {
        for (int i = 0; i < entity.columns.size(); i++) {
            if (entity.columns.get(i).name().equals(column)) {
                return i;
            }
        }
        return -1;
    }

    void add() {
        report(insertRecord(), "added");
    }

    void update() {
        report(updateRecord(), "updated");
    }

    void delete() {
        String problem = deleteProblem();
        if (problem == null) {
            int answer = JOptionPane.showConfirmDialog(owner,
                    "Are you sure you want to delete " + entity.title + " " + selectedId + "?",
                    "Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            problem = deleteRecord();
        }
        report(problem, "deleted");
    }

    private void report(String problem, String action) {
        if (problem != null) {
            JOptionPane.showMessageDialog(owner, problem, entity.title, JOptionPane.WARNING_MESSAGE);
            return;
        }
        clear();
        load();
        JOptionPane.showMessageDialog(owner, entity.title + " " + action + " successfully.");
    }

    // ── Database work. Each method returns an error message, or null on success. ──

    String insertRecord() {
        if (selectedId != null) {
            return "This record already exists. Press CLEAR before adding a new one.";
        }
        try {
            Map<String, Object> row = readAll(true);
            try (Connection con = DB.getConnection()) {
                if (row.get(key.column) == null) {
                    row.put(key.column, nextId(con));
                }
                String marks = String.join(", ", java.util.Collections.nCopies(row.size(), "?"));
                execute(con, "INSERT INTO " + entity.table + " (" + String.join(", ", row.keySet())
                        + ") VALUES (" + marks + ")", new ArrayList<>(row.values()));
            }
            return null;
        } catch (Field.InvalidInput e) {
            return e.getMessage();
        } catch (SQLException e) {
            return DbErrors.log(e);
        }
    }

    String updateRecord() {
        String problem = editProblem();
        if (problem != null) {
            return problem;
        }
        try {
            Map<String, Object> row = readAll(false);
            row.remove(key.column);
            List<Object> values = new ArrayList<>(row.values());
            values.add(selectedId);
            String assignments = String.join(", ", row.keySet().stream().map(column -> column + "=?").toList());
            try (Connection con = DB.getConnection()) {
                return execute(con, "UPDATE " + entity.table + " SET " + assignments
                        + " WHERE " + key.column + "=?", values) > 0 ? null : "This record no longer exists.";
            }
        } catch (Field.InvalidInput e) {
            return e.getMessage();
        } catch (SQLException e) {
            return DbErrors.log(e);
        }
    }

    String deleteRecord() {
        String problem = deleteProblem();
        if (problem != null) {
            return problem;
        }
        try (Connection con = DB.getConnection()) {
            return execute(con, "DELETE FROM " + entity.table + " WHERE " + key.column + "=?",
                    List.of(selectedId)) > 0 ? null : "This record no longer exists.";
        } catch (SQLException e) {
            return DbErrors.log(e);
        }
    }

    private String editProblem() {
        if (!Session.canEdit()) {
            return "You do not have permission to change records.";
        }
        return selectedId == null ? "Please select a record in the table first." : null;
    }

    private String deleteProblem() {
        String problem = editProblem();
        return problem != null ? problem : deleteRule.apply(selectedId);
    }

    private Map<String, Object> readAll(boolean adding) throws Field.InvalidInput {
        Map<String, Object> row = new LinkedHashMap<>();
        for (Field field : fields) {
            boolean keepStored = !adding
                    && (field.isAudit() || field.kind == Field.Kind.PASSWORD && field.isEmpty());
            if (!keepStored) {
                row.put(field.column, field.read(label(field)));
            }
        }
        String problem = rowRule.apply(row, adding);
        if (problem != null) {
            throw new Field.InvalidInput(problem);
        }
        return row;
    }

    private String label(Field field) {
        return field.kind == Field.Kind.PASSWORD ? "Password" : entity.label(field.column);
    }

    private int nextId(Connection con) throws SQLException {
        try (PreparedStatement pst = con.prepareStatement(
                "SELECT COALESCE(MAX(" + key.column + "), 0) + 1 FROM " + entity.table);
                ResultSet rs = pst.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static int execute(Connection con, String sql, List<Object> values) throws SQLException {
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            for (int i = 0; i < values.size(); i++) {
                pst.setObject(i + 1, values.get(i));
            }
            return pst.executeUpdate();
        }
    }
}
