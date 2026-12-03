package app.test;

import app.model.User;
import app.repository.MySqlDataRepository;

import java.nio.file.Path;

/**
 * Pemeriksaan koneksi dan isi database MySQL/MariaDB (XAMPP).
 *
 * Kelas ini tidak mengubah data pengguna; jika database masih kosong dan
 * folder data/ berisi CSV lama, repository akan memigrasikannya.
 */
public final class DatabaseCheck {
    private DatabaseCheck() {
    }

    public static void main(String[] args) {
        try {
            Path root = Path.of(System.getProperty("user.dir")).toAbsolutePath();
            MySqlDataRepository repository = new MySqlDataRepository(root);
            System.out.println("Mencoba koneksi ke " + repository.getDatabaseUrl() + "...");
            User user = repository.load();
            System.out.println("Koneksi MySQL/MariaDB berhasil.");
            System.out.println("Lokasi data: " + repository.getLokasiData());

            if (user == null) {
                System.out.println("Database belum berisi pengguna.");
                System.out.println("Jalankan aplikasi untuk membuat data awal, "
                        + "atau pastikan folder data/ berisi CSV lama untuk migrasi.");
                return;
            }

            System.out.println("Nama pengguna   : " + user.getNama());
            System.out.println("Saldo kas       : " + user.getSaldo());
            System.out.println("Profil risiko   : " + user.getRiskProfile().getLabel());
            System.out.println("Transaksi       : " + user.getTransaksi().size());
            System.out.println("Target tabungan : " + user.getTargetTabungan().size());
            System.out.println("Aset portofolio : " + user.getPortfolio().getJumlahJenisAset());
        } catch (Exception e) {
            System.err.println("Pemeriksaan database gagal: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }
}
