package dao;
import model.Dompet;
/**
 *
 * @author Sofwan
 */

/**
 * DAO untuk tabel dompet. {@code ubah} hanya mengubah nama; saldo hanya berubah lewat
 * {@link TransaksiDao} agar selalu konsisten dengan riwayat transaksi.
 */
public interface DompetDao extends Dao<Dompet> {
}
