package exception;

/**
 *
 * @author Sofwan
 */
/** Dilempar saat data dengan id tertentu tidak ada. */
public class DataTidakDitemukanException extends AplikasiException {

    private static final long serialVersionUID = 1L;

    public DataTidakDitemukanException(String entitas, long id) {
        super(entitas + " dengan ID " + id + " tidak ditemukan.");
    }
}
