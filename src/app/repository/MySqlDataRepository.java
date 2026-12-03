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
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

/**
 * Implementasi DataRepository berbasis MySQL/MariaDB.
 *
 * Cocok untuk database bawaan XAMPP (MariaDB). Semua data pengguna disimpan
 * ke empat tabel relasional: pengguna, transaksi, target_tabungan, dan
 * portofolio_aset. Skema dibuat otomatis saat aplikasi pertama kali terhubung.
 */
public class MySqlDataRepository implements DataRepository {
    private static final short USER_ID = 1;

    private final Path projectRoot;
    private final DatabaseConfig config;
    private volatile boolean schemaReady;

    public MySqlDataRepository(Path projectRoot) throws IOException {
        this.projectRoot = projectRoot.toAbsolutePath();
        this.config = DatabaseConfig.load(this.projectRoot.resolve("config").resolve("db.properties"));
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IOException(
                    "Driver JDBC MariaDB/MySQL tidak ditemukan. Pastikan file "
                            + "lib/mariadb-java-client-3.4.1.jar ada dan ikut masuk classpath.",
                    e);
        }
    }

    @Override
    public String getLokasiData() {
        return config.getDisplayName();
    }

    public String getDatabaseUrl() {
        return config.getUrl();
    }

    @Override
    public void save(User user) throws IOException {
        if (user == null) {
            throw new IllegalArgumentException("User tidak boleh null.");
        }

        try (Connection connection = open()) {
            ensureSchema(connection);
            connection.setAutoCommit(false);
            try {
                hapusData(connection);
                simpanPengguna(connection, user);
                simpanTransaksi(connection, user);
                simpanTargetTabungan(connection, user);
                simpanPortofolio(connection, user);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(connection);
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IOException("Gagal menyimpan data ke MySQL/MariaDB: " + e.getMessage(), e);
        }
    }

    @Override
    public User load() throws IOException {
        try (Connection connection = open()) {
            ensureSchema(connection);
            User user = bacaPengguna(connection);
            if (user != null) {
                return user;
            }
        } catch (SQLException | RuntimeException e) {
            throw new IOException("Gagal memuat data dari MySQL/MariaDB: " + e.getMessage(), e);
        }

        User dataLama = muatDataCsvLama();
        if (dataLama != null) {
            save(dataLama);
            System.out.println("Data CSV lama berhasil dimigrasikan ke MySQL/MariaDB.");
            return dataLama;
        }
        return null;
    }

    private User muatDataCsvLama() throws IOException {
        Path folderCsv = projectRoot.resolve("data");
        if (!Files.isRegularFile(folderCsv.resolve("user.csv"))) {
            return null;
        }
        return new CsvDataRepository(folderCsv).load();
    }

    private Connection open() throws IOException {
        try {
            return DriverManager.getConnection(config.getUrl(), config.getUser(), config.getPassword());
        } catch (SQLException e) {
            throw new IOException(
                    "Tidak dapat terhubung ke " + config.getUrl()
                            + ". Pastikan MySQL XAMPP sudah start, database sudah dibuat, "
                            + "dan config/db.properties benar. Pesan driver: " + e.getMessage(),
                    e);
        }
    }

    private void ensureSchema(Connection connection) throws SQLException {
        if (schemaReady) {
            return;
        }
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS pengguna (
                        id SMALLINT PRIMARY KEY,
                        nama VARCHAR(150) NOT NULL,
                        saldo DECIMAL(19,2) NOT NULL,
                        risk_profile VARCHAR(20) NOT NULL,
                        CONSTRAINT chk_pengguna_id CHECK (id = 1),
                        CONSTRAINT chk_pengguna_saldo CHECK (saldo >= 0)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS transaksi (
                        id CHAR(36) PRIMARY KEY,
                        pengguna_id SMALLINT NOT NULL,
                        urutan INT NOT NULL,
                        tanggal DATE NOT NULL,
                        tipe VARCHAR(20) NOT NULL,
                        nominal DECIMAL(19,2) NOT NULL,
                        keterangan VARCHAR(500) NOT NULL DEFAULT '',
                        kategori VARCHAR(150) NOT NULL DEFAULT '',
                        CONSTRAINT fk_transaksi_pengguna FOREIGN KEY (pengguna_id)
                            REFERENCES pengguna(id) ON DELETE CASCADE,
                        CONSTRAINT uq_transaksi_urutan UNIQUE (pengguna_id, urutan),
                        CONSTRAINT chk_transaksi_nominal CHECK (nominal > 0)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS target_tabungan (
                        pengguna_id SMALLINT NOT NULL,
                        urutan INT NOT NULL,
                        nama_target VARCHAR(150) NOT NULL,
                        nominal_target DECIMAL(19,2) NOT NULL,
                        terkumpul DECIMAL(19,2) NOT NULL DEFAULT 0,
                        PRIMARY KEY (pengguna_id, urutan),
                        CONSTRAINT fk_target_pengguna FOREIGN KEY (pengguna_id)
                            REFERENCES pengguna(id) ON DELETE CASCADE,
                        CONSTRAINT chk_target_nominal CHECK (nominal_target > 0),
                        CONSTRAINT chk_target_terkumpul CHECK (terkumpul >= 0)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS portofolio_aset (
                        pengguna_id SMALLINT NOT NULL,
                        kode VARCHAR(30) NOT NULL,
                        jenis VARCHAR(20) NOT NULL,
                        nama VARCHAR(150) NOT NULL,
                        harga_per_unit DECIMAL(19,2) NOT NULL,
                        jumlah_unit INT NOT NULL,
                        PRIMARY KEY (pengguna_id, kode),
                        CONSTRAINT fk_portofolio_pengguna FOREIGN KEY (pengguna_id)
                            REFERENCES pengguna(id) ON DELETE CASCADE,
                        CONSTRAINT chk_portofolio_harga CHECK (harga_per_unit > 0),
                        CONSTRAINT chk_portofolio_unit CHECK (jumlah_unit > 0)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
        }
        schemaReady = true;
    }

    private void hapusData(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM transaksi WHERE pengguna_id = " + USER_ID);
            statement.executeUpdate("DELETE FROM target_tabungan WHERE pengguna_id = " + USER_ID);
            statement.executeUpdate("DELETE FROM portofolio_aset WHERE pengguna_id = " + USER_ID);
            statement.executeUpdate("DELETE FROM pengguna WHERE id = " + USER_ID);
        }
    }

    private void simpanPengguna(Connection connection, User user) throws SQLException {
        String sql = "INSERT INTO pengguna (id, nama, saldo, risk_profile) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setShort(1, USER_ID);
            statement.setString(2, user.getNama());
            statement.setBigDecimal(3, uang(user.getSaldo()));
            statement.setString(4, user.getRiskProfile().name());
            statement.executeUpdate();
        }
    }

    private void simpanTransaksi(Connection connection, User user) throws SQLException {
        String sql = """
                INSERT INTO transaksi
                    (id, pengguna_id, urutan, tanggal, tipe, nominal, keterangan, kategori)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int urutan = 0;
            for (Transaction transaksi : user.getTransaksi()) {
                urutan++;
                UUID id;
                try {
                    id = UUID.fromString(transaksi.getId());
                } catch (IllegalArgumentException e) {
                    id = UUID.randomUUID();
                }
                statement.setString(1, id.toString());
                statement.setShort(2, USER_ID);
                statement.setInt(3, urutan);
                statement.setDate(4, Date.valueOf(transaksi.getTanggal()));
                statement.setString(5, transaksi.getType());
                statement.setBigDecimal(6, uang(transaksi.getNominal()));
                statement.setString(7, nullToEmpty(transaksi.getKeterangan()));
                statement.setString(8, nullToEmpty(transaksi.getKategoriAtauSumber()));
                statement.addBatch();
            }
            if (urutan > 0) {
                statement.executeBatch();
            }
        }
    }

    private void simpanTargetTabungan(Connection connection, User user) throws SQLException {
        String sql = """
                INSERT INTO target_tabungan
                    (pengguna_id, urutan, nama_target, nominal_target, terkumpul)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int urutan = 0;
            for (SavingGoal goal : user.getTargetTabungan()) {
                urutan++;
                statement.setShort(1, USER_ID);
                statement.setInt(2, urutan);
                statement.setString(3, goal.getNamaTarget());
                statement.setBigDecimal(4, uang(goal.getNominalTarget()));
                statement.setBigDecimal(5, uang(goal.getTerkumpul()));
                statement.addBatch();
            }
            if (urutan > 0) {
                statement.executeBatch();
            }
        }
    }

    private void simpanPortofolio(Connection connection, User user) throws SQLException {
        String sql = """
                INSERT INTO portofolio_aset
                    (pengguna_id, kode, jenis, nama, harga_per_unit, jumlah_unit)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            int jumlah = 0;
            for (Asset aset : user.getPortfolio().getDaftarAset()) {
                statement.setShort(1, USER_ID);
                statement.setString(2, aset.getKode());
                statement.setString(3, aset.getJenis());
                statement.setString(4, aset.getNama());
                statement.setBigDecimal(5, uang(aset.getHargaPerUnit()));
                statement.setInt(6, aset.getJumlahUnit());
                statement.addBatch();
                jumlah++;
            }
            if (jumlah > 0) {
                statement.executeBatch();
            }
        }
    }

    private User bacaPengguna(Connection connection) throws SQLException {
        String sql = "SELECT nama, saldo, risk_profile FROM pengguna WHERE id = ?";
        String nama;
        double saldo;
        RiskProfile profil;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setShort(1, USER_ID);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                nama = result.getString("nama");
                saldo = result.getBigDecimal("saldo").doubleValue();
                String nilaiProfil = result.getString("risk_profile");
                try {
                    profil = RiskProfile.valueOf(nilaiProfil);
                } catch (IllegalArgumentException e) {
                    throw new SQLException("Profil risiko tidak dikenal di database: " + nilaiProfil, e);
                }
            }
        }

        User user = new User(nama, saldo, profil);
        bacaTransaksi(connection, user);
        bacaTargetTabungan(connection, user);
        bacaPortofolio(connection, user);
        return user;
    }

    private void bacaTransaksi(Connection connection, User user) throws SQLException {
        String sql = """
                SELECT tanggal, tipe, nominal, keterangan, kategori
                FROM transaksi
                WHERE pengguna_id = ?
                ORDER BY urutan
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setShort(1, USER_ID);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    LocalDate tanggal = result.getDate("tanggal").toLocalDate();
                    String tipe = result.getString("tipe");
                    double nominal = result.getBigDecimal("nominal").doubleValue();
                    String keterangan = result.getString("keterangan");
                    String kategori = result.getString("kategori");
                    Transaction transaksi;
                    if ("Pemasukan".equalsIgnoreCase(tipe)) {
                        transaksi = new Income(tanggal, nominal, kategori, keterangan);
                    } else if ("Pengeluaran".equalsIgnoreCase(tipe)) {
                        transaksi = new Expense(tanggal, nominal, kategori, keterangan);
                    } else {
                        throw new SQLException("Tipe transaksi tidak dikenal di database: " + tipe);
                    }
                    user.tambahTransaksi(transaksi);
                }
            }
        }
    }

    private void bacaTargetTabungan(Connection connection, User user) throws SQLException {
        String sql = """
                SELECT nama_target, nominal_target, terkumpul
                FROM target_tabungan
                WHERE pengguna_id = ?
                ORDER BY urutan
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setShort(1, USER_ID);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    SavingGoal goal = new SavingGoal(
                            result.getString("nama_target"),
                            result.getBigDecimal("nominal_target").doubleValue());
                    double terkumpul = result.getBigDecimal("terkumpul").doubleValue();
                    if (terkumpul > 0) {
                        try {
                            goal.tambah(terkumpul);
                        } catch (InvalidAmountException e) {
                            throw new SQLException("Dana tabungan tidak valid di database.", e);
                        }
                    }
                    user.tambahTargetTabungan(goal);
                }
            }
        }
    }

    private void bacaPortofolio(Connection connection, User user) throws SQLException {
        String sql = """
                SELECT jenis, kode, nama, harga_per_unit, jumlah_unit
                FROM portofolio_aset
                WHERE pengguna_id = ?
                ORDER BY kode
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setShort(1, USER_ID);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    String jenis = result.getString("jenis");
                    String kode = result.getString("kode");
                    String nama = result.getString("nama");
                    double harga = result.getBigDecimal("harga_per_unit").doubleValue();
                    int unit = result.getInt("jumlah_unit");
                    Asset aset = switch (jenis.toLowerCase(Locale.ROOT)) {
                        case "saham" -> new Stock(kode, nama, harga, unit);
                        case "obligasi" -> new Bond(kode, nama, harga, unit);
                        case "reksa dana" -> new MutualFund(kode, nama, harga, unit);
                        case "emas" -> new Gold(kode, nama, harga, unit);
                        default -> throw new SQLException("Jenis aset tidak dikenal di database: " + jenis);
                    };
                    try {
                        user.getPortfolio().beli(aset, unit);
                    } catch (InvalidAmountException e) {
                        throw new SQLException("Data portofolio tidak valid di database.", e);
                    }
                }
            }
        }
    }

    private BigDecimal uang(double nilai) {
        return BigDecimal.valueOf(nilai);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private void rollback(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // Kegagalan rollback tidak boleh menutupi error utama.
        }
    }
}
