import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MahasiswaDAO {

    public void tambah(Mahasiswa m) throws SQLException {
        ubahData("INSERT", m.getNim(),
                "INSERT INTO mahasiswa (nim, nama, prodi) VALUES (?, ?, ?)",
                m.getNim(), m.getNama(), m.getProdi());
    }

    public List<Mahasiswa> ambilSemua() throws SQLException {
        String sql = "SELECT nim, nama, prodi FROM mahasiswa ORDER BY nim";
        List<Mahasiswa> daftar = new ArrayList<>();

        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Mahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("prodi")));
            }
        }
        return daftar;
    }

    public void ubah(Mahasiswa m) throws SQLException {
        ubahData("UPDATE", m.getNim(),
                "UPDATE mahasiswa SET nama = ?, prodi = ? WHERE nim = ?",
                m.getNama(), m.getProdi(), m.getNim());
    }

    public void hapus(String nim) throws SQLException {
        ubahData("DELETE", nim,
                "DELETE FROM mahasiswa WHERE nim = ?", nim);
    }

    // Transaksi: perubahan data dan log harus berhasil keduanya
    private void ubahData(String aksi, String nim, String sql, String... nilai)
            throws SQLException {
        String sqlLog = "INSERT INTO log_aktivitas (aksi, nim) VALUES (?, ?)";

        try (Connection c = Koneksi.buka()) {
            c.setAutoCommit(false);

            try (PreparedStatement ps = c.prepareStatement(sql);
                 PreparedStatement log = c.prepareStatement(sqlLog)) {

                for (int i = 0; i < nilai.length; i++) {
                    ps.setString(i + 1, nilai[i]);
                }
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("NIM tidak ditemukan");
                }

                log.setString(1, aksi);
                log.setString(2, nim);
                log.executeUpdate();

                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}