package app.model;

/**
 * Emas: aset lindung nilai yang cenderung menguat saat pasar bear.
 */
public class Gold extends Asset {
    public Gold(String kode, String nama, double hargaPerUnit, int jumlahUnit) {
        super(kode, nama, hargaPerUnit, jumlahUnit);
    }

    @Override
    public String getJenis() {
        return "Emas";
    }

    @Override
    public Asset copyWithUnits(int unit) {
        return new Gold(getKode(), getNama(), getHargaPerUnit(), unit);
    }

    @Override
    public double simulateValue(Scenario scenario) {
        validasiScenario(scenario);
        return getNilaiSaatIni() * scenario.getFaktor(getJenis());
    }
}
