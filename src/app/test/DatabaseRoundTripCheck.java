package app.test;

import app.model.RiskProfile;
import app.model.SavingGoal;
import app.model.User;
import app.repository.MySqlDataRepository;
import app.service.FinanceManager;

import java.nio.file.Path;

/**
 * Uji round-trip MySQL/MariaDB pada database terpisah finsmart_test.
 *
 * Jalankan melalui scripts/test-db.ps1 agar data asli di database finsmart
 * tidak tertimpa. Kelas ini menolak berjalan jika URL tidak mengarah ke
 * database yang namanya mengandung "_test".
 */
public final class DatabaseRoundTripCheck {
    private DatabaseRoundTripCheck() {
    }

    public static void main(String[] args) {
        try {
            String url = System.getenv("FINSMART_DB_URL");
            if (url == null || !url.toLowerCase().contains("_test")) {
                throw new IllegalStateException(
                        "Gunakan scripts/test-db.ps1. URL database uji harus mengandung \"_test\" "
                                + "agar data asli tidak tertimpa.");
            }

            Path root = Path.of(System.getProperty("user.dir")).toAbsolutePath();
            MySqlDataRepository repo = new MySqlDataRepository(root);
            User user = new User("Pengguna Uji DB", 5_000_000, RiskProfile.MODERAT);
            FinanceManager fm = new FinanceManager(user, repo);

            fm.catatPemasukan(1_000_000, "Gaji, bonus",
                    "Pemasukan dengan koma, di keterangan");
            fm.catatPengeluaran(250_000, "Makan", "Makan siang");
            SavingGoal goal = fm.tambahTargetTabungan("Dana Darurat", 2_000_000);
            fm.setorTabungan(goal, 500_000);
            fm.beliAset("SAHAM-BBCA", 3);
            fm.setProfilRisiko(RiskProfile.AGRESIF);
            double saldoAkhir = user.getSaldo();

            User hasil = repo.load();
            check(hasil != null, "data pengguna harus dimuat");
            check("Pengguna Uji DB".equals(hasil.getNama()), "nama");
            check(Math.abs(saldoAkhir - hasil.getSaldo()) < 0.01, "saldo");
            check(hasil.getRiskProfile() == RiskProfile.AGRESIF, "profil risiko");
            check(hasil.getTransaksi().size() == 2, "jumlah transaksi");
            check("Gaji, bonus".equals(
                    hasil.getTransaksi().get(0).getKategoriAtauSumber()), "teks berkoma");
            check(hasil.getTargetTabungan().size() == 1, "target tabungan");
            check(Math.abs(hasil.getTargetTabungan().get(0).getTerkumpul() - 500_000) < 0.01,
                    "dana tabungan");
            check(hasil.getPortfolio().getAset("SAHAM-BBCA") != null, "aset");
            check(hasil.getPortfolio().getAset("SAHAM-BBCA").getJumlahUnit() == 3,
                    "jumlah unit aset");

            System.out.println("ROUND TRIP MYSQL/MARIADB: LULUS");
            System.out.println("Database uji: " + repo.getLokasiData());
        } catch (Exception e) {
            System.err.println("Uji round-trip database gagal: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static void check(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }
}
