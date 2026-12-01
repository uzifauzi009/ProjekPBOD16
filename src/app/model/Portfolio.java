package app.model;

import app.exception.InvalidAmountException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Portofolio milik seorang pengguna.
 * Relasi Portfolio-Asset adalah aggregation: aset master tetap berada di katalog,
 * sedangkan portofolio menyimpan salinan aset yang dimiliki.
 */
public class Portfolio {
    private final Map<String, Asset> daftarAset = new LinkedHashMap<>();

    public void beli(Asset aset, int unit) throws InvalidAmountException {
        if (aset == null) {
            throw new InvalidAmountException("Aset tidak boleh null.");
        }
        if (unit <= 0) {
            throw new InvalidAmountException("Jumlah unit pembelian harus lebih dari 0.");
        }
        String key = aset.getKode().toUpperCase(Locale.ROOT);
        Asset dimiliki = daftarAset.get(key);
        if (dimiliki == null) {
            daftarAset.put(key, aset.copyWithUnits(unit));
        } else {
            dimiliki.tambahUnit(unit);
        }
    }

    public void jual(String kode, int unit) throws InvalidAmountException {
        Asset dimiliki = getAset(kode);
        if (dimiliki == null) {
            throw new InvalidAmountException("Aset dengan kode " + kode + " tidak ditemukan di portofolio.");
        }
        dimiliki.kurangUnit(unit);
        if (dimiliki.getJumlahUnit() == 0) {
            daftarAset.remove(kode.trim().toUpperCase(Locale.ROOT));
        }
    }

    public Asset getAset(String kode) {
        if (kode == null) {
            return null;
        }
        return daftarAset.get(kode.trim().toUpperCase(Locale.ROOT));
    }

    public List<Asset> getDaftarAset() {
        return Collections.unmodifiableList(List.copyOf(daftarAset.values()));
    }

    public boolean isEmpty() {
        return daftarAset.isEmpty();
    }

    public int getJumlahJenisAset() {
        return daftarAset.size();
    }

    public double getTotalNilai() {
        double total = 0;
        for (Asset aset : daftarAset.values()) {
            total += aset.getNilaiSaatIni();
        }
        return total;
    }

    /**
     * Menjalankan simulasi seluruh aset. Setiap aset memakai rumus subclass-nya.
     */
    public double simulasi(Scenario scenario) {
        if (scenario == null) {
            throw new IllegalArgumentException("Skenario tidak boleh null.");
        }
        double total = 0;
        for (Asset aset : daftarAset.values()) {
            total += aset.simulateValue(scenario);
        }
        return total;
    }

    /**
     * Alokasi aktual per jenis aset dalam persen.
     */
    public Map<String, Double> getAlokasiAktual() {
        LinkedHashMap<String, Double> nilai = new LinkedHashMap<>();
        nilai.put("Saham", 0.0);
        nilai.put("Reksa Dana", 0.0);
        nilai.put("Obligasi", 0.0);
        nilai.put("Emas", 0.0);

        for (Asset aset : daftarAset.values()) {
            nilai.merge(aset.getJenis(), aset.getNilaiSaatIni(), Double::sum);
        }

        double total = getTotalNilai();
        if (total <= 0) {
            return Collections.unmodifiableMap(nilai);
        }

        LinkedHashMap<String, Double> persen = new LinkedHashMap<>();
        for (Map.Entry<String, Double> entry : nilai.entrySet()) {
            persen.put(entry.getKey(), entry.getValue() / total * 100);
        }
        return Collections.unmodifiableMap(persen);
    }
}
