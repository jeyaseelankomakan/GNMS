package gnms;

import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Shared behaviour of every "search by field" screen. */
final class SearchForm {

    private final JFrame owner;
    private final JTable table;
    private final Entity entity;
    private final JComboBox<String> choice;
    private final JTextField input;

    SearchForm(JFrame owner, JTable table, Entity entity, JComboBox<String> choice, JTextField input) {
        this.owner = owner;
        this.table = table;
        this.entity = entity;
        this.choice = choice;
        this.input = input;
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement("<-Select->");
        entity.columns.forEach(column -> model.addElement(column.label()));
        choice.setModel(model);
        UITheme.applyTo(owner);
        ScreenLayout.searching(owner, table, choice, input);
        showAll();
    }

    void clear() {
        input.setText("");
        choice.setSelectedIndex(0);
        showAll();
    }

    private void showAll() {
        try (Connection con = DB.getConnection()) {
            Tables.fill(con, table, entity, "");
        } catch (SQLException e) {
            DbErrors.show(owner, e);
        }
    }

    void search() {
        String text = input.getText().trim();
        if (choice.getSelectedIndex() <= 0) {
            warn("Please select a field to search.");
            return;
        }
        if (text.isEmpty()) {
            warn("Please enter a value to search.");
            return;
        }
        Entity.Column column = entity.columns.get(choice.getSelectedIndex() - 1);
        try (Connection con = DB.getConnection()) {
            if (Tables.search(con, table, entity, column, text) == 0) {
                JOptionPane.showMessageDialog(owner, "No records found.");
            }
        } catch (NumberFormatException e) {
            warn(column.label() + " must be a number.");
        } catch (SQLException e) {
            DbErrors.show(owner, e);
        }
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(owner, message, "Search", JOptionPane.WARNING_MESSAGE);
    }
}
