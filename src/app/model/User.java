package app.model;

import app.exception.InsufficientBalanceException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entitas utama pengguna aplikasi.
 *
 * Relasi:
 * - User *-- Portfolio (composition)
 * - User *-- Transaction (composition)
 * - User *-- SavingGoal (composition)
 * - User o-- RiskProfile (association)
 */
public class User {
    private String nama;
    private double saldo;
    private RiskProfile riskProfile;
    private final Portfolio portfolio;
    private final List<Transaction> transaksi;
    private final List<SavingGoal> targetTabungan;

    public User(String nama, double saldo, RiskProfile riskProfile) {
        if (nama == null || nama.isBlank()) {
            this.nama = "Pengguna";
        } else {
            this.nama = nama.trim();
        }
        if (!Double.isFinite(saldo) || saldo < 0) {
            throw new IllegalArgumentException("Saldo awal tidak boleh negatif.");
        }
        this.saldo = saldo;
        this.riskProfile = Objects.requireNonNullElse(riskProfile, RiskProfile.MODERAT);
        this.portfolio = new Portfolio();
        this.transaksi = new ArrayList<>();
        this.targetTabungan = new ArrayList<>();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public double getSaldo() {
        return saldo;
    }

    /**
     * Menambah atau mengurangi saldo kas. Nilai negatif berarti pengurangan.
     */
    public void ubahSaldo(double delta) throws InsufficientBalanceException {
        if (!Double.isFinite(delta)) {
            throw new IllegalArgumentException("Perubahan saldo tidak valid.");
        }
        double saldoBaru = saldo + delta;
        if (saldoBaru < -0.000001) {
            throw new InsufficientBalanceException(
                    "Saldo kas tidak mencukupi. Saldo saat ini: " + saldo);
        }
        saldo = Math.max(0, saldoBaru);
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public void tambahTransaksi(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh null.");
        }
        transaksi.add(transaction);
    }

    public List<Transaction> getTransaksi() {
        return Collections.unmodifiableList(transaksi);
    }

    public void tambahTargetTabungan(SavingGoal goal) {
        if (goal == null) {
            throw new IllegalArgumentException("Target tabungan tidak boleh null.");
        }
        targetTabungan.add(goal);
    }

    public List<SavingGoal> getTargetTabungan() {
        return Collections.unmodifiableList(targetTabungan);
    }

    public double getTotalTabungan() {
        double total = 0;
        for (SavingGoal goal : targetTabungan) {
            total += goal.getTerkumpul();
        }
        return total;
    }

    public RiskProfile getRiskProfile() {
        return riskProfile;
    }

    public void setRiskProfile(RiskProfile riskProfile) {
        this.riskProfile = Objects.requireNonNullElse(riskProfile, RiskProfile.MODERAT);
    }
}
