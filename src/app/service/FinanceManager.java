package app.service;

import app.exception.InsufficientBalanceException;
import app.exception.InvalidAmountException;
import app.model.Asset;
import app.model.AssetCatalog;
import app.model.Expense;
import app.model.Income;
import app.model.Portfolio;
import app.model.RiskProfile;
import app.model.SavingGoal;
import app.model.Scenario;
import app.model.Transaction;
import app.model.User;
import app.repository.CsvDataRepository;
import app.repository.DataRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Lapisan logika bisnis utama. Semua perubahan data pengguna dan penyimpanan
 * CSV dikoordinasikan dari kelas ini.
 */
public class FinanceManager {
    private static final double TOLERANSI_ALOKASI = 10.0;
    private static final double EPSILON = 0.000001;

    private final User user;
    private final DataRepository repo;

    public FinanceManager(User user, DataRepository repo) {
        this.user = Objects.requireNonNull(user, "User tidak boleh null.");
        this.repo = Objects.requireNonNull(repo, "Repository tidak boleh null.");
    }

    public User getUser() {
        return user;
    }

    public DataRepository getRepo() {
        return repo;
    }

    public List<Asset> getKatalogAset() {
        return AssetCatalog.getAll();
    }

    public String getLokasiData() {
        if (repo instanceof CsvDataRepository csv) {
            return csv.getFolder().toString();
        }
        return "-";
    }

    public void catatPemasukan(double nominal, String sumber, String keterangan)
            throws InvalidAmountException, InsufficientBalanceException, IOException {
        validasiNominal(nominal, "Nominal pemasukan");
        Income income = new Income(nominal, sumber, keterangan);
        user.tambahTransaksi(income);
        user.ubahSaldo(income.getEfekSaldo());
        repo.save(user);
    }

    public void catatPengeluaran(double nominal, String kategori, String keterangan)
            throws InvalidAmountException, InsufficientBalanceException, IOException {
        validasiNominal(nominal, "Nominal pengeluaran");
        if (user.getSaldo() + EPSILON < nominal) {
            throw new InsufficientBalanceException(
                    "Saldo kas tidak mencukupi. Saldo: " + user.getSaldo() + ", kebutuhan: " + nominal);
        }
        Expense expense = new Expense(nominal, kategori, keterangan);
        user.tambahTransaksi(expense);
        user.ubahSaldo(expense.getEfekSaldo());
        repo.save(user);
    }

    /**
     * Memindahkan kas ke dana tabungan. Dana tabungan tetap dihitung dalam kekayaan bersih.
     */
    public void setorTabungan(SavingGoal goal, double nominal)
            throws InvalidAmountException, InsufficientBalanceException, IOException {
        if (goal == null || !user.getTargetTabungan().contains(goal)) {
            throw new InvalidAmountException("Target tabungan tidak ditemukan.");
        }
        validasiNominal(nominal, "Nominal setoran tabungan");
        if (user.getSaldo() + EPSILON < nominal) {
            throw new InsufficientBalanceException(
                    "Saldo kas tidak mencukupi untuk setoran tabungan. Saldo: " + user.getSaldo());
        }
        goal.tambah(nominal);
        user.ubahSaldo(-nominal);
        repo.save(user);
    }

    public SavingGoal tambahTargetTabungan(String namaTarget, double nominalTarget)
            throws InvalidAmountException, IOException {
        validasiNominal(nominalTarget, "Nominal target tabungan");
        if (namaTarget == null || namaTarget.isBlank()) {
            throw new InvalidAmountException("Nama target tabungan tidak boleh kosong.");
        }
        for (SavingGoal goal : user.getTargetTabungan()) {
            if (goal.getNamaTarget().equalsIgnoreCase(namaTarget.trim())) {
                throw new InvalidAmountException("Nama target tabungan sudah digunakan.");
            }
        }
        SavingGoal goal = new SavingGoal(namaTarget, nominalTarget);
        user.tambahTargetTabungan(goal);
        repo.save(user);
        return goal;
    }

    public void beliAset(String kode, int unit)
            throws InvalidAmountException, InsufficientBalanceException, IOException {
        validasiUnit(unit);
        Asset aset = AssetCatalog.find(kode);
        if (aset == null) {
            throw new InvalidAmountException("Kode aset tidak ditemukan: " + kode);
        }
        beliAset(aset, unit);
    }

    /**
     * Overload sesuai diagram kelas: pembelian dapat memakai objek Asset yang dipilih.
     */
    public void beliAset(Asset aset, int unit)
            throws InvalidAmountException, InsufficientBalanceException, IOException {
        if (aset == null) {
            throw new InvalidAmountException("Aset tidak boleh null.");
        }
        validasiUnit(unit);
        Asset katalog = AssetCatalog.find(aset.getKode());
        if (katalog == null) {
            throw new InvalidAmountException("Aset tidak terdapat pada katalog: " + aset.getKode());
        }

        double totalHarga = katalog.getHargaPerUnit() * unit;
        if (!Double.isFinite(totalHarga) || totalHarga <= 0) {
            throw new InvalidAmountException("Total harga tidak valid.");
        }
        if (user.getSaldo() + EPSILON < totalHarga) {
            throw new InsufficientBalanceException(
                    "Saldo kas tidak mencukupi. Total harga: " + totalHarga + ", saldo: " + user.getSaldo());
        }

        user.getPortfolio().beli(katalog, unit);
        user.ubahSaldo(-totalHarga);
        repo.save(user);
    }

    public void jualAset(String kode, int unit)
            throws InvalidAmountException, InsufficientBalanceException, IOException {
        validasiUnit(unit);
        Asset aset = user.getPortfolio().getAset(kode);
        if (aset == null) {
            throw new InvalidAmountException("Aset tidak ditemukan di portofolio: " + kode);
        }
        if (unit > aset.getJumlahUnit()) {
            throw new InvalidAmountException(
                    "Unit yang dijual melebihi kepemilikan. Dimiliki: " + aset.getJumlahUnit());
        }
        double hasilPenjualan = aset.getHargaPerUnit() * unit;
        user.getPortfolio().jual(kode, unit);
        user.ubahSaldo(hasilPenjualan);
        repo.save(user);
    }

    public void setProfilRisiko(RiskProfile profile) throws IOException {
        if (profile == null) {
            throw new IllegalArgumentException("Profil risiko tidak boleh null.");
        }
        user.setRiskProfile(profile);
        repo.save(user);
    }

    public double jalankanSimulasi(Scenario scenario) {
        if (scenario == null) {
            throw new IllegalArgumentException("Skenario simulasi tidak boleh null.");
        }
        return user.getPortfolio().simulasi(scenario);
    }

    /**
     * Mengevaluasi apakah alokasi portofolio menyimpang lebih dari 10 poin persen
     * dari alokasi ideal profil risiko.
     */
    public String cekPenyimpanganAlokasi() {
        Portfolio portfolio = user.getPortfolio();
        double total = portfolio.getTotalNilai();
        if (total <= 0) {
            return "Portofolio masih kosong. Belum ada alokasi yang dapat dievaluasi.";
        }

        Map<String, Double> aktual = portfolio.getAlokasiAktual();
        Map<String, Double> ideal = user.getRiskProfile().getAlokasiIdeal();
        List<String> penyimpangan = new ArrayList<>();

        for (Map.Entry<String, Double> entry : ideal.entrySet()) {
            double nilaiAktual = aktual.getOrDefault(entry.getKey(), 0.0);
            double selisih = nilaiAktual - entry.getValue();
            if (Math.abs(selisih) > TOLERANSI_ALOKASI) {
                String arah = selisih > 0 ? "di atas" : "di bawah";
                penyimpangan.add(String.format(Locale.forLanguageTag("id-ID"),
                        "• %s %.1f%% (%s target %.1f%%, %s %.1f poin)",
                        entry.getKey(), nilaiAktual, arah, entry.getValue(),
                        arah.equals("di atas") ? "kelebihan" : "kekurangan", Math.abs(selisih)));
            }
        }

        if (penyimpangan.isEmpty()) {
            return "Alokasi portofolio sudah sesuai dengan profil risiko "
                    + user.getRiskProfile().getLabel() + " (toleransi 10%).";
        }

        return "Alokasi portofolio belum sesuai profil risiko "
                + user.getRiskProfile().getLabel() + ":\n"
                + String.join("\n", penyimpangan);
    }

    /**
     * Rekomendasi sederhana berbasis selisih alokasi.
     */
    public String getRekomendasi() {
        String evaluasi = cekPenyimpanganAlokasi();
        if (user.getPortfolio().isEmpty()) {
            return "Portofolio masih kosong.\nMulai dari instrumen sesuai profil "
                    + user.getRiskProfile().getLabel()
                    + ", misalnya reksa dana pasar uang atau obligasi untuk risiko rendah.";
        }
        if (evaluasi.startsWith("Alokasi portofolio sudah sesuai")) {
            return evaluasi + "\nPertahankan komposisi dan lakukan rebalancing secara berkala.";
        }
        return evaluasi
                + "\n\nRekomendasi: kurangi jenis aset yang kelebihan dan tambah jenis aset "
                + "yang masih kekurangan agar sesuai profil risiko.";
    }

    public double hitungKekayaanBersih() {
        return user.getSaldo()
                + user.getPortfolio().getTotalNilai()
                + user.getTotalTabungan();
    }

    public double getTotalPemasukan() {
        double total = 0;
        for (Transaction transaksi : user.getTransaksi()) {
            if (transaksi.getEfekSaldo() > 0) {
                total += transaksi.getNominal();
            }
        }
        return total;
    }

    public double getTotalPengeluaran() {
        double total = 0;
        for (Transaction transaksi : user.getTransaksi()) {
            if (transaksi.getEfekSaldo() < 0) {
                total += transaksi.getNominal();
            }
        }
        return total;
    }

    public void simpan() throws IOException {
        repo.save(user);
    }

    private void validasiNominal(double nominal, String label) throws InvalidAmountException {
        if (!Double.isFinite(nominal) || nominal <= 0) {
            throw new InvalidAmountException(label + " harus lebih dari 0.");
        }
    }

    private void validasiUnit(int unit) throws InvalidAmountException {
        if (unit <= 0) {
            throw new InvalidAmountException("Jumlah unit harus lebih dari 0.");
        }
    }
}
