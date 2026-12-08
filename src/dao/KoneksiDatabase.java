package dao;
import exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
/**
 *
 * @author Sofwan
 */
public final class KoneksiDatabase {

    private KoneksiDatabase() {
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection buka() throws DatabaseException {
        Properties konfigurasi = bacaKonfigurasi();
        try {
            return DriverManager.getConnection(
                    konfigurasi.getProperty("db.url"),
                    konfigurasi.getProperty("db.user"),
                    konfigurasi.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw DatabaseException.dari("terhubung ke database", e);
        }
    }

    private static Properties bacaKonfigurasi() throws DatabaseException {
        try (InputStream in = KoneksiDatabase.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new DatabaseException(
                        "Berkas db.properties tidak ditemukan. Salin db.properties.example menjadi db.properties.", null);
            }
            Properties p = new Properties();
            p.load(in);
            if (p.getProperty("db.url") == null || p.getProperty("db.user") == null) {
                throw new DatabaseException("db.properties harus berisi db.url dan db.user.", null);
            }
            return p;
        } catch (IOException e) {
            throw new DatabaseException("Gagal membaca db.properties.", e);
        }
    }
}
