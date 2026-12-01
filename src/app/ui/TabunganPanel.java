package app.ui;

import app.exception.InsufficientBalanceException;
import app.exception.InvalidAmountException;
import app.model.SavingGoal;
import app.service.FinanceManager;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;

public class TabunganPanel extends JPanel implements Refreshable {
    private final MainFrame frame;
    private final FinanceManager manager;

    private final JTextField namaTargetField = Ui.textField(20);
    private final JTextField nominalTargetField = Ui.textField(14);
    private final DefaultComboBoxModel<SavingGoal> goalModel = new DefaultComboBoxModel<>();
    private final JComboBox<SavingGoal> goalCombo = new JComboBox<>(goalModel);
    private final JTextField setoranField = Ui.textField(14);
    private final DefaultTableModel model;
    private final JTable table;

    public TabunganPanel(MainFrame frame, FinanceManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 14));
        setBackground(Ui.BG);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Ui.title("Target Tabungan"));
        heading.add(Box.createVerticalStrut(3));
        heading.add(Ui.subtitle("Buat target, setor dana, dan pantau progres pencapaian."));
        add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.add(buildCreateCard(), BorderLayout.NORTH);

        model = Ui.tableModel("Nama Target", "Target", "Terkumpul", "Progress", "Status");
        table = Ui.table(model);
        Ui.rightAlign(table, 1);
        Ui.rightAlign(table, 2);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                if (!isSelected) {
                    c.setForeground(Ui.GREEN);
                }
                setBorder(new EmptyBorder(0, 7, 0, 7));
                return c;
            }
        });
        body.add(buildTableCard(), BorderLayout.CENTER);
        body.add(buildDepositCard(), BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    private JPanel buildCreateCard() {
        JPanel card = Ui.card();
        JPanel inner = new JPanel(new BorderLayout(0, 9));
        inner.setOpaque(false);
        inner.add(Ui.label("Buat Target Baru"), BorderLayout.NORTH);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.add(Ui.label("Nama target"));
        namaTargetField.setPreferredSize(new Dimension(210, 34));
        row.add(namaTargetField);
        row.add(Ui.label("Target (Rp)"));
        nominalTargetField.setPreferredSize(new Dimension(150, 34));
        row.add(nominalTargetField);
        JButton tambah = Ui.primaryButton("+ Tambah Target");
        tambah.addActionListener(e -> tambahTarget());
        row.add(tambah);
        inner.add(row, BorderLayout.CENTER);

        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = Ui.card();
        card.add(Ui.label("Daftar Target Tabungan"), BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        JLabel info = Ui.muted("Dana tabungan dipisahkan dari kas dan tetap dihitung sebagai kekayaan bersih.");
        info.setBorder(new EmptyBorder(8, 0, 0, 0));
        card.add(info, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildDepositCard() {
        JPanel card = Ui.card();
        JPanel inner = new JPanel(new BorderLayout(0, 9));
        inner.setOpaque(false);
        inner.add(Ui.label("Setor ke Target"), BorderLayout.NORTH);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.add(Ui.label("Pilih target"));
        goalCombo.setPreferredSize(new Dimension(230, 34));
        row.add(goalCombo);
        row.add(Ui.label("Nominal setoran"));
        setoranField.setPreferredSize(new Dimension(150, 34));
        row.add(setoranField);
        JButton setor = Ui.successButton("Setor Tabungan");
        setor.addActionListener(e -> setorTabungan());
        row.add(setor);
        inner.add(row, BorderLayout.CENTER);

        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    private void tambahTarget() {
        try {
            double target = Ui.parseAmount(nominalTargetField.getText());
            SavingGoal goal = manager.tambahTargetTabungan(namaTargetField.getText(), target);
            frame.showStatus("Target tabungan " + goal.getNamaTarget() + " berhasil dibuat.");
            namaTargetField.setText("");
            nominalTargetField.setText("");
            frame.refreshAll();
        } catch (NumberFormatException e) {
            Ui.showError(this, "Nominal tidak valid", new InvalidAmountException("Nominal target harus berupa angka lebih dari 0."));
        } catch (InvalidAmountException e) {
            Ui.showError(this, "Data tidak valid", e);
        } catch (IOException e) {
            Ui.showError(this, "Gagal menyimpan data", e);
        }
    }

    private void setorTabungan() {
        SavingGoal goal = (SavingGoal) goalCombo.getSelectedItem();
        if (goal == null) {
            Ui.showError(this, "Target belum dipilih", new InvalidAmountException("Buat target tabungan terlebih dahulu."));
            return;
        }
        try {
            double nominal = Ui.parseAmount(setoranField.getText());
            manager.setorTabungan(goal, nominal);
            setoranField.setText("");
            frame.showStatus("Setoran " + Ui.rupiah(nominal) + " ke " + goal.getNamaTarget() + " berhasil.");
            frame.refreshAll();
            if (goal.isTercapai()) {
                Ui.showInfo(this, "Target tercapai", "Selamat, target \"" + goal.getNamaTarget() + "\" telah tercapai!");
            }
        } catch (NumberFormatException e) {
            Ui.showError(this, "Nominal tidak valid", new InvalidAmountException("Nominal setoran harus berupa angka lebih dari 0."));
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
        for (SavingGoal goal : manager.getUser().getTargetTabungan()) {
            model.addRow(new Object[]{
                    goal.getNamaTarget(),
                    Ui.rupiah(goal.getNominalTarget()),
                    Ui.rupiah(goal.getTerkumpul()),
                    Ui.persen(goal.getProgress() * 100),
                    goal.isTercapai() ? "Tercapai" : "Berjalan"
            });
        }
        if (model.getRowCount() == 0) {
            model.addRow(new Object[]{"Belum ada target", "—", "—", "—", "—"});
        }

        SavingGoal terpilih = (SavingGoal) goalCombo.getSelectedItem();
        goalModel.removeAllElements();
        for (SavingGoal goal : manager.getUser().getTargetTabungan()) {
            goalModel.addElement(goal);
        }
        if (terpilih != null) {
            for (int i = 0; i < goalModel.getSize(); i++) {
                if (goalModel.getElementAt(i).getNamaTarget().equalsIgnoreCase(terpilih.getNamaTarget())) {
                    goalCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        goalCombo.setEnabled(goalModel.getSize() > 0);
    }
}
