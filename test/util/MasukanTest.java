package util;

import exception.*;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Sofwan
 */

/** Menguji pengubah teks isian form menjadi tanggal, bulan, dan rupiah. */
public class MasukanTest {

    @Test
    public void rupiahMengabaikanAwalanDanTitikRibuan() throws Exception {
        assertEquals(25_000, Masukan.rupiah("25000", false));
        assertEquals(25_000, Masukan.rupiah("25.000", false));
        assertEquals(25_000, Masukan.rupiah(" Rp 25.000 ", false));
    }

    @Test
    public void rupiahNolHanyaBolehBilaDiizinkan() throws Exception {
        assertEquals(0, Masukan.rupiah("0", true));
        try {
            Masukan.rupiah("0", false);
            fail("0 seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertTrue(e.getMessage().contains("lebih dari 0"));
        }
    }

    @Test(expected = DataTidakValidException.class)
    public void rupiahHurufDitolak() throws Exception {
        Masukan.rupiah("dua puluh", false);
    }

    @Test(expected = DataTidakValidException.class)
    public void rupiahKosongDitolak() throws Exception {
        Masukan.rupiah("   ", false);
    }

    @Test
    public void tanggalDanBulanValid() throws Exception {
        assertEquals(LocalDate.of(2026, 12, 11), Masukan.tanggal("2026-12-11"));
        assertEquals(YearMonth.of(2026, 12), Masukan.bulan("2026-12"));
    }

    @Test(expected = DataTidakValidException.class)
    public void tanggalTidakAdaDitolak() throws Exception {
        Masukan.tanggal("2026-02-30");
    }
}
