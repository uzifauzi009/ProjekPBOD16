package app.ui;

import app.service.FinanceManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Jendela utama aplikasi. Navigasi memakai sidebar dan CardLayout.
 */
public class MainFrame extends JFrame {
    private final FinanceManager manager;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final List<Refreshable> refreshables = new ArrayList<>();

    private final JLabel netWorthHeader = new JLabel();
    private final JLabel profileHeader = new JLabel();
    private final JLabel statusLabel = new JLabel("Siap digunakan.");
    private String activeCard = "dashboard";

    public MainFrame(FinanceManager manager) {
        super("FinSmart - Personal Finance & Investment Simulator");
        this.manager = manager;
        initUi();
        showCard("dashboard");
    }

    private void initUi() {
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int dpi = Toolkit.getDefaultToolkit().getScreenResolution();
        double skala = Math.max(1.0, dpi / 96.0);
        int lebar = Math.min(1200, Math.max(960, (int) (layar.width / skala) - 50));
        int tinggi = Math.min(780, Math.max(620, (int) (layar.height / skala) - 70));
        setMinimumSize(new Dimension(Math.min(960, lebar), Math.min(620, tinggi)));
        setSize(lebar, tinggi);
        if (skala > 1.05) {
            // Pada Windows High-DPI, posisi hasil center dapat ikut terskala sehingga
            // jendela keluar layar. Menempatkan di kiri atas lebih aman.
            setLocation(10, 10);
        } else {
            setLocationRelativeTo(null);
        }
        getContentPane().setBackground(Ui.BG);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                tutupAplikasi();
            }
        });
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Ui.NAVY);
        sidebar.setPreferredSize(new Dimension(232, 0));

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(26, 24, 24, 20));

        JLabel logo = new JLabel("FinSmart");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Finance & Investment");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tagline.setForeground(new Color(151, 166, 190));
        JLabel tagline2 = new JLabel("Simulator");
        tagline2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tagline2.setForeground(new Color(151, 166, 190));
        brand.add(logo);
        brand.add(Box.createVerticalStrut(2));
        brand.add(tagline);
        brand.add(tagline2);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(4, 14, 14, 14));
        addNavButton(nav, "Dashboard", "dashboard");
        addNavButton(nav, "Transaksi", "transaksi");
        addNavButton(nav, "Target Tabungan", "tabungan");
        addNavButton(nav, "Investasi", "investasi");
        addNavButton(nav, "Simulasi & Risiko", "simulasi");
        addNavButton(nav, "Laporan", "laporan");
        sidebar.add(nav, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(new EmptyBorder(10, 22, 22, 18));
        JLabel info = new JLabel("<html><body style='width:175px'>Data tersimpan otomatis<br>ke database MySQL (XAMPP).</body></html>");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        info.setForeground(new Color(137, 153, 178));
        JLabel path = new JLabel("<html><body style='width:175px'>" + Ui.escapeHtml(manager.getLokasiData()) + "</body></html>");
        path.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        path.setForeground(new Color(108, 126, 153));
        path.setToolTipText(manager.getLokasiData());
        footer.add(info);
        footer.add(Box.createVerticalStrut(7));
        footer.add(path);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavButton(JPanel nav, String label, String card) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(Ui.BODY_BOLD);
        button.setForeground(new Color(214, 223, 236));
        button.setBackground(Ui.NAVY);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        button.setBorder(new CompoundBorder(
                new MatteBorder(0, 3, 0, 0, Ui.NAVY),
                new EmptyBorder(10, 16, 10, 12)));
        button.addActionListener(e -> showCard(card));
        navButtons.put(card, button);
        nav.add(button);
        nav.add(Box.createVerticalStrut(3));
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Ui.BG);
        main.add(buildHeader(), BorderLayout.NORTH);
        main.add(buildCards(), BorderLayout.CENTER);
        main.add(buildStatusBar(), BorderLayout.SOUTH);
        return main;
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, Ui.BORDER),
                new EmptyBorder(15, 28, 15, 28)));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Personal Finance & Investment Simulator");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Ui.TEXT);
        JLabel subtitle = Ui.subtitle("Kelola kas, target tabungan, portofolio, dan simulasi investasi.");
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);
        header.add(titleBox, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        right.setOpaque(false);

        JPanel netBox = new JPanel();
        netBox.setOpaque(false);
        netBox.setLayout(new BoxLayout(netBox, BoxLayout.Y_AXIS));
        JLabel netLabel = new JLabel("Kekayaan Bersih");
        netLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        netLabel.setForeground(Ui.MUTED);
        netLabel.setAlignmentX(JLabel.RIGHT_ALIGNMENT);
        netWorthHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        netWorthHeader.setForeground(Ui.ACCENT_DARK);
        netWorthHeader.setAlignmentX(JLabel.RIGHT_ALIGNMENT);
        netBox.add(netLabel);
        netBox.add(netWorthHeader);

        profileHeader.setFont(Ui.BODY_BOLD);
        profileHeader.setForeground(Ui.TEXT);
        JLabel profileLabel = new JLabel("PROFIL AKTIF");
        profileLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        profileLabel.setForeground(Ui.MUTED);
        JPanel profileBox = new JPanel();
        profileBox.setOpaque(false);
        profileBox.setLayout(new BoxLayout(profileBox, BoxLayout.Y_AXIS));
        profileLabel.setAlignmentX(JLabel.RIGHT_ALIGNMENT);
        profileHeader.setAlignmentX(JLabel.RIGHT_ALIGNMENT);
        profileBox.add(profileLabel);
        profileBox.add(profileHeader);

        right.add(netBox);
        right.add(profileBox);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCards() {
        cards.setBackground(Ui.BG);
        cards.setBorder(new EmptyBorder(18, 22, 16, 22));

        DashboardPanel dashboard = new DashboardPanel(this, manager);
        TransaksiPanel transaksi = new TransaksiPanel(this, manager);
        TabunganPanel tabungan = new TabunganPanel(this, manager);
        InvestasiPanel investasi = new InvestasiPanel(this, manager);
        SimulasiPanel simulasi = new SimulasiPanel(this, manager);
        LaporanPanel laporan = new LaporanPanel(this, manager);

        addCard("dashboard", dashboard);
        addCard("transaksi", transaksi);
        addCard("tabungan", tabungan);
        addCard("investasi", investasi);
        addCard("simulasi", simulasi);
        addCard("laporan", laporan);

        refreshables.add(dashboard);
        refreshables.add(transaksi);
        refreshables.add(tabungan);
        refreshables.add(investasi);
        refreshables.add(simulasi);
        refreshables.add(laporan);
        return cards;
    }

    private void addCard(String key, JPanel panel) {
        cards.add(panel, key);
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, Ui.BORDER),
                new EmptyBorder(7, 24, 7, 24)));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusLabel.setForeground(Ui.MUTED);
        JLabel autoSave = new JLabel("Database MySQL aktif");
        autoSave.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        autoSave.setForeground(Ui.GREEN);
        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(autoSave, BorderLayout.EAST);
        return bar;
    }

    public void showCard(String key) {
        activeCard = key;
        cardLayout.show(cards, key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean aktif = entry.getKey().equals(key);
            JButton button = entry.getValue();
            button.setBackground(aktif ? Ui.ACCENT : Ui.NAVY);
            button.setForeground(aktif ? Color.WHITE : new Color(214, 223, 236));
            button.setBorder(new CompoundBorder(
                    new MatteBorder(0, 3, 0, 0, aktif ? new Color(121, 179, 255) : Ui.NAVY),
                    new EmptyBorder(10, 16, 10, 12)));
        }
        refreshAll();
    }

    public void refreshAll() {
        netWorthHeader.setText(Ui.rupiah(manager.hitungKekayaanBersih()));
        profileHeader.setText(manager.getUser().getRiskProfile().getLabel()
                + " • " + manager.getUser().getNama());
        for (Refreshable refreshable : refreshables) {
            refreshable.refreshData();
        }
    }

    public void showStatus(String message) {
        statusLabel.setText(message);
    }

    public FinanceManager getManager() {
        return manager;
    }

    public String getActiveCard() {
        return activeCard;
    }

    private void tutupAplikasi() {
        try {
            manager.simpan();
            dispose();
            System.exit(0);
        } catch (IOException e) {
            Ui.showError(this, "Gagal menyimpan data", e);
        }
    }
}
