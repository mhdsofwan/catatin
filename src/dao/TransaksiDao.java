package dao;
import exception.DatabaseException;
import model.Transaksi;
import java.util.List;

/**
 *
 * @author Sofwan
 */

/**
 * DAO untuk tabel transaksi. Setiap {@code simpan}, {@code ubah}, dan {@code hapus} sekaligus
 * memperbarui saldo dompet dan pemakaian anggaran dalam satu transaksi database: semuanya
 * berhasil, atau tidak ada yang berubah.
 */
public interface TransaksiDao extends Dao<Transaksi> {

    /** Mencari transaksi yang keterangannya mengandung kata kunci. */
    List<Transaksi> cari(String kataKunci) throws DatabaseException;
}
