package app.ui;

import app.model.Asset;
import app.model.RiskProfile;
import app.model.Scenario;
import app.service.FinanceManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.Map;

public class SimulasiPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final FinanceManager manager;

    private final JComboBox<RiskProfile> profilCombo = new JComboBox<>(RiskProfile.values());
    private final JTextArea deskripsiProfilArea = Ui.textArea(false);
    private final JTextArea alokasiIdealArea = Ui.textArea(false);
    private final JTextArea evaluasiArea = Ui.textArea(false);

    private final JComboBox<Scenario> skenarioCombo = new JComboBox<>(Scenario.values());
    private final JLabel deskripsiSkenario = Ui.muted("");
    private final JLabel nilaiSekarang = Ui.valueLabel();
    private final JLabel nilaiProyeksi = Ui.valueLabel();
    private final JLabel selisih = Ui.valueLabel();
    private final JLabel persentase = Ui.valueLabel();
    private final DefaultTableModel simulasiModel = Ui.tableModel("Kode", "Jenis", "Nilai Sekarang", "Nilai Proyeksi");
    private final JTable simulasiTable = Ui.table(simulasiModel);
    private boolean sudahSimulasi;

    public SimulasiPanel(MainFrame frame, FinanceManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Ui.BG);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Ui.title("Simulasi & Profil Risiko"));
        heading.add(Box.createVerticalStrut(3));
        heading.add(Ui.subtitle("Tentukan profil risiko dan uji proyeksi portofolio pada tiga skenario pasar."));
        add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);
        body.add(buildProfilCard());
        body.add(buildSimulasiCard());
        add(body, BorderLayout.CENTER);

        profilCombo.addActionListener(e -> {
            RiskProfile profile = (RiskProfile) profilCombo.getSelectedItem();
            if (profile != null) {
                deskripsiProfilArea.setText(profile.getDeskripsi());
                tampilkanAlokasiIdeal(profile);
            }
        });
        skenarioCombo.addActionListener(e -> {
            Scenario scenario = (Scenario) skenarioCombo.getSelectedItem();
            if (scenario != null) {
                deskripsiSkenario.setText("<html><body style='width:380px'>"
                        + Ui.escapeHtml(scenario.getDeskripsi()) + "</body></html>");
            }
        });
        profilCombo.setSelectedItem(manager.getUser().getRiskProfile());
        skenarioCombo.setSelectedItem(Scenario.NORMAL);
        pasangGayaTabel();
    }

    private JPanel buildProfilCard() {
        JPanel card = Ui.card();
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = Ui.label("Profil Risiko Pengguna");
        title.setFont(Ui.BODY_BOLD);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(10));

        JPanel pilih = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pilih.setOpaque(false);
        pilih.setAlignmentX(Component.LEFT_ALIGNMENT);
        pilih.add(Ui.label("Profil"));
        profilCombo.setPreferredSize(new Dimension(150, 32));
        pilih.add(profilCombo);
        JButton terapkan = Ui.primaryButton("Terapkan");
        terapkan.addActionListener(e -> terapkanProfil());
        pilih.add(terapkan);
        pilih.setMaximumSize(new Dimension(Integer.MAX_VALUE, pilih.getPreferredSize().height));
        content.add(pilih);
        content.add(Box.createVerticalStrut(10));

        deskripsiProfilArea.setRows(3);
        deskripsiProfilArea.setForeground(Ui.MUTED);
        deskripsiProfilArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        deskripsiProfilArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        content.add(deskripsiProfilArea);
        content.add(Box.createVerticalStrut(12));

        JLabel idealTitle = Ui.label("Alokasi ideal");
        idealTitle.setFont(Ui.BODY_BOLD);
        idealTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(idealTitle);
        alokasiIdealArea.setRows(3);
        alokasiIdealArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        alokasiIdealArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        content.add(alokasiIdealArea);
        content.add(Box.createVerticalStrut(12));

        JLabel evalTitle = Ui.label("Evaluasi portofolio");
        evalTitle.setFont(Ui.BODY_BOLD);
        evalTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(evalTitle);
        content.add(Box.createVerticalStrut(4));

        evaluasiArea.setRows(8);
        JScrollPane scroll = Ui.scroll(evaluasiArea);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.setPreferredSize(new Dimension(0, 165));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        content.add(scroll);
        content.add(Box.createVerticalGlue());

        JLabel info = new JLabel("<html><body style='width:300px'>Perubahan profil akan langsung mempengaruhi "
                + "evaluasi alokasi dan rekomendasi.</body></html>");
        info.setFont(Ui.BODY);
        info.setForeground(Ui.MUTED);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(info);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSimulasiCard() {
        JPanel card = Ui.card();
        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel title = Ui.label("Simulasi Skenario Pasar");
        title.setFont(Ui.BODY_BOLD);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        atas.add(title);
        atas.add(Box.createVerticalStrut(9));

        JPanel pilih = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pilih.setOpaque(false);
        pilih.setAlignmentX(Component.LEFT_ALIGNMENT);
        pilih.add(Ui.label("Skenario"));
        skenarioCombo.setPreferredSize(new Dimension(110, 32));
        pilih.add(skenarioCombo);
        JButton jalankan = Ui.successButton("Jalankan Simulasi");
        jalankan.addActionListener(e -> jalankanSimulasi(true));
        pilih.add(jalankan);
        atas.add(pilih);
        atas.add(Box.createVerticalStrut(6));
        deskripsiSkenario.setAlignmentX(Component.LEFT_ALIGNMENT);
        deskripsiSkenario.setText("<html><body style='width:380px'>"
                + Scenario.NORMAL.getDeskripsi() + "</body></html>");
        atas.add(deskripsiSkenario);
        atas.add(Box.createVerticalStrut(12));

        JPanel hasil = new JPanel(new GridLayout(2, 2, 10, 10));
        hasil.setOpaque(false);
        hasil.setAlignmentX(Component.LEFT_ALIGNMENT);
        hasil.add(miniCard("Nilai portofolio sekarang", nilaiSekarang, Ui.ACCENT));
        hasil.add(miniCard("Nilai setelah simulasi", nilaiProyeksi, Ui.PURPLE));
        hasil.add(miniCard("Selisih", selisih, Ui.GREEN));
        hasil.add(miniCard("Return simulasi", persentase, Ui.ORANGE));
        hasil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 142));
        atas.add(hasil);
        content.add(atas, BorderLayout.NORTH);

        simulasiTable.getColumnModel().getColumn(0).setPreferredWidth(105);
        simulasiTable.getColumnModel().getColumn(1).setPreferredWidth(85);
        simulasiTable.getColumnModel().getColumn(2).setPreferredWidth(130);
        simulasiTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        Ui.rightAlign(simulasiTable, 2);
        Ui.rightAlign(simulasiTable, 3);
        JPanel tablePanel = new JPanel(new BorderLayout(0, 5));
        tablePanel.setOpaque(false);
        tablePanel.add(Ui.label("Rincian per aset"), BorderLayout.NORTH);
        tablePanel.add(Ui.scroll(simulasiTable), BorderLayout.CENTER);
        content.add(tablePanel, BorderLayout.CENTER);

        JLabel catatan = Ui.muted("Setiap subclass aset memakai rumus simulasi yang berbeda.");
        catatan.setBorder(new EmptyBorder(7, 0, 0, 0));
        content.add(catatan, BorderLayout.SOUTH);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel miniCard(String judul, JLabel nilai, Color aksen) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setBackground(new Color(248, 250, 253));
        p.setBorder(new EmptyBorder(9, 10, 9, 10));
        JPanel bar = new JPanel();
        bar.setBackground(aksen);
        bar.setPreferredSize(new Dimension(4, 10));
        p.add(bar, BorderLayout.WEST);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(judul);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        label.setForeground(Ui.MUTED);
        nilai.setFont(new Font("Segoe UI", Font.BOLD, 16));
        text.add(label);
        text.add(Box.createVerticalStrut(4));
        text.add(nilai);
        p.add(text, BorderLayout.CENTER);
        return p;
    }

    private void pasangGayaTabel() {
        simulasiTable.setRowHeight(29);
    }

    private void terapkanProfil() {
        RiskProfile profile = (RiskProfile) profilCombo.getSelectedItem();
        if (profile == null) {
            return;
        }
        try {
            manager.setProfilRisiko(profile);
            frame.showStatus("Profil risiko diubah menjadi " + profile.getLabel() + ".");
            frame.refreshAll();
        } catch (IOException e) {
            Ui.showError(this, "Gagal menyimpan data", e);
        }
    }

    private void jalankanSimulasi(boolean tampilkanPesan) {
        Scenario scenario = (Scenario) skenarioCombo.getSelectedItem();
        if (scenario == null) {
            return;
        }
        sudahSimulasi = true;
        double sekarang = manager.getUser().getPortfolio().getTotalNilai();
        double proyeksi = manager.jalankanSimulasi(scenario);
        double delta = proyeksi - sekarang;
        double persen = sekarang > 0 ? delta / sekarang * 100 : 0;

        nilaiSekarang.setText(Ui.rupiah(sekarang));
        nilaiProyeksi.setText(Ui.rupiah(proyeksi));
        selisih.setText((delta >= 0 ? "+" : "−") + Ui.rupiah(Math.abs(delta)));
        selisih.setForeground(delta >= 0 ? Ui.GREEN : Ui.RED);
        persentase.setText((persen >= 0 ? "+" : "") + Ui.persen(persen));
        persentase.setForeground(persen >= 0 ? Ui.GREEN : Ui.RED);

        simulasiModel.setRowCount(0);
        for (Asset aset : manager.getUser().getPortfolio().getDaftarAset()) {
            simulasiModel.addRow(new Object[]{
                    aset.getKode(),
                    aset.getJenis(),
                    Ui.rupiah(aset.getNilaiSaatIni()),
                    Ui.rupiah(aset.simulateValue(scenario))
            });
        }
        if (simulasiModel.getRowCount() == 0) {
            simulasiModel.addRow(new Object[]{"—", "—", "Rp0", "Rp0"});
        }
        if (tampilkanPesan) {
            if (manager.getUser().getPortfolio().isEmpty()) {
                frame.showStatus("Portofolio masih kosong; tambahkan aset terlebih dahulu.");
            } else {
                frame.showStatus("Simulasi " + scenario.getLabel() + " selesai.");
            }
        }
    }

    @Override
    public void refreshData() {
        RiskProfile profile = manager.getUser().getRiskProfile();
        if (profilCombo.getSelectedItem() != profile) {
            profilCombo.setSelectedItem(profile);
        }
        deskripsiProfilArea.setText(profile.getDeskripsi());
        tampilkanAlokasiIdeal(profile);
        evaluasiArea.setText(manager.getRekomendasi());
        evaluasiArea.setCaretPosition(0);

        Scenario scenario = (Scenario) skenarioCombo.getSelectedItem();
        if (scenario != null) {
            deskripsiSkenario.setText("<html><body style='width:380px'>"
                    + Ui.escapeHtml(scenario.getDeskripsi()) + "</body></html>");
        }
        if (sudahSimulasi) {
            jalankanSimulasi(false);
        } else {
            double sekarang = manager.getUser().getPortfolio().getTotalNilai();
            nilaiSekarang.setText(Ui.rupiah(sekarang));
            nilaiProyeksi.setText(Ui.rupiah(sekarang));
            selisih.setText("Rp0");
            selisih.setForeground(Ui.TEXT);
            persentase.setText("0,0%");
            persentase.setForeground(Ui.TEXT);
            simulasiModel.setRowCount(0);
            simulasiModel.addRow(new Object[]{"—", "—", "Klik Jalankan Simulasi", "—"});
        }
    }

    private void tampilkanAlokasiIdeal(RiskProfile profile) {
        if (profile == null) {
            alokasiIdealArea.setText("");
            return;
        }
        Map<String, Double> ideal = profile.getAlokasiIdeal();
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (Map.Entry<String, Double> entry : ideal.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(Ui.persen(entry.getValue()));
            if (i % 2 == 1) {
                sb.append('\n');
            } else {
                sb.append("    ");
            }
            i++;
        }
        if (sb.charAt(sb.length() - 1) != '\n') {
            sb.append('\n');
        }
        alokasiIdealArea.setText(sb.toString());
    }
}
