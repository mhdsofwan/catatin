package exception;
import util.FormatRupiah;
        
/**
 *
 * @author Sofwan
 */
/** Dilempar saat pengeluaran melebihi saldo dompet. */
public class SaldoTidakCukupException extends AplikasiException {

    private static final long serialVersionUID = 1L;

    private final long kekurangan;

    public SaldoTidakCukupException(String namaDompet, long saldo, long dibutuhkan) {
        super("Saldo dompet " + namaDompet + " tidak cukup. Saldo: "
                + FormatRupiah.format(saldo) + ", dibutuhkan: " + FormatRupiah.format(dibutuhkan) + ".");
        this.kekurangan = dibutuhkan - saldo;
    }

    public long getKekurangan() {
        return kekurangan;
    }
}
