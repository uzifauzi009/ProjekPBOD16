package app.repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Utilitas kecil untuk menulis dan membaca CSV tanpa library eksternal.
 * Mendukung tanda kutip, koma di dalam teks, dan escape dua tanda kutip.
 */
final class CsvUtil {
    private CsvUtil() {
    }

    static String escape(String value) {
        String aman = value == null ? "" : value.replace("\r", " ").replace("\n", " ");
        boolean perluKutip = aman.contains(",") || aman.contains("\"");
        if (!perluKutip) {
            return aman;
        }
        return "\"" + aman.replace("\"", "\"\"") + "\"";
    }

    static List<String> parse(String line) {
        List<String> hasil = new ArrayList<>();
        if (line == null) {
            return hasil;
        }
        StringBuilder current = new StringBuilder();
        boolean dalamKutip = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (dalamKutip) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        dalamKutip = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                dalamKutip = true;
            } else if (c == ',') {
                hasil.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        hasil.add(current.toString());
        return hasil;
    }
}
