package export;

import exception.EksporException;
import laporan.Laporan;
import model.Transaksi;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;

/**
 *
 * @author Sofwan
 */
/** Strategi ekspor ke teks biasa: ringkasan laporan diikuti rincian transaksi. */
public class EksporTxt implements EksporStrategy {

    @Override
    public String getNama() {
        return "Teks (.txt)";
    }

    @Override
    public String getEkstensi() {
        return "txt";
    }

    @Override
    public void tulis(YearMonth bulan, List<Transaksi> transaksi, List<Laporan> laporan, Path tujuan)
            throws EksporException {
        try (BufferedWriter w = Files.newBufferedWriter(tujuan, StandardCharsets.UTF_8)) {
            w.write("LAPORAN KEUANGAN " + bulan);
            w.newLine();
            w.write("=".repeat(60));
            w.newLine();
            for (Laporan l : laporan) {
                w.newLine();
                w.write(l.ringkasan());
                w.newLine();
            }
            w.newLine();
            w.write("RINCIAN TRANSAKSI");
            w.newLine();
            w.write("-".repeat(60));
            w.newLine();
            if (transaksi.isEmpty()) {
                w.write("(tidak ada transaksi pada bulan ini)");
                w.newLine();
            }
            for (Transaksi t : transaksi) {
                w.write(t.toString());
                w.newLine();
            }
        } catch (IOException e) {
            throw new EksporException("Gagal menulis berkas " + tujuan.getFileName()
                    + ". Pastikan lokasinya dapat ditulis dan berkas tidak sedang dibuka di aplikasi lain.", e);
        }
    }

    @Override
    public String toString() {
        return getNama();
    }
}
