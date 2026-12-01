package app.model;

import app.exception.InvalidAmountException;

/**
 * Target tabungan milik pengguna.
 * Dana tabungan dicatat terpisah dari saldo kas, tetapi tetap dihitung sebagai kekayaan.
 */
public class SavingGoal {
    private final String namaTarget;
    private final double nominalTarget;
    private double terkumpul;

    public SavingGoal(String namaTarget, double nominalTarget) {
        if (namaTarget == null || namaTarget.isBlank()) {
            throw new IllegalArgumentException("Nama target tabungan tidak boleh kosong.");
        }
        if (!Double.isFinite(nominalTarget) || nominalTarget <= 0) {
            throw new IllegalArgumentException("Nominal target harus lebih dari 0.");
        }
        this.namaTarget = namaTarget.trim();
        this.nominalTarget = nominalTarget;
    }

    public String getNamaTarget() {
        return namaTarget;
    }

    public double getNominalTarget() {
        return nominalTarget;
    }

    public double getTerkumpul() {
        return terkumpul;
    }

    public void tambah(double nominal) throws InvalidAmountException {
        if (!Double.isFinite(nominal) || nominal <= 0) {
            throw new InvalidAmountException("Nominal setoran tabungan harus lebih dari 0.");
        }
        terkumpul += nominal;
    }

    /**
     * Progres dalam rentang 0.0 - 1.0.
     */
    public double getProgress() {
        if (nominalTarget <= 0) {
            return 0;
        }
        return Math.min(1.0, terkumpul / nominalTarget);
    }

    public double getSisaTarget() {
        return Math.max(0, nominalTarget - terkumpul);
    }

    public boolean isTercapai() {
        return terkumpul >= nominalTarget;
    }

    @Override
    public String toString() {
        return namaTarget;
    }
}
