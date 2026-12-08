package laporan;
import java.time.YearMonth;
import java.util.List;
import model.Transaksi;
import util.FormatRupiah;
/**
 *
 * @author Sofwan
 */
public class LaporanBulanan implements Laporan {

    private final YearMonth bulan;
    private final List<? extends Transaksi> transaksi;

    public LaporanBulanan(YearMonth bulan, List<? extends Transaksi> transaksi) {
        this.bulan = bulan;
        this.transaksi = transaksi;
    }

    @Override
    public String getJudul() {
        return "Laporan Arus Kas " + bulan;
    }

    private long totalMasuk() {
        return transaksi.stream().filter(t -> YearMonth.from(t.getTanggal()).equals(bulan))
                .mapToLong(Transaksi::hitungDampakSaldo).filter(d -> d > 0).sum();
    }

    private long totalKeluar() {
        return -transaksi.stream().filter(t -> YearMonth.from(t.getTanggal()).equals(bulan))
                .mapToLong(Transaksi::hitungDampakSaldo).filter(d -> d < 0).sum();
    }

    /** Selisih pemasukan dan pengeluaran pada bulan tersebut. */
    @Override
    public long hitungTotal() {
        return totalMasuk() - totalKeluar();
    }

    @Override
    public String ringkasan() {
        return getJudul() + "\n"
                + "  Pemasukan   : " + FormatRupiah.format(totalMasuk()) + "\n"
                + "  Pengeluaran : " + FormatRupiah.format(totalKeluar()) + "\n"
                + "  Selisih     : " + FormatRupiah.format(hitungTotal());
    }
}
