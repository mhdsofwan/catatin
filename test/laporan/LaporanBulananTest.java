package laporan;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import model.*;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Sofwan
 */

/** Menguji laporan arus kas: hanya transaksi pada bulan yang dipilih yang dihitung. */
public class LaporanBulananTest {

    @Test
    public void selisihHanyaMenghitungBulanTerpilih() throws Exception {
        Dompet d = new Dompet(1, "Bank", 0);
        Kategori k = new Kategori(1, "Makanan");
        List<Transaksi> semua = List.of(
                new Pemasukan(LocalDate.of(2026, 12, 1), "Gaji", 1_000_000, d),
                new Pengeluaran(LocalDate.of(2026, 12, 5), "Makan", 250_000, d, k),
                new Pengeluaran(LocalDate.of(2026, 11, 30), "Bulan lalu", 999_999, d, k));
        Laporan laporan = new LaporanBulanan(YearMonth.of(2026, 12), semua);
        assertEquals(750_000, laporan.hitungTotal());
        assertTrue(laporan.ringkasan().contains("Rp250.000"));
    }
}
