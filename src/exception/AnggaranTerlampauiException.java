package exception;
import util.FormatRupiah;
/**
 *
 * @author Sofwan
 */
/** Dilempar saat pengeluaran baru akan membuat total kategori melewati anggaran bulanan. */
public class AnggaranTerlampauiException extends AplikasiException {

    private static final long serialVersionUID = 1L;

    private final long kelebihan;

    public AnggaranTerlampauiException(String namaKategori, long batas, long totalBaru) {
        super("Anggaran kategori " + namaKategori + " terlampaui. Batas: "
                + FormatRupiah.format(batas) + ", total jika disimpan: " + FormatRupiah.format(totalBaru) + ".");
        this.kelebihan = totalBaru - batas;
    }

    public long getKelebihan() {
        return kelebihan;
    }
}
