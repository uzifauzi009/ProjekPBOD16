package app.model;

import app.exception.InvalidAmountException;

import java.util.Objects;

/**
 * Kelas abstrak untuk semua instrumen investasi.
 * Objek aset dapat disalin ke portofolio dengan jumlah unit tertentu.
 */
public abstract class Asset implements Simulatable {
    private final String kode;
    private final String nama;
    private final double hargaPerUnit;
    private int jumlahUnit;

    protected Asset(String kode, String nama, double hargaPerUnit, int jumlahUnit) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode aset tidak boleh kosong.");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama aset tidak boleh kosong.");
        }
        if (!Double.isFinite(hargaPerUnit) || hargaPerUnit <= 0) {
            throw new IllegalArgumentException("Harga per unit harus lebih dari 0.");
        }
        if (jumlahUnit < 0) {
            throw new IllegalArgumentException("Jumlah unit tidak boleh negatif.");
        }
        this.kode = kode.trim();
        this.nama = nama.trim();
        this.hargaPerUnit = hargaPerUnit;
        this.jumlahUnit = jumlahUnit;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public double getHargaPerUnit() {
        return hargaPerUnit;
    }

    public int getJumlahUnit() {
        return jumlahUnit;
    }

    public double getNilaiSaatIni() {
        return hargaPerUnit * jumlahUnit;
    }

    public void tambahUnit(int unit) throws InvalidAmountException {
        if (unit <= 0) {
            throw new InvalidAmountException("Jumlah unit harus lebih dari 0.");
        }
        jumlahUnit += unit;
    }

    public void kurangUnit(int unit) throws InvalidAmountException {
        if (unit <= 0) {
            throw new InvalidAmountException("Jumlah unit harus lebih dari 0.");
        }
        if (unit > jumlahUnit) {
            throw new InvalidAmountException(
                    "Unit yang dijual (" + unit + ") melebihi unit yang dimiliki (" + jumlahUnit + ").");
        }
        jumlahUnit -= unit;
    }

    public abstract String getJenis();

    /**
     * Membuat salinan aset dengan jumlah unit tertentu agar katalog tetap aman.
     */
    public abstract Asset copyWithUnits(int unit);

    /**
     * Setiap subclass menerapkan rumus simulasi yang berbeda (polimorfisme).
     */
    @Override
    public abstract double simulateValue(Scenario scenario);

    protected void validasiScenario(Scenario scenario) {
        Objects.requireNonNull(scenario, "Skenario tidak boleh null.");
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
