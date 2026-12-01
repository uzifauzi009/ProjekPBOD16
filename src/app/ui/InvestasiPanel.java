package app.ui;

import app.exception.InsufficientBalanceException;
import app.exception.InvalidAmountException;
import app.model.Asset;
import app.model.AssetCatalog;
import app.service.FinanceManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class InvestasiPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final FinanceManager manager;

    private final List<Asset> katalog = new ArrayList<>(AssetCatalog.getAll());
    private final DefaultTableModel katalogModel = Ui.tableModel("Kode", "Jenis", "Nama", "Harga / Unit");
    private final JTable katalogTable = Ui.table(katalogModel);
    private final JLabel pilihanLabel = Ui.muted("Pilih aset pada tabel.");

    private final DefaultTableModel portofolioModel = Ui.tableModel("Kode", "Jenis", "Nama", "Unit", "Nilai");
    private final JTable portofolioTable = Ui.table(portofolioModel);
    private final JLabel totalPortofolioLabel = new JLabel("Rp0");
    private final JComboBox<Asset> jualCombo = Ui.comboBox();
    private final JSpinner unitBeli = new JSpinner(new SpinnerNumberModel(1, 1, 100_000, 1));
    private final JSpinner unitJual = new JSpinner(new SpinnerNumberModel(1, 1, 100_000, 1));
    private final JTextArea alokasiArea = Ui.textArea(false);

    public InvestasiPanel(MainFrame frame, FinanceManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Ui.BG);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Ui.title("Investasi & Portofolio"));
        heading.add(Box.createVerticalStrut(3));
        heading.add(Ui.subtitle("Beli aset dari katalog, jual kepemilikan, dan evaluasi alokasi portofolio."));
        add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);
        body.add(buildKatalogCard());
        body.add(buildPortfolioCard());
        add(body, BorderLayout.CENTER);

        isiKatalog();
        if (katalogModel.getRowCount() > 0) {
            katalogTable.setRowSelectionInterval(0, 0);
        }
    }

    private JPanel buildKatalogCard() {
        JPanel card = Ui.card();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.label("Katalog Aset"), BorderLayout.WEST);
        header.add(Ui.muted("Harga master"), BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JScrollPane scroll = Ui.scroll(katalogTable);
        katalogTable.getColumnModel().getColumn(0).setPreferredWidth(100);
        katalogTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        katalogTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        katalogTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        Ui.rightAlign(katalogTable, 3);
        katalogTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Asset aset = getAsetKatalogTerpilih();
                if (aset != null) {
                    pilihanLabel.setText(aset.getKode() + " • " + Ui.rupiah(aset.getHargaPerUnit()) + " / unit");
                }
            }
        });
        card.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(new EmptyBorder(10, 0, 0, 0));

        pilihanLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.add(pilihanLabel);
        footer.add(Box.createVerticalStrut(8));

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        aksi.setAlignmentX(Component.LEFT_ALIGNMENT);
        aksi.add(Ui.label("Unit"));
        unitBeli.setPreferredSize(new Dimension(75, 32));
        aksi.add(unitBeli);
        JButton beli = Ui.primaryButton("Beli Aset");
        beli.addActionListener(e -> beliAset());
        aksi.add(beli);
        footer.add(aksi);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildPortfolioCard() {
        JPanel card = Ui.card();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Ui.label("Portofolio Saya"), BorderLayout.WEST);
        totalPortofolioLabel.setFont(Ui.BODY_BOLD);
        totalPortofolioLabel.setForeground(Ui.ACCENT_DARK);
        header.add(totalPortofolioLabel, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        portofolioTable.getColumnModel().getColumn(0).setPreferredWidth(95);
        portofolioTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        portofolioTable.getColumnModel().getColumn(2).setPreferredWidth(145);
        portofolioTable.getColumnModel().getColumn(3).setPreferredWidth(55);
        portofolioTable.getColumnModel().getColumn(4).setPreferredWidth(105);
        Ui.rightAlign(portofolioTable, 3);
        Ui.rightAlign(portofolioTable, 4);
        card.add(Ui.scroll(portofolioTable), BorderLayout.CENTER);

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        bawah.setBorder(new EmptyBorder(10, 0, 0, 0));

        alokasiArea.setRows(3);
        alokasiArea.setBorder(new EmptyBorder(0, 0, 4, 0));
        alokasiArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        JScrollPane alokasiScroll = Ui.scroll(alokasiArea);
        alokasiScroll.setPreferredSize(new Dimension(0, 58));
        alokasiScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        bawah.add(alokasiScroll);
        bawah.add(Box.createVerticalStrut(8));

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        aksi.setAlignmentX(Component.LEFT_ALIGNMENT);
        aksi.add(Ui.label("Jual"));
        jualCombo.setPreferredSize(new Dimension(175, 32));
        aksi.add(jualCombo);
        unitJual.setPreferredSize(new Dimension(65, 32));
        aksi.add(unitJual);
        JButton jual = Ui.dangerButton("Jual");
        jual.addActionListener(e -> jualAset());
        aksi.add(jual);
        bawah.add(aksi);
        card.add(bawah, BorderLayout.SOUTH);
        return card;
    }

    private void isiKatalog() {
        katalogModel.setRowCount(0);
        for (Asset aset : katalog) {
            katalogModel.addRow(new Object[]{
                    aset.getKode(),
                    aset.getJenis(),
                    aset.getNama(),
                    Ui.rupiah(aset.getHargaPerUnit())
            });
        }
    }

    private Asset getAsetKatalogTerpilih() {
        int row = katalogTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        int modelRow = katalogTable.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= katalog.size()) {
            return null;
        }
        return katalog.get(modelRow);
    }

    private void beliAset() {
        Asset aset = getAsetKatalogTerpilih();
        if (aset == null) {
            Ui.showError(this, "Aset belum dipilih", new InvalidAmountException("Pilih salah satu aset pada katalog."));
            return;
        }
        int unit = (Integer) unitBeli.getValue();
        try {
            manager.beliAset(aset.getKode(), unit);
            frame.showStatus(unit + " unit " + aset.getNama() + " berhasil dibeli.");
            unitBeli.setValue(1);
            frame.refreshAll();
        } catch (InvalidAmountException e) {
            Ui.showError(this, "Pembelian tidak valid", e);
        } catch (InsufficientBalanceException e) {
            Ui.showError(this, "Saldo tidak cukup", e);
        } catch (IOException e) {
            Ui.showError(this, "Gagal menyimpan data", e);
        }
    }

    private void jualAset() {
        Asset aset = (Asset) jualCombo.getSelectedItem();
        if (aset == null) {
            Ui.showError(this, "Portofolio kosong", new InvalidAmountException("Belum ada aset yang dapat dijual."));
            return;
        }
        int unit = (Integer) unitJual.getValue();
        try {
            manager.jualAset(aset.getKode(), unit);
            frame.showStatus(unit + " unit " + aset.getNama() + " berhasil dijual.");
            unitJual.setValue(1);
            frame.refreshAll();
        } catch (InvalidAmountException e) {
            Ui.showError(this, "Penjualan tidak valid", e);
        } catch (InsufficientBalanceException e) {
            Ui.showError(this, "Gagal menambah saldo", e);
        } catch (IOException e) {
            Ui.showError(this, "Gagal menyimpan data", e);
        }
    }

    @Override
    public void refreshData() {
        totalPortofolioLabel.setText(Ui.rupiah(manager.getUser().getPortfolio().getTotalNilai()));
        portofolioModel.setRowCount(0);

        String kodeTerpilih = null;
        Asset sebelumnya = (Asset) jualCombo.getSelectedItem();
        if (sebelumnya != null) {
            kodeTerpilih = sebelumnya.getKode();
        }

        jualCombo.removeAllItems();
        for (Asset aset : manager.getUser().getPortfolio().getDaftarAset()) {
            portofolioModel.addRow(new Object[]{
                    aset.getKode(),
                    aset.getJenis(),
                    aset.getNama(),
                    aset.getJumlahUnit(),
                    Ui.rupiah(aset.getNilaiSaatIni())
            });
            jualCombo.addItem(aset);
        }
        if (kodeTerpilih != null) {
            for (int i = 0; i < jualCombo.getItemCount(); i++) {
                if (jualCombo.getItemAt(i).getKode().equals(kodeTerpilih)) {
                    jualCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        jualCombo.setEnabled(jualCombo.getItemCount() > 0);
        unitJual.setEnabled(jualCombo.getItemCount() > 0);

        if (portofolioModel.getRowCount() == 0) {
            portofolioModel.addRow(new Object[]{"—", "—", "Belum ada aset", "—", "—"});
        }

        StringBuilder sb = new StringBuilder("Alokasi aktual: ");
        Map<String, Double> alokasi = manager.getUser().getPortfolio().getAlokasiAktual();
        boolean pertama = true;
        for (Map.Entry<String, Double> entry : alokasi.entrySet()) {
            if (!pertama) {
                sb.append("  •  ");
            }
            sb.append(entry.getKey()).append(' ').append(Ui.persen(entry.getValue()));
            pertama = false;
        }
        sb.append('\n').append(manager.cekPenyimpanganAlokasi());
        alokasiArea.setText(sb.toString());
        alokasiArea.setCaretPosition(0);
    }
}
