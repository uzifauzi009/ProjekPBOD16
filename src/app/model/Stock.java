package app.model;

/**
 * Saham: volatilitas paling tinggi, sehingga faktor pasar diperkuat 1,20x.
 */
public class Stock extends Asset {
    public Stock(String kode, String nama, double hargaPerUnit, int jumlahUnit) {
        super(kode, nama, hargaPerUnit, jumlahUnit);
    }

    @Override
    public String getJenis() {
        return "Saham";
    }

    @Override
    public Asset copyWithUnits(int unit) {
        return new Stock(getKode(), getNama(), getHargaPerUnit(), unit);
    }

    @Override
    public double simulateValue(Scenario scenario) {
        validasiScenario(scenario);
        double faktor = scenario.getFaktor(getJenis());
        return getNilaiSaatIni() * (1 + (faktor - 1) * 1.20);
    }
}
