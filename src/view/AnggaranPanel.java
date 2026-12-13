package view;

import controller.KeuanganController;
import exception.DataTidakValidException;
import model.Anggaran;
import model.Kategori;
import util.FormatRupiah;
import util.Masukan;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Function;

/**
 *
 * @author Sofwan
 */

/** Halaman untuk mengatur batas anggaran per kategori per bulan. */
public class AnggaranPanel extends PanelDasar {

    private record Muatan(List<Anggaran> anggaran, List<Kategori> kategori) {
    }

    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private final JTextField tfBulan = new JTextField(YearMonth.now().toString(), 10);
    private final JTextField tfBatas = new JTextField(12);
    private final JButton btnTambah = tombol("Tambah", e -> tambah());
    private final JButton btnUbah = tombol("Ubah Batas", e -> ubahBatas());
    private final JButton btnHapus = tombol("Hapus", e -> hapus());

    private final TabelModel<Anggaran> model = new TabelModel<>(
            new String[]{"ID", "Kategori", "Bulan", "Batas", "Terpakai", "Sisa"},
            List.<Function<Anggaran, Object>>of(
                    Anggaran::getId,
                    a -> a.getKategori().getNama(),
                    Anggaran::getBulan,
                    a -> FormatRupiah.format(a.getBatas()),
                    a -> FormatRupiah.format(a.getTerpakai()),
                    a -> FormatRupiah.format(a.getSisa())));
    private final JTable tabel = new JTable(model);
    private Anggaran terpilih;

    public AnggaranPanel(KeuanganController kontrol) {
        super(kontrol);
        JPanel form = formBaru();
        tambahPasangan(form, 0, 0, "Kategori", cbKategori);
        tambahPasangan(form, 0, 1, "Bulan (yyyy-MM)", tfBulan);
        tambahPasangan(form, 1, 0, "Batas (Rp)", tfBatas);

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
                isiForm(terpilih);
            }
            aturTombol();
        });
        ratakanKanan(tabel, 3, 4, 5);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        aturTombol();
    }

    @Override
    public void muatUlang() {
        Kategori kategoriLama = (Kategori) cbKategori.getSelectedItem();
        TugasLatar.muat(this, () -> new Muatan(kontrol.daftarAnggaran(), kontrol.daftarKategori()), m -> {
            isiCombo(cbKategori, m.kategori(), k -> k.equals(kategoriLama));
            model.setData(m.anggaran());
            terpilih = null;
            aturTombol();
            info(m.anggaran().size() + " anggaran.");
        });
    }

    private void isiForm(Anggaran a) {
        for (int i = 0; i < cbKategori.getItemCount(); i++) {
            if (cbKategori.getItemAt(i).getId() == a.getKategori().getId()) {
                cbKategori.setSelectedIndex(i);
            }
        }
        tfBulan.setText(a.getBulan().toString());
        tfBatas.setText(Long.toString(a.getBatas()));
    }

    private void aturTombol() {
        boolean ada = terpilih != null;
        btnTambah.setEnabled(!ada);
        btnUbah.setEnabled(ada);
        btnHapus.setEnabled(ada);
        cbKategori.setEnabled(!ada); // kategori dan bulan menjadi identitas anggaran, tidak diubah
        tfBulan.setEnabled(!ada);
    }

    private void kosongkanForm() {
        tabel.clearSelection();
        terpilih = null;
        tfBulan.setText(YearMonth.now().toString());
        tfBatas.setText("");
        aturTombol();
    }

    private void tambah() {
        Kategori kategori = (Kategori) cbKategori.getSelectedItem();
        String bulan = tfBulan.getText();
        String batas = tfBatas.getText();
        TugasLatar.jalankanTanpaHasil(this, () -> {
            if (kategori == null) {
                throw new DataTidakValidException("Pilih kategori dulu. Buat kategori di tab Kategori bila belum ada.");
            }
            kontrol.aturAnggaran(kategori, Masukan.bulan(bulan), Masukan.rupiah(batas, false));
        }, () -> {
            kosongkanForm();
            muatUlang();
            info("Anggaran ditambahkan.");
        });
    }

    private void ubahBatas() {
        Anggaran a = terpilih;
        String batas = tfBatas.getText();
        if (a == null) {
            return;
        }
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.ubahBatasAnggaran(a, Masukan.rupiah(batas, false)), () -> {
            kosongkanForm();
            muatUlang();
            info("Batas anggaran diubah.");
        });
    }

    private void hapus() {
        Anggaran a = terpilih;
        if (a == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus anggaran " + a.getKategori() + " bulan " + a.getBulan() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.hapusAnggaran(a.getId()), () -> {
            kosongkanForm();
            muatUlang();
            info("Anggaran dihapus.");
        });
    }
}
