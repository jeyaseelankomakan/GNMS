package gnms;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/**
 * GNMS UI Theme Utility
 * Apply UITheme.applyGlobal() once at startup, then use the helper
 * methods in each form constructor AFTER initComponents().
 */
public class UITheme {

    // ── Brand palette ─────────────────────────────────────────────────────────
    public static final Color PRIMARY      = new Color(130, 0, 0);
    public static final Color PRIMARY_DARK = new Color(80, 0, 0);
    public static final Color PRIMARY_HOVER= new Color(170, 20, 20);
    public static final Color PRIMARY_LIGHT= new Color(255, 235, 235);
    public static final Color BG           = new Color(250, 248, 248);
    public static final Color TEXT_MAIN    = new Color(25,  25,  25);
    public static final Color TEXT_MUTED   = new Color(130, 130, 130);
    public static final Color BORDER_IDLE  = new Color(210, 210, 210);
    public static final Color WHITE        = Color.WHITE;

    public static final Color MENU_HOVER = new Color(255, 215, 130);

    private static final int MENU_ICON_SIZE = 32;
    private static final Font TABLE_HEAD = uiFont(Font.BOLD, 12);
    private static final Font TABLE_ROW = uiFont(Font.PLAIN, 12);
    private static final Font TABLE_ROW_SELECTED = uiFont(Font.BOLD, 12);

    // ── Global L&F + UIDefaults ───────────────────────────────────────────────
    public static void applyGlobal() {
        // Use Nimbus as the base L&F
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) { }

        FontUIResource regular = new FontUIResource("Segoe UI", Font.PLAIN, 13);
        FontUIResource bold    = new FontUIResource("Segoe UI", Font.BOLD,  13);
        FontUIResource small   = new FontUIResource("Segoe UI", Font.PLAIN, 12);

        // Fonts
        UIManager.put("defaultFont",          regular);
        UIManager.put("Label.font",           regular);
        UIManager.put("TextField.font",       regular);
        UIManager.put("PasswordField.font",   regular);
        UIManager.put("Button.font",          bold);
        UIManager.put("ComboBox.font",        regular);
        UIManager.put("Table.font",           regular);
        UIManager.put("TableHeader.font",     bold);
        UIManager.put("OptionPane.messageFont", regular);
        UIManager.put("OptionPane.buttonFont",  bold);
        UIManager.put("TitledBorder.font",    bold);
        UIManager.put("ToolTip.font",         small);

        // Colors
        UIManager.put("TextField.background",       new ColorUIResource(WHITE));
        UIManager.put("TextField.foreground",       new ColorUIResource(TEXT_MAIN));
        UIManager.put("TextField.caretForeground",  new ColorUIResource(PRIMARY));
        UIManager.put("PasswordField.caretForeground", new ColorUIResource(PRIMARY));
        UIManager.put("Button.focus",               new ColorUIResource(new Color(0, 0, 0, 0)));

        // ScrollBar
        UIManager.put("ScrollBar.thumb",           new ColorUIResource(new Color(180, 60, 60)));
        UIManager.put("ScrollBar.track",           new ColorUIResource(new Color(235, 235, 235)));
        UIManager.put("ScrollBar.thumbDarkShadow", new ColorUIResource(PRIMARY_DARK));
        UIManager.put("ScrollBar.thumbHighlight",  new ColorUIResource(PRIMARY_HOVER));
        UIManager.put("ScrollBar.width",           10);

        // ToolTip
        UIManager.put("ToolTip.background", new ColorUIResource(new Color(50, 50, 50)));
        UIManager.put("ToolTip.foreground", new ColorUIResource(WHITE));
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(4, 8, 4, 8));

        // Table selection
        UIManager.put("Table.selectionBackground", new ColorUIResource(new Color(150, 0, 0)));
        UIManager.put("Table.selectionForeground", new ColorUIResource(WHITE));
        UIManager.put("Table.gridColor",           new ColorUIResource(new Color(220, 215, 215)));
    }

    /** Unlike "new Font", this also displays Tamil and Sinhala text. */
    private static Font uiFont(int style, int size) {
        return javax.swing.text.StyleContext.getDefaultStyleContext().getFont("Segoe UI", style, size);
    }

    // ── Field helpers ─────────────────────────────────────────────────────────

    /** Applies rounded border, modern font and focus glow to a JTextField. */
    public static void styleTextField(JTextField field) {
        field.setFont(uiFont(Font.PLAIN, 13));
        field.setForeground(TEXT_MAIN);
        field.setBackground(WHITE);
        applyRoundedBorder(field, BORDER_IDLE);
        addFocusBorderEffect(field);
    }

    /** Applies rounded border, modern font and focus glow to a JPasswordField. */
    public static void stylePasswordField(JPasswordField field) {
        field.setFont(uiFont(Font.PLAIN, 13));
        field.setForeground(TEXT_MAIN);
        field.setBackground(WHITE);
        applyRoundedBorder(field, BORDER_IDLE);
        addFocusBorderEffect(field);
    }

    /** Applies rounded border to a JComboBox. */
    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(uiFont(Font.PLAIN, 13));
        box.setForeground(TEXT_MAIN);
        box.setBackground(WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8, BORDER_IDLE),
            BorderFactory.createEmptyBorder(0, 4, 0, 0)
        ));
    }

    private static void applyRoundedBorder(JComponent c, Color borderColor) {
        c.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(8, borderColor),
            BorderFactory.createEmptyBorder(1, 6, 1, 6)
        ));
    }

    private static void addFocusBorderEffect(JComponent c) {
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { applyRoundedBorder(c, PRIMARY); }
            @Override public void focusLost  (FocusEvent e) { applyRoundedBorder(c, BORDER_IDLE); }
        });
    }

    // ── Button helpers ────────────────────────────────────────────────────────

    /**
     * Styles a JButton with the primary red brand color and hover animation.
     */
    public static void stylePrimaryButton(JButton btn) {
        styleButton(btn, PRIMARY, PRIMARY_HOVER, WHITE);
    }

    /**
     * Styles a JButton with a custom base/hover/foreground color.
     */
    public static void styleButton(JButton btn, Color base, Color hover, Color fg) {
        btn.setBackground(base);
        btn.setForeground(fg);
        btn.setFont(uiFont(Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            @Override public void mouseExited (MouseEvent e) { btn.setBackground(base);  }
            @Override public void mousePressed(MouseEvent e) { btn.setBackground(base.darker()); }
            @Override public void mouseReleased(MouseEvent e){ btn.setBackground(hover); }
        });
    }

    // ── Whole screens ─────────────────────────────────────────────────────────

    /** Applies the theme to every input, button and table, and lets the window be dragged. */
    public static void applyTo(JFrame frame) {
        styleChildren(frame.getContentPane());
        MouseAdapter drag = new MouseAdapter() {
            private Point start = new Point();
            @Override public void mousePressed(MouseEvent e) { start = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                Point now = e.getLocationOnScreen();
                frame.setLocation(now.x - start.x, now.y - start.y);
            }
        };
        frame.getContentPane().addMouseListener(drag);
        frame.getContentPane().addMouseMotionListener(drag);
    }

    private static void styleChildren(Container parent) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JPasswordField field) {
                stylePasswordField(field);
            } else if (child instanceof JTextField field) {
                styleTextField(field);
            } else if (child instanceof JComboBox<?> box) {
                styleComboBox(box);
            } else if (child instanceof JButton button) {
                styleByText(button);
            } else if (child instanceof JTable table) {
                styleTable(table);
            } else if (child instanceof com.toedter.calendar.JCalendar calendar) {
                calendar.setWeekOfYearVisible(false);
                calendar.setSundayForeground(WHITE);
                calendar.setWeekdayForeground(WHITE);
            } else if (child instanceof Container container && !isDateChooser(child)) {
                styleChildren(container);
            }
        }
    }

    private static boolean isDateChooser(Component c) {
        return c instanceof com.toedter.calendar.JDateChooser;
    }

    private static void styleByText(JButton button) {
        switch (button.getText() == null ? "" : button.getText().trim().toUpperCase(java.util.Locale.ROOT)) {
            case "ADD", "SEARCH", "SAVE" -> styleButton(button, new Color(170, 30, 30), new Color(200, 50, 50), WHITE);
            case "UPDATE", "PRINT" -> styleButton(button, new Color(0, 100, 160), new Color(0, 130, 200), WHITE);
            case "DELETE" -> styleButton(button, new Color(160, 50, 0), new Color(200, 80, 0), WHITE);
            case "CLEAR" -> styleButton(button, new Color(60, 60, 60), new Color(90, 90, 90), WHITE);
            default -> { }
        }
    }

    // ── Tables ────────────────────────────────────────────────────────────────

    public static void styleTable(JTable table) {
        if (table instanceof rojerusan.RSTableMetro metro) {
            metro.setColorBackgoundHead(PRIMARY_DARK);
            metro.setColorBordeFilas(BORDER_IDLE);
            metro.setFuenteHead(TABLE_HEAD);
            metro.setFuenteFilas(TABLE_ROW);
            metro.setFuenteFilasSelect(TABLE_ROW_SELECTED);
        }
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    /** Makes every column wide enough for its text; scrolls sideways when they do not all fit. */
    public static void fitColumns(JTable table) {
        final int padding = 20;
        final int maxWidth = 280;
        final int sampleRows = 100;
        FontMetrics headFont = table.getFontMetrics(TABLE_HEAD);
        FontMetrics rowFont = table.getFontMetrics(TABLE_ROW_SELECTED);
        int total = 0;
        for (int c = 0; c < table.getColumnCount(); c++) {
            javax.swing.table.TableColumn column = table.getColumnModel().getColumn(c);
            int width = headFont.stringWidth(String.valueOf(column.getHeaderValue()));
            for (int r = 0; r < Math.min(table.getRowCount(), sampleRows); r++) {
                Object value = table.getValueAt(r, c);
                width = Math.max(width, value == null ? 0 : rowFont.stringWidth(value.toString()));
            }
            width = Math.min(width + padding, maxWidth);
            column.setPreferredWidth(width);
            total += width;
        }
        chooseResizeMode(table, total);
    }

    /** Fills the available space, or scrolls when there is too little. Repeated when the window is laid out. */
    private static void chooseResizeMode(JTable table, int needed) {
        final String neededKey = "gnms.neededWidth";
        boolean firstTime = table.getClientProperty(neededKey) == null;
        table.putClientProperty(neededKey, needed);
        if (!(table.getParent() instanceof JViewport viewport)) {
            return;
        }
        Runnable choose = () -> table.setAutoResizeMode(
                (Integer) table.getClientProperty(neededKey) <= viewport.getWidth()
                ? JTable.AUTO_RESIZE_ALL_COLUMNS : JTable.AUTO_RESIZE_OFF);
        choose.run();
        if (firstTime) {
            viewport.addComponentListener(new ComponentAdapter() {
                @Override public void componentResized(ComponentEvent e) { choose.run(); }
            });
        }
    }

    // ── Home page menu ────────────────────────────────────────────────────────

    /** White text and icons, readable on the red menu. */
    public static void styleMenu(Container menu) {
        for (Component child : menu.getComponents()) {
            if (child instanceof JLabel label) {
                label.setForeground(WHITE);
                if (label.getIcon() instanceof ImageIcon icon) {
                    label.setIcon(whiten(icon));
                    ScreenLayout.menuEntry(label);
                }
            } else if (child instanceof Container container) {
                styleMenu(container);
            }
        }
    }

    /** All results have the same size, so the texts next to them line up. */
    private static ImageIcon whiten(ImageIcon icon) {
        int width = MENU_ICON_SIZE;
        int height = MENU_ICON_SIZE;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.drawImage(icon.getImage(), (width - icon.getIconWidth()) / 2, (height - icon.getIconHeight()) / 2, null);
        g.setComposite(AlphaComposite.SrcIn);
        g.setColor(WHITE);
        g.fillRect(0, 0, width, height);
        g.dispose();
        return new ImageIcon(image);
    }

    // ── Rounded border ────────────────────────────────────────────────────────

    public static class RoundedBorder implements Border {
        private final int   radius;
        private final Color color;

        public RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color  = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(x + 1, y + 1, w - 2, h - 2, radius, radius);
            g2.dispose();
        }

        @Override public Insets  getBorderInsets(Component c) { return new Insets(2, 8, 2, 8); }
        @Override public boolean isBorderOpaque() { return false; }
    }
}
