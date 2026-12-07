package exception;

/**
 *
 * @author Sofwan
 */
/**
 * Eksepsi induk untuk seluruh kesalahan yang dikenali aplikasi.
 * Bersifat checked agar pemanggil wajib menanganinya dan menampilkan pesan ke pengguna.
 */
public class AplikasiException extends Exception {

    private static final long serialVersionUID = 1L;

    public AplikasiException(String pesan) {
        super(pesan);
    }

    public AplikasiException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }
}
