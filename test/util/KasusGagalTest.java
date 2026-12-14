package util;

import exception.*;
import org.junit.Test;
import static org.junit.Assert.*;


/**
 *
 * @author Sofwan
 */

/**
 * KASUS GAGAL (sengaja didokumentasikan): uji ini menemukan kekurangan nyata pada Masukan.rupiah().
 * Titik dibuang tanpa melihat posisinya, jadi "1.5" (salah ketik) diam-diam dibaca 15, bukan ditolak.
 * Uji ini akan LULUS setelah Masukan.rupiah() hanya menerima titik sebagai pemisah ribuan (pola 1.234.567).
 */
public class KasusGagalTest {

    @Test(expected = DataTidakValidException.class)
    public void titikDiPosisiSalahSeharusnyaDitolak() throws Exception {
        Masukan.rupiah("1.5", false);
    }
}
