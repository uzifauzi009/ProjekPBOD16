# Dokumentasi Pengujian FinSmart

Pengujian dilakukan dengan **18 skenario otomatis** menggunakan test runner mandiri (`src/app/test/TestRunner.java`) tanpa JUnit, Maven, atau Gradle. Setiap skenario memakai direktori sementara sendiri sehingga tidak mengganggu data asli pengguna. Untuk persistensi MySQL/MariaDB (XAMPP), tersedia pemeriksaan terpisah `src/app/test/DatabaseCheck.java`.

---

## 1. Cara Menjalankan

Dari folder proyek:

```powershell
.\test.bat
```

atau:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test.ps1
```

atau langsung:

```powershell
java -cp "build\classes;lib\*" app.test.TestRunner
```

Jika test gagal, proses akan mengembalikan exit code `1`.

Cek database MySQL/MariaDB XAMPP:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\check-db.ps1
```

Uji round-trip pada database terpisah `finsmart_test`:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\test-db.ps1
```

---

## 2. Hasil Terakhir

```text
====================================================
  PENGUJIAN FINSMART - PERSONAL FINANCE SIMULATOR
====================================================

[01] Pemasukan menambah saldo dan riwayat
     [LULUS]

[02] Pengeluaran valid mengurangi saldo
     [LULUS]

[03] Pengeluaran melebihi saldo ditolak
     [LULUS]

[04] Nominal nol/negatif ditolak
     [LULUS]

[05] Pembelian dengan unit tidak valid ditolak
     [LULUS]

[06] Pembelian melebihi saldo ditolak
     [LULUS]

[07] Pembelian aset valid memperbarui portofolio
     [LULUS]

[08] Penjualan sebagian aset berhasil
     [LULUS]

[09] Penjualan melebihi kepemilikan ditolak
     [LULUS]

[10] Setoran tabungan dan progres target
     [LULUS]

[11] Setoran tabungan melebihi saldo ditolak
     [LULUS]

[12] Polimorfisme rumus simulasi tiap aset
     [LULUS]

[13] Simulasi portofolio menjumlahkan semua aset
     [LULUS]

[14] Penyimpanan dan pemuatan CSV legacy (termasuk koma)
     [LULUS]

[15] Peringatan penyimpangan alokasi risiko
     [LULUS]

[16] Perhitungan kekayaan bersih
     [LULUS]

[17] Koleksi dilindungi dari perubahan langsung
     [LULUS]

[18] Pemetaan skor ke profil risiko
     [LULUS]
----------------------------------------------------
HASIL AKHIR: 18 LULUS, 0 GAGAL, TOTAL 18 SKENARIO
====================================================
```

---

## 3. Rincian Skenario

| No | Skenario | Data / Aksi | Hasil yang Diharapkan | Status |
|---:|---|---|---|---|
| 1 | Pemasukan menambah saldo dan riwayat | Saldo awal Rp1.000.000; pemasukan Rp500.000 | Saldo Rp1.500.000; 1 transaksi bertipe `Income` | LULUS |
| 2 | Pengeluaran valid mengurangi saldo | Saldo awal Rp1.000.000; pengeluaran Rp250.000 | Saldo Rp750.000; efek saldo −Rp250.000 | LULUS |
| 3 | Pengeluaran melebihi saldo ditolak | Saldo Rp100.000; pengeluaran Rp150.000 | `InsufficientBalanceException`; saldo dan transaksi tidak berubah | LULUS |
| 4 | Nominal nol/negatif ditolak | Pemasukan Rp0; pengeluaran −Rp10.000 | `InvalidAmountException`; tidak ada perubahan state | LULUS |
| 5 | Unit pembelian tidak valid | Beli 0 unit, −2 unit, dan kode aset tidak dikenal | `InvalidAmountException`; portofolio kosong | LULUS |
| 6 | Pembelian melebihi saldo | Saldo Rp10.000; beli 2 saham @Rp9.500 | `InsufficientBalanceException`; saldo tetap | LULUS |
| 7 | Pembelian aset valid | Saldo Rp1.000.000; beli 3 saham @Rp9.500 | Saldo Rp971.500; 3 unit; nilai portofolio Rp28.500 | LULUS |
| 8 | Penjualan sebagian aset | Beli 5 unit, jual 2 unit | Sisa 3 unit; saldo Rp971.500; nilai portofolio Rp28.500 | LULUS |
| 9 | Penjualan melebihi kepemilikan | Beli 1 unit, jual 2 unit | `InvalidAmountException`; unit dan saldo tidak berubah | LULUS |
| 10 | Setoran tabungan | Saldo Rp2.000.000; target Rp1.000.000; setor Rp400.000 | Saldo Rp1.600.000; dana Rp400.000; progres 40%; kekayaan bersih tetap Rp2.000.000 | LULUS |
| 11 | Setoran melebihi saldo | Saldo Rp100.000; setor Rp200.000 | `InsufficientBalanceException`; saldo dan tabungan tetap | LULUS |
| 12 | Polimorfisme rumus simulasi | Simulasi Rp1.000 pada Bull untuk empat subclass | Saham Rp1.360; Obligasi Rp1.100; Reksa Dana Rp1.174,10; Emas Rp1.120; urutan hasil berbeda | LULUS |
| 13 | Simulasi portofolio | 2 saham + 1 obligasi; simulasi Normal | Total = hasil simulasi masing-masing aset; nilai naik | LULUS |
| 14 | Simpan/muat CSV legacy | Pemasukan, pengeluaran, target tabungan, setoran, pembelian, profil Agresif, teks berkoma | Data dan saldo sama setelah `load()`; teks berkoma tetap utuh | LULUS |
| 15 | Penyimpangan alokasi | Profil Konservatif; beli 1 saham | Peringatan “belum sesuai”, menyebut Saham; rekomendasi tersedia | LULUS |
| 16 | Kekayaan bersih | Saldo Rp2.000.000; beli 2 saham; setor tabungan Rp100.000 | Kas Rp1.881.000 + portofolio Rp19.000 + tabungan Rp100.000 = Rp2.000.000 | LULUS |
| 17 | Koleksi terlindungi | Tambah data, lalu coba `add/clear` pada collection dari getter | `UnsupportedOperationException`; data tetap utuh | LULUS |
| 18 | Pemetaan skor risiko | Skor 0, 39, 40, 69, 70, 100, 101; total alokasi tiap profil | 0–39 Konservatif, 40–69 Moderat, 70–100 Agresif; skor 101 ditolak; total alokasi 100% | LULUS |

---

## 4. Cakupan Pengujian terhadap Kebutuhan OOP

| Kebutuhan | Skenario yang membuktikan |
|---|---|
| Class, object, constructor | 1, 2, 12, 14 |
| Encapsulation | 17 |
| Inheritance | 1, 2, 12 |
| Polymorphism | 12, 13 |
| Abstraction | 12, 13, 14 |
| Association/aggregation/composition | 10, 13, 14, 16 |
| Exception handling | 3, 4, 5, 6, 9, 11 |
| Collection | 14, 17 |
| Logika bisnis | 1–11, 15, 16 |
| Simulasi dan pengambilan keputusan | 12, 13, 15, 18 |
| Penyimpanan data | 14, pengujian database MySQL (XAMPP) |

---

## 5. Pengujian Database MySQL (XAMPP)

Pengujian database dilakukan terpisah agar 18 skenario unit/integrasi bisnis tetap
bisa berjalan tanpa server database. Langkahnya:

1. Start **MySQL** dari XAMPP Control Panel.
2. Siapkan database dengan `scripts/setup-db.ps1`.
3. Jalankan `scripts/check-db.ps1`.
4. Jalankan sekali lagi untuk memastikan data dibaca dari database, bukan dari CSV.
5. Jalankan `scripts/test-db.ps1` untuk uji round-trip pada `finsmart_test`.

Contoh hasil pemeriksaan:

```text
Mencoba koneksi ke jdbc:mariadb://localhost:3306/finsmart...
Data CSV lama berhasil dimigrasikan ke MySQL/MariaDB.
Koneksi MySQL/MariaDB berhasil.
Lokasi data: MySQL - finsmart
Nama pengguna   : Pengguna
Saldo kas       : 1.01E7
Profil risiko   : Agresif
Transaksi       : 2
Target tabungan : 1
Aset portofolio : 0
```

Pemeriksaan tambahan di phpMyAdmin atau terminal:

```powershell
C:\xampp\mysql\bin\mysql.exe -u finsmart -pfinsmart123 -D finsmart -e "SHOW TABLES;"
C:\xampp\mysql\bin\mysql.exe -u finsmart -pfinsmart123 -D finsmart -e "SELECT count(*) FROM transaksi;"
```

Pengujian round-trip MySQL terdapat di
`src/app/test/DatabaseRoundTripCheck.java` dan dijalankan dengan
`scripts/test-db.ps1`. Skenarionya:

- simpan pengguna, dua transaksi, satu target tabungan, dan tiga unit saham;
- muat kembali dari database;
- cocokkan nama, saldo, profil risiko, isi transaksi, dana terkumpul, kode aset, dan jumlah unit.

Hasil:

```text
ROUND TRIP MYSQL/MARIADB: LULUS
Database uji: MySQL - finsmart_test
```

---

## 6. Catatan Teknis Pengujian

- Setiap `Env` pengujian membuat `Files.createTempDirectory("finsmart-test-")`.
- Data uji tidak ditulis ke `D:\ProjekPBO\data`.
- Assertion dibuat manual (`sama`, `samaUang`, `samaDesimal`, `tegas`, `harapkan`) agar proyek tidak bergantung pada library eksternal.
- Test runner mencetak status per skenario dan ringkasan akhir.
- Skenario 14 menguji escaping CSV legacy: teks `"Gaji, bonus"` dan keterangan yang mengandung koma harus kembali utuh setelah `load()`.
- `DatabaseCheck` memakai koneksi MySQL/MariaDB XAMPP nyata dan dapat memicu migrasi CSV otomatis saat database masih kosong.
- `DatabaseRoundTripCheck` menolak berjalan jika URL database tidak mengandung `_test`, sehingga data asli tidak tertimpa.

---

## 7. Kesimpulan

Seluruh **18 skenario pengujian lulus**. Implementasi telah memenuhi kebutuhan minimal 10 skenario pengujian dan mencakup validasi, exception handling, collection, inheritance, polymorphism, abstraction, relasi objek, logika bisnis, simulasi, serta persistensi data. Persistensi MySQL/MariaDB (XAMPP) juga telah diuji melalui migrasi CSV dan round-trip data.
