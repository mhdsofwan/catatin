package dao;

import exception.AplikasiException;
import exception.DataTidakDitemukanException;
import exception.DatabaseException;
import java.util.List;
/**
 *
 * @author Sofwan
 */

/**
 * Kontrak CRUD generik untuk semua DAO. Controller hanya bergantung pada interface ini,
 * bukan pada JDBC, sehingga implementasi bisa diganti (misalnya dengan DAO palsu saat pengujian).
 *
 * @param <T> tipe entitas
 */
public interface Dao<T> {

    List<T> semua() throws DatabaseException;

    T cariById(long id) throws DatabaseException, DataTidakDitemukanException;

    /** Menyimpan entitas baru; id hasil database diisikan ke objek. */
    void simpan(T entitas) throws AplikasiException;

    void ubah(T entitas) throws AplikasiException;

    void hapus(long id) throws AplikasiException;
}