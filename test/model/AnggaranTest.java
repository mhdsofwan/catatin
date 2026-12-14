package model;

import exception.*;
import java.time.YearMonth;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Sofwan
 */
/** Menguji batas anggaran per kategori per bulan. */
public class AnggaranTest {

    private final Kategori makan = new Kategori(1, "Makanan");
    private final YearMonth des = YearMonth.of(2026, 12);

    public AnggaranTest() throws Exception {
    }

    /** BATAS 3: pemakaian tepat sama dengan batas masih diperbolehkan. */
    @Test
    public void pemakaianTepatDiBatasDiperbolehkan() throws Exception {
        Anggaran a = new Anggaran(makan, des, 100_000);
        a.tambahPemakaian(100_000);
        assertEquals(100_000, a.getTerpakai());
    }

    /** BATAS 4: lebih Rp1 dari batas ditolak dan pemakaian tidak bertambah. */
    @Test
    public void lebihSatuRupiahDariBatasDitolak() throws Exception {
        Anggaran a = new Anggaran(makan, des, 100_000);
        a.tambahPemakaian(99_999);
        try {
            a.tambahPemakaian(2);
            fail("Seharusnya melempar AnggaranTerlampauiException");
        } catch (AnggaranTerlampauiException e) {
            assertEquals(1, e.getKelebihan());
            assertEquals(99_999, a.getTerpakai());
        }
    }

    @Test
    public void cocokHanyaUntukKategoriDanBulanYangSama() throws Exception {
        Anggaran a = new Anggaran(makan, des, 100_000);
        assertTrue(a.cocok(new Kategori(9, "Makanan"), des));
        assertFalse(a.cocok(makan, des.plusMonths(1)));
    }

    @Test(expected = DataTidakValidException.class)
    public void batasNolDitolak() throws Exception {
        new Anggaran(makan, des, 0);
    }
}
