package app.model;

/**
 * Obligasi: perubahan harga relatif kecil, ditambah kupon tahunan 5%.
 */
public class Bond extends Asset {
    private static final double KUPON_TAHUNAN = 0.05;

    public Bond(String kode, String nama, double hargaPerUnit, int jumlahUnit) {
        super(kode, nama, hargaPerUnit, jumlahUnit);
    }

    @Override
    public String getJenis() {
        return "Obligasi";
    }

    @Override
    public Asset copyWithUnits(int unit) {
        return new Bond(getKode(), getNama(), getHargaPerUnit(), unit);
    }

    @Override
    public double simulateValue(Scenario scenario) {
        validasiScenario(scenario);
        double nilaiDasar = getNilaiSaatIni();
        return nilaiDasar * scenario.getFaktor(getJenis()) + nilaiDasar * KUPON_TAHUNAN;
    }
}
