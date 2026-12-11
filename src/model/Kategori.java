package model;
import exception.*;
import java.util.Objects;
/**
 *
 * @author Sofwan
 */
/** Kategori pengeluaran (Makanan, Transportasi, dst.). Dipakai sebagai kunci Map, jadi punya equals/hashCode. */
public class Kategori {

    private long id;
    private String nama;

    /** Konstruktor lengkap (dipakai DAO saat membaca dari database). */
    public Kategori(long id, String nama) throws DataTidakValidException {
        this.id = id;
        setNama(nama);
    }

    /** Overloading: kategori baru yang belum punya id. */
    public Kategori(String nama) throws DataTidakValidException {
        this(0, nama);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) throws DataTidakValidException {
        if (nama == null || nama.isBlank()) {
            throw new DataTidakValidException("Nama kategori tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return nama.equalsIgnoreCase(((Kategori) o).nama);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nama.toLowerCase());
    }

    @Override
    public String toString() {
        return nama;
    }
    
    
}
