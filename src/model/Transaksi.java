package model;
import exception.*;
import util.*;
import java.time.LocalDate;
/**
 *
 * @author Sofwan
 */

/**
 * Induk semua transaksi keuangan. Nominal selalu positif; arah (menambah atau mengurangi saldo)
 * ditentukan turunan lewat {@link #hitungDampakSaldo()}, sehingga pemanggil cukup memanggil
 * method tersebut tanpa perlu mengecek tipe objek (polimorfisme).
 */
public abstract class Transaksi {

    private long id;
    private LocalDate tanggal;
    private String keterangan;
    private long nominal; // rupiah utuh, memakai long agar tidak ada galat pembulatan
    private Dompet dompet;

    protected Transaksi(long id, LocalDate tanggal, String keterangan, long nominal, Dompet dompet)
            throws DataTidakValidException {
        this.id = id;
        setTanggal(tanggal);
        setKeterangan(keterangan);
        setNominal(nominal);
        setDompet(dompet);
    }

    /** Perubahan saldo dompet akibat transaksi ini: positif bila menambah, negatif bila mengurangi. */
    public abstract long hitungDampakSaldo();

    /** Nama jenis transaksi untuk ditampilkan. */
    public abstract String getJenis();

    /**
     * Kategori yang terkait dengan transaksi ini, bila ada. Secara bawaan kosong (pemasukan tidak
     * punya kategori); {@link Pengeluaran} meng-override-nya. Lapisan DAO dan controller memakai
     * ini agar tidak perlu instanceof untuk membedakan jenis transaksi.
     */
    public java.util.Optional<Kategori> getKategoriTerkait() {
        return java.util.Optional.empty();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public final void setTanggal(LocalDate tanggal) throws DataTidakValidException {
        if (tanggal == null) {
            throw new DataTidakValidException("Tanggal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public final void setKeterangan(String keterangan) throws DataTidakValidException {
        if (keterangan == null || keterangan.isBlank()) {
            throw new DataTidakValidException("Keterangan tidak boleh kosong.");
        }
        this.keterangan = keterangan.trim();
    }

    public long getNominal() {
        return nominal;
    }

    public final void setNominal(long nominal) throws DataTidakValidException {
        if (nominal <= 0) {
            throw new DataTidakValidException("Nominal harus lebih dari 0.");
        }
        this.nominal = nominal;
    }

    public Dompet getDompet() {
        return dompet;
    }

    public final void setDompet(Dompet dompet) throws DataTidakValidException {
        if (dompet == null) {
            throw new DataTidakValidException("Dompet harus dipilih.");
        }
        this.dompet = dompet;
    }

    @Override
    public String toString() {
        return String.format("#%d %s %-11s %-22s %12s", id, tanggal, getJenis(), keterangan,
                FormatRupiah.format(hitungDampakSaldo()));
    }
}