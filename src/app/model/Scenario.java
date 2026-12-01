package app.model;

/**
 * Skenario pasar yang digunakan oleh mesin simulasi.
 * Setiap jenis aset memiliki faktor perubahan yang berbeda.
 */
public enum Scenario {
    BULL("Bull", "Pasar sedang naik; aset berisiko cenderung tumbuh lebih tinggi."),
    NORMAL("Normal", "Kondisi pasar stabil dengan pertumbuhan wajar."),
    BEAR("Bear", "Pasar sedang turun; aset defensif seperti emas dan obligasi lebih tahan.");

    private final String label;
    private final String deskripsi;

    Scenario(String label, String deskripsi) {
        this.label = label;
        this.deskripsi = deskripsi;
    }

    /**
     * Faktor pengali nilai aset untuk jenis aset tertentu.
     */
    public double getFaktor(String jenisAset) {
        if (jenisAset == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null.");
        }
        String jenis = jenisAset.trim();
        if (jenis.equalsIgnoreCase("Saham")) {
            return switch (this) {
                case BULL -> 1.30;
                case NORMAL -> 1.08;
                case BEAR -> 0.75;
            };
        }
        if (jenis.equalsIgnoreCase("Obligasi")) {
            return switch (this) {
                case BULL -> 1.05;
                case NORMAL -> 1.03;
                case BEAR -> 0.98;
            };
        }
        if (jenis.equalsIgnoreCase("Reksa Dana")) {
            return switch (this) {
                case BULL -> 1.18;
                case NORMAL -> 1.06;
                case BEAR -> 0.85;
            };
        }
        if (jenis.equalsIgnoreCase("Emas")) {
            return switch (this) {
                case BULL -> 1.12;
                case NORMAL -> 1.03;
                case BEAR -> 1.15;
            };
        }
        throw new IllegalArgumentException("Jenis aset tidak dikenal: " + jenisAset);
    }

    public String getLabel() {
        return label;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    @Override
    public String toString() {
        return label;
    }
}
