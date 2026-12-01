package app;

import app.model.RiskProfile;
import app.model.User;
import app.repository.CsvDataRepository;
import app.service.FinanceManager;
import app.ui.MainFrame;
import app.ui.Ui;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Entry point aplikasi FinSmart.
 *
 * Jalankan dari root proyek D:\\ProjekPBO agar folder data CSV berada di
 * D:\\ProjekPBO\\data.
 */
public final class Main {
    private static final double SALDO_AWAL_DEMO = 10_000_000;

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::mulai);
    }

    private static void mulai() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Look and feel sistem tidak wajib; Swing tetap berjalan dengan default.
        }
        Ui.installDefaults();

        Path folderData = Path.of(System.getProperty("user.dir"), "data");
        CsvDataRepository repository = new CsvDataRepository(folderData);
        User user;
        try {
            user = repository.load();
            if (user == null) {
                user = new User("Pengguna", SALDO_AWAL_DEMO, RiskProfile.MODERAT);
                repository.save(user);
            }
        } catch (IOException e) {
            int pilihan = JOptionPane.showConfirmDialog(
                    null,
                    "Data CSV tidak dapat dimuat:\n" + e.getMessage()
                            + "\n\nMulai dengan data baru? Data lama tidak dihapus otomatis.",
                    "Gagal memuat data",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.ERROR_MESSAGE);
            if (pilihan != JOptionPane.YES_OPTION) {
                System.exit(1);
                return;
            }
            user = new User("Pengguna", SALDO_AWAL_DEMO, RiskProfile.MODERAT);
            try {
                repository.save(user);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null,
                        "Gagal membuat data awal:\n" + ex.getMessage(),
                        "Kesalahan penyimpanan",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }
        }

        FinanceManager manager = new FinanceManager(user, repository);
        MainFrame frame = new MainFrame(manager);
        frame.setVisible(true);
        // Dipanggil setelah window tampil agar Windows benar-benar menerapkan
        // maximize dan tidak memotong sidebar pada layar High-DPI.
        frame.setExtendedState(frame.getExtendedState() | JFrame.MAXIMIZED_BOTH);
    }
}
