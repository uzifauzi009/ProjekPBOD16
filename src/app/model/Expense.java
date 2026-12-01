package app.model;

import java.time.LocalDate;

/**
 * Transaksi pengeluaran. Efek saldo negatif sebesar nominal.
 */
public class Expense extends Transaction {
    private final String kategori;

    public Expense(double nominal, String kategori, String keterangan) {
        this(LocalDate.now(), nominal, kategori, keterangan);
    }

    public Expense(LocalDate tanggal, double nominal, String kategori, String keterangan) {
        super(tanggal, nominal, keterangan);
        this.kategori = kategori == null || kategori.isBlank() ? "Lainnya" : kategori.trim();
    }

    public String getKategori() {
        return kategori;
    }

    @Override
    public String getType() {
        return "Pengeluaran";
    }

    @Override
    public double getEfekSaldo() {
        return -getNominal();
    }

    @Override
    public String getKategoriAtauSumber() {
        return kategori;
    }
}
