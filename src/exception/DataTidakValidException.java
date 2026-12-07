package exception;

/**
 *
 * @author Sofwan
 */
/** Dilempar saat masukan pengguna tidak memenuhi aturan (kosong, nominal <= 0, dst.). */
public class DataTidakValidException extends AplikasiException {

    private static final long serialVersionUID = 1L;

    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}
