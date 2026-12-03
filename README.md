# FinSmart - Personal Finance & Investment Simulator

Aplikasi desktop Java untuk tugas **Pemrograman Berorientasi Objek (PBO)**. Proyek ini merupakan implementasi tahap OOP dari rancangan OOA/OOD **Personal Finance & Investment Simulator**.

Aplikasi dapat dijalankan **langsung dari VS Code** tanpa NetBeans, Maven, atau Gradle. Kebutuhan utama: **JDK 17+**, **XAMPP (MySQL/MariaDB)**, dan ekstensi Java untuk VS Code. Driver JDBC MariaDB/MySQL sudah disertakan di `lib/`.

---

## 1. Fitur Aplikasi

| No | Fitur | Keterangan |
|---|---|---|
| 1 | Dashboard | Ringkasan kas, portofolio, dana tabungan, kekayaan bersih, transaksi terbaru, dan rekomendasi. |
| 2 | Catat pemasukan | Menambah saldo kas dan menyimpan riwayat transaksi. |
| 3 | Catat pengeluaran | Memvalidasi nominal dan saldo sebelum menyimpan. |
| 4 | Riwayat transaksi | Menampilkan seluruh transaksi beserta efek terhadap saldo. |
| 5 | Target tabungan | Membuat target, menyetor dana, dan memantau progres pencapaian. |
| 6 | Beli aset | Membeli saham, obligasi, reksa dana, atau emas dari katalog. |
| 7 | Jual aset | Menjual sebagian/seluruh unit aset yang dimiliki. |
| 8 | Portofolio | Menampilkan nilai aset, jumlah unit, dan alokasi aktual. |
| 9 | Profil risiko | Konservatif, Moderat, atau Agresif beserta alokasi ideal. |
| 10 | Simulasi investasi | Skenario Bull, Normal, Bear dengan rumus berbeda per subclass aset. |
| 11 | Evaluasi risiko | Memberi peringatan jika alokasi menyimpang lebih dari 10 poin persen. |
| 12 | Laporan keuangan | Ringkasan pemasukan, pengeluaran, arus kas, dan seluruh transaksi. |
| 13 | Penyimpanan MySQL (XAMPP) | Data otomatis disimpan ke database `finsmart` setiap ada perubahan. |

Data awal saat pertama kali dijalankan:

- Nama: `Pengguna`
- Saldo kas: `Rp10.000.000`
- Profil risiko: `Moderat`
- Portofolio dan transaksi masih kosong

Jika database masih kosong dan folder `data/` berisi CSV lama, aplikasi akan
**memigrasikan data CSV tersebut ke MySQL/MariaDB secara otomatis** pada saat pertama
kali dijalankan. File CSV tidak dihapus.

---

## 2. Cara Menjalankan di VS Code

### Persiapan

1. Install **JDK 17 atau lebih baru**.
2. Install **XAMPP**, lalu buka **XAMPP Control Panel** dan klik **Start** pada
   **MySQL** (Apache tidak wajib dinyalakan kecuali ingin membuka phpMyAdmin).
3. Install VS Code dan ekstensi **Extension Pack for Java** (`vscjava.vscode-java-pack`).
4. Siapkan database. Dari terminal PowerShell di folder proyek:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\setup-db.ps1
   ```

   Script memakai `mysql.exe` bawaan XAMPP. Tekan Enter jika password
   `root` kosong (default XAMPP). Script membuat:
   - database: `finsmart`
   - user database: `finsmart`
   - password: `finsmart123`

   Jika ingin manual: buka **phpMyAdmin** (`http://localhost/phpmyadmin`), pilih
   tab **SQL**, lalu tempel/import isi [`database/setup.sql`](database/setup.sql).

5. Sesuaikan [`config/db.properties`](config/db.properties) bila user/password
   database Anda berbeda. Konfigurasi default:

   ```properties
   db.url=jdbc:mariadb://localhost:3306/finsmart
   db.user=finsmart
   db.password=finsmart123
   ```

6. Cek koneksi database:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\check-db.ps1
   ```

7. Buka folder proyek:

   ```text
   D:\ProjekPBO
   ```

   Gunakan `File > Open Folder...`, bukan membuka satu file Java saja.

### Cara 1 - Run and Debug (paling mudah)

1. Buka panel **Run and Debug** (`Ctrl+Shift+D`).
2. Pilih konfigurasi:
   - `Jalankan FinSmart` untuk menjalankan aplikasi.
   - `Jalankan 18 Skenario Pengujian` untuk menjalankan pengujian.
   - `Cek Database MySQL XAMPP` untuk memeriksa koneksi dan isi database.
   - `Uji Round-trip Database` untuk menguji simpan/muat ke `finsmart_test`.
3. Tekan `F5`.

### Cara 2 - Terminal VS Code

Jalankan aplikasi:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\run.ps1
```

Atau klik dua kali:

```text
run.bat
```

Menjalankan pengujian:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test.ps1
```

Atau klik dua kali:

```text
test.bat
```

### Cara 3 - Task VS Code

1. Tekan `Ctrl+Shift+B` untuk **Build FinSmart**.
2. Buka **Terminal > Run Task...**, lalu pilih:
   - `Run FinSmart`
   - `Test FinSmart`

### Build manual tanpa script

```powershell
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -encoding UTF-8 -d build\classes $files
java -cp "build\classes;lib\*" app.Main
```

---

## 3. Struktur Proyek

```text
D:\ProjekPBO
├── .vscode/
│   ├── extensions.json
│   ├── launch.json
│   ├── settings.json
│   └── tasks.json
├── config/
│   ├── db.properties             # koneksi MySQL/MariaDB XAMPP
│   └── db.properties.example
├── data/                         # CSV lama; dipakai sekali untuk migrasi
│   ├── user.csv
│   ├── transactions.csv
│   ├── goals.csv
│   └── portfolio.csv
├── database/
│   └── setup.sql                 # membuat user + database MySQL
├── docs/
│   ├── PEMETAAN_OOP.md
│   └── PENGUJIAN.md
├── lib/
│   └── mariadb-java-client-3.4.1.jar # driver JDBC MariaDB/MySQL
├── scripts/
│   ├── build.ps1
│   ├── check-db.ps1
│   ├── run.ps1
│   ├── setup-db.ps1
│   ├── test-db.ps1
│   └── test.ps1
├── src/app/
│   ├── Main.java
│   ├── exception/
│   │   ├── InvalidAmountException.java
│   │   └── InsufficientBalanceException.java
│   ├── model/
│   │   ├── Asset.java
│   │   ├── AssetCatalog.java
│   │   ├── Bond.java
│   │   ├── Expense.java
│   │   ├── Gold.java
│   │   ├── Income.java
│   │   ├── MutualFund.java
│   │   ├── Portfolio.java
│   │   ├── RiskProfile.java
│   │   ├── SavingGoal.java
│   │   ├── Scenario.java
│   │   ├── Simulatable.java
│   │   ├── Stock.java
│   │   ├── Transaction.java
│   │   └── User.java
│   ├── repository/
│   │   ├── CsvDataRepository.java    # legacy/migrasi CSV
│   │   ├── CsvUtil.java
│   │   ├── DatabaseConfig.java
│   │   ├── DataRepository.java
│   │   └── MySqlDataRepository.java
│   ├── service/
│   │   └── FinanceManager.java
│   ├── test/
│   │   ├── DatabaseCheck.java
│   │   ├── DatabaseRoundTripCheck.java
│   │   └── TestRunner.java
│   └── ui/
│       ├── DashboardPanel.java
│       ├── InvestasiPanel.java
│       ├── LaporanPanel.java
│       ├── MainFrame.java
│       ├── Refreshable.java
│       ├── SimulasiPanel.java
│       ├── TabunganPanel.java
│       ├── TransaksiPanel.java
│       └── Ui.java
├── run.bat
└── test.bat
```

---

## 4. Penerapan Konsep OOP

### 4.1 Class dan Object

Semua entitas bisnis dibuat sebagai class, lalu diinstansiasi menjadi object, misalnya:

- `new User(...)`
- `new Stock(...)`
- `new Expense(...)`
- `new SavingGoal(...)`
- `new FinanceManager(...)`

### 4.2 Constructor

Constructor dipakai untuk memastikan object langsung berada pada kondisi valid, contoh:

- `User(String nama, double saldo, RiskProfile riskProfile)`
- `Asset(String kode, String nama, double hargaPerUnit, int jumlahUnit)`
- `Income(double nominal, String sumber, String keterangan)`
- `FinanceManager(User user, DataRepository repo)`

### 4.3 Encapsulation

- Field `private` pada `User`, `Asset`, `Portfolio`, `SavingGoal`, dan lainnya.
- Akses data melalui getter/setter terkontrol.
- `User.getTransaksi()`, `getTargetTabungan()`, dan `Portfolio.getDaftarAset()` mengembalikan **unmodifiable collection** agar data tidak bisa diubah dari luar secara langsung.

### 4.4 Inheritance

```text
Transaction
├── Income
└── Expense

Asset
├── Stock
├── Bond
├── MutualFund
└── Gold
```

### 4.5 Polymorphism

- `Transaction.getType()` di-override oleh `Income` dan `Expense`.
- `Asset.simulateValue(Scenario)` di-override oleh setiap subclass dengan rumus berbeda.
- `Portfolio.simulasi()` memanggil `asset.simulateValue()` secara polimorfik tanpa mengetahui subclass konkret.

### 4.6 Abstraction

- `Transaction` dan `Asset` adalah abstract class.
- `Simulatable` adalah interface untuk kemampuan simulasi.
- `DataRepository` adalah interface penyimpanan. Implementasi utama adalah
  `MySqlDataRepository`; `CsvDataRepository` dipertahankan untuk migrasi data lama.

### 4.7 Association, Aggregation, Composition

| Relasi | Jenis | Implementasi |
|---|---|---|
| `User` - `RiskProfile` | Association | User memiliki atribut `riskProfile`. |
| `FinanceManager` - `User` | Association | Manager menerima User pada constructor. |
| `FinanceManager` - `DataRepository` | Association / dependency | Manager menyimpan data melalui interface repository. |
| `Portfolio` - `Asset` | Aggregation | Aset master ada di katalog; portofolio menyimpan salinan aset yang dimiliki. |
| `User` - `Portfolio` | Composition | User membuat dan memiliki Portfolio sendiri. |
| `User` - `Transaction` | Composition | Transaksi hidup dalam daftar milik User. |
| `User` - `SavingGoal` | Composition | Target tabungan hanya bermakna dalam konteks User. |

### 4.8 Exception Handling

Custom exception:

- `InvalidAmountException` untuk nominal/unit tidak valid.
- `InsufficientBalanceException` untuk saldo kas tidak cukup.

Exception ditangani di layer GUI dan ditampilkan sebagai pesan yang ramah pengguna. Transaksi yang gagal tidak mengubah saldo atau portofolio.

### 4.9 Collection

- `List<Transaction>` dan `List<SavingGoal>` pada `User`.
- `Map<String, Asset>` pada `Portfolio` untuk pencarian aset berdasarkan kode.
- `List<Asset>` pada katalog aset.
- Collection dikembalikan sebagai unmodifiable view.

### 4.10 Logika Bisnis

- Validasi nominal dan saldo.
- Pembelian aset: cek unit, cek saldo, hitung total harga, tambahkan ke portofolio, kurangi saldo.
- Penjualan aset: cek kepemilikan unit, kurangi unit, tambah saldo.
- Setoran tabungan: pindahkan kas ke dana tabungan.
- Perhitungan kekayaan bersih = kas + nilai portofolio + dana tabungan.
- Evaluasi alokasi: bandingkan alokasi aktual dengan alokasi ideal profil risiko, toleransi 10 poin persen.
- Simulasi: setiap subclass aset memakai faktor dan rumus berbeda.
- Rekomendasi: dibuat berdasarkan hasil evaluasi alokasi.

### 4.11 Rumus Simulasi

Faktor pasar:

| Jenis Aset | Bull | Normal | Bear |
|---|---:|---:|---:|
| Saham | 1,30 | 1,08 | 0,75 |
| Obligasi | 1,05 | 1,03 | 0,98 |
| Reksa Dana | 1,18 | 1,06 | 0,85 |
| Emas | 1,12 | 1,03 | 1,15 |

Rumus tiap subclass:

- **Saham**: `nilai × (1 + (faktor - 1) × 1,20)` (volatilitas diperkuat).
- **Obligasi**: `nilai × faktor + nilai × 5%` (kupon tahunan).
- **Reksa Dana**: `nilai × faktor × 0,995` (biaya pengelolaan 0,5%).
- **Emas**: `nilai × faktor`.

Dokumentasi pemetaan lebih lengkap ada di [`docs/PEMETAAN_OOP.md`](docs/PEMETAAN_OOP.md).

---

## 5. Pengujian

Proyek memiliki **18 skenario pengujian** yang dijalankan tanpa JUnit agar tidak memerlukan dependency eksternal.

```powershell
.\test.bat
```

Atau:

```powershell
java -cp "build\classes;lib\*" app.test.TestRunner
```

Hasil terakhir:

```text
HASIL AKHIR: 18 LULUS, 0 GAGAL, TOTAL 18 SKENARIO
```

Rincian seluruh skenario ada di [`docs/PENGUJIAN.md`](docs/PENGUJIAN.md).

Test runner membuat direktori sementara secara otomatis sehingga data asli di folder `data/` tidak terpengaruh. Pemeriksaan koneksi dan migrasi database dilakukan terpisah:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\check-db.ps1
```

Uji simpan/muat database memakai database terpisah `finsmart_test`, sehingga data
asli di `finsmart` tidak terhapus:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test-db.ps1
```

Hasil yang diharapkan:

```text
ROUND TRIP MYSQL/MARIADB: LULUS
Database uji: MySQL - finsmart_test
```

---

## 6. Penyimpanan Data MySQL (XAMPP)

Data utama disimpan ke MySQL/MariaDB, bukan lagi ke CSV. CSV hanya dipakai untuk
migrasi satu kali dari versi sebelumnya.

### 6.1 Setup database

1. Buka **XAMPP Control Panel**.
2. Klik **Start** pada **MySQL** (Apache hanya diperlukan untuk phpMyAdmin).
3. Jalankan:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\setup-db.ps1
   ```

4. Jika password `root` kosong (default XAMPP), langsung tekan Enter.
   Jika password `root` sudah diubah, jalankan dengan parameter:

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\setup-db.ps1 -AdminPassword "password-root-anda"
   ```

Atau manual melalui phpMyAdmin:

1. Buka `http://localhost/phpmyadmin`.
2. Pilih tab **SQL**.
3. Salin isi `database/setup.sql`, lalu klik **Go**.

Konfigurasi koneksi ada di `config/db.properties`:

```properties
db.url=jdbc:mariadb://localhost:3306/finsmart
db.user=finsmart
db.password=finsmart123
```

Nilai dapat ditimpa dengan environment variable:
`FINSMART_DB_URL`, `FINSMART_DB_USER`, `FINSMART_DB_PASSWORD`.

Script setup juga membuat database `finsmart_test` untuk pengujian round-trip.
Database tersebut hanya dipakai oleh `scripts/test-db.ps1` dan tidak menyentuh
data asli di `finsmart`.

### 6.2 Skema tabel

Tabel dibuat otomatis oleh `MySqlDataRepository` saat aplikasi pertama kali
terhubung.

| Tabel | Isi |
|---|---|
| `pengguna` | Nama, saldo kas, profil risiko. |
| `transaksi` | Tanggal, tipe, nominal, keterangan, kategori/sumber. |
| `target_tabungan` | Nama target, nominal target, dana terkumpul. |
| `portofolio_aset` | Jenis, kode, nama aset, harga per unit, jumlah unit. |

Relasi:

- `pengguna` 1 --- * `transaksi`
- `pengguna` 1 --- * `target_tabungan`
- `pengguna` 1 --- * `portofolio_aset`

Semua tabel anak memakai foreign key `pengguna_id` dengan `ON DELETE CASCADE`.
Aplikasi ini single user, sehingga `pengguna.id` selalu bernilai `1`.

### 6.3 Migrasi CSV lama

Saat database masih kosong dan `data/user.csv` ada, aplikasi otomatis:

1. membaca data CSV lama,
2. menyimpannya ke MySQL/MariaDB,
3. menjalankan aplikasi dengan data tersebut.

File CSV tidak dihapus. Jika database sudah berisi pengguna, CSV diabaikan.

### 6.4 Melihat data

Gunakan phpMyAdmin, atau terminal XAMPP:

```powershell
C:\xampp\mysql\bin\mysql.exe -u finsmart -pfinsmart123 -D finsmart -e "SELECT * FROM pengguna;"
C:\xampp\mysql\bin\mysql.exe -u finsmart -pfinsmart123 -D finsmart -e "SELECT * FROM transaksi;"
```

Di phpMyAdmin, database `finsmart` akan muncul di sidebar setelah aplikasi
pertama kali dijalankan.

### 6.5 Reset data

Untuk mengosongkan database dan memulai dari data awal lagi:

```sql
TRUNCATE TABLE transaksi;
TRUNCATE TABLE target_tabungan;
TRUNCATE TABLE portofolio_aset;
TRUNCATE TABLE pengguna;
```

Atau lewat phpMyAdmin: pilih database `finsmart`, tab **SQL**, jalankan perintah
di atas. Setelah itu jalankan aplikasi. Jika masih ada `data/user.csv`, data CSV
akan dimigrasikan lagi. Pindahkan/rename folder `data/` bila ingin benar-benar
mulai dari data awal.

### 6.6 Troubleshooting

| Gejala | Perbaikan |
|---|---|
| `Connection refused` | Start **MySQL** dari XAMPP Control Panel. |
| `Access denied for user 'finsmart'` | Jalankan `database/setup.sql` atau `scripts/setup-db.ps1`; periksa `config/db.properties`. |
| `Unknown database 'finsmart'` | Jalankan `database/setup.sql` atau `scripts/setup-db.ps1`. |
| `Driver JDBC MariaDB/MySQL tidak ditemukan` | Pastikan `lib/mariadb-java-client-3.4.1.jar` ada dan classpath memakai `lib\*`. |
| Port 3306 sudah dipakai aplikasi lain | Hentikan aplikasi tersebut atau ubah port MySQL XAMPP dan `db.url`. |
| Tabel belum ada | Jalankan aplikasi atau `scripts/check-db.ps1`; skema dibuat otomatis. |

---

## 7. Batasan Versi

- Aplikasi desktop satu pengguna (single user).
- Database MySQL/MariaDB berjalan lokal melalui XAMPP di komputer yang sama.
- Harga aset adalah data master statis untuk kebutuhan simulasi, bukan harga pasar real-time.
- Belum ada autentikasi/login aplikasi; autentikasi hanya pada koneksi database.
- Fokus proyek adalah penerapan OOP, bukan aplikasi produksi.

---

## 8. Kesesuaian dengan Use Case OOA/OOD

| Use Case | Implementasi |
|---|---|
| UC-01 Mengatur profil & target tabungan | Tab `Simulasi & Risiko` dan `Target Tabungan` |
| UC-02 Mencatat pemasukan | Tab `Transaksi` |
| UC-03 Mencatat pengeluaran | Tab `Transaksi` dengan validasi saldo |
| UC-04 Melihat riwayat transaksi | Tab `Transaksi`, `Dashboard`, dan `Laporan` |
| UC-05 Memantau progres tabungan | Tab `Target Tabungan` dan kartu Dashboard |
| UC-06 Menambah aset investasi | Tab `Investasi` |
| UC-07 Mencairkan aset investasi | Tab `Investasi`, bagian Jual |
| UC-08 Melihat ringkasan portofolio & evaluasi risiko | Tab `Dashboard` dan `Simulasi & Risiko` |
| UC-09 Menjalankan simulasi investasi | Tab `Simulasi & Risiko` |
