package app.model;

/**
 * Reksa dana: mengikuti pasar, tetapi dikurangi biaya pengelolaan 0,5%.
 */
public class MutualFund extends Asset {
    private static final double BIAYA_PENGELOLAAN = 0.005;

    public MutualFund(String kode, String nama, double hargaPerUnit, int jumlahUnit) {
        super(kode, nama, hargaPerUnit, jumlahUnit);
    }

    @Override
    public String getJenis() {
        return "Reksa Dana";
    }

    @Override
    public Asset copyWithUnits(int unit) {
        return new MutualFund(getKode(), getNama(), getHargaPerUnit(), unit);
    }

    @Override
    public double simulateValue(Scenario scenario) {
        validasiScenario(scenario);
        double nilaiKotor = getNilaiSaatIni() * scenario.getFaktor(getJenis());
        return nilaiKotor * (1 - BIAYA_PENGELOLAAN);
    }
}
