package dao;
import exception.*;
import model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Sofwan
 */
public class KategoriDaoJdbc implements KategoriDao {

    @Override
    public List<Kategori> semua() throws DatabaseException {
        String sql = "SELECT id, nama FROM kategori ORDER BY nama";
        try (Connection c = KoneksiDatabase.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Kategori> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(new Kategori(rs.getLong("id"), rs.getString("nama")));
            }
            return hasil;
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca kategori", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data kategori di database tidak valid.", e);
        }
    }

    @Override
    public Kategori cariById(long id) throws DatabaseException, DataTidakDitemukanException {
        String sql = "SELECT id, nama FROM kategori WHERE id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataTidakDitemukanException("Kategori", id);
                }
                return new Kategori(rs.getLong("id"), rs.getString("nama"));
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca kategori", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data kategori di database tidak valid.", e);
        }
    }

    @Override
    public void simpan(Kategori kategori) throws AplikasiException {
        String sql = "INSERT INTO kategori (nama) VALUES (?)";
        try (Connection c = KoneksiDatabase.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kategori.getNama());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    kategori.setId(kunci.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("menyimpan kategori", e);
        }
    }

    @Override
    public void ubah(Kategori kategori) throws AplikasiException {
        String sql = "UPDATE kategori SET nama = ? WHERE id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kategori.getNama());
            ps.setLong(2, kategori.getId());
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Kategori", kategori.getId());
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("mengubah kategori", e);
        }
    }

    @Override
    public void hapus(long id) throws AplikasiException {
        String sql = "DELETE FROM kategori WHERE id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Kategori", id);
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("menghapus kategori", e);
        }
    }
}
