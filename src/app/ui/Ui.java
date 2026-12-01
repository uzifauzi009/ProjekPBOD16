package app.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Kumpulan komponen dan gaya visual agar tampilan aplikasi konsisten.
 */
public final class Ui {
    public static final Color BG = new Color(244, 246, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color NAVY = new Color(22, 34, 56);
    public static final Color NAVY_LIGHT = new Color(35, 51, 78);
    public static final Color ACCENT = new Color(34, 116, 246);
    public static final Color ACCENT_DARK = new Color(22, 91, 204);
    public static final Color GREEN = new Color(20, 156, 104);
    public static final Color RED = new Color(214, 59, 59);
    public static final Color ORANGE = new Color(234, 137, 24);
    public static final Color PURPLE = new Color(126, 84, 214);
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(107, 117, 133);
    public static final Color BORDER = new Color(225, 229, 236);
    public static final Color TABLE_ALT = new Color(248, 250, 253);

    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font VALUE = new Font("Segoe UI", Font.BOLD, 24);

    private Ui() {
    }

    public static void installDefaults() {
        UIManager.put("Label.font", BODY);
        UIManager.put("Button.font", BODY_BOLD);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("Spinner.font", BODY);
        UIManager.put("Table.font", BODY);
        UIManager.put("TableHeader.font", BODY_BOLD);
        UIManager.put("TabbedPane.font", BODY_BOLD);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BODY_BOLD);
        UIManager.put("ToolTip.font", BODY);
        UIManager.put("Table.showGrid", false);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
    }

    public static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BG);
        return panel;
    }

    public static JPanel card() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD);
        panel.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        return panel;
    }

    public static JPanel statCard(String judul, JLabel nilai, Color aksen) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(CARD);
        card.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(14, 14, 14, 14)));

        JPanel bar = new JPanel();
        bar.setBackground(aksen);
        bar.setPreferredSize(new Dimension(5, 10));
        card.add(bar, BorderLayout.WEST);

        JPanel body = new JPanel(new GridLayout(2, 1, 0, 5));
        body.setOpaque(false);
        JLabel label = new JLabel(judul);
        label.setForeground(MUTED);
        label.setFont(BODY);
        nilai.setForeground(TEXT);
        nilai.setFont(VALUE);
        body.add(label);
        body.add(nilai);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY);
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel subtitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SUBTITLE);
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel valueLabel() {
        JLabel label = new JLabel("Rp0");
        label.setFont(VALUE);
        label.setForeground(TEXT);
        return label;
    }

    public static JButton primaryButton(String text) {
        return button(text, ACCENT, Color.WHITE);
    }

    public static JButton successButton(String text) {
        return button(text, GREEN, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return button(text, RED, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return button(text, new Color(235, 239, 245), TEXT);
    }

    public static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(BODY_BOLD);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 16, 9, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);
        return button;
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(BODY);
        field.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(7, 9, 7, 9)));
        return field;
    }

    public static <T> JComboBox<T> comboBox() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setFont(BODY);
        combo.setBackground(Color.WHITE);
        return combo;
    }

    public static JTextArea textArea(boolean editable) {
        JTextArea area = new JTextArea();
        area.setFont(BODY);
        area.setForeground(TEXT);
        area.setBackground(CARD);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(editable);
        area.setBorder(new EmptyBorder(0, 0, 0, 0));
        area.setOpaque(true);
        return area;
    }

    public static JScrollPane scroll(Component component) {
        JScrollPane scroll = new JScrollPane(component);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CARD);
        return scroll;
    }

    public static DefaultTableModel tableModel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(BODY);
        table.setForeground(TEXT);
        table.setBackground(CARD);
        table.setRowHeight(31);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(238, 241, 246));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(BODY_BOLD);
        header.setForeground(new Color(71, 85, 105));
        header.setBackground(new Color(248, 250, 252));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD : TABLE_ALT);
                }
                setBorder(new EmptyBorder(0, 7, 0, 7));
                return c;
            }
        });
        return table;
    }

    public static void rightAlign(JTable table, int column) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(column).setCellRenderer(renderer);
    }

    public static String rupiah(double nilai) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        format.setMinimumFractionDigits(0);
        format.setMaximumFractionDigits(0);
        return format.format(nilai);
    }

    public static String persen(double nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "%.1f%%", nilai);
    }

    /**
     * Menerima 1000000, 1.000.000, atau 1.000.000,50.
     */
    public static double parseAmount(String raw) {
        if (raw == null) {
            throw new NumberFormatException("Nominal kosong.");
        }
        String teks = raw.trim()
                .replace("Rp", "")
                .replace("rp", "")
                .replace(" ", "");
        if (teks.isBlank()) {
            throw new NumberFormatException("Nominal kosong.");
        }
        if (teks.contains(",") && teks.contains(".")) {
            teks = teks.replace(".", "").replace(",", ".");
        } else if (teks.contains(",")) {
            teks = teks.replace(",", ".");
        } else if (teks.matches("\\d{1,3}(\\.\\d{3})+")) {
            teks = teks.replace(".", "");
        }
        double nilai = Double.parseDouble(teks);
        if (!Double.isFinite(nilai) || nilai <= 0) {
            throw new NumberFormatException("Nominal harus lebih dari 0.");
        }
        return nilai;
    }

    public static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("\n", "<br>");
    }

    public static void showError(Component parent, String judul, Exception exception) {
        String pesan = exception.getMessage();
        if (pesan == null || pesan.isBlank()) {
            pesan = exception.getClass().getSimpleName();
        }
        JOptionPane.showMessageDialog(parent, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String judul, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, judul, JOptionPane.INFORMATION_MESSAGE);
    }

    public static JComponent verticalSpace(int height) {
        JPanel space = new JPanel();
        space.setOpaque(false);
        space.setPreferredSize(new Dimension(1, height));
        return space;
    }
}
