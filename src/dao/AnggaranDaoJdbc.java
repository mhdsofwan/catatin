package dao;
import exception.*;
import model.Anggaran;
import model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
/**
 *
 * @author Sofwan
 */
public class AnggaranDaoJdbc implements AnggaranDao {

    private static final String SELECT_DASAR =
            "SELECT a.id, a.bulan, a.batas, a.terpakai, k.id AS k_id, k.nama AS k_nama "
                    + "FROM anggaran a JOIN kategori k ON k.id = a.kategori_id ";

    @Override
    public List<Anggaran> semua() throws DatabaseException {
        String sql = SELECT_DASAR + "ORDER BY a.bulan DESC, k.nama";
        try (Connection c = KoneksiDatabase.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Anggaran> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca anggaran", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data anggaran di database tidak valid.", e);
        }
    }

    @Override
    public Anggaran cariById(long id) throws DatabaseException, DataTidakDitemukanException {
        String sql = SELECT_DASAR + "WHERE a.id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataTidakDitemukanException("Anggaran", id);
                }
                return petakan(rs);
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca anggaran", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data anggaran di database tidak valid.", e);
        }
    }

    @Override
    public Optional<Anggaran> cari(Kategori kategori, YearMonth bulan) throws DatabaseException {
        String sql = SELECT_DASAR + "WHERE a.kategori_id = ? AND a.bulan = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, kategori.getId());
            ps.setString(2, bulan.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(petakan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca anggaran", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data anggaran di database tidak valid.", e);
        }
    }

    @Override
    public void simpan(Anggaran anggaran) throws AplikasiException {
        String sql = "INSERT INTO anggaran (kategori_id, bulan, batas, terpakai) VALUES (?, ?, ?, ?)";
        try (Connection c = KoneksiDatabase.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, anggaran.getKategori().getId());
            ps.setString(2, anggaran.getBulan().toString());
            ps.setLong(3, anggaran.getBatas());
            ps.setLong(4, anggaran.getTerpakai());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    anggaran.setId(kunci.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("menyimpan anggaran", e);
        }
    }

    /** Hanya mengubah batas. Nilai terpakai dikelola oleh TransaksiDao. */
    @Override
    public void ubah(Anggaran anggaran) throws AplikasiException {
        String sql = "UPDATE anggaran SET batas = ? WHERE id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, anggaran.getBatas());
            ps.setLong(2, anggaran.getId());
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Anggaran", anggaran.getId());
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("mengubah anggaran", e);
        }
    }

    @Override
    public void hapus(long id) throws AplikasiException {
        String sql = "DELETE FROM anggaran WHERE id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Anggaran", id);
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("menghapus anggaran", e);
        }
    }

    private static Anggaran petakan(ResultSet rs) throws SQLException, DataTidakValidException {
        Kategori kategori = new Kategori(rs.getLong("k_id"), rs.getString("k_nama"));
        return new Anggaran(rs.getLong("id"), kategori, YearMonth.parse(rs.getString("bulan")),
                rs.getLong("batas"), rs.getLong("terpakai"));
    }
}
