
import exception.AplikasiException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import laporan.Laporan;
import laporan.LaporanBulanan;
import laporan.LaporanPerKategori;
import model.Anggaran;
import model.Dompet;
import model.Kategori;
import model.Transaksi;
import service.TransaksiService;
/**
 *
 * @author Sofwan
 */
public class Main {
    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) throws AplikasiException {
        YearMonth bulan = YearMonth.of(2026, 11);
        TransaksiService service = new TransaksiService();

        Dompet tunai = service.buatDompet("Tunai", 0);
        Dompet bank = service.buatDompet("Bank", 0);
        Kategori makan = service.buatKategori("Makanan");
        Kategori transport = service.buatKategori("Transportasi");
        Kategori hiburan = service.buatKategori("Hiburan");
        Anggaran anggaranMakan = service.aturAnggaran(makan, bulan, 600_000);
        service.aturAnggaran(hiburan, bulan, 100_000);

        judul("1. Pencatatan normal");
        service.catatPemasukan(LocalDate.of(2026, 11, 1), "Uang saku bulanan", 1_500_000, bank);
        service.catatPemasukan(LocalDate.of(2026, 11, 2), "Tarik tunai", 200_000, tunai);
        service.catatPengeluaran(LocalDate.of(2026, 11, 3), "Makan siang kantin", 25_000, tunai, makan);
        service.catatPengeluaran(LocalDate.of(2026, 11, 5), "Isi e-money", 100_000, bank, transport);
        service.catatPengeluaran(LocalDate.of(2026, 11, 9), "Belanja bulanan", 350_000, bank, makan);
        service.catatPengeluaran(LocalDate.of(2026, 11, 12), "Nonton bioskop", 60_000, bank, hiburan);
        cek("saldo Bank = 1.500.000 - 100.000 - 350.000 - 60.000", bank.getSaldo() == 990_000);
        cek("saldo Tunai = 200.000 - 25.000", tunai.getSaldo() == 175_000);
        cek("anggaran Makanan terpakai 375.000", anggaranMakan.getTerpakai() == 375_000);

        judul("2. Polimorfisme: List<Transaksi> tanpa instanceof");
        for (Transaksi t : service.urutkan(TransaksiService.TERBARU)) {
            System.out.println("  " + t);
        }
        long bersih = service.getSemuaTransaksi().stream().mapToLong(Transaksi::hitungDampakSaldo).sum();
        cek("jumlah dampak semua transaksi = jumlah saldo semua dompet",
                bersih == bank.getSaldo() + tunai.getSaldo());

        judul("3. Sorting dan filter (Comparator, lambda)");
        List<Transaksi> terbesar = service.urutkan(TransaksiService.NOMINAL_TERBESAR);
        cek("nominal terbesar di urutan pertama", terbesar.get(0).getNominal() == 1_500_000);
        cek("filter kategori Makanan = 2 data", service.filterKategori(makan).size() == 2);
        cek("filter lambda nominal >= 100.000 (pengeluaran) = 2 data",
                service.filter(p -> p.getNominal() >= 100_000).size() == 2);

        judul("4. Laporan lewat interface Laporan");
        List<Laporan> laporan = List.of(
                new LaporanBulanan(bulan, service.getSemuaTransaksi()),
                new LaporanPerKategori(bulan, service.totalPerKategori(bulan)));
        for (Laporan l : laporan) {
            System.out.println(l.ringkasan());
        }
        cek("total pengeluaran per kategori = 535.000", laporan.get(1).hitungTotal() == 535_000);

        judul("5. Penanganan eksepsi (aplikasi tetap berjalan setelah masukan salah)");
        long saldoSebelum = bank.getSaldo();
        coba("nominal nol", () -> service.catatPengeluaran(LocalDate.of(2026, 11, 13), "Salah", 0, bank, makan));
        coba("keterangan kosong", () -> service.catatPengeluaran(LocalDate.of(2026, 11, 13), "  ", 5_000, bank, makan));
        coba("saldo tidak cukup", () -> service.catatPengeluaran(LocalDate.of(2026, 11, 13), "Laptop", 5_000_000, bank, transport));
        coba("anggaran terlampaui (Hiburan 100.000, sudah 60.000)",
                () -> service.catatPengeluaran(LocalDate.of(2026, 11, 14), "Konser", 50_000, bank, hiburan));
        coba("ID tidak ada", () -> service.cariPengeluaran(999));
        cek("semua percobaan gagal tidak mengubah saldo", bank.getSaldo() == saldoSebelum);
        cek("anggaran Hiburan tetap 60.000", service.totalPerKategori(bulan).get(hiburan) == 60_000);

        System.out.println();
        System.out.println("Hasil: " + lulus + " lulus, " + gagal + " gagal.");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    @FunctionalInterface
    private interface Aksi {
        void jalankan() throws AplikasiException;
    }

    /** Menjalankan aksi yang diharapkan gagal dan menampilkan pesan yang akan dilihat pengguna. */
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
}
