package model;

import exception.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Sofwan
 */

/** Menguji polimorfisme Transaksi: satu pemanggilan hitungDampakSaldo(), hasil berbeda per subclass. */
public class TransaksiPolimorfismeTest {

    @Test
    public void dampakSaldoBerbedaMenurutJenis() throws Exception {
        Dompet d = new Dompet(1, "Tunai", 0);
        LocalDate hari = LocalDate.of(2026, 12, 1);
        List<Transaksi> daftar = List.of(
                new Pemasukan(hari, "Uang saku", 500_000, d),
                new Pengeluaran(hari, "Makan", 20_000, d, new Kategori(1, "Makanan")));
        assertEquals(500_000, daftar.get(0).hitungDampakSaldo());
        assertEquals(-20_000, daftar.get(1).hitungDampakSaldo());
    }

    @Test
    public void hanyaPengeluaranPunyaKategoriTerkait() throws Exception {
        Dompet d = new Dompet(1, "Tunai", 0);
        LocalDate hari = LocalDate.of(2026, 12, 1);
        assertTrue(new Pemasukan(hari, "Gaji", 1, d).getKategoriTerkait().isEmpty());
        assertTrue(new Pengeluaran(hari, "Kopi", 1, d, new Kategori(1, "Jajan")).getKategoriTerkait().isPresent());
    }

    @Test
    public void nominalSatuDiterimaNolDitolak() throws Exception {
        Dompet d = new Dompet(1, "Tunai", 0);
        LocalDate hari = LocalDate.of(2026, 12, 1);
        assertEquals(1, new Pemasukan(hari, "Receh", 1, d).getNominal());
        try {
            new Pemasukan(hari, "Nol", 0, d);
            fail("Nominal 0 seharusnya ditolak");
        } catch (DataTidakValidException e) {
            assertTrue(e.getMessage().contains("lebih dari 0"));
        }
    }
}
