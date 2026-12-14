package model;

import exception.*;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Sofwan
 */

/** Menguji aturan saldo dompet, termasuk nilai batas (saldo tepat habis dan kurang Rp1). */
public class DompetTest {

    private Dompet dompet(long saldo) throws Exception {
        return new Dompet(1, "Tunai", saldo);
    }

    private Pengeluaran keluar(Dompet d, long nominal) throws Exception {
        return new Pengeluaran(LocalDate.of(2026, 12, 1), "Makan", nominal, d, new Kategori(1, "Makanan"));
    }

    @Test
    public void pengeluaranMengurangiSaldo() throws Exception {
        Dompet d = dompet(100_000);
        d.terapkan(keluar(d, 25_000));
        assertEquals(75_000, d.getSaldo());
    }

    /** BATAS 1: pengeluaran sama persis dengan saldo harus berhasil dan menyisakan 0. */
    @Test
    public void batasSaldoTepatHabisBerhasil() throws Exception {
        Dompet d = dompet(50_000);
        d.terapkan(keluar(d, 50_000));
        assertEquals(0, d.getSaldo());
    }

    /** BATAS 2: pengeluaran lebih Rp1 dari saldo harus ditolak, saldo tidak berubah. */
    @Test
    public void batasKurangSatuRupiahDitolak() throws Exception {
        Dompet d = dompet(50_000);
        try {
            d.terapkan(keluar(d, 50_001));
            fail("Seharusnya melempar SaldoTidakCukupException");
        } catch (SaldoTidakCukupException e) {
            assertEquals(1, e.getKekurangan());
            assertEquals(50_000, d.getSaldo());
        }
    }

    @Test(expected = DataTidakValidException.class)
    public void saldoAwalNegatifDitolak() throws Exception {
        new Dompet(1, "Bank", -1);
    }
}
