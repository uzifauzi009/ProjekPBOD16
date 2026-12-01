package app.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Katalog aset master. Objek di sini tidak pernah diubah; saat dibeli,
 * portofolio menerima salinan objek dengan jumlah unit tertentu.
 */
public final class AssetCatalog {
    private static final Map<String, Asset> ASSETS = new LinkedHashMap<>();

    static {
        register(new Stock("SAHAM-BBCA", "Saham Bank Central Asia", 9_500, 0));
        register(new Stock("SAHAM-TLKM", "Saham Telkom Indonesia", 4_200, 0));
        register(new Bond("OBLIGASI-SBN", "Obligasi Negara Ritel", 1_000_000, 0));
        register(new MutualFund("REKSA-PASAR", "Reksa Dana Pasar Uang", 1_500, 0));
        register(new MutualFund("REKSA-SAHAM", "Reksa Dana Saham", 2_500, 0));
        register(new Gold("EMAS-ANTAM", "Emas Antam", 1_200_000, 0));
    }

    private AssetCatalog() {
    }

    private static void register(Asset asset) {
        ASSETS.put(asset.getKode().toUpperCase(Locale.ROOT), asset);
    }

    public static Asset find(String kode) {
        if (kode == null) {
            return null;
        }
        return ASSETS.get(kode.trim().toUpperCase(Locale.ROOT));
    }

    public static List<Asset> getAll() {
        return Collections.unmodifiableList(List.copyOf(ASSETS.values()));
    }
}
