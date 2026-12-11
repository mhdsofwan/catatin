package model;
import exception.*;
import java.time.LocalDate;
import java.util.Optional;
/**
 *
 * @author Sofwan
 */
/** Transaksi yang mengurangi saldo dompet dan tercatat pada sebuah kategori. */
public class Pengeluaran extends Transaksi {

    private Kategori kategori;

    public Pengeluaran(long id, LocalDate tanggal, String keterangan, long nominal,
                       Dompet dompet, Kategori kategori) throws DataTidakValidException {
        super(id, tanggal, keterangan, nominal, dompet);
        setKategori(kategori);
    }

    /** Overloading: pengeluaran baru yang belum punya id. */
    public Pengeluaran(LocalDate tanggal, String keterangan, long nominal,
                       Dompet dompet, Kategori kategori) throws DataTidakValidException {
        this(0, tanggal, keterangan, nominal, dompet, kategori);
    }

    public Kategori getKategori() {
        return kategori;
    }

    public final void setKategori(Kategori kategori) throws DataTidakValidException {
        if (kategori == null) {
            throw new DataTidakValidException("Kategori harus dipilih.");
        }
        this.kategori = kategori;
    }

    @Override
    public long hitungDampakSaldo() {
        return -getNominal();
    }

    @Override
    public String getJenis() {
        return "Pengeluaran";
    }

    @Override
    public String toString() {
        return super.toString() + "  [" + kategori + "]";
    }
    
    @Override
    public Optional<Kategori> getKategoriTerkait() {
        return Optional.of(kategori);
    }
}
