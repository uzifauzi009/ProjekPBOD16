package app.ui;

import app.model.SavingGoal;
import app.model.Transaction;
import app.service.FinanceManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID"));

    private final MainFrame frame;
    private final FinanceManager manager;

    private final JLabel kasValue = Ui.valueLabel();
    private final JLabel portofolioValue = Ui.valueLabel();
    private final JLabel tabunganValue = Ui.valueLabel();
    private final JLabel kekayaanValue = Ui.valueLabel();
    private final JTextArea rekomendasiArea = Ui.textArea(false);
    private final JTextArea progresArea = Ui.textArea(false);
    private final JLabel profilLabel = new JLabel();
    private final DefaultTableModel transaksiModel;
    private final JTable transaksiTable;

    public DashboardPanel(MainFrame frame, FinanceManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Ui.BG);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(buildHeading());
        top.add(Box.createVerticalStrut(14));
        top.add(buildStats());
        top.add(Box.createVerticalStrut(14));
        top.add(buildMiddle());

        transaksiModel = Ui.tableModel("Tanggal", "Tipe", "Kategori", "Nominal", "Keterangan");
        transaksiTable = Ui.table(transaksiModel);
        transaksiTable.setPreferredScrollableViewportSize(new Dimension(700, 170));
        Ui.rightAlign(transaksiTable, 3);

        JPanel isi = new DashboardContent();
        isi.add(top, BorderLayout.NORTH);
        isi.add(buildRecentCard(), BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(isi,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(Ui.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHeading() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.title("Ringkasan Keuangan"));
        text.add(Box.createVerticalStrut(3));
        text.add(Ui.subtitle("Pantau kondisi kas, portofolio, dan target tabungan Anda."));
        wrapper.add(text, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton catat = Ui.primaryButton("+ Catat Transaksi");
        catat.addActionListener(e -> frame.showCard("transaksi"));
        JButton investasi = Ui.secondaryButton("Kelola Investasi");
        investasi.addActionListener(e -> frame.showCard("investasi"));
        actions.add(catat);
        actions.add(investasi);
        wrapper.add(actions, BorderLayout.EAST);
        return wrapper;
    }

    private JPanel buildStats() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(Ui.statCard("Kas Tersedia", kasValue, Ui.ACCENT));
        stats.add(Ui.statCard("Nilai Portofolio", portofolioValue, Ui.PURPLE));
        stats.add(Ui.statCard("Dana Tabungan", tabunganValue, Ui.GREEN));
        stats.add(Ui.statCard("Kekayaan Bersih", kekayaanValue, Ui.ORANGE));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        return stats;
    }

    private JPanel buildMiddle() {
        JPanel middle = new JPanel(new GridLayout(1, 2, 14, 0));
        middle.setOpaque(false);

        JPanel rekomendasiCard = Ui.card();
        JPanel rekomendasiHeader = new JPanel(new BorderLayout());
        rekomendasiHeader.setOpaque(false);
        rekomendasiHeader.add(Ui.label("Rekomendasi & Profil Risiko"), BorderLayout.WEST);
        profilLabel.setFont(Ui.BODY_BOLD);
        profilLabel.setForeground(Ui.ACCENT_DARK);
        rekomendasiHeader.add(profilLabel, BorderLayout.EAST);
        rekomendasiCard.add(rekomendasiHeader, BorderLayout.NORTH);
        rekomendasiArea.setRows(4);
        rekomendasiArea.setLineWrap(true);
        rekomendasiArea.setWrapStyleWord(true);
        rekomendasiArea.setBorder(new EmptyBorder(10, 0, 10, 0));
        rekomendasiCard.add(Ui.scroll(rekomendasiArea), BorderLayout.CENTER);
        JButton bukaSimulasi = Ui.secondaryButton("Buka Simulasi & Risiko");
        bukaSimulasi.addActionListener(e -> frame.showCard("simulasi"));
        JPanel rekomendasiFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rekomendasiFooter.setOpaque(false);
        rekomendasiFooter.add(bukaSimulasi);
        rekomendasiCard.add(rekomendasiFooter, BorderLayout.SOUTH);

        JPanel progresCard = Ui.card();
        JPanel progresHeader = new JPanel(new BorderLayout());
        progresHeader.setOpaque(false);
        progresHeader.add(Ui.label("Target Tabungan"), BorderLayout.WEST);
        JButton kelola = Ui.secondaryButton("Kelola");
        kelola.addActionListener(e -> frame.showCard("tabungan"));
        progresHeader.add(kelola, BorderLayout.EAST);
        progresCard.add(progresHeader, BorderLayout.NORTH);
        progresArea.setRows(4);
        progresArea.setBorder(new EmptyBorder(10, 0, 10, 0));
        progresCard.add(Ui.scroll(progresArea), BorderLayout.CENTER);

        middle.add(rekomendasiCard);
        middle.add(progresCard);
        middle.setPreferredSize(new Dimension(0, 205));
        return middle;
    }

    private JPanel buildRecentCard() {
        JPanel card = Ui.card();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.label("Transaksi Terbaru"), BorderLayout.WEST);
        JLabel info = Ui.muted("5 transaksi terakhir");
        header.add(info, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JScrollPane scroll = Ui.scroll(transaksiTable);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refreshData() {
        var user = manager.getUser();
        kasValue.setText(Ui.rupiah(user.getSaldo()));
        portofolioValue.setText(Ui.rupiah(user.getPortfolio().getTotalNilai()));
        tabunganValue.setText(Ui.rupiah(user.getTotalTabungan()));
        kekayaanValue.setText(Ui.rupiah(manager.hitungKekayaanBersih()));

        rekomendasiArea.setText(manager.getRekomendasi());
        rekomendasiArea.setCaretPosition(0);
        profilLabel.setText(user.getRiskProfile().getLabel());
        renderProgres();

        transaksiModel.setRowCount(0);
        List<Transaction> transaksi = user.getTransaksi();
        int mulai = Math.max(0, transaksi.size() - 5);
        for (int i = transaksi.size() - 1; i >= mulai; i--) {
            Transaction t = transaksi.get(i);
            transaksiModel.addRow(new Object[]{
                    TANGGAL.format(t.getTanggal()),
                    t.getType(),
                    t.getKategoriAtauSumber(),
                    Ui.rupiah(t.getNominal()),
                    t.getKeterangan()
            });
        }
        if (transaksiModel.getRowCount() == 0) {
            transaksiModel.addRow(new Object[]{"—", "Belum ada transaksi", "—", "—", "Mulai catat pemasukan atau pengeluaran."});
        }
    }

    private void renderProgres() {
        List<SavingGoal> goals = manager.getUser().getTargetTabungan();
        if (goals.isEmpty()) {
            progresArea.setText("Belum ada target tabungan.\nBuat target pertama Anda pada menu Target Tabungan.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (SavingGoal goal : goals) {
                sb.append("• ").append(goal.getNamaTarget()).append('\n');
                sb.append("   ").append(Ui.rupiah(goal.getTerkumpul()))
                        .append(" dari ").append(Ui.rupiah(goal.getNominalTarget()))
                        .append(" (").append(Ui.persen(goal.getProgress() * 100)).append(")");
                if (goal.isTercapai()) {
                    sb.append("  ✓ Tercapai");
                }
                sb.append('\n');
            }
            progresArea.setText(sb.toString());
        }
        progresArea.setCaretPosition(0);
    }

    /**
     * Panel isi dashboard yang mengisi tinggi viewport saat ruang cukup,
     * tetapi tetap bisa digulir saat jendela diperkecil.
     */
    private static final class DashboardContent extends JPanel implements Scrollable {
        private DashboardContent() {
            super(new BorderLayout(0, 14));
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(40, visibleRect.height - 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport viewport
                    && viewport.getHeight() > getPreferredSize().height;
        }
    }
}
