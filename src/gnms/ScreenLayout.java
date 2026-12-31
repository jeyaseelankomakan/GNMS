package gnms;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Gives screens of the same kind the same alignment. Runs after initComponents(), so positions set
 * in the form designer do not matter for the components placed here.
 */
final class ScreenLayout {

    private static final int WIDTH = 970;
    private static final int HEIGHT = 530;
    private static final int MARGIN = 20;
    private static final int LABEL_HEIGHT = 20;
    private static final int INPUT_HEIGHT = 30;
    private static final int ROW_HEIGHT = 58;
    private static final int BUTTON_GAP = 10;
    private static final Font TITLE = new Font("Segoe UI", Font.BOLD, 20);

    private static final int FORM_WIDTH = 390;
    private static final int FORM_TOP = 60;
    private static final int FORM_BUTTONS_Y = 440;
    private static final int COLUMN_GAP = 10;
    /** More fields than this are shown in two columns. */
    private static final int ONE_COLUMN_FIELDS = 6;

    private static final int SEARCH_HEIGHT = 160;

    private static final int HOME_MENU_WIDTH = 220;
    private static final int HOME_HEADER_HEIGHT = 80;
    private static final int CARD_WIDTH = 130;
    private static final int CARD_HEIGHT = 150;

    private ScreenLayout() {
    }

    // ── Management screens: form on the left, table on the right ──────────────

    static void management(JFrame owner, JTable table, List<Field> fields, Function<Field, String> labelText,
            JButton... buttons) {
        List<Field> visible = fields.stream().filter(field -> !field.isAudit()).toList();
        Container form = visible.get(0).input.getParent();
        Container records = tablePanel(table);
        form.doLayout();
        List<JLabel> labels = visible.stream().map(field -> labelAbove(form, field.input)).toList();

        absolute(owner.getContentPane(), form, records);
        form.setBounds(0, 0, FORM_WIDTH, HEIGHT);
        records.setBounds(FORM_WIDTH, 0, WIDTH - FORM_WIDTH, HEIGHT);

        int columns = visible.size() > ONE_COLUMN_FIELDS ? 2 : 1;
        int width = (FORM_WIDTH - 2 * MARGIN - (columns - 1) * COLUMN_GAP) / columns;
        for (int i = 0; i < visible.size(); i++) {
            int x = MARGIN + i % columns * (width + COLUMN_GAP);
            int y = FORM_TOP + i / columns * ROW_HEIGHT;
            JLabel label = labels.get(i);
            label.setText(labelText.apply(visible.get(i)));
            label.setLabelFor(visible.get(i).input);
            label.setBounds(x, y, width, LABEL_HEIGHT);
            visible.get(i).input.setBounds(x, y + LABEL_HEIGHT, width, INPUT_HEIGHT);
        }
        buttonRow(MARGIN, FORM_BUTTONS_Y, FORM_WIDTH - 2 * MARGIN, buttons);

        title(records, 45);
        windowButtons(records);
        scrollPane(table).setBounds(MARGIN, 95, records.getWidth() - 2 * MARGIN, HEIGHT - 95 - MARGIN);
        resize(owner);
    }

    // ── Search screens: criteria on top, table below ──────────────────────────

    static void searching(JFrame owner, JTable table, JComponent choice, JComponent input) {
        final int choiceWidth = 170;
        final int inputWidth = 250;
        Container criteria = choice.getParent();
        Container records = tablePanel(table);
        criteria.doLayout();
        JLabel choiceLabel = labelAbove(criteria, choice);
        JLabel inputLabel = labelAbove(criteria, input);

        absolute(owner.getContentPane(), criteria, records);
        criteria.setBounds(0, 0, WIDTH, SEARCH_HEIGHT);
        records.setBounds(0, SEARCH_HEIGHT, WIDTH, HEIGHT - SEARCH_HEIGHT);

        int x = (WIDTH - choiceWidth - BUTTON_GAP - inputWidth) / 2;
        int inputX = x + choiceWidth + BUTTON_GAP;
        choiceLabel.setBounds(x, 50, choiceWidth, LABEL_HEIGHT);
        choice.setBounds(x, 70, choiceWidth, INPUT_HEIGHT);
        inputLabel.setBounds(inputX, 50, inputWidth, LABEL_HEIGHT);
        input.setBounds(inputX, 70, inputWidth, INPUT_HEIGHT);
        buttonRow(WIDTH / 2 - 95, 115, 190, childrenOf(criteria, JButton.class).toArray(JButton[]::new));

        title(criteria, 8);
        windowButtons(criteria);
        scrollPane(table).setBounds(MARGIN, 10, WIDTH - 2 * MARGIN, records.getHeight() - 10 - MARGIN);
        resize(owner);
    }

    // ── Home pages ────────────────────────────────────────────────────────────

    /** Places the title on the left and the user's name next to the window buttons. */
    static void homeHeader(JFrame owner, JPanel header, JLabel title, JLabel picture, JLabel welcome) {
        absolute(header);
        header.setPreferredSize(new Dimension(WIDTH, HOME_HEADER_HEIGHT));
        header.setBounds(0, 0, WIDTH, HOME_HEADER_HEIGHT);
        title.setBounds(MARGIN, 0, 450, HOME_HEADER_HEIGHT);
        picture.setBounds(690, 15, 50, 50);
        welcome.setBounds(750, 0, 150, HOME_HEADER_HEIGHT);
        windowButtons(header);
        owner.setSize(WIDTH, owner.getHeight());
        owner.setLocationRelativeTo(null);
    }

    /** Puts number cards into a grid; each card is a caption followed by its panel. */
    static void cards(int x, int y, int columns, JComponent... captionsAndPanels) {
        for (int i = 0; i < captionsAndPanels.length / 2; i++) {
            section(captionsAndPanels[2 * i], captionsAndPanels[2 * i + 1],
                    x + i % columns * (CARD_WIDTH + MARGIN), y + i / columns * (CARD_HEIGHT + 45),
                    CARD_WIDTH, CARD_HEIGHT);
        }
    }

    /** A caption with its content directly below it. */
    static void section(JComponent caption, JComponent content, int x, int y, int width, int height) {
        caption.setBounds(x, y, width, LABEL_HEIGHT);
        content.setBounds(x, y + LABEL_HEIGHT + 5, width, height);
    }

    /** Starts every menu entry at the same position, whatever the size of its icon. */
    static void menuEntry(JLabel label) {
        Container row = label.getParent();
        label.setText(label.getText().trim());
        label.setIconTextGap(12);
        absolute(row);
        label.setBounds(12, 0, HOME_MENU_WIDTH - 12, 30);
    }

    // ── Shared parts ──────────────────────────────────────────────────────────

    /** Turns automatic layout off; the windows have a fixed size. */
    static void absolute(Container... containers) {
        for (Container container : containers) {
            container.setLayout(null);
        }
    }

    private static void resize(JFrame owner) {
        owner.getContentPane().setPreferredSize(new Dimension(WIDTH, HEIGHT));
        owner.pack();
        owner.setLocationRelativeTo(null);
    }

    private static JScrollPane scrollPane(JTable table) {
        return (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
    }

    private static Container tablePanel(JTable table) {
        return scrollPane(table).getParent();
    }

    /** The designer puts each caption just above its input. Must run before anything is moved. */
    private static JLabel labelAbove(Container panel, Component input) {
        JLabel nearest = null;
        int best = Integer.MAX_VALUE;
        for (JLabel label : childrenOf(panel, JLabel.class)) {
            int distance = Math.abs(label.getX() - input.getX()) + input.getY() - label.getY();
            if (label.getY() < input.getY() && distance < best) {
                best = distance;
                nearest = label;
            }
        }
        return nearest;
    }

    private static void buttonRow(int x, int y, int width, JButton... buttons) {
        int buttonWidth = (width - (buttons.length - 1) * BUTTON_GAP) / buttons.length;
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setBounds(x + i * (buttonWidth + BUTTON_GAP), y, buttonWidth, INPUT_HEIGHT);
        }
    }

    /** Centres the heading and draws its line at the same width. */
    private static void title(Container panel, int y) {
        JLabel title = childrenOf(panel, JLabel.class).stream()
                .filter(label -> label.getFont().isBold() && !isWindowButton(label))
                .findFirst().orElseThrow();
        title.setFont(TITLE);
        Dimension size = title.getPreferredSize();
        int x = (panel.getWidth() - size.width) / 2;
        title.setBounds(x, y, size.width, size.height);
        childrenOf(panel, JPanel.class).stream()
                .filter(line -> line.getComponentCount() == 0)
                .forEach(line -> line.setBounds(x, y + size.height + 2, size.width, 4));
    }

    private static void windowButtons(Container panel) {
        for (JLabel label : childrenOf(panel, JLabel.class)) {
            if (isWindowButton(label)) {
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBounds(panel.getWidth() - ("X".equals(label.getText()) ? 35 : 65), 2, 30, 30);
            }
        }
    }

    private static boolean isWindowButton(JLabel label) {
        return "X".equals(label.getText()) || "-".equals(label.getText());
    }

    private static <T extends Component> List<T> childrenOf(Container parent, Class<T> type) {
        List<T> found = new ArrayList<>();
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                found.add(type.cast(child));
            }
        }
        return found;
    }
}
