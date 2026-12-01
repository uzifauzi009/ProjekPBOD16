package app.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Kelas abstrak transaksi keuangan. Subclass menentukan efek terhadap saldo kas.
 */
public abstract class Transaction {
    private final String id;
    private final LocalDate tanggal;
    private double nominal;
    private String keterangan;

    protected Transaction(LocalDate tanggal, double nominal, String keterangan) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal transaksi tidak boleh null.");
        }
        setNominal(nominal);
        this.id = UUID.randomUUID().toString();
        this.tanggal = tanggal;
        setKeterangan(keterangan);
    }

    public String getId() {
        return id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public double getNominal() {
        return nominal;
    }

    public final void setNominal(double nominal) {
        if (!Double.isFinite(nominal) || nominal <= 0) {
            throw new IllegalArgumentException("Nominal transaksi harus lebih dari 0.");
        }
        this.nominal = nominal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public final void setKeterangan(String keterangan) {
        this.keterangan = keterangan == null ? "" : keterangan.trim();
    }

    public abstract String getType();

    public abstract double getEfekSaldo();

    public abstract String getKategoriAtauSumber();

    @Override
    public String toString() {
        return getType() + " " + nominal + " (" + getKeterangan() + ")";
    }
}
