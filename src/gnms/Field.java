package gnms;

import com.toedter.calendar.JDateChooser;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.function.Function;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.text.JTextComponent;

/** Connects one input component to one database column. */
final class Field {

    enum Kind { KEY, INTEGER, COUNT, MONEY, TEXT, CHOICE, DATE, PASSWORD, CREATED_BY, CREATED_DATE }

    /** A value that cannot be saved; the message is shown to the user. */
    static final class InvalidInput extends Exception {
        InvalidInput(String message) {
            super(message);
        }
    }

    final Kind kind;
    final String column;
    /** Null for audit fields, which are never typed. */
    final JComponent input;
    private final Function<String, String> textRule;
    private Function<LocalDate, String> dateRule = date -> null;
    private boolean required = true;

    private Field(Kind kind, String column, JComponent input, Function<String, String> textRule) {
        this.kind = kind;
        this.column = column;
        this.input = input;
        this.textRule = textRule;
    }

    /** Primary key. Leave it empty on ADD to get the next free number. */
    static Field key(String column, JTextComponent input) {
        return new Field(Kind.KEY, column, input, null).optional();
    }

    static Field integer(String column, JTextComponent input) {
        return new Field(Kind.INTEGER, column, input, null);
    }

    /** A whole number that may be 0, unlike an ID. */
    static Field count(String column, JTextComponent input) {
        return new Field(Kind.COUNT, column, input, null);
    }

    static Field money(String column, JTextComponent input) {
        return new Field(Kind.MONEY, column, input, null);
    }

    static Field text(String column, JTextComponent input, Function<String, String> rule) {
        return new Field(Kind.TEXT, column, input, rule);
    }

    static Field password(String column, JTextComponent input) {
        return new Field(Kind.PASSWORD, column, input, Validator::password);
    }

    static Field choice(String column, JComboBox<String> input) {
        return new Field(Kind.CHOICE, column, input, null);
    }

    static Field date(String column, JDateChooser input, Function<LocalDate, String> rule) {
        Field field = new Field(Kind.DATE, column, input, null);
        field.dateRule = rule;
        return field;
    }

    /** Filled from the signed-in user. Not on the form, only in the table. */
    static Field createdBy(String column) {
        return new Field(Kind.CREATED_BY, column, null, null);
    }

    /** Filled with today's date. Not on the form, only in the table. */
    static Field createdDate(String column) {
        return new Field(Kind.CREATED_DATE, column, null, null);
    }

    Field optional() {
        required = false;
        return this;
    }

    boolean isAudit() {
        return kind == Kind.CREATED_BY || kind == Kind.CREATED_DATE;
    }

    boolean isEmpty() {
        return switch (input) {
            case JComboBox<?> box -> box.getSelectedIndex() <= 0;
            case JDateChooser chooser -> chooser.getDate() == null;
            case JTextComponent text -> text.getText().trim().isEmpty();
            default -> throw new IllegalStateException("Unsupported input " + input.getClass());
        };
    }

    /** Reads and checks the input. Returns null for an empty optional field. */
    Object read(String label) throws InvalidInput {
        if (kind == Kind.CREATED_BY) {
            return Session.userId();
        }
        if (kind == Kind.CREATED_DATE) {
            return LocalDate.now();
        }
        if (isEmpty()) {
            if (required) {
                throw new InvalidInput(label + (kind == Kind.CHOICE || kind == Kind.DATE
                        ? " must be selected." : " cannot be empty."));
            }
            return null;
        }
        return switch (kind) {
            case CHOICE -> ((JComboBox<?>) input).getSelectedItem();
            case DATE -> {
                LocalDate date = ((JDateChooser) input).getDate().toInstant()
                        .atZone(ZoneId.systemDefault()).toLocalDate();
                reject(label, dateRule.apply(date));
                yield date;
            }
            case KEY, INTEGER, COUNT -> readInteger(label);
            case MONEY -> readMoney(label);
            default -> {
                String text = ((JTextComponent) input).getText();
                String value = kind == Kind.PASSWORD ? text : text.trim();
                reject(label, textRule.apply(value));
                yield kind == Kind.PASSWORD ? Passwords.hash(value) : value;
            }
        };
    }

    private Integer readInteger(String label) throws InvalidInput {
        try {
            int number = Integer.parseInt(((JTextComponent) input).getText().trim());
            if (kind == Kind.COUNT) {
                reject(label, number >= 0 ? null : "cannot be negative.");
                return number;
            }
            if (number == 0 && !required && kind != Kind.KEY) {
                return null; // Older records store "no ID" as 0.
            }
            reject(label, number > 0 ? null : "must be greater than 0.");
            return number;
        } catch (NumberFormatException e) {
            throw new InvalidInput(label + " must be a whole number.");
        }
    }

    private BigDecimal readMoney(String label) throws InvalidInput {
        String text = ((JTextComponent) input).getText().trim().replace(",", "");
        reject(label, text.startsWith("-") ? "cannot be negative." : null);
        reject(label, text.matches("\\d{1,13}(\\.\\d{1,2})?") ? null : "must be an amount such as 1500 or 1500.50.");
        return new BigDecimal(text);
    }

    private static void reject(String label, String problem) throws InvalidInput {
        if (problem != null) {
            throw new InvalidInput(label + " " + problem);
        }
    }

    /** Shows a database value; null clears the input. */
    void show(Object value) {
        if (isAudit()) {
            return;
        }
        switch (input) {
            case JComboBox<?> box -> selectIgnoringCase(box, value);
            case JDateChooser chooser -> chooser.setDate(toDate(value));
            case JTextComponent text -> text.setText(toText(value));
            default -> throw new IllegalStateException("Unsupported input " + input.getClass());
        }
    }

    /** Large amounts in DOUBLE columns must not appear as 1.0E7. */
    private static String toText(Object value) {
        return switch (value) {
            case null -> "";
            case Double number -> BigDecimal.valueOf(number).toPlainString();
            default -> value.toString();
        };
    }

    private static void selectIgnoringCase(JComboBox<?> box, Object value) {
        box.setSelectedIndex(0);
        for (int i = 1; value != null && i < box.getItemCount(); i++) {
            if (box.getItemAt(i).toString().equalsIgnoreCase(value.toString().trim())) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private static Date toDate(Object value) {
        return switch (value) {
            case null -> null;
            case LocalDateTime time -> Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
            case Date date -> new Date(date.getTime());
            default -> throw new IllegalStateException("Not a date: " + value);
        };
    }
}
