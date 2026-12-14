package util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Sofwan
 */

public class FormatRupiahTest {

    @Test
    public void formatDenganTitikRibuan() {
        assertEquals("Rp25.000", FormatRupiah.format(25_000));
        assertEquals("Rp1.500.000", FormatRupiah.format(1_500_000));
    }

    @Test
    public void nolDanNegatif() {
        assertEquals("Rp0", FormatRupiah.format(0));
        assertEquals("-Rp350.000", FormatRupiah.format(-350_000));
    }
}
