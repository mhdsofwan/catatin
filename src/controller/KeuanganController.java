package controller;
import dao.*;
import export.EksporStrategy;
import exception.*;
import laporan.*;
import model.*;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 *
 * @author Sofwan
 */

/**
 * Penghubung antara tampilan (view) dan data (DAO). Berisi logika aplikasi; tidak mengandung
 * kode JDBC maupun Swing. DAO diterima lewat interface sehingga mudah diganti saat pengujian.
 */

public class KeuanganController {

    /** Urutan dari tanggal terbaru. */
    public static final Comparator<Transaksi> TERBARU =
            Comparator.comparing(Transaksi::getTanggal).reversed().thenComparing(Transaksi::getId);

    /** Urutan dari nominal terbesar. */
    public static final Comparator<Transaksi> NOMINAL_TERBESAR =
            Comparator.comparingLong(Transaksi::getNominal).reversed();

    private final DompetDao dompetDao;
    private final KategoriDao kategoriDao;
    private final AnggaranDao anggaranDao;
    private final TransaksiDao transaksiDao;

    public KeuanganController(DompetDao dompetDao, KategoriDao kategoriDao,
                              AnggaranDao anggaranDao, TransaksiDao transaksiDao) {
        this.dompetDao = dompetDao;
        this.kategoriDao = kategoriDao;
        this.anggaranDao = anggaranDao;
        this.transaksiDao = transaksiDao;
    }

    // ------------------------------------------------------------ dompet

    public List<Dompet> daftarDompet() throws AplikasiException {
        return dompetDao.semua();
    }

    public Dompet buatDompet(String nama, long saldoAwal) throws AplikasiException {
        Dompet dompet = new Dompet(nama, saldoAwal);
        dompetDao.simpan(dompet);
        return dompet;
    }

    public void ubahNamaDompet(Dompet dompet, String namaBaru) throws AplikasiException {
        dompet.setNama(namaBaru);
        dompetDao.ubah(dompet);
    }

    public void hapusDompet(long id) throws AplikasiException {
        dompetDao.hapus(id);
    }

    // ------------------------------------------------------------ kategori

    public List<Kategori> daftarKategori() throws AplikasiException {
        return kategoriDao.semua();
    }

    public Kategori buatKategori(String nama) throws AplikasiException {
        Kategori kategori = new Kategori(nama);
        kategoriDao.simpan(kategori);
        return kategori;
    }

    public void ubahNamaKategori(Kategori kategori, String namaBaru) throws AplikasiException {
        kategori.setNama(namaBaru);
        kategoriDao.ubah(kategori);
    }

    public void hapusKategori(long id) throws AplikasiException {
        kategoriDao.hapus(id);
    }

    // ------------------------------------------------------------ anggaran

    public List<Anggaran> daftarAnggaran() throws AplikasiException {
        return anggaranDao.semua();
    }

    public Anggaran aturAnggaran(Kategori kategori, YearMonth bulan, long batas) throws AplikasiException {
        if (anggaranDao.cari(kategori, bulan).isPresent()) {
            throw new DataTidakValidException("Anggaran " + kategori + " bulan " + bulan + " sudah ada. Ubah batasnya saja.");
        }
        Anggaran anggaran = new Anggaran(kategori, bulan, batas);
        anggaranDao.simpan(anggaran);
        return anggaran;
    }

    public void ubahBatasAnggaran(Anggaran anggaran, long batasBaru) throws AplikasiException {
        anggaran.setBatas(batasBaru);
        anggaranDao.ubah(anggaran);
    }

    public void hapusAnggaran(long id) throws AplikasiException {
        anggaranDao.hapus(id);
    }

    // ------------------------------------------------------------ transaksi

    /**
        * Mencatat pengeluaran baru. Saldo dompet dan pemakaian anggaran diperbarui secara atomik
        * oleh DAO dalam satu transaksi database (commit, atau rollback bila gagal).
        *
        * @param tanggal    tanggal pengeluaran
        * @param keterangan deskripsi singkat, tidak boleh kosong
        * @param nominal    jumlah rupiah, harus lebih dari 0
        * @param dompet     dompet sumber dana
        * @param kategori   kategori pengeluaran
        * @return pengeluaran yang sudah tersimpan (berisi id dari database)
        * @throws AplikasiException bila data tidak valid, saldo tidak cukup, anggaran terlampaui, atau database gagal
    */
    public Pengeluaran catatPengeluaran(LocalDate tanggal, String keterangan, long nominal,
                                        Dompet dompet, Kategori kategori) throws AplikasiException {
        Pengeluaran pengeluaran = new Pengeluaran(tanggal, keterangan, nominal, dompet, kategori);
        transaksiDao.simpan(pengeluaran);
        return pengeluaran;
    }

    public Pemasukan catatPemasukan(LocalDate tanggal, String keterangan, long nominal, Dompet dompet)
            throws AplikasiException {
        Pemasukan pemasukan = new Pemasukan(tanggal, keterangan, nominal, dompet);
        transaksiDao.simpan(pemasukan);
        return pemasukan;
    }

    /** Menyimpan perubahan pada transaksi yang sudah dimodifikasi lewat setter-nya. */
    public void ubahTransaksi(Transaksi transaksi) throws AplikasiException {
        transaksiDao.ubah(transaksi);
    }

    public void hapusTransaksi(long id) throws AplikasiException {
        transaksiDao.hapus(id);
    }

    public Transaksi cariTransaksiById(long id) throws AplikasiException {
        return transaksiDao.cariById(id);
    }

    public List<Transaksi> daftarTransaksi() throws AplikasiException {
        return transaksiDao.semua();
    }

    /** Pencarian berdasarkan kata kunci pada keterangan. */
    public List<Transaksi> cariTransaksi(String kataKunci) throws AplikasiException {
        return transaksiDao.cari(kataKunci);
    }

    /** Semua transaksi, diurutkan dengan comparator yang diberikan. */
    public List<Transaksi> urutkan(Comparator<Transaksi> pembanding) throws AplikasiException {
        return transaksiDao.semua().stream().sorted(pembanding).collect(Collectors.toList());
    }

    /** Penyaringan umum; kriteria diberikan pemanggil sebagai lambda. */
    public List<Transaksi> filter(Predicate<Transaksi> kriteria) throws AplikasiException {
        return transaksiDao.semua().stream().filter(kriteria).collect(Collectors.toList());
    }

    public List<Transaksi> filterBulan(YearMonth bulan) throws AplikasiException {
        return filter(t -> YearMonth.from(t.getTanggal()).equals(bulan));
    }

    public List<Transaksi> filterKategori(Kategori kategori) throws AplikasiException {
        return filter(t -> t.getKategoriTerkait().map(kategori::equals).orElse(false));
    }

    /** Total pengeluaran per kategori pada satu bulan. Pemasukan (tanpa kategori) otomatis terlewati. */
    public Map<Kategori, Long> totalPerKategori(YearMonth bulan) throws AplikasiException {
        Map<Kategori, Long> hasil = new HashMap<>();
        for (Transaksi t : filterBulan(bulan)) {
            t.getKategoriTerkait().ifPresent(k -> hasil.merge(k, t.getNominal(), Long::sum));
        }
        return hasil;
    }

    // ------------------------------------------------------------ laporan

    public Laporan laporanBulanan(YearMonth bulan) throws AplikasiException {
        return new LaporanBulanan(bulan, transaksiDao.semua());
    }

    public Laporan laporanPerKategori(YearMonth bulan) throws AplikasiException {
        return new LaporanPerKategori(bulan, totalPerKategori(bulan));
    }

    /**
        * Mengekspor laporan satu bulan ke berkas memakai strategi yang dipilih pengguna.
        * Controller tidak tahu format berkasnya; seluruh penulisan diserahkan ke {@code strategi}.
        *
        * @param bulan   bulan laporan
        * @param strategi format ekspor (misalnya {@code EksporCsv} atau {@code EksporTxt})
        * @param tujuan  lokasi berkas hasil
        * @throws AplikasiException bila data gagal dibaca atau berkas gagal ditulis
    */
    public void eksporLaporan(YearMonth bulan, EksporStrategy strategi, Path tujuan) throws AplikasiException {
        List<Transaksi> transaksi = new ArrayList<>(filterBulan(bulan));
        transaksi.sort(Comparator.comparing(Transaksi::getTanggal).thenComparing(Transaksi::getId));
        List<Laporan> ringkasan = List.of(laporanBulanan(bulan), laporanPerKategori(bulan));
        strategi.tulis(bulan, transaksi, ringkasan, tujuan);
    }
}
