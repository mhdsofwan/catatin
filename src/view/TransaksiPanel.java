package view;

import controller.KeuanganController;
import exception.DataTidakValidException;
import model.Dompet;
import model.Kategori;
import model.Pemasukan;
import model.Pengeluaran;
import model.Transaksi;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 *
 * @author Sofwan
 */

/** Halaman untuk mencatat, mengubah, menghapus, mencari, dan mengurutkan transaksi. */
public class TransaksiPanel extends PanelDasar {

    private static final String PENGELUARAN = "Pengeluaran";
    private static final String PEMASUKAN = "Pemasukan";

    /** Data yang dimuat sekaligus di thread latar, lalu dipasang ke tampilan. */
    private record Muatan(List<Dompet> dompet, List<Kategori> kategori, List<Transaksi> transaksi) {
    }

    private final JComboBox<String> cbJenis = new JComboBox<>(new String[]{PENGELUARAN, PEMASUKAN});
    private final JTextField tfTanggal = new JTextField(LocalDate.now().toString(), 12);
    private final JComboBox<Dompet> cbDompet = new JComboBox<>();
    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private final JTextField tfKeterangan = new JTextField(20);
    private final JTextField tfNominal = new JTextField(12);
    private final JTextField tfCari = new JTextField(16);
    private final JComboBox<String> cbUrut = new JComboBox<>(new String[]{"Terbaru", "Nominal terbesar"});

    private final JButton btnSimpan = tombol("Simpan Baru", e -> simpan());
    private final JButton btnUbah = tombol("Simpan Perubahan", e -> ubah());
    private final JButton btnHapus = tombol("Hapus", e -> hapus());

    private final TabelModel<Transaksi> model = new TabelModel<>(
            new String[]{"ID", "Tanggal", "Jenis", "Kategori", "Dompet", "Keterangan", "Nominal"},
            List.<Function<Transaksi, Object>>of(
                    Transaksi::getId,
                    Transaksi::getTanggal,
                    Transaksi::getJenis,
                    t -> t.getKategoriTerkait().map(Kategori::getNama).orElse("-"),
                    t -> t.getDompet().getNama(),
                    Transaksi::getKeterangan,
                    t -> FormatRupiah.format(t.hitungDampakSaldo())));
    private final JTable tabel = new JTable(model);

    private Transaksi terpilih;
    private boolean mengisiForm;

    public TransaksiPanel(KeuanganController kontrol) {
        super(kontrol);

        JPanel form = formBaru();
        tambahPasangan(form, 0, 0, "Jenis", cbJenis);
        tambahPasangan(form, 0, 1, "Tanggal (yyyy-MM-dd)", tfTanggal);
        tambahPasangan(form, 1, 0, "Dompet", cbDompet);
        tambahPasangan(form, 1, 1, "Kategori", cbKategori);
        tambahPasangan(form, 2, 0, "Keterangan", tfKeterangan);
        tambahPasangan(form, 2, 1, "Nominal (Rp)", tfNominal);

        JPanel tombolForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombolForm.add(btnSimpan);
        tombolForm.add(btnUbah);
        tombolForm.add(btnHapus);
        tombolForm.add(tombol("Bersihkan Form", e -> kosongkanForm()));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombolForm, BorderLayout.SOUTH);

        JPanel bilahCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bilahCari.add(new javax.swing.JLabel("Cari keterangan:"));
        bilahCari.add(tfCari);
        bilahCari.add(new javax.swing.JLabel("Urutkan:"));
        bilahCari.add(cbUrut);
        bilahCari.add(tombol("Cari", e -> muatUlang()));
        tfCari.addActionListener(e -> muatUlang());
        cbUrut.addActionListener(e -> muatUlang());

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rapikan(tabel);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || mengisiForm) {
                return;
            }
            int baris = tabel.getSelectedRow();
            if (baris < 0) {
                terpilih = null;
                aturTombol();
            } else {
                isiForm(model.getBaris(baris));
            }
        });
        ratakanKanan(tabel, 6);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(bilahCari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        cbJenis.addActionListener(e -> cbKategori.setEnabled(PENGELUARAN.equals(cbJenis.getSelectedItem())));

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        aturTombol();
    }

    @Override
    public void muatUlang() {
        String kata = tfCari.getText();
        boolean terbaru = cbUrut.getSelectedIndex() == 0;
        TugasLatar.muat(this, () -> {
            List<Transaksi> daftar = new ArrayList<>(kontrol.cariTransaksi(kata));
            daftar.sort(terbaru ? KeuanganController.TERBARU : KeuanganController.NOMINAL_TERBESAR);
            return new Muatan(kontrol.daftarDompet(), kontrol.daftarKategori(), daftar);
        }, this::tampilkan);
    }

    private void tampilkan(Muatan m) {
        Dompet dompetLama = (Dompet) cbDompet.getSelectedItem();
        Kategori kategoriLama = (Kategori) cbKategori.getSelectedItem();
        isiCombo(cbDompet, m.dompet(), d -> dompetLama != null && d.getId() == dompetLama.getId());
        isiCombo(cbKategori, m.kategori(), k -> k.equals(kategoriLama));
        mengisiForm = true;
        model.setData(m.transaksi());
        mengisiForm = false;
        terpilih = null;
        aturTombol();
        info(m.transaksi().size() + " transaksi.");
    }

    private void isiForm(Transaksi t) {
        mengisiForm = true;
        terpilih = t;
        cbJenis.setSelectedItem(t.getJenis());
        tfTanggal.setText(t.getTanggal().toString());
        for (int i = 0; i < cbDompet.getItemCount(); i++) {
            if (cbDompet.getItemAt(i).getId() == t.getDompet().getId()) {
                cbDompet.setSelectedIndex(i);
            }
        }
        t.getKategoriTerkait().ifPresent(kat -> {
            for (int i = 0; i < cbKategori.getItemCount(); i++) {
                if (cbKategori.getItemAt(i).getId() == kat.getId()) {
                    cbKategori.setSelectedIndex(i);
                }
            }
        });
        tfKeterangan.setText(t.getKeterangan());
        tfNominal.setText(Long.toString(t.getNominal()));
        mengisiForm = false;
        aturTombol();
    }

    private void kosongkanForm() {
        tabel.clearSelection();
        terpilih = null;
        tfTanggal.setText(LocalDate.now().toString());
        tfKeterangan.setText("");
        tfNominal.setText("");
        aturTombol();
    }

    /** Simpan baru hanya saat tidak ada baris dipilih; ubah dan hapus hanya saat ada. */
    private void aturTombol() {
        boolean ada = terpilih != null;
        btnSimpan.setEnabled(!ada);
        btnUbah.setEnabled(ada);
        btnHapus.setEnabled(ada);
        cbJenis.setEnabled(!ada); // jenis transaksi tidak diubah setelah tersimpan
        cbKategori.setEnabled(PENGELUARAN.equals(cbJenis.getSelectedItem()));
    }

    private void simpan() {
        // Baca komponen Swing di sini (thread Swing); thread latar hanya memegang nilainya.
        boolean pengeluaran = PENGELUARAN.equals(cbJenis.getSelectedItem());
        String tgl = tfTanggal.getText();
        String ket = tfKeterangan.getText();
        String nom = tfNominal.getText();
        Dompet dompet = (Dompet) cbDompet.getSelectedItem();
        Kategori kategori = (Kategori) cbKategori.getSelectedItem();
        TugasLatar.jalankanTanpaHasil(this, () -> {
            LocalDate tanggal = Masukan.tanggal(tgl);
            long nominal = Masukan.rupiah(nom, false);
            periksaPilihan(dompet, kategori, pengeluaran);
            if (pengeluaran) {
                kontrol.catatPengeluaran(tanggal, ket, nominal, dompet, kategori);
            } else {
                kontrol.catatPemasukan(tanggal, ket, nominal, dompet);
            }
        }, () -> {
            kosongkanForm();
            muatUlang();
            info("Transaksi tersimpan.");
        });
    }

    private void ubah() {
        Transaksi lama = terpilih;
        if (lama == null) {
            return;
        }
        boolean pengeluaran = lama.getKategoriTerkait().isPresent();
        String tgl = tfTanggal.getText();
        String ket = tfKeterangan.getText();
        String nom = tfNominal.getText();
        Dompet dompet = (Dompet) cbDompet.getSelectedItem();
        Kategori kategori = (Kategori) cbKategori.getSelectedItem();
        TugasLatar.jalankanTanpaHasil(this, () -> {
            LocalDate tanggal = Masukan.tanggal(tgl);
            long nominal = Masukan.rupiah(nom, false);
            periksaPilihan(dompet, kategori, pengeluaran);
            Transaksi baru = pengeluaran
                    ? new Pengeluaran(lama.getId(), tanggal, ket, nominal, dompet, kategori)
                    : new Pemasukan(lama.getId(), tanggal, ket, nominal, dompet);
            kontrol.ubahTransaksi(baru);
        }, () -> {
            kosongkanForm();
            muatUlang();
            info("Perubahan tersimpan.");
        });
    }

    private void hapus() {
        Transaksi t = terpilih;
        if (t == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Hapus transaksi \"" + t.getKeterangan() + "\"?\nSaldo dompet dan anggaran akan dikembalikan.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.hapusTransaksi(t.getId()), () -> {
            kosongkanForm();
            muatUlang();
            info("Transaksi dihapus.");
        });
    }

    private static void periksaPilihan(Dompet dompet, Kategori kategori, boolean perluKategori)
            throws DataTidakValidException {
        if (dompet == null) {
            throw new DataTidakValidException("Pilih dompet dulu. Buat dompet di tab Dompet bila belum ada.");
        }
        if (perluKategori && kategori == null) {
            throw new DataTidakValidException("Pilih kategori dulu. Buat kategori di tab Kategori bila belum ada.");
        }
    }
}
