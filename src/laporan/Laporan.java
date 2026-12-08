package laporan;

/**
 *
 * @author Sofwan
 */

/** Kontrak untuk semua jenis laporan yang bisa dihitung dan diringkas menjadi teks. */
public interface Laporan {

    String getJudul();

    /** Angka utama laporan, dalam rupiah. */
    long hitungTotal();

    /** Isi laporan dalam bentuk teks siap tampil atau siap diekspor. */
    String ringkasan();
}
