package view;

import exception.AplikasiException;
import exception.DatabaseException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Toolkit;
import java.awt.Window;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Menjalankan pekerjaan yang lambat (akses database, penulisan berkas) di thread latar memakai
 * {@link SwingWorker}, supaya jendela tidak membeku. Hasilnya diserahkan kembali ke thread Swing,
 * dan setiap {@link AplikasiException} otomatis ditampilkan sebagai kotak pesan.
 *
 * <p>Semua method di kelas ini harus dipanggil dari thread Swing.
 */

/**
 *
 * @author Sofwan
 */

public final class TugasLatar {

    /** Pekerjaan yang menghasilkan nilai. Berjalan di thread latar. */
    @FunctionalInterface
    public interface Kerja<T> {
        T jalankan() throws AplikasiException;
    }

    /** Pekerjaan tanpa hasil. Berjalan di thread latar. */
    @FunctionalInterface
    public interface KerjaTanpaHasil {
        void jalankan() throws AplikasiException;
    }

    private static final Deque<Runnable> ANTREAN = new ArrayDeque<>();
    private static boolean sibuk = false;

    private TugasLatar() {
    }

    /**
     * Aksi pengguna (simpan, ubah, hapus, ekspor). Bila masih ada pekerjaan berjalan, klik
     * berikutnya diabaikan agar data tidak tersimpan dua kali.
     */
    public static <T> void jalankan(Component induk, Kerja<T> kerja, Consumer<T> selesai) {
        if (sibuk) {
            Toolkit.getDefaultToolkit().beep();
            return;
        }
        mulai(induk, kerja, selesai);
    }

    /** Sama seperti {@link #jalankan}, untuk pekerjaan yang tidak menghasilkan nilai. */
    public static void jalankanTanpaHasil(Component induk, KerjaTanpaHasil kerja, Runnable selesai) {
        jalankan(induk, () -> {
            kerja.jalankan();
            return null;
        }, hasil -> selesai.run());
    }

    /**
     * Pemuatan data untuk tampilan. Bila masih ada pekerjaan berjalan, pemuatan menunggu giliran
     * (tidak dibuang) supaya tampilan tidak tertinggal data lama.
     */
    public static <T> void muat(Component induk, Kerja<T> kerja, Consumer<T> selesai) {
        if (sibuk) {
            ANTREAN.add(() -> mulai(induk, kerja, selesai));
            return;
        }
        mulai(induk, kerja, selesai);
    }

    private static <T> void mulai(Component induk, Kerja<T> kerja, Consumer<T> selesai) {
        sibuk = true;
        aturKursor(induk, Cursor.WAIT_CURSOR);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return kerja.jalankan(); // thread latar: jangan menyentuh komponen Swing di sini
            }

            @Override
            protected void done() { // kembali di thread Swing
                sibuk = false;
                aturKursor(induk, Cursor.DEFAULT_CURSOR);
                try {
                    selesai.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    tampilkanKesalahan(induk, e.getCause());
                } finally {
                    Runnable berikut = ANTREAN.poll();
                    if (berikut != null) {
                        berikut.run();
                    }
                }
            }
        }.execute();
    }

    /** Menampilkan kesalahan sebagai kotak pesan. Pesan teknis hanya dicatat di konsol. */
    public static void tampilkanKesalahan(Component induk, Throwable sebab) {
        if (sebab instanceof DatabaseException) {
            sebab.printStackTrace(); // untuk penelusuran; pengguna cukup melihat pesan awam
            JOptionPane.showMessageDialog(induk, sebab.getMessage(), "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } else if (sebab instanceof AplikasiException) {
            JOptionPane.showMessageDialog(induk, sebab.getMessage(), "Periksa Kembali", JOptionPane.WARNING_MESSAGE);
        } else {
            if (sebab != null) {
                sebab.printStackTrace();
            }
            JOptionPane.showMessageDialog(induk, "Terjadi kesalahan yang tidak terduga. Coba lagi, dan "
                    + "laporkan bila berulang.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void aturKursor(Component induk, int jenis) {
        Window jendela = SwingUtilities.getWindowAncestor(induk);
        if (jendela != null) {
            jendela.setCursor(Cursor.getPredefinedCursor(jenis));
        }
    }
}
