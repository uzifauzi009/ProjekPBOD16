package app.model;

import java.time.LocalDate;

/**
 * Transaksi pemasukan. Efek saldo positif sebesar nominal.
 */
public class Income extends Transaction {
    private final String sumber;

    public Income(double nominal, String sumber, String keterangan) {
        this(LocalDate.now(), nominal, sumber, keterangan);
    }

    public Income(LocalDate tanggal, double nominal, String sumber, String keterangan) {
        super(tanggal, nominal, keterangan);
        this.sumber = sumber == null || sumber.isBlank() ? "Lainnya" : sumber.trim();
    }

    public String getSumber() {
        return sumber;
    }

    @Override
    public String getType() {
        return "Pemasukan";
    }

    @Override
    public double getEfekSaldo() {
        return getNominal();
    }

    @Override
    public String getKategoriAtauSumber() {
        return sumber;
    }
}
