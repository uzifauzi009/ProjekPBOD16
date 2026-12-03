package app.test;

import app.exception.InsufficientBalanceException;
import app.exception.InvalidAmountException;
import app.model.Asset;
import app.model.Bond;
import app.model.Gold;
import app.model.MutualFund;
import app.model.Portfolio;
import app.model.RiskProfile;
import app.model.SavingGoal;
import app.model.Scenario;
import app.model.Stock;
import app.model.Transaction;
import app.model.User;
import app.repository.CsvDataRepository;
import app.service.FinanceManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pengujian aplikasi tanpa JUnit agar dapat dijalankan langsung dari VS Code
 * atau PowerShell. Minimal 10 skenario; proyek ini menjalankan 18 skenario.
 */
public final class TestRunner {
    private static final AtomicInteger NOMOR = new AtomicInteger();
    private static int lulus;
    private static int gagal;

    private TestRunner() {
    }

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("  PENGUJIAN FINSMART - PERSONAL FINANCE SIMULATOR");
        System.out.println("====================================================");

        skenario("Pemasukan menambah saldo dan riwayat", TestRunner::ujiPemasukan);
        skenario("Pengeluaran valid mengurangi saldo", TestRunner::ujiPengeluaran);
        skenario("Pengeluaran melebihi saldo ditolak", TestRunner::ujiSaldoTidakCukup);
        skenario("Nominal nol/negatif ditolak", TestRunner::ujiNominalTidakValid);
        skenario("Pembelian dengan unit tidak valid ditolak", TestRunner::ujiUnitTidakValid);
        skenario("Pembelian melebihi saldo ditolak", TestRunner::ujiBeliSaldoKurang);
        skenario("Pembelian aset valid memperbarui portofolio", TestRunner::ujiBeliAset);
        skenario("Penjualan sebagian aset berhasil", TestRunner::ujiJualSebagian);
        skenario("Penjualan melebihi kepemilikan ditolak", TestRunner::ujiJualMelebihi);
        skenario("Setoran tabungan dan progres target", TestRunner::ujiTabungan);
        skenario("Setoran tabungan melebihi saldo ditolak", TestRunner::ujiTabunganSaldoKurang);
        skenario("Polimorfisme rumus simulasi tiap aset", TestRunner::ujiPolimorfisme);
        skenario("Simulasi portofolio menjumlahkan semua aset", TestRunner::ujiSimulasiPortofolio);
        skenario("Penyimpanan dan pemuatan CSV legacy (termasuk koma)", TestRunner::ujiCsvRoundTrip);
        skenario("Peringatan penyimpangan alokasi risiko", TestRunner::ujiPenyimpanganAlokasi);
        skenario("Perhitungan kekayaan bersih", TestRunner::ujiKekayaanBersih);
        skenario("Koleksi dilindungi dari perubahan langsung", TestRunner::ujiKoleksiTerlindungi);
        skenario("Pemetaan skor ke profil risiko", TestRunner::ujiProfilRisiko);

        System.out.println("----------------------------------------------------");
        System.out.printf("HASIL AKHIR: %d LULUS, %d GAGAL, TOTAL %d SKENARIO%n",
                lulus, gagal, lulus + gagal);
        System.out.println("====================================================");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void skenario(String nama, TestBody body) {
        int no = NOMOR.incrementAndGet();
        System.out.printf("%n[%02d] %s%n", no, nama);
        try {
            body.run();
            lulus++;
            System.out.println("     [LULUS]");
        } catch (Throwable t) {
            gagal++;
            System.out.println("     [GAGAL] " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    private static void ujiPemasukan() throws Exception {
        Env e = env(1_000_000);
        e.fm.catatPemasukan(500_000, "Gaji", "Gaji bulan November");
        samaUang(1_500_000, e.user.getSaldo(), "Saldo setelah pemasukan");
        sama(1, e.user.getTransaksi().size(), "Jumlah transaksi");
        tegas(e.user.getTransaksi().get(0) instanceof app.model.Income, "Transaksi harus bertipe Income");
    }

    private static void ujiPengeluaran() throws Exception {
        Env e = env(1_000_000);
        e.fm.catatPengeluaran(250_000, "Makan", "Belanja bulanan");
        samaUang(750_000, e.user.getSaldo(), "Saldo setelah pengeluaran");
        sama(1, e.user.getTransaksi().size(), "Jumlah transaksi");
        samaUang(-250_000, e.user.getTransaksi().get(0).getEfekSaldo(), "Efek saldo pengeluaran");
    }

    private static void ujiSaldoTidakCukup() throws Exception {
        Env e = env(100_000);
        harapkan(InsufficientBalanceException.class,
                () -> e.fm.catatPengeluaran(150_000, "Belanja", "Melebihi saldo"));
        samaUang(100_000, e.user.getSaldo(), "Saldo tidak boleh berubah");
        sama(0, e.user.getTransaksi().size(), "Tidak boleh ada transaksi tersimpan");
    }

    private static void ujiNominalTidakValid() throws Exception {
        Env e = env(1_000_000);
        harapkan(InvalidAmountException.class,
                () -> e.fm.catatPemasukan(0, "Gaji", "Nol"));
        harapkan(InvalidAmountException.class,
                () -> e.fm.catatPengeluaran(-10_000, "Makan", "Negatif"));
        samaUang(1_000_000, e.user.getSaldo(), "Saldo tetap");
        sama(0, e.user.getTransaksi().size(), "Tidak ada transaksi");
    }

    private static void ujiUnitTidakValid() throws Exception {
        Env e = env(10_000_000);
        harapkan(InvalidAmountException.class, () -> e.fm.beliAset("SAHAM-BBCA", 0));
        harapkan(InvalidAmountException.class, () -> e.fm.beliAset("SAHAM-BBCA", -2));
        harapkan(InvalidAmountException.class, () -> e.fm.beliAset("TIDAK-ADA", 1));
        tegas(e.user.getPortfolio().isEmpty(), "Portofolio harus tetap kosong");
        samaUang(10_000_000, e.user.getSaldo(), "Saldo tetap");
    }

    private static void ujiBeliSaldoKurang() throws Exception {
        Env e = env(10_000);
        harapkan(InsufficientBalanceException.class, () -> e.fm.beliAset("SAHAM-BBCA", 2));
        tegas(e.user.getPortfolio().isEmpty(), "Portofolio harus tetap kosong");
        samaUang(10_000, e.user.getSaldo(), "Saldo tetap");
    }

    private static void ujiBeliAset() throws Exception {
        Env e = env(1_000_000);
        e.fm.beliAset("SAHAM-BBCA", 3);
        Asset aset = e.user.getPortfolio().getAset("SAHAM-BBCA");
        tegas(aset != null, "Aset harus ada di portofolio");
        sama(3, aset.getJumlahUnit(), "Jumlah unit saham");
        samaUang(28_500, e.user.getPortfolio().getTotalNilai(), "Nilai portofolio");
        samaUang(971_500, e.user.getSaldo(), "Saldo setelah pembelian");
        sama(1, e.user.getPortfolio().getJumlahJenisAset(), "Jenis aset di portofolio");
    }

    private static void ujiJualSebagian() throws Exception {
        Env e = env(1_000_000);
        e.fm.beliAset("SAHAM-BBCA", 5);
        e.fm.jualAset("SAHAM-BBCA", 2);
        Asset aset = e.user.getPortfolio().getAset("SAHAM-BBCA");
        sama(3, aset.getJumlahUnit(), "Sisa unit setelah penjualan");
        samaUang(971_500, e.user.getSaldo(), "Saldo setelah beli 5 dan jual 2");
        samaUang(28_500, e.user.getPortfolio().getTotalNilai(), "Nilai portofolio tersisa");
    }

    private static void ujiJualMelebihi() throws Exception {
        Env e = env(1_000_000);
        e.fm.beliAset("SAHAM-BBCA", 1);
        double saldoSebelum = e.user.getSaldo();
        harapkan(InvalidAmountException.class, () -> e.fm.jualAset("SAHAM-BBCA", 2));
        sama(1, e.user.getPortfolio().getAset("SAHAM-BBCA").getJumlahUnit(), "Unit tetap");
        samaUang(saldoSebelum, e.user.getSaldo(), "Saldo tidak berubah");
    }

    private static void ujiTabungan() throws Exception {
        Env e = env(2_000_000);
        SavingGoal goal = e.fm.tambahTargetTabungan("Dana Darurat", 1_000_000);
        e.fm.setorTabungan(goal, 400_000);
        samaUang(1_600_000, e.user.getSaldo(), "Kas setelah setor tabungan");
        samaUang(400_000, goal.getTerkumpul(), "Dana terkumpul");
        samaDesimal(0.4, goal.getProgress(), 0.0001, "Progres target");
        samaUang(2_000_000, e.fm.hitungKekayaanBersih(), "Kekayaan bersih tetap");
        tegas(!goal.isTercapai(), "Target belum tercapai");
    }

    private static void ujiTabunganSaldoKurang() throws Exception {
        Env e = env(100_000);
        SavingGoal goal = e.fm.tambahTargetTabungan("Liburan", 500_000);
        harapkan(InsufficientBalanceException.class, () -> e.fm.setorTabungan(goal, 200_000));
        samaUang(100_000, e.user.getSaldo(), "Saldo tetap");
        samaUang(0, goal.getTerkumpul(), "Dana tabungan tetap nol");
    }

    private static void ujiPolimorfisme() {
        Stock saham = new Stock("S", "Saham Uji", 1_000, 1);
        Bond obligasi = new Bond("B", "Obligasi Uji", 1_000, 1);
        MutualFund reksa = new MutualFund("R", "Reksa Dana Uji", 1_000, 1);
        Gold emas = new Gold("G", "Emas Uji", 1_000, 1);

        double vSaham = saham.simulateValue(Scenario.BULL);
        double vObligasi = obligasi.simulateValue(Scenario.BULL);
        double vReksa = reksa.simulateValue(Scenario.BULL);
        double vEmas = emas.simulateValue(Scenario.BULL);

        samaDesimal(1_360, vSaham, 0.001, "Rumus saham bull");
        samaDesimal(1_100, vObligasi, 0.001, "Rumus obligasi bull");
        samaDesimal(1_174.1, vReksa, 0.001, "Rumus reksa dana bull");
        samaDesimal(1_120, vEmas, 0.001, "Rumus emas bull");
        tegas(vSaham > vReksa && vReksa > vEmas && vEmas > vObligasi,
                "Rumus tiap subclass harus menghasilkan nilai berbeda");
        tegas(emas.simulateValue(Scenario.BEAR) > saham.simulateValue(Scenario.BEAR),
                "Emas harus lebih defensif dibanding saham saat bear");
    }

    private static void ujiSimulasiPortofolio() throws Exception {
        Portfolio portfolio = new Portfolio();
        Stock saham = new Stock("S", "Saham Uji", 1_000, 2);
        Bond obligasi = new Bond("B", "Obligasi Uji", 1_000, 1);
        portfolio.beli(saham, 2);
        portfolio.beli(obligasi, 1);

        double total = portfolio.simulasi(Scenario.NORMAL);
        double expected = saham.simulateValue(Scenario.NORMAL)
                + obligasi.simulateValue(Scenario.NORMAL);
        samaDesimal(expected, total, 0.001, "Total simulasi portofolio");
        tegas(total > portfolio.getTotalNilai(), "Simulasi normal harus menaikkan nilai");
    }

    private static void ujiCsvRoundTrip() throws Exception {
        Env e = env(5_000_000);
        e.fm.catatPemasukan(1_000_000, "Gaji, bonus", "Pemasukan dengan koma, di keterangan");
        e.fm.catatPengeluaran(250_000, "Makan", "Makan siang");
        SavingGoal goal = e.fm.tambahTargetTabungan("Dana Darurat", 2_000_000);
        e.fm.setorTabungan(goal, 500_000);
        e.fm.beliAset("SAHAM-BBCA", 3);
        e.fm.setProfilRisiko(RiskProfile.AGRESIF);

        double saldoAkhir = e.user.getSaldo();
        CsvDataRepository repoBaru = new CsvDataRepository(e.folder);
        User hasil = repoBaru.load();
        tegas(hasil != null, "Data user harus berhasil dimuat");
        sama("Pengguna Uji", hasil.getNama(), "Nama hasil load");
        samaUang(saldoAkhir, hasil.getSaldo(), "Saldo hasil load");
        tegas(hasil.getRiskProfile() == RiskProfile.AGRESIF, "Profil risiko harus sama");
        sama(2, hasil.getTransaksi().size(), "Jumlah transaksi hasil load");
        sama("Gaji, bonus", hasil.getTransaksi().get(0).getKategoriAtauSumber(), "Koma pada CSV");
        sama(1, hasil.getTargetTabungan().size(), "Jumlah target tabungan");
        samaUang(500_000, hasil.getTargetTabungan().get(0).getTerkumpul(), "Dana tabungan hasil load");
        tegas(hasil.getPortfolio().getAset("SAHAM-BBCA") != null, "Aset hasil load");
        sama(3, hasil.getPortfolio().getAset("SAHAM-BBCA").getJumlahUnit(), "Unit hasil load");
    }

    private static void ujiPenyimpanganAlokasi() throws Exception {
        Env e = env(10_000_000);
        e.fm.setProfilRisiko(RiskProfile.KONSERVATIF);
        e.fm.beliAset("SAHAM-BBCA", 1);
        String evaluasi = e.fm.cekPenyimpanganAlokasi();
        tegas(evaluasi.contains("belum sesuai"), "Harus ada peringatan ketidaksesuaian");
        tegas(evaluasi.contains("Saham"), "Peringatan menyebut Saham");
        tegas(e.fm.getRekomendasi().contains("Rekomendasi"), "Rekomendasi harus tersedia");
    }

    private static void ujiKekayaanBersih() throws Exception {
        Env e = env(2_000_000);
        e.fm.beliAset("SAHAM-BBCA", 2);
        SavingGoal goal = e.fm.tambahTargetTabungan("Pendidikan", 1_000_000);
        e.fm.setorTabungan(goal, 100_000);
        samaUang(2_000_000, e.fm.hitungKekayaanBersih(), "Kekayaan bersih");
        samaUang(1_881_000, e.user.getSaldo(), "Kas akhir");
        samaUang(19_000, e.user.getPortfolio().getTotalNilai(), "Portofolio");
        samaUang(100_000, e.user.getTotalTabungan(), "Tabungan");
    }

    private static void ujiKoleksiTerlindungi() throws Exception {
        Env e = env(1_000_000);
        e.fm.catatPemasukan(100_000, "Bonus", "Uji koleksi");
        e.fm.tambahTargetTabungan("Uji", 500_000);
        e.fm.beliAset("SAHAM-BBCA", 1);

        harapkan(UnsupportedOperationException.class,
                () -> e.user.getTransaksi().add(new app.model.Income(1, "X", "Y")));
        harapkan(UnsupportedOperationException.class,
                () -> e.user.getTargetTabungan().clear());
        harapkan(UnsupportedOperationException.class,
                () -> e.user.getPortfolio().getDaftarAset().clear());
        tegas(e.user.getPortfolio().getTotalNilai() > 0, "Data portofolio tetap utuh");
    }

    private static void ujiProfilRisiko() throws Exception {
        tegas(RiskProfile.fromSkor(0) == RiskProfile.KONSERVATIF, "Skor 0 Konservatif");
        tegas(RiskProfile.fromSkor(39) == RiskProfile.KONSERVATIF, "Skor 39 Konservatif");
        tegas(RiskProfile.fromSkor(40) == RiskProfile.MODERAT, "Skor 40 Moderat");
        tegas(RiskProfile.fromSkor(69) == RiskProfile.MODERAT, "Skor 69 Moderat");
        tegas(RiskProfile.fromSkor(70) == RiskProfile.AGRESIF, "Skor 70 Agresif");
        tegas(RiskProfile.fromSkor(100) == RiskProfile.AGRESIF, "Skor 100 Agresif");
        harapkan(IllegalArgumentException.class, () -> RiskProfile.fromSkor(101));
        for (RiskProfile p : RiskProfile.values()) {
            double total = 0;
            for (Map.Entry<String, Double> entry : p.getAlokasiIdeal().entrySet()) {
                total += entry.getValue();
            }
            samaDesimal(100, total, 0.001, "Total alokasi " + p.getLabel());
        }
    }

    private static Env env(double saldo) throws IOException {
        Path folder = Files.createTempDirectory("finsmart-test-");
        CsvDataRepository repo = new CsvDataRepository(folder);
        User user = new User("Pengguna Uji", saldo, RiskProfile.MODERAT);
        FinanceManager fm = new FinanceManager(user, repo);
        return new Env(folder, repo, user, fm);
    }

    private static void sama(Object expected, Object actual, String pesan) {
        if (!expected.equals(actual)) {
            throw new AssertionError(pesan + " | expected=" + expected + ", actual=" + actual);
        }
    }

    private static void samaUang(double expected, double actual, String pesan) {
        if (Math.abs(expected - actual) > 0.01) {
            throw new AssertionError(pesan + " | expected=" + expected + ", actual=" + actual);
        }
    }

    private static void samaDesimal(double expected, double actual, double delta, String pesan) {
        if (Math.abs(expected - actual) > delta) {
            throw new AssertionError(pesan + " | expected=" + expected + ", actual=" + actual);
        }
    }

    private static void tegas(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    private static <T extends Throwable> T harapkan(Class<T> tipe, TestBody body) throws Exception {
        try {
            body.run();
        } catch (Throwable t) {
            if (tipe.isInstance(t)) {
                return tipe.cast(t);
            }
            throw new AssertionError("Tipe exception salah. Diharapkan " + tipe.getSimpleName()
                    + ", tetapi " + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
        }
        throw new AssertionError("Diharapkan " + tipe.getSimpleName() + " tetapi tidak ada exception.");
    }

    @FunctionalInterface
    private interface TestBody {
        void run() throws Exception;
    }

    private static final class Env {
        final Path folder;
        final CsvDataRepository repo;
        final User user;
        final FinanceManager fm;

        Env(Path folder, CsvDataRepository repo, User user, FinanceManager fm) {
            this.folder = folder;
            this.repo = repo;
            this.user = user;
            this.fm = fm;
        }
    }
}
