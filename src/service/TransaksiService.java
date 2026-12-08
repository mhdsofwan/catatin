package service;
import model.*;
import exception.*;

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
/** Logika bisnis pencatatan. Sementara menyimpan data di memori. */
public class TransaksiService {

    /** Urutan dari tanggal terbaru. */
    public static final Comparator<Transaksi> TERBARU =
            Comparator.comparing(Transaksi::getTanggal).reversed().thenComparing(Transaksi::getId);

    /** Urutan dari nominal terbesar. */
    public static final Comparator<Transaksi> NOMINAL_TERBESAR =
            Comparator.comparingLong(Transaksi::getNominal).reversed();

    private final List<Dompet> daftarDompet = new ArrayList<>();
    private final List<Kategori> daftarKategori = new ArrayList<>();
    private final List<Anggaran> daftarAnggaran = new ArrayList<>();
    private final List<Transaksi> semuaTransaksi = new ArrayList<>();
    private final List<Pengeluaran> daftarPengeluaran = new ArrayList<>();
    private long idDompet = 1;
    private long idKategori = 1;
    private long idAnggaran = 1;
    private long idTransaksi = 1;

    public Dompet buatDompet(String nama, long saldoAwal) throws DataTidakValidException {
        Dompet d = new Dompet(idDompet, nama, saldoAwal);
        idDompet++;
        daftarDompet.add(d);
        return d;
    }

    public Kategori buatKategori(String nama) throws DataTidakValidException {
        Kategori k = new Kategori(idKategori, nama);
        if (daftarKategori.contains(k)) {
            throw new DataTidakValidException("Kategori " + k + " sudah ada.");
        }
        idKategori++;
        daftarKategori.add(k);
        return k;
    }

    public Anggaran aturAnggaran(Kategori kategori, YearMonth bulan, long batas) throws DataTidakValidException {
        if (cariAnggaran(kategori, bulan) != null) {
            throw new DataTidakValidException("Anggaran " + kategori + " bulan " + bulan + " sudah ada.");
        }
        Anggaran a = new Anggaran(kategori, bulan, batas);
        a.setId(idAnggaran++);
        daftarAnggaran.add(a);
        return a;
    }

    /**
     * Mencatat pengeluaran. Semua pemeriksaan dilakukan sebelum data diubah, jadi bila salah satu
     * gagal (nominal tidak valid, anggaran terlampaui, saldo kurang) tidak ada yang berubah.
     */
    public Pengeluaran catatPengeluaran(LocalDate tanggal, String keterangan, long nominal,
                                        Dompet dompet, Kategori kategori) throws AplikasiException {
        Pengeluaran p = new Pengeluaran(idTransaksi, tanggal, keterangan, nominal, dompet, kategori);
        Anggaran anggaran = cariAnggaran(kategori, YearMonth.from(tanggal));
        if (anggaran != null) {
            anggaran.periksa(nominal);
        }
        dompet.terapkan(p);
        if (anggaran != null) {
            anggaran.tambahPemakaian(nominal);
        }
        idTransaksi++;
        semuaTransaksi.add(p);
        daftarPengeluaran.add(p);
        return p;
    }

    public Pemasukan catatPemasukan(LocalDate tanggal, String keterangan, long nominal, Dompet dompet)
            throws AplikasiException {
        Pemasukan m = new Pemasukan(idTransaksi, tanggal, keterangan, nominal, dompet);
        dompet.terapkan(m);
        idTransaksi++;
        semuaTransaksi.add(m);
        return m;
    }

    public Pengeluaran cariPengeluaran(long id) throws DataTidakDitemukanException {
        return daftarPengeluaran.stream().filter(p -> p.getId() == id).findFirst()
                .orElseThrow(() -> new DataTidakDitemukanException("Pengeluaran", id));
    }

    /** Salinan daftar transaksi yang sudah diurutkan memakai comparator yang diberikan. */
    public List<Transaksi> urutkan(Comparator<Transaksi> pembanding) {
        List<Transaksi> salinan = new ArrayList<>(semuaTransaksi);
        salinan.sort(pembanding);
        return salinan;
    }

    /** Penyaringan umum; kriteria diberikan pemanggil sebagai lambda. */
    public List<Pengeluaran> filter(Predicate<Pengeluaran> kriteria) {
        return daftarPengeluaran.stream().filter(kriteria).collect(Collectors.toList());
    }

    public List<Pengeluaran> filterBulan(YearMonth bulan) {
        return filter(p -> YearMonth.from(p.getTanggal()).equals(bulan));
    }

    public List<Pengeluaran> filterKategori(Kategori kategori) {
        return filter(p -> p.getKategori().equals(kategori));
    }

    /** Total pengeluaran per kategori pada satu bulan. */
    public Map<Kategori, Long> totalPerKategori(YearMonth bulan) {
        Map<Kategori, Long> hasil = new HashMap<>();
        for (Pengeluaran p : filterBulan(bulan)) {
            hasil.merge(p.getKategori(), p.getNominal(), Long::sum);
        }
        return hasil;
    }

    public List<Transaksi> getSemuaTransaksi() {
        return List.copyOf(semuaTransaksi);
    }

    public List<Pengeluaran> getDaftarPengeluaran() {
        return List.copyOf(daftarPengeluaran);
    }

    public List<Dompet> getDaftarDompet() {
        return List.copyOf(daftarDompet);
    }

    public List<Kategori> getDaftarKategori() {
        return List.copyOf(daftarKategori);
    }

    private Anggaran cariAnggaran(Kategori kategori, YearMonth bulan) {
        return daftarAnggaran.stream().filter(a -> a.cocok(kategori, bulan)).findFirst().orElse(null);
    }
}
