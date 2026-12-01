package app.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Profil risiko pengguna beserta komposisi alokasi aset yang disarankan.
 * Total alokasi selalu 100%.
 */
public enum RiskProfile {
    KONSERVATIF(
            "Konservatif", 0, 39, 45, 30, 15, 10,
            "Prioritas pada keamanan modal. Cocok untuk pengguna yang tidak siap menghadapi fluktuasi besar."),
    MODERAT(
            "Moderat", 40, 69, 30, 35, 25, 10,
            "Keseimbangan antara pertumbuhan dan keamanan. Cocok untuk tujuan jangka menengah."),
    AGRESIF(
            "Agresif", 70, 100, 10, 30, 55, 5,
            "Prioritas pada pertumbuhan jangka panjang dan siap menerima risiko fluktuasi tinggi.");

    private final String label;
    private final int skorMin;
    private final int skorMaks;
    private final double alokasiObligasi;
    private final double alokasiReksaDana;
    private final double alokasiSaham;
    private final double alokasiEmas;
    private final String deskripsi;

    RiskProfile(String label, int skorMin, int skorMaks,
                double alokasiObligasi, double alokasiReksaDana,
                double alokasiSaham, double alokasiEmas,
                String deskripsi) {
        this.label = label;
        this.skorMin = skorMin;
        this.skorMaks = skorMaks;
        this.alokasiObligasi = alokasiObligasi;
        this.alokasiReksaDana = alokasiReksaDana;
        this.alokasiSaham = alokasiSaham;
        this.alokasiEmas = alokasiEmas;
        this.deskripsi = deskripsi;
    }

    /**
     * Memetakan skor kuesioner 0-100 ke profil risiko.
     */
    public static RiskProfile fromSkor(int skor) {
        if (skor < 0 || skor > 100) {
            throw new IllegalArgumentException("Skor risiko harus berada pada rentang 0-100.");
        }
        for (RiskProfile profile : values()) {
            if (skor >= profile.skorMin && skor <= profile.skorMaks) {
                return profile;
            }
        }
        return MODERAT;
    }

    /**
     * Alokasi ideal dalam satuan persen.
     */
    public Map<String, Double> getAlokasiIdeal() {
        LinkedHashMap<String, Double> alokasi = new LinkedHashMap<>();
        alokasi.put("Saham", alokasiSaham);
        alokasi.put("Reksa Dana", alokasiReksaDana);
        alokasi.put("Obligasi", alokasiObligasi);
        alokasi.put("Emas", alokasiEmas);
        return Collections.unmodifiableMap(alokasi);
    }

    public String getLabel() {
        return label;
    }

    public int getSkorMin() {
        return skorMin;
    }

    public int getSkorMaks() {
        return skorMaks;
    }

    public double getAlokasiObligasi() {
        return alokasiObligasi;
    }

    public double getAlokasiReksaDana() {
        return alokasiReksaDana;
    }

    public double getAlokasiSaham() {
        return alokasiSaham;
    }

    public double getAlokasiEmas() {
        return alokasiEmas;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    @Override
    public String toString() {
        return label;
    }
}
