package export;

import exception.EksporException;
import laporan.Laporan;
import model.Transaksi;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

/**
 *
 * @author Sofwan
 */
/**
 * Strategy: satu cara menuliskan laporan sebulan ke berkas. Controller memilih strategi saat
 * ekspor berjalan, sehingga format baru (misalnya PDF) cukup ditambahkan sebagai kelas baru
 * tanpa mengubah controller maupun tampilan.
 */
public interface EksporStrategy {

    /** Nama format untuk ditampilkan di tampilan, misalnya "CSV (.csv)". */
    String getNama();

    /** Ekstensi berkas tanpa titik, misalnya "csv". */
    String getEkstensi();

    /**
     * Menulis laporan ke berkas.
     *
     * @param bulan     bulan yang dilaporkan
     * @param transaksi rincian transaksi bulan itu, urut dari tanggal terlama
     * @param laporan   ringkasan laporan (arus kas dan per kategori)
     * @param tujuan    lokasi berkas; berkas lama ditimpa
     * @throws EksporException bila berkas tidak bisa ditulis
     */
    void tulis(YearMonth bulan, List<Transaksi> transaksi, List<Laporan> laporan, Path tujuan)
            throws EksporException;
}
