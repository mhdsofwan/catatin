import controller.KeuanganController;
import dao.AnggaranDaoJdbc;
import dao.DompetDaoJdbc;
import dao.KategoriDaoJdbc;
import dao.TransaksiDaoJdbc;
import view.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author Sofwan
 */

/** Titik masuk aplikasi: merangkai DAO, controller, dan tampilan lalu membuka jendela utama. */
public class Catatin {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Tampilan bawaan sistem tidak tersedia, memakai tampilan standar: " + e);
            }
            KeuanganController kontrol = new KeuanganController(
                    new DompetDaoJdbc(), new KategoriDaoJdbc(), new AnggaranDaoJdbc(), new TransaksiDaoJdbc());
            new MainFrame(kontrol).setVisible(true);
        });
    }
}

