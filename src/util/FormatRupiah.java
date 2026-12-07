package util;
import java.text.NumberFormat;
import java.util.Locale;
/**
 *
 * @author Sofwan
 */
/** Pemformat nominal rupiah, misalnya 50000 menjadi "Rp50.000". */
public final class FormatRupiah {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private FormatRupiah() {
    }

    public static String format(long nominal) {
        String angka = NumberFormat.getIntegerInstance(INDONESIA).format(Math.abs(nominal));
        return (nominal < 0 ? "-Rp" : "Rp") + angka;
    }
}
