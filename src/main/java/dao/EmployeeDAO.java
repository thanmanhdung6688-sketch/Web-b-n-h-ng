
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeeDAO {

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=du_an;encrypt=true;trustServerCertificate=true";

    private static final String USER = "sa";
    private static final String PASS = "123456";

    private Connection getConn() throws Exception {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // LẤY NHÂN VIÊN THEO ID
    public Map<String, Object> findById(int id) {
        String sql = """
            SELECT id, ho_ten, ngay_sinh, so_dien_thoai,
                   email, gioi_tinh, mat_khau,
                   chuc_vu, vai_tro, trang_thai
            FROM nhan_vien
            WHERE id = ?
            """;

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> nv = new HashMap<>();

                    nv.put("id", rs.getInt("id"));
                    nv.put("hoTen", rs.getString("ho_ten"));
                    nv.put("ngaySinh", rs.getDate("ngay_sinh"));
                    nv.put("sdt", rs.getString("so_dien_thoai"));
                    nv.put("email", rs.getString("email"));
                    nv.put("gioiTinh", rs.getInt("gioi_tinh"));
                    nv.put("matKhau", rs.getString("mat_khau"));
                    nv.put("chucVu", rs.getString("chuc_vu"));
                    nv.put("vaiTro", rs.getString("vai_tro"));
                    nv.put("trangThai", rs.getInt("trang_thai"));

                    return nv;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // THÊM NHÂN VIÊN
    public boolean insert(
            String hoTen,
            String ngaySinh,
            String sdt,
            String email,
            int gioiTinh,
            String matKhau,
            String chucVu,
            String vaiTro,
            int trangThai) {

        String sql = """
            INSERT INTO nhan_vien
            (ho_ten, ngay_sinh, so_dien_thoai, email,
             gioi_tinh, mat_khau, chuc_vu, vai_tro,
             tao_luc, tao_boi, trang_thai)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, GETDATE(), 1, ?)
            """;

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, hoTen);
            ps.setDate(2, Date.valueOf(ngaySinh));
            ps.setString(3, sdt);
            ps.setString(4, email);
            ps.setInt(5, gioiTinh);
            ps.setString(6, matKhau);
            ps.setString(7, chucVu);
            ps.setString(8, vaiTro);
            ps.setInt(9, trangThai);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // CẬP NHẬT NHÂN VIÊN
    public boolean update(
            int id,
            String hoTen,
            String ngaySinh,
            String sdt,
            String email,
            int gioiTinh,
            String matKhau,
            String chucVu,
            String vaiTro,
            int trangThai) {

        String sql = """
            UPDATE nhan_vien SET
                ho_ten = ?,
                ngay_sinh = ?,
                so_dien_thoai = ?,
                email = ?,
                gioi_tinh = ?,
                mat_khau = CASE
                    WHEN ? IS NULL OR ? = ''
                    THEN mat_khau ELSE ? END,
                chuc_vu = ?,
                vai_tro = ?,
                cap_nhat_luc = GETDATE(),
                cap_nhat_boi = 1,
                trang_thai = ?
            WHERE id = ?
            """;

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, hoTen);
            ps.setDate(2, Date.valueOf(ngaySinh));
            ps.setString(3, sdt);
            ps.setString(4, email);
            ps.setInt(5, gioiTinh);

            ps.setString(6, matKhau);
            ps.setString(7, matKhau);
            ps.setString(8, matKhau);

            ps.setString(9, chucVu);
            ps.setString(10, vaiTro);
            ps.setInt(11, trangThai);
            ps.setInt(12, id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // XÓA MỀM: CHUYỂN TRẠNG THÁI THÀNH 0
    public boolean delete(int id) {
        String sql = """
            UPDATE nhan_vien
            SET trang_thai = 0,
                cap_nhat_luc = GETDATE(),
                cap_nhat_boi = 1
            WHERE id = ?
            """;

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ĐIỀU KIỆN TÌM KIẾM
    private String buildWhere(
            String keyword, String vaiTro, String trangThai) {

        return """
            WHERE (
                ? IS NULL OR ? = ''
                OR ho_ten LIKE ?
                OR email LIKE ?
                OR so_dien_thoai LIKE ?
            )
            AND (? IS NULL OR ? = '' OR vai_tro = ?)
            AND (? IS NULL OR ? = '' OR trang_thai = ?)
            """;
    }

    private void setSearchParams(
            PreparedStatement ps,
            String keyword,
            String vaiTro,
            String trangThai) throws SQLException {

        String k = keyword == null ? "" : keyword.trim();
        String v = vaiTro == null ? "" : vaiTro.trim();
        String t = trangThai == null ? "" : trangThai.trim();

        ps.setString(1, k);
        ps.setString(2, k);
        ps.setString(3, "%" + k + "%");
        ps.setString(4, "%" + k + "%");
        ps.setString(5, "%" + k + "%");

        ps.setString(6, v);
        ps.setString(7, v);
        ps.setString(8, v);

        ps.setString(9, t);
        ps.setString(10, t);
        ps.setString(11, t);
    }

    // ĐẾM SỐ NHÂN VIÊN
    public int countSearch(
            String keyword, String vaiTro, String trangThai) {

        String sql = """
            SELECT COUNT(*)
            FROM nhan_vien
            """ + buildWhere(keyword, vaiTro, trangThai);

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            setSearchParams(ps, keyword, vaiTro, trangThai);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // TÌM KIẾM VÀ PHÂN TRANG
    public List<Map<String, Object>> search(
            String keyword,
            String vaiTro,
            String trangThai,
            int page,
            int pageSize) {

        List<Map<String, Object>> list = new ArrayList<>();

        String sql = """
            SELECT id, ho_ten, so_dien_thoai, email,
                   chuc_vu, vai_tro, trang_thai
            FROM nhan_vien
            """ + buildWhere(keyword, vaiTro, trangThai) + """
            ORDER BY id DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            setSearchParams(ps, keyword, vaiTro, trangThai);

            ps.setInt(12, (page - 1) * pageSize);
            ps.setInt(13, pageSize);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> nv = new HashMap<>();

                    nv.put("id", rs.getInt("id"));
                    nv.put("hoTen", rs.getString("ho_ten"));
                    nv.put("sdt", rs.getString("so_dien_thoai"));
                    nv.put("email", rs.getString("email"));
                    nv.put("chucVu", rs.getString("chuc_vu"));
                    nv.put("vaiTro", rs.getString("vai_tro"));
                    nv.put("trangThai", rs.getInt("trang_thai"));

                    list.add(nv);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
