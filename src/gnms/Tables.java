package gnms;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Reads records of an entity into a read-only table. */
final class Tables {

    private Tables() {
    }

    /** Runs the entity's SELECT plus an optional condition and returns the number of rows shown. */
    static int fill(Connection con, JTable table, Entity entity, String condition, Object... values)
            throws SQLException {
        List<Entity.Column> columns = entity.columns;
        DefaultTableModel model = new DefaultTableModel(
                columns.stream().map(Entity.Column::label).toArray(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        try (PreparedStatement pst = con.prepareStatement(
                entity.select() + " " + condition + " ORDER BY " + entity.key())) {
            for (int i = 0; i < values.length; i++) {
                pst.setObject(i + 1, values[i]);
            }
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Object[] row = new Object[columns.size()];
                    for (int i = 0; i < row.length; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    model.addRow(row);
                }
            }
        }
        table.setModel(model);
        UITheme.fitColumns(table);
        return model.getRowCount();
    }

    /** Search by one column: exact match for numbers, "contains" for everything else. */
    static int search(Connection con, JTable table, Entity entity, Entity.Column column, String text)
            throws SQLException {
        if (column.numeric()) {
            return fill(con, table, entity, "WHERE " + column.name() + " = ?", new BigDecimal(text));
        }
        String escaped = text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return fill(con, table, entity, "WHERE " + column.name() + " LIKE ? ESCAPE '!'", "%" + escaped + "%");
    }
}
