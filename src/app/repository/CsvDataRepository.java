package app.repository;

import app.exception.InvalidAmountException;
import app.model.Asset;
import app.model.Bond;
import app.model.Expense;
import app.model.Gold;
import app.model.Income;
import app.model.MutualFund;
import app.model.RiskProfile;
import app.model.SavingGoal;
import app.model.Stock;
import app.model.Transaction;
import app.model.User;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Implementasi DataRepository berbasis empat file CSV:
 * user.csv, transactions.csv, goals.csv, dan portfolio.csv.
 */
public class CsvDataRepository implements DataRepository {
    private final Path folder;
    private final Path userFile;
    private final Path transactionFile;
    private final Path goalFile;
    private final Path portfolioFile;

    public CsvDataRepository(String folderPath) {
        this(Path.of(folderPath));
    }

    public CsvDataRepository(Path folder) {
        this.folder = folder.toAbsolutePath();
        this.userFile = this.folder.resolve("user.csv");
        this.transactionFile = this.folder.resolve("transactions.csv");
        this.goalFile = this.folder.resolve("goals.csv");
        this.portfolioFile = this.folder.resolve("portfolio.csv");
    }

    public Path getFolder() {
        return folder;
    }

    @Override
    public String getLokasiData() {
        return "CSV - " + folder;
    }

    @Override
    public void save(User user) throws IOException {
        if (user == null) {
            throw new IllegalArgumentException("User tidak boleh null.");
        }
        Files.createDirectories(folder);

        List<String> userLines = new ArrayList<>();
        userLines.add("nama,saldo,riskProfile");
        userLines.add(String.join(",",
                CsvUtil.escape(user.getNama()),
                angka(user.getSaldo()),
                user.getRiskProfile().name()));
        tulisAtomik(userFile, userLines);

        List<String> transaksiLines = new ArrayList<>();
        transaksiLines.add("id,tanggal,tipe,nominal,keterangan,kategoriAtauSumber");
        for (Transaction transaksi : user.getTransaksi()) {
            transaksiLines.add(String.join(",",
                    CsvUtil.escape(transaksi.getId()),
                    transaksi.getTanggal().toString(),
                    transaksi.getType(),
                    angka(transaksi.getNominal()),
                    CsvUtil.escape(transaksi.getKeterangan()),
                    CsvUtil.escape(transaksi.getKategoriAtauSumber())));
        }
        tulisAtomik(transactionFile, transaksiLines);

        List<String> goalLines = new ArrayList<>();
        goalLines.add("namaTarget,nominalTarget,terkumpul");
        for (SavingGoal goal : user.getTargetTabungan()) {
            goalLines.add(String.join(",",
                    CsvUtil.escape(goal.getNamaTarget()),
                    angka(goal.getNominalTarget()),
                    angka(goal.getTerkumpul())));
        }
        tulisAtomik(goalFile, goalLines);

        List<String> portfolioLines = new ArrayList<>();
        portfolioLines.add("jenis,kode,nama,hargaPerUnit,jumlahUnit");
        for (Asset aset : user.getPortfolio().getDaftarAset()) {
            portfolioLines.add(String.join(",",
                    CsvUtil.escape(aset.getJenis()),
                    CsvUtil.escape(aset.getKode()),
                    CsvUtil.escape(aset.getNama()),
                    angka(aset.getHargaPerUnit()),
                    Integer.toString(aset.getJumlahUnit())));
        }
        tulisAtomik(portfolioFile, portfolioLines);
    }

    @Override
    public User load() throws IOException {
        if (!Files.exists(userFile)) {
            return null;
        }

        List<String> userLines = baca(userFile);
        if (userLines.size() < 2) {
            throw new IOException("File user.csv tidak memiliki data pengguna.");
        }
        List<String> userCols = CsvUtil.parse(userLines.get(1));
        if (userCols.size() < 3) {
            throw new IOException("Format user.csv tidak valid.");
        }

        String nama = userCols.get(0);
        double saldo = parseDouble(userCols.get(1), "saldo");
        RiskProfile profile;
        try {
            profile = RiskProfile.valueOf(userCols.get(2).trim());
        } catch (IllegalArgumentException e) {
            throw new IOException("Profil risiko tidak dikenal: " + userCols.get(2), e);
        }

        User user = new User(nama, saldo, profile);

        for (List<String> cols : bacaData(transactionFile, 6)) {
            try {
                LocalDate tanggal = LocalDate.parse(cols.get(1));
                String tipe = cols.get(2);
                double nominal = parseDouble(cols.get(3), "nominal transaksi");
                String keterangan = cols.get(4);
                String kategori = cols.get(5);
                Transaction transaksi;
                if ("Pemasukan".equalsIgnoreCase(tipe)) {
                    transaksi = new Income(tanggal, nominal, kategori, keterangan);
                } else if ("Pengeluaran".equalsIgnoreCase(tipe)) {
                    transaksi = new Expense(tanggal, nominal, kategori, keterangan);
                } else {
                    throw new IOException("Tipe transaksi tidak dikenal: " + tipe);
                }
                user.tambahTransaksi(transaksi);
            } catch (RuntimeException e) {
                throw new IOException("Data transaksi tidak valid: " + cols, e);
            }
        }

        for (List<String> cols : bacaData(goalFile, 3)) {
            try {
                SavingGoal goal = new SavingGoal(cols.get(0), parseDouble(cols.get(1), "target tabungan"));
                double terkumpul = parseDouble(cols.get(2), "tabungan terkumpul");
                if (terkumpul > 0) {
                    goal.tambah(terkumpul);
                }
                user.tambahTargetTabungan(goal);
            } catch (InvalidAmountException | RuntimeException e) {
                throw new IOException("Data target tabungan tidak valid: " + cols, e);
            }
        }

        for (List<String> cols : bacaData(portfolioFile, 5)) {
            try {
                String jenis = cols.get(0);
                String kode = cols.get(1);
                String namaAset = cols.get(2);
                double harga = parseDouble(cols.get(3), "harga aset");
                int unit = Integer.parseInt(cols.get(4).trim());
                Asset aset = switch (jenis.toLowerCase(Locale.ROOT)) {
                    case "saham" -> new Stock(kode, namaAset, harga, unit);
                    case "obligasi" -> new Bond(kode, namaAset, harga, unit);
                    case "reksa dana" -> new MutualFund(kode, namaAset, harga, unit);
                    case "emas" -> new Gold(kode, namaAset, harga, unit);
                    default -> throw new IOException("Jenis aset tidak dikenal: " + jenis);
                };
                user.getPortfolio().beli(aset, unit);
            } catch (InvalidAmountException | RuntimeException e) {
                throw new IOException("Data portofolio tidak valid: " + cols, e);
            }
        }

        return user;
    }

    private List<List<String>> bacaData(Path file, int minimalKolom) throws IOException {
        List<List<String>> hasil = new ArrayList<>();
        if (!Files.exists(file)) {
            return hasil;
        }
        List<String> lines = baca(file);
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            List<String> cols = CsvUtil.parse(line);
            if (cols.size() < minimalKolom) {
                throw new IOException("Jumlah kolom tidak valid pada " + file.getFileName() + " baris " + (i + 1));
            }
            hasil.add(cols);
        }
        return hasil;
    }

    private List<String> baca(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (!lines.isEmpty() && lines.get(0).startsWith("\uFEFF")) {
            lines.set(0, lines.get(0).substring(1));
        }
        return lines;
    }

    private void tulisAtomik(Path target, List<String> lines) throws IOException {
        Path temp = Files.createTempFile(folder, target.getFileName().toString(), ".tmp");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private double parseDouble(String value, String label) throws IOException {
        try {
            double angka = Double.parseDouble(value.trim());
            if (!Double.isFinite(angka)) {
                throw new NumberFormatException("bukan angka finite");
            }
            return angka;
        } catch (NumberFormatException e) {
            throw new IOException("Nilai " + label + " tidak valid: " + value, e);
        }
    }

    private String angka(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }
}
