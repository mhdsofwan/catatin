package view;

import controller.KeuanganController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.function.Predicate;

/**
 *
 * @author Sofwan
 */

/**
 * Kelas dasar semua halaman (tab). Menyimpan controller, baris status, dan pembantu tata letak.
 * Tiap halaman wajib menyediakan {@link #muatUlang()}.
 */
public abstract class PanelDasar extends JPanel {

    protected final KeuanganController kontrol;
    protected final JLabel status = new JLabel(" ");

    protected PanelDasar(KeuanganController kontrol) {
        super(new BorderLayout(8, 8));
        this.kontrol = kontrol;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /** Membaca ulang data dari database dan menyegarkan tampilan halaman ini. */
    public abstract void muatUlang();

    protected void info(String pesan) {
        status.setText(pesan);
    }

    protected static JButton tombol(String teks, ActionListener aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(aksi);
        return b;
    }

    /** Menaruh label dan isian pada baris/kolom pasangan tertentu di form ber-GridBagLayout. */
    protected static void tambahPasangan(JPanel form, int baris, int kolomPasangan, String label, JComponent isian) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.gridy = baris;
        g.gridx = kolomPasangan * 2;
        g.anchor = GridBagConstraints.WEST;
        form.add(new JLabel(label), g);
        g.gridx = kolomPasangan * 2 + 1;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(isian, g);
    }

    protected static JPanel formBaru() {
        return new JPanel(new GridBagLayout());
    }

    /** Mengisi pilihan combo box dan memilih item pertama yang cocok dengan {@code pilih}. */
    protected static <T> void isiCombo(JComboBox<T> combo, List<T> isi, Predicate<T> pilih) {
        combo.removeAllItems();
        for (T item : isi) {
            combo.addItem(item);
        }
        isi.stream().filter(pilih).findFirst().ifPresent(combo::setSelectedItem);
    }

    /** Mempersempit kolom pertama (ID) dan merapikan tinggi baris. */
    protected static void rapikan(JTable tabel) {
        tabel.getColumnModel().getColumn(0).setMaxWidth(70);
        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabel.setRowHeight(22);
    }

    protected static void ratakanKanan(JTable tabel, int... kolom) {
        DefaultTableCellRenderer kanan = new DefaultTableCellRenderer();
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int k : kolom) {
            tabel.getColumnModel().getColumn(k).setCellRenderer(kanan);
        }
    }
}
