package util;

 import exception.DataTidakValidException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

 /**
 * 
 *
 * @author Sofwan
 */
 
 /**
 * Mengubah teks dari kolom isian menjadi tipe data yang tepat. Teks yang salah ditolak dengan
 * {@link DataTidakValidException} berisi pesan yang langsung bisa dibaca pengguna.
 */
 
public final class Masukan {

    private Masukan() {
    }

    /** Teks berformat tahun-bulan-hari, misalnya 2026-12-11. */
    public static LocalDate tanggal(String teks) throws DataTidakValidException {
        try {
            return LocalDate.parse(teks == null ? "" : teks.trim());
        } catch (DateTimeParseException e) {
            throw new DataTidakValidException("Tanggal harus berformat tahun-bulan-hari, misalnya 2026-12-11.");
        }
    }

    /** Teks berformat tahun-bulan, misalnya 2026-12. */
    public static YearMonth bulan(String teks) throws DataTidakValidException {
        try {
            return YearMonth.parse(teks == null ? "" : teks.trim());
        } catch (DateTimeParseException e) {
            throw new DataTidakValidException("Bulan harus berformat tahun-bulan, misalnya 2026-12.");
        }
    }

    /**
     * Nominal rupiah bulat positif. Awalan "Rp", spasi, dan titik pemisah ribuan diabaikan,
     * jadi "25000", "25.000", dan "Rp 25.000" sama-sama bernilai 25000.
     *
     * @param bolehNol true bila nilai 0 diperbolehkan (misalnya saldo awal dompet)
     */
    public static long rupiah(String teks, boolean bolehNol) throws DataTidakValidException {
        if (teks == null || teks.isBlank()) {
            throw new DataTidakValidException("Nominal tidak boleh kosong.");
        }
        String mentah = teks.trim().replaceAll("(?i)^rp", "").trim();
        if (!mentah.matches("\\d{1,15}|\\d{1,3}(\\.\\d{3})+")) {
            throw new DataTidakValidException("Nominal harus berupa angka bulat positif, misalnya 25000 atau 25.000.");
        }
        String bersih = mentah.replace(".", "");
        if (!bersih.matches("\\d{1,15}")) {
            throw new DataTidakValidException("Nominal harus berupa angka bulat positif, misalnya 25000 atau 25.000.");
        }
        long nilai = Long.parseLong(bersih);
        if (nilai == 0 && !bolehNol) {
            throw new DataTidakValidException("Nominal harus lebih dari 0.");
        }
        return nilai;
    }
}