package app.ui;

import app.model.Transaction;
import app.service.FinanceManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class LaporanPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID"));

    private final MainFrame frame;
    private final FinanceManager manager;

    private final JLabel masukValue = Ui.valueLabel();
    private final JLabel keluarValue = Ui.valueLabel();
    private final JLabel arusKasValue = Ui.valueLabel();
    private final JTextArea laporanArea = Ui.textArea(false);
    private final DefaultTableModel model = Ui.tableModel("Tanggal", "Tipe", "Kategori", "Nominal", "Keterangan");
    private final JTable table = Ui.table(model);

    public LaporanPanel(MainFrame frame, FinanceManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Ui.BG);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Ui.title("Laporan Keuangan"));
        heading.add(Box.createVerticalStrut(3));
        heading.add(Ui.subtitle("Ringkasan kondisi keuangan dan seluruh riwayat transaksi."));
        add(heading, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(Ui.statCard("Total Pemasukan", masukValue, Ui.GREEN));
        stats.add(Ui.statCard("Total Pengeluaran", keluarValue, Ui.RED));
        stats.add(Ui.statCard("Arus Kas Bersih", arusKasValue, Ui.ACCENT));
        stats.setPreferredSize(new java.awt.Dimension(0, 88));

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);
        body.add(buildRingkasanCard());
        body.add(buildTableCard());

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setOpaque(false);
        isi.add(stats, BorderLayout.NORTH);
        isi.add(body, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        Ui.rightAlign(table, 3);
        laporanArea.setFont(new Font("Consolas", Font.PLAIN, 13));
    }

    private JPanel buildRingkasanCard() {
        JPanel card = Ui.card();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.label("Ringkasan"), BorderLayout.WEST);
        JLabel lokasi = Ui.muted("DB: " + manager.getLokasiData());
        lokasi.setToolTipText(manager.getLokasiData());
        header.add(lokasi, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        laporanArea.setLineWrap(true);
        laporanArea.setWrapStyleWord(true);
        JScrollPane scroll = Ui.scroll(laporanArea);
        scroll.setBorder(new EmptyBorder(10, 0, 10, 0));
        scroll.setBackground(Ui.CARD);
        scroll.setOpaque(true);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton simpan = Ui.primaryButton("Simpan ke Database");
        simpan.addActionListener(e -> simpanData());
        JButton segarkan = Ui.secondaryButton("Segarkan");
        segarkan.addActionListener(e -> frame.refreshAll());
        actions.add(simpan);
        actions.add(segarkan);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = Ui.card();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.label("Seluruh Transaksi"), BorderLayout.WEST);
        JLabel count = Ui.muted("");
        header.add(count, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        JLabel info = Ui.muted("Tabel dapat diurutkan dengan mengklik judul kolom.");
        info.setBorder(new EmptyBorder(8, 0, 0, 0));
        card.add(info, BorderLayout.SOUTH);
        return card;
    }

    private void simpanData() {
        try {
            manager.simpan();
            frame.showStatus("Data berhasil disimpan ke database MySQL.");
        } catch (IOException e) {
            Ui.showError(this, "Gagal menyimpan data", e);
        }
    }

    @Override
    public void refreshData() {
        double masuk = manager.getTotalPemasukan();
        double keluar = manager.getTotalPengeluaran();
        double arus = masuk - keluar;
        masukValue.setText(Ui.rupiah(masuk));
        keluarValue.setText(Ui.rupiah(keluar));
        arusKasValue.setText(Ui.rupiah(arus));
        arusKasValue.setForeground(arus >= 0 ? Ui.GREEN : Ui.RED);

        var user = manager.getUser();
        String laporan = "LAPORAN KEUANGAN\n"
                + "========================================\n"
                + "Nama              : " + user.getNama() + "\n"
                + "Profil risiko     : " + user.getRiskProfile().getLabel() + "\n"
                + "Jumlah transaksi  : " + user.getTransaksi().size() + "\n\n"
                + "KAS & KEKAYAAN\n"
                + "----------------------------------------\n"
                + "Kas tersedia      : " + Ui.rupiah(user.getSaldo()) + "\n"
                + "Dana tabungan     : " + Ui.rupiah(user.getTotalTabungan()) + "\n"
                + "Nilai portofolio  : " + Ui.rupiah(user.getPortfolio().getTotalNilai()) + "\n"
                + "Kekayaan bersih   : " + Ui.rupiah(manager.hitungKekayaanBersih()) + "\n\n"
                + "ARUS KAS\n"
                + "----------------------------------------\n"
                + "Total pemasukan   : " + Ui.rupiah(masuk) + "\n"
                + "Total pengeluaran : " + Ui.rupiah(keluar) + "\n"
                + "Arus kas bersih   : " + Ui.rupiah(arus) + "\n\n"
                + "CATATAN\n"
                + "----------------------------------------\n"
                + "• Setoran tabungan memindahkan kas ke dana tabungan.\n"
                + "• Pembelian/penjualan aset tidak dihitung sebagai\n"
                + "  pemasukan/pengeluaran, tetapi mengubah komposisi aset.\n"
                + "• Data disimpan otomatis ke database MySQL (XAMPP).\n";
        laporanArea.setText(laporan);
        laporanArea.setCaretPosition(0);

        model.setRowCount(0);
        for (int i = user.getTransaksi().size() - 1; i >= 0; i--) {
            Transaction t = user.getTransaksi().get(i);
            model.addRow(new Object[]{
                    TANGGAL.format(t.getTanggal()),
                    t.getType(),
                    t.getKategoriAtauSumber(),
                    Ui.rupiah(t.getNominal()),
                    t.getKeterangan()
            });
        }
        if (model.getRowCount() == 0) {
            model.addRow(new Object[]{"—", "—", "Belum ada transaksi", "—", "—"});
        }
    }
}
