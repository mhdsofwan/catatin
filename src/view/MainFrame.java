package view;

import controller.KeuanganController;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import java.util.List;

/**
 *
 * @author Sofwan
 */

/** Jendela utama: satu tab per halaman. Data dimuat ulang setiap kali tab dibuka. */
public class MainFrame extends JFrame {

    public MainFrame(KeuanganController kontrol) {
        super("CATATIN - Pencatat Keuangan Bulanan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        List<PanelDasar> halaman = List.of(
                new TransaksiPanel(kontrol),
                new DompetPanel(kontrol),
                new KategoriPanel(kontrol),
                new AnggaranPanel(kontrol),
                new LaporanPanel(kontrol));
        String[] judul = {"Transaksi", "Dompet", "Kategori", "Anggaran", "Laporan"};

        JTabbedPane tab = new JTabbedPane();
        for (int i = 0; i < halaman.size(); i++) {
            tab.addTab(judul[i], halaman.get(i));
        }
        // Polimorfisme: semua halaman diperlakukan sama lewat PanelDasar.muatUlang()
        tab.addChangeListener(e -> halaman.get(tab.getSelectedIndex()).muatUlang());

        add(tab);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        halaman.get(0).muatUlang();
    }
}
