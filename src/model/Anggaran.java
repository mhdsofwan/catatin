package model;
import exception.*;
import java.time.YearMonth;

/**
 *
 * @author Sofwan
 */
/** Batas pengeluaran untuk satu kategori pada satu bulan. */
public class Anggaran {

    private long id;
    private final Kategori kategori;
    private final YearMonth bulan;
    private long batas;
    private long terpakai;

    public Anggaran(long id, Kategori kategori, YearMonth bulan, long batas, long terpakai)
            throws DataTidakValidException {
        if (kategori == null || bulan == null) {
            throw new DataTidakValidException("Kategori dan bulan anggaran harus diisi.");
        }
        if (batas <= 0) {
            throw new DataTidakValidException("Batas anggaran harus lebih dari 0.");
        }
        if (terpakai < 0) {
            throw new DataTidakValidException("Pemakaian anggaran tidak boleh negatif.");
        }
        this.id = id;
        this.kategori = kategori;
        this.bulan = bulan;
        this.batas = batas;
        this.terpakai = terpakai;
    }

    /** Overloading: anggaran baru, belum punya id dan belum terpakai. */
    public Anggaran(Kategori kategori, YearMonth bulan, long batas) throws DataTidakValidException {
        this(0, kategori, bulan, batas, 0);
    }

    /** Memeriksa tanpa mengubah apa pun; melempar eksepsi bila tambahan melewati batas. */
    public void periksa(long tambahan) throws AnggaranTerlampauiException {
        if (terpakai + tambahan > batas) {
            throw new AnggaranTerlampauiException(kategori.getNama(), batas, terpakai + tambahan);
        }
    }

    public void tambahPemakaian(long tambahan) throws AnggaranTerlampauiException {
        periksa(tambahan);
        terpakai += tambahan;
    }

    public boolean cocok(Kategori k, YearMonth b) {
        return kategori.equals(k) && bulan.equals(b);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public YearMonth getBulan() {
        return bulan;
    }

    public long getBatas() {
        return batas;
    }
    
    public void setBatas(long batas) throws DataTidakValidException {
        if (batas <= 0) {
            throw new DataTidakValidException("Batas anggaran harus lebih dari 0.");
        }
    this.batas = batas;
    }

    public long getTerpakai() {
        return terpakai;
    }

    public long getSisa() {
        return batas - terpakai;
    }
}
