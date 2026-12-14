# CATATIN – Pencatat Keuangan Selama Sebulan

Aplikasi desktop untuk mencatat pemasukan dan pengeluaran selama sebulan: dompet, kategori,
anggaran per kategori, transaksi, serta laporan yang dapat diekspor ke CSV/TXT.
Proyek mandiri mata kuliah **Pemrograman Berorientasi Objek II** (kategori Sistem Informasi).

Teknologi: Java, Swing, MySQL (JDBC), NetBeans (Ant), JUnit 4.

## Fitur
- CRUD **Dompet**, **Kategori**, **Anggaran**, dan **Transaksi** (pemasukan/pengeluaran) beserta pencarian dan pengurutan.
- Satu transaksi mengubah data lain secara atomik: saldo dompet dan pemakaian anggaran ikut diperbarui
  dalam satu transaksi database (commit/rollback).
- Validasi dengan pesan yang mudah dibaca: saldo tidak cukup, anggaran terlampaui, input salah.
- Laporan arus kas bulanan dan per kategori, diekspor ke **CSV** atau **TXT** (pola Strategy).
- Operasi database berjalan di latar belakang (SwingWorker) sehingga tampilan tidak membeku.

## Cara menjalankan
1. Pasang **JDK 17+**, **MySQL**, dan **NetBeans** (proyek Java with Ant).
2. Buat database dengan menjalankan `pengeluaran.sql` di MySQL.
3. Salin `src/db.properties.example` menjadi `src/db.properties`, lalu isi user dan password MySQL Anda.
4. Pastikan driver `mysql-connector-j` ada di Libraries proyek.
5. Buka proyek di NetBeans, jadikan `Main` sebagai kelas utama, lalu **Run**.

Atau dari JAR (halaman Releases): jalankan `java -jar CATATIN.jar` dengan folder `lib/` di sebelahnya
dan berkas `db.properties` di folder yang sama dengan JAR.

## Menjalankan tes
NetBeans: klik kanan proyek > **Test** (Alt+F6). Perlu JUnit 4.13 dan Hamcrest 1.3 di *Test Libraries*.
Ada 21 tes: 4 uji nilai batas (saldo dan anggaran), uji polimorfisme, validasi input, dan laporan.

## Struktur dan pemetaan syarat teknis
| Paket | Isi | Syarat |
|---|---|---|
| `model` | `Transaksi` (abstract) → `Pengeluaran`, `Pemasukan`; `Dompet`, `Kategori`, `Anggaran` | 1, 2 |
| `laporan` | interface `Laporan` → `LaporanBulanan`, `LaporanPerKategori` | 1, 2 |
| `dao` | `Dao<T>` generik, antarmuka DAO, implementasi JDBC | 3, 5, 7 |
| `exception` | hierarki `AplikasiException` (checked) | 4 |
| `controller` | `KeuanganController` (hanya bergantung pada antarmuka DAO) | 7 |
| `view` | panel Swing, `TabelModel<T>`, `TugasLatar` (SwingWorker) | 6, 7 |
| `export` | `EksporStrategy` → `EksporCsv`, `EksporTxt` | 5, 7 |
| `test` | uji JUnit | 8 |

Pola desain: **MVC**, **DAO**, **Strategy**.

## Diagram Kelas

![Arsitektur](docs/arsitektur.png)
![Model dan domain](docs/domain.png)
![View](docs/view.png)
![Controller](docs/controller.png)
![DAO](docs/dao.png)
![Laporan](docs/laporan.png)
![Export](docs/export.png)
![Exception](docs/exception.png)

## Atribusi penggunaan AI
Rancangan arsitektur, kerangka kode awal, dan kerangka tes dibuat dengan bantuan **Claude (Anthropic)**.
Bagian yang dibantu ditandai komentar `[ATRIBUSI AI]` pada berkas terkait. Seluruh kode telah dibaca,
dijalankan, dan dapat dijelaskan oleh penulis.

## Keterbatasan yang diketahui
- Nominal hanya bilangan bulat rupiah (tanpa sen).
- Tidak ada sistem login; aplikasi dipakai satu pengguna.

## Penulis
Muhammad Sofwan – github.com/mhdsofwan
