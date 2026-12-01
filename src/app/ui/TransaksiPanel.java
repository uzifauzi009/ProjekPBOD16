package app.ui;

import app.exception.InsufficientBalanceException;
import app.exception.InvalidAmountException;
import app.model.Transaction;
import app.service.FinanceManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class TransaksiPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd/MM/yyyy", new Locale("id", "ID"));

    private final MainFrame frame;
    private final FinanceManager manager;

    private final JComboBox<String> tipeCombo = Ui.comboBox();
    private final JTextField nominalField = Ui.textField(18);
    private final JTextField kategoriField = Ui.textField(18);
    private final JTextField keteranganField = Ui.textField(18);
    private DefaultTableModel model;
    private JTable table;
    private final JLabel ringkasanLabel = Ui.muted("");

    public TransaksiPanel(MainFrame frame, FinanceManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Ui.BG);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Ui.title("Transaksi Kas"));
        heading.add(Box.createVerticalStrut(3));
        heading.add(Ui.subtitle("Catat pemasukan dan pengeluaran. Validasi saldo dilakukan otomatis."));
        add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(buildForm(), BorderLayout.WEST);
        body.add(buildTableCard(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        model = (DefaultTableModel) table.getModel();
    }

    private JPanel buildForm() {
        JPanel card = Ui.card();
        card.setPreferredSize(new Dimension(305, 0));
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = Ui.label("Form Transaksi");
        title.setFont(Ui.BODY_BOLD);
        header.add(title);
        header.add(Box.createVerticalStrut(3));
        header.add(Ui.muted("Isi semua data lalu klik Simpan."));
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        tipeCombo.addItem("Pemasukan");
        tipeCombo.addItem("Pengeluaran");
        int row = 0;
        row = addField(form, row, "Jenis transaksi", tipeCombo);
        row = addField(form, row, "Nominal (Rp)", nominalField);
        row = addField(form, row, "Sumber / kategori", kategoriField);
        addField(form, row, "Keterangan", keteranganField);
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setOpaque(false);
        formWrapper.add(form, BorderLayout.NORTH);
        card.add(formWrapper, BorderLayout.CENTER);

        JLabel hint = new JLabel("<html><body style='width:240px'>Contoh nominal: <b>1.000.000</b> "
                + "atau <b>1000000</b>.</body></html>");
        hint.setFont(Ui.BODY);
        hint.setForeground(Ui.MUTED);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 0, 0, 0));
        JButton simpan = Ui.primaryButton("Simpan Transaksi");
        simpan.addActionListener(e -> simpanTransaksi());
        footer.add(hint, BorderLayout.NORTH);
        footer.add(simpan, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private int addField(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.weightx = 1;
        labelConstraints.fill = GridBagConstraints.HORIZONTAL;
        labelConstraints.insets = new Insets(0, 0, 4, 0);
        form.add(Ui.label(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 0;
        fieldConstraints.gridy = row + 1;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(0, 0, 10, 0);
        field.setPreferredSize(new Dimension(120, 34));
        field.setMinimumSize(new Dimension(80, 34));
        form.add(field, fieldConstraints);
        return row + 2;
    }

    private JPanel buildTableCard() {
        JPanel card = Ui.card();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.label("Riwayat Transaksi"), BorderLayout.WEST);
        header.add(ringkasanLabel, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        DefaultTableModel m = Ui.tableModel("Tanggal", "Tipe", "Kategori", "Nominal", "Keterangan", "Efek");
        JTable t = Ui.table(m);
        Ui.rightAlign(t, 3);
        Ui.rightAlign(t, 5);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        t.getColumnModel().getColumn(0).setPreferredWidth(90);
        t.getColumnModel().getColumn(1).setPreferredWidth(92);
        t.getColumnModel().getColumn(2).setPreferredWidth(88);
        t.getColumnModel().getColumn(3).setPreferredWidth(98);
        t.getColumnModel().getColumn(4).setPreferredWidth(112);
        t.getColumnModel().getColumn(5).setPreferredWidth(92);
        t.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.RIGHT);
                if (!isSelected) {
                    String teks = String.valueOf(value);
                    c.setForeground(teks.startsWith("+") ? Ui.GREEN : Ui.RED);
                }
                setBorder(new EmptyBorder(0, 7, 0, 7));
                return c;
            }
        });
        this.table = t;
        JScrollPane scroll = Ui.scroll(t);
        card.add(scroll, BorderLayout.CENTER);

        JLabel footer = Ui.muted("Riwayat ditampilkan dari transaksi terbaru.");
        footer.setBorder(new EmptyBorder(9, 0, 0, 0));
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void simpanTransaksi() {
        try {
            double nominal = Ui.parseAmount(nominalField.getText());
            String tipe = (String) tipeCombo.getSelectedItem();
            String kategori = kategoriField.getText();
            String keterangan = keteranganField.getText();
            if ("Pemasukan".equals(tipe)) {
                manager.catatPemasukan(nominal, kategori, keterangan);
                frame.showStatus("Pemasukan " + Ui.rupiah(nominal) + " berhasil dicatat.");
            } else {
                manager.catatPengeluaran(nominal, kategori, keterangan);
                frame.showStatus("Pengeluaran " + Ui.rupiah(nominal) + " berhasil dicatat.");
            }
            nominalField.setText("");
            keteranganField.setText("");
            frame.refreshAll();
        } catch (NumberFormatException e) {
            Ui.showError(this, "Nominal tidak valid", new InvalidAmountException("Masukkan nominal angka yang lebih dari 0."));
        } catch (InvalidAmountException e) {
            Ui.showError(this, "Data tidak valid", e);
        } catch (InsufficientBalanceException e) {
            Ui.showError(this, "Saldo tidak cukup", e);
        } catch (IOException e) {
            Ui.showError(this, "Gagal menyimpan data", e);
        }
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        for (int i = manager.getUser().getTransaksi().size() - 1; i >= 0; i--) {
            Transaction t = manager.getUser().getTransaksi().get(i);
            String efek = (t.getEfekSaldo() >= 0 ? "+" : "−") + Ui.rupiah(Math.abs(t.getEfekSaldo()));
            model.addRow(new Object[]{
                    TANGGAL.format(t.getTanggal()),
                    t.getType(),
                    t.getKategoriAtauSumber(),
                    Ui.rupiah(t.getNominal()),
                    t.getKeterangan(),
                    efek
            });
        }
        if (model.getRowCount() == 0) {
            model.addRow(new Object[]{"—", "—", "Belum ada transaksi", "—", "Mulai catat transaksi pertama.", "—"});
        }
        ringkasanLabel.setText("Masuk " + Ui.rupiah(manager.getTotalPemasukan())
                + "  •  Keluar " + Ui.rupiah(manager.getTotalPengeluaran()));
    }
}
