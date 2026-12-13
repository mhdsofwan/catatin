package export;

import exception.EksporException;
import laporan.Laporan;
import model.Kategori;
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
/** Strategi ekspor ke CSV (satu baris per transaksi) yang dapat dibuka di Excel atau spreadsheet lain. */
public class EksporCsv implements EksporStrategy {

    @Override
    public String getNama() {
        return "CSV (.csv)";
    }

    @Override
    public String getEkstensi() {
        return "csv";
    }

    @Override
    public void tulis(YearMonth bulan, List<Transaksi> transaksi, List<Laporan> laporan, Path tujuan)
            throws EksporException {
        try (BufferedWriter w = Files.newBufferedWriter(tujuan, StandardCharsets.UTF_8)) {
            w.write('﻿'); // penanda UTF-8 agar Excel membaca huruf dengan benar
            w.write("tanggal,jenis,kategori,dompet,keterangan,nominal,dampak_saldo");
            w.newLine();
            for (Transaksi t : transaksi) {
                String kategori = t.getKategoriTerkait().map(Kategori::getNama).orElse("");
                w.write(String.join(",",
                        t.getTanggal().toString(),
                        t.getJenis(),
                        escape(kategori),
                        escape(t.getDompet().getNama()),
                        escape(t.getKeterangan()),
                        Long.toString(t.getNominal()),
                        Long.toString(t.hitungDampakSaldo())));
                w.newLine();
            }
        } catch (IOException e) {
            throw new EksporException("Gagal menulis berkas " + tujuan.getFileName()
                    + ". Pastikan lokasinya dapat ditulis dan berkas tidak sedang dibuka di aplikasi lain.", e);
        }
    }

    /** Membungkus teks dengan tanda kutip bila mengandung koma, kutip, atau baris baru. */
    static String escape(String teks) {
        if (teks.contains(",") || teks.contains("\"") || teks.contains("\n") || teks.contains("\r")) {
            return "\"" + teks.replace("\"", "\"\"") + "\"";
        }
        return teks;
    }

    @Override
    public String toString() {
        return getNama();
    }
}
