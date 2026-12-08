package laporan;
import model.Kategori;
import util.FormatRupiah;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.Map;
/**
 *
 * @author Sofwan
 */
/** Laporan total pengeluaran per kategori, diurutkan dari yang terbesar. */
public class LaporanPerKategori implements Laporan {

    private final YearMonth bulan;
    private final Map<Kategori, Long> totalPerKategori;

    public LaporanPerKategori(YearMonth bulan, Map<Kategori, Long> totalPerKategori) {
        this.bulan = bulan;
        this.totalPerKategori = totalPerKategori;
    }

    @Override
    public String getJudul() {
        return "Pengeluaran per Kategori " + bulan;
    }

    @Override
    public long hitungTotal() {
        return totalPerKategori.values().stream().mapToLong(Long::longValue).sum();
    }

    @Override
    public String ringkasan() {
        long total = hitungTotal();
        StringBuilder sb = new StringBuilder(getJudul()).append('\n');
        totalPerKategori.entrySet().stream()
                .sorted(Map.Entry.<Kategori, Long>comparingByValue(Comparator.reverseOrder()))
                .forEach(e -> sb.append(String.format("  %-14s %12s  (%d%%)%n",
                        e.getKey(), FormatRupiah.format(e.getValue()), e.getValue() * 100 / total)));
        sb.append("  Total          ").append(String.format("%12s", FormatRupiah.format(total)));
        return sb.toString();
    }
}
