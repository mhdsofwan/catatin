package dao;
import exception.DatabaseException;
import model.Anggaran;
import model.Kategori;

import java.time.YearMonth;
import java.util.Optional;

/**
 *
 * @author Sofwan
 */

/**
 * DAO untuk tabel anggaran. {@code ubah} hanya mengubah batas; nilai terpakai dikelola
 * oleh {@link TransaksiDao} saat transaksi dicatat, diubah, atau dihapus.
 */
public interface AnggaranDao extends Dao<Anggaran> {

    Optional<Anggaran> cari(Kategori kategori, YearMonth bulan) throws DatabaseException;
}
