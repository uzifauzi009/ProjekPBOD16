# FinSmart - Personal Finance & Investment Simulator

Aplikasi desktop Java untuk tugas **Pemrograman Berorientasi Objek (PBO)**. Proyek ini merupakan implementasi tahap OOP dari rancangan OOA/OOD **Personal Finance & Investment Simulator**.

Aplikasi dapat dijalankan **langsung dari VS Code** tanpa NetBeans, Maven, atau Gradle. Hanya membutuhkan **JDK 17+** dan ekstensi Java untuk VS Code.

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
| 13 | Penyimpanan CSV | Data otomatis disimpan ke folder `data/` setiap ada perubahan. |

Data awal saat pertama kali dijalankan:

- Nama: `Pengguna`
- Saldo kas: `Rp10.000.000`
- Profil risiko: `Moderat`
- Portofolio dan transaksi masih kosong

---

## 2. Cara Menjalankan di VS Code

### Persiapan

1. Install **JDK 17 atau lebih baru**.
2. Install VS Code.
3. Install ekstensi **Extension Pack for Java** (`vscjava.vscode-java-pack`).
4. Buka folder proyek:

   ```text
   D:\ProjekPBO
   ```

   Gunakan `File > Open Folder...`, bukan membuka satu file Java saja.

### Cara 1 - Run and Debug (paling mudah)

1. Buka panel **Run and Debug** (`Ctrl+Shift+D`).
2. Pilih konfigurasi:
   - `Jalankan FinSmart` untuk menjalankan aplikasi.
   - `Jalankan 18 Skenario Pengujian` untuk menjalankan pengujian.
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
java -cp build\classes app.Main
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
├── data/                         # dibuat otomatis saat aplikasi pertama dijalankan
│   ├── user.csv
│   ├── transactions.csv
│   ├── goals.csv
│   └── portfolio.csv
├── docs/
│   ├── PEMETAAN_OOP.md
│   └── PENGUJIAN.md
├── scripts/
│   ├── build.ps1
│   ├── run.ps1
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
│   │   ├── CsvDataRepository.java
│   │   ├── CsvUtil.java
│   │   └── DataRepository.java
│   ├── service/
│   │   └── FinanceManager.java
│   ├── test/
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
- `DataRepository` adalah interface penyimpanan; implementasinya `CsvDataRepository`.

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
java -cp build\classes app.test.TestRunner
```

Hasil terakhir:

```text
HASIL AKHIR: 18 LULUS, 0 GAGAL, TOTAL 18 SKENARIO
```

Rincian seluruh skenario ada di [`docs/PENGUJIAN.md`](docs/PENGUJIAN.md).

Test runner membuat direktori sementara secara otomatis sehingga data asli di folder `data/` tidak terpengaruh.

---

## 6. Penyimpanan Data CSV

Data disimpan otomatis di `D:\ProjekPBO\data` saat aplikasi dijalankan dari folder proyek.

| File | Isi |
|---|---|
| `user.csv` | Nama, saldo kas, profil risiko. |
| `transactions.csv` | ID, tanggal, tipe, nominal, keterangan, kategori/sumber. |
| `goals.csv` | Nama target, nominal target, dana terkumpul. |
| `portfolio.csv` | Jenis, kode, nama aset, harga per unit, jumlah unit. |

Jika ingin memulai dari data awal lagi:

1. Tutup aplikasi.
2. Hapus/rename folder `data/`.
3. Jalankan aplikasi kembali.

---

## 7. Batasan Versi

- Aplikasi desktop satu pengguna (single user).
- Harga aset adalah data master statis untuk kebutuhan simulasi, bukan harga pasar real-time.
- Belum ada autentikasi/login.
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
