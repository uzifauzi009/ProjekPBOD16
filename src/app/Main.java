package app;

import app.model.RiskProfile;
import app.model.User;
import app.repository.MySqlDataRepository;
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
 * Jalankan dari root proyek D:\ProjekPBO agar config/db.properties dan
 * folder data/ (untuk migrasi CSV lama) ditemukan.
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

        Path root = Path.of(System.getProperty("user.dir")).toAbsolutePath();
        MySqlDataRepository repository;
        User user;
        try {
            repository = new MySqlDataRepository(root);
            System.out.println("Database: " + repository.getLokasiData()
                    + " -> " + repository.getDatabaseUrl());
            user = repository.load();
            if (user == null) {
                user = new User("Pengguna", SALDO_AWAL_DEMO, RiskProfile.MODERAT);
                repository.save(user);
            }
        } catch (IOException e) {
            tampilkanKesalahanDatabase(e);
            System.exit(1);
            return;
        }

        FinanceManager manager = new FinanceManager(user, repository);
        MainFrame frame = new MainFrame(manager);
        frame.setVisible(true);
        // Dipanggil setelah window tampil agar Windows benar-benar menerapkan
        // maximize dan tidak memotong sidebar pada layar High-DPI.
        frame.setExtendedState(frame.getExtendedState() | JFrame.MAXIMIZED_BOTH);
    }

    private static void tampilkanKesalahanDatabase(IOException e) {
        String pesan = """
                Aplikasi tidak dapat menggunakan database MySQL/MariaDB XAMPP.

                %s

                Periksa langkah berikut:
                1. MySQL sudah di-start dari XAMPP Control Panel.
                2. Database dan user sudah dibuat (jalankan database/setup.sql).
                3. Konfigurasi config/db.properties sudah benar.
                4. File lib/mariadb-java-client-3.4.1.jar tersedia di folder lib.
                """.formatted(e.getMessage());
        System.err.println(pesan);
        JOptionPane.showMessageDialog(
                null,
                pesan,
                "Koneksi database gagal",
                JOptionPane.ERROR_MESSAGE);
    }
}
