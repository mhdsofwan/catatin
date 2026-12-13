package view;

import controller.KeuanganController;
import model.Kategori;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Function;

/**
 *
 * @author Sofwan
 */

/** Halaman untuk mengelola kategori pengeluaran. */
public class KategoriPanel extends PanelDasar {

    private final JTextField tfNama = new JTextField(20);
    private final JButton btnTambah = tombol("Tambah", e -> tambah());
    private final JButton btnUbah = tombol("Ubah Nama", e -> ubahNama());
    private final JButton btnHapus = tombol("Hapus", e -> hapus());

    private final TabelModel<Kategori> model = new TabelModel<>(
            new String[]{"ID", "Nama"},
            List.<Function<Kategori, Object>>of(Kategori::getId, Kategori::getNama));
    private final JTable tabel = new JTable(model);
    private Kategori terpilih;

    public KategoriPanel(KeuanganController kontrol) {
        super(kontrol);
        JPanel form = formBaru();
        tambahPasangan(form, 0, 0, "Nama kategori", tfNama);

        JPanel tombolForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombolForm.add(btnTambah);
        tombolForm.add(btnUbah);
        tombolForm.add(btnHapus);
        tombolForm.add(tombol("Bersihkan Form", e -> kosongkanForm()));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombolForm, BorderLayout.SOUTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rapikan(tabel);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int baris = tabel.getSelectedRow();
            terpilih = baris < 0 ? null : model.getBaris(baris);
            if (terpilih != null) {
                tfNama.setText(terpilih.getNama());
            }
            aturTombol();
        });

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        aturTombol();
    }

    @Override
    public void muatUlang() {
        TugasLatar.muat(this, kontrol::daftarKategori, daftar -> {
            model.setData(daftar);
            terpilih = null;
            aturTombol();
            info(daftar.size() + " kategori.");
        });
    }

    private void aturTombol() {
        boolean ada = terpilih != null;
        btnTambah.setEnabled(!ada);
        btnUbah.setEnabled(ada);
        btnHapus.setEnabled(ada);
    }

    private void kosongkanForm() {
        tabel.clearSelection();
        terpilih = null;
        tfNama.setText("");
        aturTombol();
    }

    private void tambah() {
        String nama = tfNama.getText();
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.buatKategori(nama), () -> {
            kosongkanForm();
            muatUlang();
            info("Kategori ditambahkan.");
        });
    }

    private void ubahNama() {
        Kategori k = terpilih;
        String nama = tfNama.getText();
        if (k == null) {
            return;
        }
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.ubahNamaKategori(k, nama), () -> {
            kosongkanForm();
            muatUlang();
            info("Nama kategori diubah.");
        });
    }

    private void hapus() {
        Kategori k = terpilih;
        if (k == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus kategori \"" + k.getNama() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.hapusKategori(k.getId()), () -> {
            kosongkanForm();
            muatUlang();
            info("Kategori dihapus.");
        });
    }
}
