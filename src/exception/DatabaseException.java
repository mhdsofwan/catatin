package exception;

import java.sql.SQLException;
/**
 *
 * @author Sofwan
 */
/**
 * Membungkus kegagalan akses database. Pesan untuk pengguna dibuat awam; pesan teknis asli
 * tetap tersimpan sebagai sebab ({@link #getCause()}) untuk keperluan penelusuran.
 */
public class DatabaseException extends AplikasiException {

    private static final long serialVersionUID = 1L;

    // Kode kesalahan MySQL
    private static final int DUPLIKAT = 1062;
    private static final int DATA_MASIH_DIPAKAI = 1451;
    private static final int DATA_INDUK_TIDAK_ADA = 1452;

    public DatabaseException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }

    /** Membuat eksepsi dengan pesan awam sesuai jenis kesalahan SQL. */
    public static DatabaseException dari(String aksi, SQLException e) {
        switch (e.getErrorCode()) {
            case DUPLIKAT:
                return new DatabaseException("Gagal " + aksi + ": data dengan nama yang sama sudah ada.", e);
            case DATA_MASIH_DIPAKAI:
                return new DatabaseException("Gagal " + aksi + ": data masih dipakai oleh data lain.", e);
            case DATA_INDUK_TIDAK_ADA:
                return new DatabaseException("Gagal " + aksi + ": data yang dirujuk tidak ditemukan.", e);
            default:
                return new DatabaseException("Gagal " + aksi + ". Periksa koneksi ke database lalu coba lagi.", e);
        }
    }
}
