package dao;
import exception.*;
import model.Dompet;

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
public class DompetDaoJdbc implements DompetDao {

    @Override
    public List<Dompet> semua() throws DatabaseException {
        String sql = "SELECT id, nama, saldo FROM dompet ORDER BY nama";
        try (Connection c = KoneksiDatabase.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Dompet> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca dompet", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data dompet di database tidak valid.", e);
        }
    }

    @Override
    public Dompet cariById(long id) throws DatabaseException, DataTidakDitemukanException {
        String sql = "SELECT id, nama, saldo FROM dompet WHERE id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DataTidakDitemukanException("Dompet", id);
                }
                return petakan(rs);
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("membaca dompet", e);
        } catch (DataTidakValidException e) {
            throw new DatabaseException("Data dompet di database tidak valid.", e);
        }
    }

    @Override
    public void simpan(Dompet dompet) throws AplikasiException {
        String sql = "INSERT INTO dompet (nama, saldo) VALUES (?, ?)";
        try (Connection c = KoneksiDatabase.buka();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dompet.getNama());
            ps.setLong(2, dompet.getSaldo());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    dompet.setId(kunci.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("menyimpan dompet", e);
        }
    }

    /** Hanya mengubah nama. Saldo tidak disentuh agar tetap sesuai riwayat transaksi. */
    @Override
    public void ubah(Dompet dompet) throws AplikasiException {
        String sql = "UPDATE dompet SET nama = ? WHERE id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, dompet.getNama());
            ps.setLong(2, dompet.getId());
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Dompet", dompet.getId());
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("mengubah dompet", e);
        }
    }

    @Override
    public void hapus(long id) throws AplikasiException {
        String sql = "DELETE FROM dompet WHERE id = ?";
        try (Connection c = KoneksiDatabase.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DataTidakDitemukanException("Dompet", id);
            }
        } catch (SQLException e) {
            throw DatabaseException.dari("menghapus dompet", e);
        }
    }

    private static Dompet petakan(ResultSet rs) throws SQLException, DataTidakValidException {
        return new Dompet(rs.getLong("id"), rs.getString("nama"), rs.getLong("saldo"));
    }
}
