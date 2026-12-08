package model;
import exception.*;
import java.time.LocalDate;
/**
 *
 * @author Sofwan
 */
/** Transaksi yang menambah saldo dompet (uang saku, gaji, dst.). */
public class Pemasukan extends Transaksi {

    public Pemasukan(long id, LocalDate tanggal, String keterangan, long nominal, Dompet dompet)
            throws DataTidakValidException {
        super(id, tanggal, keterangan, nominal, dompet);
    }

    /** Overloading: pemasukan baru yang belum punya id. */
    public Pemasukan(LocalDate tanggal, String keterangan, long nominal, Dompet dompet)
            throws DataTidakValidException {
        this(0, tanggal, keterangan, nominal, dompet);
    }

    @Override
    public long hitungDampakSaldo() {
        return getNominal();
    }

    @Override
    public String getJenis() {
        return "Pemasukan";
    }
}
