# Pemetaan OOP Proyek FinSmart

Dokumen ini menjelaskan hubungan antara rancangan OOA/OOD dan implementasi kode pada proyek **FinSmart - Personal Finance & Investment Simulator**.

---

## 1. Ringkasan Arsitektur

```text
┌──────────────────────────────────────────────────────────┐
│                        UI (Swing)                        │
│ MainFrame, DashboardPanel, TransaksiPanel, TabunganPanel,│
│ InvestasiPanel, SimulasiPanel, LaporanPanel              │
└───────────────────────────┬──────────────────────────────┘
                            │ memanggil
┌───────────────────────────▼──────────────────────────────┐
│                    FinanceManager                        │
│ validasi bisnis, transaksi, tabungan, portofolio,        │
│ simulasi, evaluasi risiko, penyimpanan                   │
└───────────────┬───────────────────────────┬──────────────┘
                │                           │
┌───────────────▼──────────────┐  ┌─────────▼──────────────┐
│            Model             │  │      DataRepository    │
│ User, Portfolio, Asset,      │  │  (interface)           │
│ Transaction, SavingGoal,     │  │        ▲               │
│ RiskProfile, Scenario        │  │        │ implements      │
└──────────────────────────────┘  │  MySqlDataRepository   │
                                  │  CsvDataRepository     │
                                  │  (migrasi CSV lama)    │
                                  └────────────────────────┘
```

Pemisahan ini menerapkan **single responsibility**: model menyimpan data dan aturan domain, service mengoordinasikan logika bisnis, repository menangani persistensi, dan UI menangani interaksi pengguna.

---

## 2. Class dan Tanggung Jawab

| Class / Interface | Jenis | Tanggung jawab utama |
|---|---|---|
| `User` | Class | Menyimpan nama, saldo, profil risiko, portofolio, transaksi, dan target tabungan. |
| `RiskProfile` | Enum | Menyediakan profil Konservatif/Moderat/Agresif, pemetaan skor, dan alokasi ideal. |
| `Transaction` | Abstract class | Kontrak transaksi: tanggal, nominal, keterangan, tipe, efek saldo. |
| `Income` | Class | Transaksi pemasukan; efek saldo positif. |
| `Expense` | Class | Transaksi pengeluaran; efek saldo negatif. |
| `SavingGoal` | Class | Target tabungan dan progres pencapaian. |
| `Portfolio` | Class | Mengelola kumpulan aset, total nilai, alokasi, dan simulasi. |
| `Asset` | Abstract class | Kontrak aset: kode, nama, harga, unit, nilai, simulasi. |
| `Stock` | Class | Saham dengan rumus simulasi volatil. |
| `Bond` | Class | Obligasi dengan kupon tahunan. |
| `MutualFund` | Class | Reksa dana dengan biaya pengelolaan. |
| `Gold` | Class | Emas sebagai aset lindung nilai. |
| `Scenario` | Enum | Skenario Bull/Normal/Bear dan faktor per jenis aset. |
| `Simulatable` | Interface | Kontrak `simulateValue(Scenario)`. |
| `DataRepository` | Interface | Kontrak `save(User)`, `load()`, dan lokasi penyimpanan. |
| `MySqlDataRepository` | Class | Implementasi persistensi utama ke MySQL/MariaDB (XAMPP). |
| `CsvDataRepository` | Class | Implementasi persistensi CSV untuk migrasi data lama. |
| `DatabaseConfig` | Class | Membaca konfigurasi koneksi dari `config/db.properties`. |
| `FinanceManager` | Class | Logika bisnis dan koordinasi penyimpanan. |
| `InvalidAmountException` | Exception | Nominal/unit tidak valid. |
| `InsufficientBalanceException` | Exception | Saldo kas tidak cukup. |
| `MainFrame` + panel | Class | Antarmuka desktop Swing. |
| `TestRunner` | Class | 18 skenario pengujian tanpa dependency eksternal. |

---

## 3. Pemenuhan Butir Tugas OOP

### 3.a Implementasi hasil perancangan menjadi aplikasi yang dapat dijalankan

- Entry point: `src/app/Main.java`.
- Build: `scripts/build.ps1`.
- Run: `scripts/run.ps1`, `run.bat`, atau F5 di VS Code.
- Database utama: MySQL/MariaDB dari XAMPP, database `finsmart`.
- Skema tabel dibuat otomatis oleh `MySqlDataRepository`.
- Data CSV lama di folder `data/` dimigrasikan otomatis saat database masih kosong.
- GUI Swing dengan enam tab fungsional.

### 3.b Class, Object, Constructor, Encapsulation, Inheritance, Polymorphism, Abstraction

| Konsep | Bukti implementasi |
|---|---|
| **Class** | `User`, `Asset`, `Transaction`, `Portfolio`, `FinanceManager`, dan seluruh panel UI. |
| **Object** | Object dibuat di `Main`, `FinanceManager`, `Portfolio`, dan panel, misalnya `new User(...)`, `new Stock(...)`, `new Expense(...)`. |
| **Constructor** | `User(...)`, `Asset(...)`, `Income(...)`, `Expense(...)`, `SavingGoal(...)`, `FinanceManager(...)`. |
| **Encapsulation** | Field `private`/`final`; akses melalui getter/setter; daftar transaksi, tabungan, dan aset dikembalikan sebagai unmodifiable collection. |
| **Inheritance** | `Income` dan `Expense` mewarisi `Transaction`; `Stock`, `Bond`, `MutualFund`, `Gold` mewarisi `Asset`. |
| **Polymorphism** | Override `getType()`, `getEfekSaldo()`, `simulateValue()`, dan dynamic dispatch di `Portfolio.simulasi()`. |
| **Abstraction** | `Transaction` dan `Asset` abstract; `Simulatable` dan `DataRepository` interface. |

Contoh polymorphism:

```java
public double simulasi(Scenario scenario) {
    double total = 0;
    for (Asset aset : daftarAset.values()) {
        total += aset.simulateValue(scenario); // dispatch ke Stock/Bond/MutualFund/Gold
    }
    return total;
}
```

### 3.c Association, Aggregation, Composition

| Relasi | Jenis | Bukti |
|---|---|---|
| `User` ke `RiskProfile` | Association | Atribut `riskProfile` pada `User`. |
| `FinanceManager` ke `User` | Association | Constructor `FinanceManager(User user, DataRepository repo)`. |
| `FinanceManager` ke `DataRepository` | Association/dependency | Field `repo`. |
| `Portfolio` ke `Asset` | Aggregation | Aset master di `AssetCatalog`; portofolio menyimpan salinan yang dimiliki. |
| `User` ke `Portfolio` | Composition | `new Portfolio()` di dalam constructor `User`; portofolio menjadi bagian dari User. |
| `User` ke `Transaction` | Composition | `new ArrayList<>()` di dalam `User`; transaksi tidak berdiri sendiri. |
| `User` ke `SavingGoal` | Composition | Daftar target tabungan dibuat dan dimiliki User. |
| `MySqlDataRepository` ke `DataRepository` | Realization | `implements DataRepository`. |
| `CsvDataRepository` ke `DataRepository` | Realization | `implements DataRepository` untuk migrasi data lama. |

### 3.d Exception Handling dan Collection

**Custom exception:**

```java
public class InvalidAmountException extends Exception { ... }
public class InsufficientBalanceException extends Exception { ... }
```

**Tempat pelemparan:**

- `FinanceManager.validasiNominal()`
- `FinanceManager.validasiUnit()`
- `FinanceManager.catatPengeluaran()` jika saldo kurang.
- `FinanceManager.beliAset()` jika unit tidak valid atau saldo kurang.
- `FinanceManager.jualAset()` jika unit melebihi kepemilikan.
- `FinanceManager.setorTabungan()` jika saldo kurang.

**Penanganan di UI:** setiap panel menangkap exception dan menampilkan dialog error; state tidak berubah ketika operasi gagal.

**Collection:**

- `List<Transaction>` — `User.transaksi`.
- `List<SavingGoal>` — `User.targetTabungan`.
- `Map<String, Asset>` — `Portfolio.daftarAset`.
- `List<Asset>` — katalog aset.
- `Collections.unmodifiableList` / `unmodifiableMap` untuk melindungi enkapsulasi.

### 3.e Logika bisnis, simulasi, dan pengambilan keputusan

#### Validasi transaksi

```text
nominal <= 0                    -> InvalidAmountException
saldo < nominal pengeluaran     -> InsufficientBalanceException
unit pembelian <= 0             -> InvalidAmountException
total harga > saldo             -> InsufficientBalanceException
unit jual > unit dimiliki       -> InvalidAmountException
setoran > saldo                 -> InsufficientBalanceException
```

#### Pembelian aset

1. Cari aset pada katalog.
2. Hitung `total = hargaPerUnit × unit`.
3. Pastikan saldo mencukupi.
4. Salin aset ke portofolio.
5. Kurangi saldo.
6. Simpan ke database MySQL.

#### Penjualan aset

1. Cari aset di portofolio.
2. Pastikan unit mencukupi.
3. Kurangi unit aset.
4. Tambah saldo sebesar `hargaPerUnit × unit`.
5. Hapus aset dari portofolio jika unit menjadi nol.
6. Simpan ke database MySQL.

#### Evaluasi risiko

- Hitung alokasi aktual per jenis aset.
- Bandingkan dengan alokasi ideal profil risiko.
- Jika selisih lebih dari 10 poin persen, tampilkan peringatan.
- Rekomendasi dihasilkan dari hasil evaluasi.

#### Simulasi

- `Scenario` menyediakan faktor per jenis aset.
- Setiap subclass `Asset` mengimplementasikan rumusnya sendiri.
- `Portfolio.simulasi()` menjumlahkan nilai seluruh aset.
- UI menampilkan nilai sekarang, nilai proyeksi, selisih, dan persentase return.

### 3.f Pengujian minimal 10 skenario

- Implementasi: `src/app/test/TestRunner.java`.
- Jumlah: **18 skenario**.
- Rincian: `docs/PENGUJIAN.md`.
- Perintah: `test.bat` atau `scripts/test.ps1`.
- Status terakhir: **18 lulus, 0 gagal**.

---

## 4. Alur OOD yang Diimplementasikan

### 4.1 Sequence diagram pencatatan pengeluaran

```text
Pengguna
  -> TransaksiPanel: isi form, klik Simpan
  -> FinanceManager: catatPengeluaran(nominal, kategori, ket)
      -> validasi nominal > 0
      -> validasi saldo >= nominal
      -> new Expense(...)
      -> User.tambahTransaksi(...)
      -> User.ubahSaldo(-nominal)
      -> MySqlDataRepository.save(user)
  -> UI menampilkan konfirmasi dan me-refresh tabel
```

### 4.2 Sequence diagram pembelian aset

```text
Pengguna
  -> InvestasiPanel: pilih aset, unit, klik Beli
  -> FinanceManager: beliAset(kode, unit)
      -> cari aset di AssetCatalog
      -> hitung total harga
      -> validasi saldo
      -> Portfolio.beli(asset, unit)
      -> User.ubahSaldo(-total)
      -> MySqlDataRepository.save(user)
  -> UI refresh tabel portofolio dan alokasi
```

### 4.3 Sequence diagram simulasi

```text
Pengguna
  -> SimulasiPanel: pilih skenario, klik Jalankan
  -> FinanceManager: jalankanSimulasi(scenario)
      -> Portfolio.simulasi(scenario)
          -> loop setiap Asset
              -> Asset.simulateValue(scenario)  [polimorfisme]
  -> UI menampilkan nilai awal, nilai akhir, selisih, return
```

---

## 5. Catatan Pengembangan

- Penambahan `alokasiEmas` pada `RiskProfile` diperlukan karena OOD memiliki aset `Gold`, sedangkan tiga field awal hanya mencakup saham, reksa dana, dan obligasi. Total alokasi tetap 100%.
- `AssetCatalog` ditambahkan sebagai katalog master agar objek aset yang dibeli tidak mengubah data master.
- Harga aset bersifat statis karena fokus proyek adalah simulasi OOP, bukan integrasi API pasar.
- Dana tabungan dihitung sebagai bagian kekayaan bersih, tetapi dipisahkan dari kas yang dapat dibelanjakan.
