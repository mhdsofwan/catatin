package view;

import controller.KeuanganController;
import export.EksporCsv;
import export.EksporStrategy;
import export.EksporTxt;
import util.Masukan;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;

/**
 *
 * @author Sofwan
 */

/** Halaman laporan bulanan: tampilkan di layar dan ekspor ke berkas dengan format pilihan. */
public class LaporanPanel extends PanelDasar {

    private final JTextField tfBulan = new JTextField(YearMonth.now().toString(), 8);
    private final JComboBox<EksporStrategy> cbFormat =
            new JComboBox<>(new EksporStrategy[]{new EksporCsv(), new EksporTxt()});
    private final JTextArea area = new JTextArea();

    public LaporanPanel(KeuanganController kontrol) {
        super(kontrol);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel bilah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bilah.add(new JLabel("Bulan (yyyy-MM):"));
        bilah.add(tfBulan);
        bilah.add(tombol("Tampilkan", e -> muatUlang()));
        bilah.add(new JLabel("   Format ekspor:"));
        bilah.add(cbFormat);
        bilah.add(tombol("Ekspor ke Berkas...", e -> ekspor()));
        tfBulan.addActionListener(e -> muatUlang());

        add(bilah, BorderLayout.NORTH);
        add(new JScrollPane(area), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    @Override
    public void muatUlang() {
        String teks = tfBulan.getText();
        TugasLatar.muat(this, () -> {
            YearMonth bulan = Masukan.bulan(teks);
            return kontrol.laporanBulanan(bulan).ringkasan() + "\n\n" + kontrol.laporanPerKategori(bulan).ringkasan();
        }, hasil -> {
            area.setText(hasil);
            area.setCaretPosition(0);
            info("Laporan ditampilkan.");
        });
    }

    private void ekspor() {
        String teks = tfBulan.getText();
        EksporStrategy strategi = (EksporStrategy) cbFormat.getSelectedItem();
        if (strategi == null) {
            return;
        }
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan Laporan");
        pemilih.setFileFilter(new FileNameExtensionFilter(strategi.getNama(), strategi.getEkstensi()));
        pemilih.setSelectedFile(new File("laporan-" + teks.trim() + "." + strategi.getEkstensi()));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File berkas = pemilih.getSelectedFile();
        if (!berkas.getName().toLowerCase().endsWith("." + strategi.getEkstensi())) {
            berkas = new File(berkas.getParentFile(), berkas.getName() + "." + strategi.getEkstensi());
        }
        Path tujuan = berkas.toPath();
        if (Files.exists(tujuan)) {
            int jawab = JOptionPane.showConfirmDialog(this, "Berkas " + berkas.getName() + " sudah ada. Timpa?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (jawab != JOptionPane.YES_OPTION) {
                return;
            }
        }
        TugasLatar.jalankanTanpaHasil(this,
                () -> kontrol.eksporLaporan(Masukan.bulan(teks), strategi, tujuan),
                () -> info("Laporan diekspor ke " + tujuan));
    }
}
