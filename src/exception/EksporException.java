package exception;

/**
 *
 * @author Sofwan
 */
/** Dilempar saat laporan gagal ditulis ke berkas (lokasi tidak bisa ditulis, berkas terkunci, dst.). */
public class EksporException extends AplikasiException {

    private static final long serialVersionUID = 1L;

    public EksporException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
