

import controller.KeuanganController;
import dao.AnggaranDaoJdbc;
import dao.DompetDaoJdbc;
import dao.KategoriDaoJdbc;
import dao.TransaksiDaoJdbc;
import exception.AplikasiException;
import java.time.LocalDate;
import java.time.YearMonth;
import model.Dompet;
import model.Kategori;
import model.Pengeluaran;
import model.Transaksi;
import util.FormatRupiah;

/**
 *
 * @author Sofwan
 */
public class UjiDatabase {

    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) {
        KeuanganController kontrol = new KeuanganController(
                new DompetDaoJdbc(), new KategoriDaoJdbc(), new AnggaranDaoJdbc(), new TransaksiDaoJdbc());
        YearMonth bulan = YearMonth.of(2026, 11);

        try {
            judul("1. Data dibaca dari MySQL");
            for (Dompet d : kontrol.daftarDompet()) {
                System.out.println("  Dompet " + d + ": " + FormatRupiah.format(d.getSaldo()));
            }
            for (Transaksi t : kontrol.urutkan(KeuanganController.TERBARU)) {
                System.out.println("  " + t);
            }
            System.out.println(kontrol.laporanBulanan(bulan).ringkasan());
            System.out.println(kontrol.laporanPerKategori(bulan).ringkasan());

            Dompet tunai = cariDompet(kontrol, "Tunai");
            Kategori makan = cariKategori(kontrol, "Makanan");
            long saldoAwal = tunai.getSaldo();

            judul("2. Simpan pengeluaran (saldo dan anggaran ikut berubah)");
            Pengeluaran p = kontrol.catatPengeluaran(LocalDate.of(2026, 11, 20), "Uji DAO", 20_000, tunai, makan);
            cek("ID dibuat database", p.getId() > 0);
            cek("saldo Tunai berkurang 20.000", cariDompet(kontrol, "Tunai").getSaldo() == saldoAwal - 20_000);

            judul("3. Ubah pengeluaran (20.000 menjadi 30.000)");
            p.setNominal(30_000);
            kontrol.ubahTransaksi(p);
            cek("saldo Tunai berkurang 30.000", cariDompet(kontrol, "Tunai").getSaldo() == saldoAwal - 30_000);

            judul("4. Cari dan hapus (saldo dikembalikan)");
            cek("pencarian 'Uji DAO' = 1 data", kontrol.cariTransaksi("Uji DAO").size() == 1);
            kontrol.hapusTransaksi(p.getId());
            cek("saldo Tunai kembali ke semula", cariDompet(kontrol, "Tunai").getSaldo() == saldoAwal);

            judul("5. CRUD kategori");
            Kategori demo = kontrol.buatKategori("Kategori Uji");
            kontrol.ubahNamaKategori(demo, "Kategori Uji 2");
            cek("nama kategori berubah", cariKategori(kontrol, "Kategori Uji 2") != null);
            kontrol.hapusKategori(demo.getId());
            cek("kategori terhapus", cariKategori(kontrol, "Kategori Uji 2") == null);

            judul("6. Kesalahan ditangani, data tidak berubah");
            coba("saldo tidak cukup",
                    () -> kontrol.catatPengeluaran(LocalDate.of(2026, 11, 21), "Laptop", 9_000_000, tunai, makan));
            coba("anggaran terlampaui",
                    () -> kontrol.catatPengeluaran(LocalDate.of(2026, 11, 21), "Pesta", 400_000, cariDompet(kontrol, "Bank"), makan));
            coba("kategori masih dipakai tidak bisa dihapus", () -> kontrol.hapusKategori(makan.getId()));
            coba("kategori duplikat", () -> kontrol.buatKategori("Makanan"));
            coba("ID tidak ada", () -> kontrol.cariTransaksiById(99_999));
            cek("saldo Tunai tetap", cariDompet(kontrol, "Tunai").getSaldo() == saldoAwal);
        } catch (AplikasiException e) {
            gagal++;
            System.out.println("  [GAGAL] " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("          penyebab: " + e.getCause().getMessage());
            }
        }

        System.out.println();
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal.");
    }

    @FunctionalInterface
    private interface Aksi {
        void jalankan() throws AplikasiException;
    }

    private static void coba(String nama, Aksi aksi) {
        try {
            aksi.jalankan();
            gagal++;
            System.out.println("  [GAGAL] " + nama + ": seharusnya melempar eksepsi");
        } catch (AplikasiException e) {
            lulus++;
            System.out.println("  [OK] " + nama + " -> " + e.getMessage());
        }
    }

    private static void cek(String deskripsi, boolean benar) {
        if (benar) {
            lulus++;
        } else {
            gagal++;
        }
        System.out.println("  [" + (benar ? "OK" : "GAGAL") + "] " + deskripsi);
    }

    private static void judul(String teks) {
        System.out.println();
        System.out.println("== " + teks + " ==");
    }

    private static Dompet cariDompet(KeuanganController k, String nama) throws AplikasiException {
        return k.daftarDompet().stream().filter(d -> d.getNama().equals(nama)).findFirst().orElse(null);
    }

    private static Kategori cariKategori(KeuanganController k, String nama) throws AplikasiException {
        return k.daftarKategori().stream().filter(c -> c.getNama().equals(nama)).findFirst().orElse(null);
    }
}
