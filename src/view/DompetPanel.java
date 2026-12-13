package view;

import controller.KeuanganController;
import model.Dompet;
import util.FormatRupiah;
import util.Masukan;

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

/** Halaman untuk mengelola dompet (Tunai, Bank, E-Wallet, dst.). */
public class DompetPanel extends PanelDasar {

    private final JTextField tfNama = new JTextField(18);
    private final JTextField tfSaldoAwal = new JTextField("0", 12);
    private final JButton btnTambah = tombol("Tambah", e -> tambah());
    private final JButton btnUbah = tombol("Ubah Nama", e -> ubahNama());
    private final JButton btnHapus = tombol("Hapus", e -> hapus());

    private final TabelModel<Dompet> model = new TabelModel<>(
            new String[]{"ID", "Nama", "Saldo"},
            List.<Function<Dompet, Object>>of(
                    Dompet::getId,
                    Dompet::getNama,
                    d -> FormatRupiah.format(d.getSaldo())));
    private final JTable tabel = new JTable(model);
    private Dompet terpilih;

    public DompetPanel(KeuanganController kontrol) {
        super(kontrol);
        JPanel form = formBaru();
        tambahPasangan(form, 0, 0, "Nama dompet", tfNama);
        tambahPasangan(form, 0, 1, "Saldo awal (Rp)", tfSaldoAwal);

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
                tfSaldoAwal.setText(Long.toString(terpilih.getSaldo()));
            }
            aturTombol();
        });
        ratakanKanan(tabel, 2);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        aturTombol();
    }

    @Override
    public void muatUlang() {
        TugasLatar.muat(this, kontrol::daftarDompet, daftar -> {
            model.setData(daftar);
            terpilih = null;
            aturTombol();
            info(daftar.size() + " dompet.");
        });
    }

    private void aturTombol() {
        boolean ada = terpilih != null;
        btnTambah.setEnabled(!ada);
        btnUbah.setEnabled(ada);
        btnHapus.setEnabled(ada);
        tfSaldoAwal.setEnabled(!ada); // saldo hanya berubah lewat transaksi
    }

    private void kosongkanForm() {
        tabel.clearSelection();
        terpilih = null;
        tfNama.setText("");
        tfSaldoAwal.setText("0");
        aturTombol();
    }

    private void tambah() {
        String nama = tfNama.getText();
        String saldo = tfSaldoAwal.getText();
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.buatDompet(nama, Masukan.rupiah(saldo, true)), () -> {
            kosongkanForm();
            muatUlang();
            info("Dompet ditambahkan.");
        });
    }

    private void ubahNama() {
        Dompet d = terpilih;
        String nama = tfNama.getText();
        if (d == null) {
            return;
        }
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.ubahNamaDompet(d, nama), () -> {
            kosongkanForm();
            muatUlang();
            info("Nama dompet diubah.");
        });
    }

    private void hapus() {
        Dompet d = terpilih;
        if (d == null) {
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus dompet \"" + d.getNama() + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        TugasLatar.jalankanTanpaHasil(this, () -> kontrol.hapusDompet(d.getId()), () -> {
            kosongkanForm();
            muatUlang();
            info("Dompet dihapus.");
        });
    }
}
