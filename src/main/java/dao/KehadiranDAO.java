package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kehadiran;

public class KehadiranDAO {

    public List<Kehadiran> search(String q) throws SQLException {

        List<Kehadiran> out = new ArrayList<>();

        String sql =
            "SELECT k.id_kehadiran, k.id_pendaftaran, ps.nama AS nama_peserta, "
          + "kls.nama_kelas, k.pertemuan, k.tanggal, k.status, k.keterangan "
          + "FROM kehadiran k "
          + "INNER JOIN pendaftaran p ON k.id_pendaftaran = p.id_pendaftaran "
          + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
          + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
          + "WHERE ps.nama LIKE ? OR ps.nim LIKE ? OR kls.nama_kelas LIKE ? "
          + "OR k.status LIKE ? OR k.keterangan LIKE ? "
          + "ORDER BY k.tanggal DESC, k.id_kehadiran DESC";

        String like = "%" + (q == null ? "" : q.trim()) + "%";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 1; i <= 5; i++) {
                ps.setString(i, like);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Kehadiran x = new Kehadiran();

                    x.setIdKehadiran(rs.getInt("id_kehadiran"));
                    x.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                    x.setNamaPeserta(rs.getString("nama_peserta"));
                    x.setNamaKelas(rs.getString("nama_kelas"));
                    x.setPertemuan(rs.getInt("pertemuan"));
                    x.setTanggal(rs.getDate("tanggal"));
                    x.setStatus(rs.getString("status"));
                    x.setKeterangan(rs.getString("keterangan"));

                    out.add(x);
                }
            }
        }

        return out;
    }

    public void insert(Kehadiran x) throws SQLException {

        String sql =
            "INSERT INTO kehadiran(id_pendaftaran, pertemuan, tanggal, status, keterangan) "
          + "VALUES (?,?,?,?,?)";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, x.getIdPendaftaran());
            ps.setInt(2, x.getPertemuan());
            ps.setDate(3, x.getTanggal());
            ps.setString(4, x.getStatus());
            ps.setString(5, x.getKeterangan());

            ps.executeUpdate();
        }
    }

    public boolean update(Kehadiran x) throws SQLException {

        String sql =
            "UPDATE kehadiran SET id_pendaftaran=?, pertemuan=?, tanggal=?, "
          + "status=?, keterangan=? WHERE id_kehadiran=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, x.getIdPendaftaran());
            ps.setInt(2, x.getPertemuan());
            ps.setDate(3, x.getTanggal());
            ps.setString(4, x.getStatus());
            ps.setString(5, x.getKeterangan());
            ps.setInt(6, x.getIdKehadiran());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM kehadiran WHERE id_kehadiran=?")) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}