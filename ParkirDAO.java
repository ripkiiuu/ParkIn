import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ParkirDAO {

    public String pesanError = "";

    public int simpanMasuk(Kendaraan k) {
        String sql = "INSERT INTO parkir (plat_nomor, jenis, waktu_masuk, status) VALUES (?, ?, ?, 'AKTIF')";

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, k.getPlat());
            ps.setString(2, k.getJenis());
            ps.setTimestamp(3, Timestamp.valueOf(k.getWaktuMasuk()));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return -1;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return -1;
        }
    }

    public boolean cekPlatAktif(String plat) {
        String sql = "SELECT COUNT(*) FROM parkir WHERE plat_nomor = ? AND status = 'AKTIF'";

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, plat);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    public List<Object[]> getAktif() {
        String sql = "SELECT id, plat_nomor, jenis, waktu_masuk FROM parkir WHERE status = 'AKTIF' ORDER BY id";
        List<Object[]> daftar = new ArrayList<>();

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] baris = {
                    rs.getInt("id"),
                    rs.getString("plat_nomor"),
                    rs.getString("jenis"),
                    rs.getTimestamp("waktu_masuk").toLocalDateTime()
                };
                daftar.add(baris);
            }
            return daftar;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    public boolean prosesKeluar(int id, LocalDateTime waktuKeluar, boolean karcisHilang, int biaya) {
        String sql = "UPDATE parkir SET waktu_keluar = ?, karcis_hilang = ?, biaya = ?, status = 'SELESAI' WHERE id = ?";

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(waktuKeluar));
            ps.setBoolean(2, karcisHilang);
            ps.setInt(3, biaya);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    public List<Object[]> getRiwayat() {
        String sql = "SELECT id, plat_nomor, jenis, waktu_masuk, waktu_keluar, karcis_hilang, biaya "
                   + "FROM parkir WHERE status = 'SELESAI' ORDER BY id DESC";
        List<Object[]> daftar = new ArrayList<>();

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] baris = {
                    rs.getInt("id"),
                    rs.getString("plat_nomor"),
                    rs.getString("jenis"),
                    rs.getTimestamp("waktu_masuk").toLocalDateTime(),
                    rs.getTimestamp("waktu_keluar").toLocalDateTime(),
                    rs.getBoolean("karcis_hilang"),
                    rs.getInt("biaya")
                };
                daftar.add(baris);
            }
            return daftar;

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return null;
        }
    }

    public int getLastId() {
        String sql = "SELECT COALESCE(MAX(id), 0) FROM parkir";

        try (Connection c = DatabaseHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);

        } catch (SQLException e) {
            pesanError = e.getMessage();
            return 0;
        }
    }
}
