package dao;
import exception.*;
import model.*;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;


/**
 *
 * @author Sofwan
 */
/**
 * DAO transaksi. Menyimpan, mengubah, dan menghapus transaksi selalu disertai pembaruan saldo
 * dompet dan pemakaian anggaran dalam SATU transaksi database (commit/rollback).
 */
public class TransaksiDaoJdbc implements TransaksiDao {

    private static final String SELECT_DASAR =
            "SELECT t.id, t.jenis, t.tanggal, t.keterangan, t.nominal, "
                    + "d.id AS d_id, d.nama AS d_nama, d.saldo AS d_saldo, "
                    + "k.id AS k_id, k.nama AS k_nama "
                    + "FROM transaksi t JOIN dompet d ON d.id = t.dompet_id "
                    + "LEFT JOIN kategori k ON k.id = t.kategori_id ";
    private static final String URUTAN = "ORDER BY t.tanggal DESC, t.id DESC";

    /** Pekerjaan yang dijalankan di dalam satu transaksi database. */
    @FunctionalInterface
    private interface Kerja {
        void jalankan(Connection c) throws SQLException, AplikasiException;
    }

    // ---------------------------------------------------------------- baca

    @Override
    public List<Transaksi> semua() throws DatabaseException {
        return query(SELECT_DASAR + URUTAN, null);
    }

    @Override
    public List<Transaksi> cari(String kataKunci) throws DatabaseException {
        if (kataKunci == null || kataKunci.isBlank()) {
            return semua();
        }
        return query(SELECT_DASAR + "WHERE t.keterangan LIKE ? " + URUTAN, "%" + kataKunci.trim() + "%");
    }

    @Override
    public Transaksi cariById(long id) throws DatabaseException, DataTidakDitemukanException {
        try (Connection c = KoneksiDatabase.buka()) {
            return muat(c, id);
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca transaksi", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data transaksi di database tidak valid.", e);
        }
    }

    private List<Transaksi> query(String sql, String parameter) throws DatabaseException {
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Transaksi> hasil = new ArrayList<>();
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca transaksi", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data transaksi di database tidak valid.", e);
        }
    }

    // ---------------------------------------------------------------- tulis (transaksional)

    @Override
    public void simpan(Transaksi transaksi) throws AplikasiException {
        dalamTransaksi("menyimpan transaksi", c -> {
            terapkan(c, transaksi);
            transaksi.setId(sisip(c, transaksi));
        });
    }

    @Override
    public void ubah(Transaksi baru) throws AplikasiException {
        dalamTransaksi("mengubah transaksi", c -> {
            Transaksi lama = muat(c, baru.getId());
            batalkan(c, lama);
            terapkan(c, baru);
            perbarui(c, baru);
        });
    }

    @Override
    public void hapus(long id) throws AplikasiException {
        dalamTransaksi("menghapus transaksi", c -> {
            batalkan(c, muat(c, id));
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id = ?")) {
                ps.setLong(1, id);
                ps.executeUpdate();
            }
        });
    }

    /** Menjalankan kerja dengan commit bila berhasil dan rollback bila ada kegagalan apa pun. */
    private void dalamTransaksi(String aksi, Kerja kerja) throws AplikasiException {
        try (Connection c = KoneksiDatabase.buka()) {
            c.setAutoCommit(false);
            try {
                kerja.jalankan(c);
                c.commit();
            } catch (SQLException | AplikasiException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException rollbackGagal) {
                    e.addSuppressed(rollbackGagal);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw DatabaseException.dari(aksi, e);
        }
    }

    /** Menerapkan efek transaksi ke saldo dompet dan (bila pengeluaran) ke anggaran. */
    private void terapkan(Connection c, Transaksi t) throws SQLException, AplikasiException {
        Dompet dompet = muatDompet(c, t.getDompet().getId());
        dompet.terapkan(t); // melempar SaldoTidakCukupException bila saldo kurang
        aturSaldo(c, dompet.getId(), dompet.getSaldo());

        Optional<Kategori> kategori = t.getKategoriTerkait();
        if (kategori.isPresent()) {
            Anggaran anggaran = muatAnggaran(c, kategori.get(), YearMonth.from(t.getTanggal()));
            if (anggaran != null) {
                anggaran.tambahPemakaian(t.getNominal()); // melempar AnggaranTerlampauiException
                try (PreparedStatement ps = c.prepareStatement("UPDATE anggaran SET terpakai = ? WHERE id = ?")) {
                    ps.setLong(1, anggaran.getTerpakai());
                    ps.setLong(2, anggaran.getId());
                    ps.executeUpdate();
                }
            }
        }
    }

    /**
     * Membalik efek transaksi lama. Bila anggaran baru dibuat setelah transaksi itu dicatat,
     * pemakaian dijaga agar tidak turun di bawah nol.
     */
    private void batalkan(Connection c, Transaksi lama) throws SQLException, AplikasiException {
        Dompet dompet = muatDompet(c, lama.getDompet().getId());
        long saldoBaru = dompet.getSaldo() - lama.hitungDampakSaldo();
        if (saldoBaru < 0) {
            throw new DataTidakValidException("Transaksi ini tidak dapat diubah atau dihapus karena saldo dompet "
                    + dompet.getNama() + " akan menjadi negatif.");
        }
        aturSaldo(c, dompet.getId(), saldoBaru);

        Optional<Kategori> kategori = lama.getKategoriTerkait();
        if (kategori.isPresent()) {
            String sql = "UPDATE anggaran SET terpakai = GREATEST(terpakai - ?, 0) "
                    + "WHERE kategori_id = ? AND bulan = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, lama.getNominal());
                ps.setLong(2, kategori.get().getId());
                ps.setString(3, YearMonth.from(lama.getTanggal()).toString());
                ps.executeUpdate();
            }
        }
    }

    // ---------------------------------------------------------------- SQL pendukung

    private long sisip(Connection c, Transaksi t) throws SQLException {
        String sql = "INSERT INTO transaksi (jenis, tanggal, keterangan, nominal, dompet_id, kategori_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, t);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (!kunci.next()) {
                    throw new SQLException("ID transaksi baru tidak dikembalikan database.");
                }
                return kunci.getLong(1);
            }
        }
    }

    private void perbarui(Connection c, Transaksi t) throws SQLException {
        String sql = "UPDATE transaksi SET jenis = ?, tanggal = ?, keterangan = ?, nominal = ?, "
                + "dompet_id = ?, kategori_id = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, t);
            ps.setLong(7, t.getId());
            ps.executeUpdate();
        }
    }

    private void isiParameter(PreparedStatement ps, Transaksi t) throws SQLException {
        ps.setString(1, t.getJenis().toUpperCase(Locale.ROOT));
        ps.setDate(2, Date.valueOf(t.getTanggal()));
        ps.setString(3, t.getKeterangan());
        ps.setLong(4, t.getNominal());
        ps.setLong(5, t.getDompet().getId());
        Optional<Kategori> kategori = t.getKategoriTerkait();
        if (kategori.isPresent()) {
            ps.setLong(6, kategori.get().getId());
        } else {
            ps.setNull(6, Types.BIGINT);
        }
    }

    private void aturSaldo(Connection c, long dompetId, long saldo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE dompet SET saldo = ? WHERE id = ?")) {
            ps.setLong(1, saldo);
            ps.setLong(2, dompetId);
            ps.executeUpdate();
        }
    }

    /** Membaca dompet dan mengunci barisnya sampai transaksi selesai. */
    private Dompet muatDompet(Connection c, long id)
            throws SQLException, DataTidakValidException, DataTidakDitemukanException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id, nama, saldo FROM dompet WHERE id = ? FOR UPDATE")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataTidakDitemukanException("Dompet", id);
                }
                return new Dompet(rs.getLong("id"), rs.getString("nama"), rs.getLong("saldo"));
            }
        }
    }

    /** Membaca anggaran (dan mengunci barisnya); null bila kategori itu belum punya anggaran bulan tersebut. */
    private Anggaran muatAnggaran(Connection c, Kategori kategori, YearMonth bulan)
            throws SQLException, DataTidakValidException {
        String sql = "SELECT id, batas, terpakai FROM anggaran WHERE kategori_id = ? AND bulan = ? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, kategori.getId());
            ps.setString(2, bulan.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Anggaran(rs.getLong("id"), kategori, bulan, rs.getLong("batas"), rs.getLong("terpakai"));
            }
        }
    }

    private Transaksi muat(Connection c, long id)
            throws SQLException, DataTidakValidException, DataTidakDitemukanException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_DASAR + "WHERE t.id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataTidakDitemukanException("Transaksi", id);
                }
                return petakan(rs);
            }
        }
    }

    /** Membuat objek Pengeluaran atau Pemasukan dari satu baris, sesuai kolom jenis. */
    private static Transaksi petakan(ResultSet rs) throws SQLException, DataTidakValidException {
        Dompet dompet = new Dompet(rs.getLong("d_id"), rs.getString("d_nama"), rs.getLong("d_saldo"));
        long id = rs.getLong("id");
        LocalDate tanggal = rs.getDate("tanggal").toLocalDate();
        String keterangan = rs.getString("keterangan");
        long nominal = rs.getLong("nominal");
        if ("PENGELUARAN".equals(rs.getString("jenis"))) {
            Kategori kategori = new Kategori(rs.getLong("k_id"), rs.getString("k_nama"));
            return new Pengeluaran(id, tanggal, keterangan, nominal, dompet, kategori);
        }
        return new Pemasukan(id, tanggal, keterangan, nominal, dompet);
    }
}
