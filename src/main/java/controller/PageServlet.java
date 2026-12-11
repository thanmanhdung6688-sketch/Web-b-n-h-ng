package controller;


import dao.EmployeeDAO;
import dao.ProductDAO;
import dao.VariantDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(urlPatterns = {
        "/dashboard", "/pos", "/products", "/variants",
        "/employees", "/invoices", "/vouchers",
        "/product-form", "/variant-form", "/employee-form",
})
public class PageServlet extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final VariantDAO variantDAO = new VariantDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String page = req.getServletPath().substring(1); // products, variants, ...
        String action = req.getParameter("action");

        // ========== XÓA SẢN PHẨM ==========
        if ("products".equals(page) && "delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            productDAO.delete(id);
            resp.sendRedirect(req.getContextPath() + "/products");
            return;
        }

        // ========== XÓA BIẾN THỂ ==========
        if ("variants".equals(page) && "delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            String idSP = req.getParameter("idSanPham");
            variantDAO.deleteVariant(id);
            if (idSP != null && !idSP.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/variants?idSanPham=" + idSP);
            } else {
                resp.sendRedirect(req.getContextPath() + "/variants");
            }
            return;
        }
        // ========== XÓA NHÂN VIÊN ==========
        if ("employees".equals(page) && "delete".equals(action)) {
            int id = Integer.parseInt(req.getParameter("id"));
            employeeDAO.delete(id);

            resp.sendRedirect(req.getContextPath() + "/employees");
            return;
        }

// FORM THÊM / SỬA NHÂN VIÊN
        if ("employee-form".equals(page)) {

            if ("edit".equals(action)) {

                String idRaw = req.getParameter("id");

                if (idRaw == null || idRaw.isEmpty()) {
                    resp.sendError(400, "Thiếu ID nhân viên");
                    return;
                }

                int id = Integer.parseInt(idRaw);

                Map<String, Object> nv = employeeDAO.findById(id);

                if (nv == null) {
                    resp.sendError(404, "Không tìm thấy nhân viên");
                    return;
                }

                req.setAttribute("nv", nv);
            }

            req.getRequestDispatcher("/views/employee-form.jsp")
                    .forward(req, resp);

            return;
        }

        // ========== FORM THÊM / SỬA SẢN PHẨM ==========
        if ("product-form".equals(page)) {
            req.setAttribute("listThuongHieu", productDAO.getThuongHieu());
            req.setAttribute("listChatLieu", productDAO.getChatLieu());

            if ("edit".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                req.setAttribute("sp", productDAO.findById(id));
            } else {
                // Thêm mới → hiện mã tiếp theo
                req.setAttribute("nextMaSP", productDAO.getNextId());
            }

            req.getRequestDispatcher("/views/product-form.jsp").forward(req, resp);
            return;
        }
        // ========== FORM THÊM / SỬA BIẾN THỂ ==========
        if ("variant-form".equals(page)) {
            req.setAttribute("listSanPham", variantDAO.getSanPhamList());
            req.setAttribute("listMauSac", variantDAO.getMauSac());
            req.setAttribute("listKichThuoc", variantDAO.getKichThuoc());

            String idSP = req.getParameter("idSanPham");
            if (idSP != null && !idSP.isEmpty()) {
                req.setAttribute("idSanPham", idSP);
            }

            if ("edit".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                Map<String, Object> ct = variantDAO.findVariantById(id);
                req.setAttribute("ct", ct);
                if (ct != null) {
                    req.setAttribute("idSanPham", String.valueOf(ct.get("idSanPham")));
                }
            }
            req.getRequestDispatcher("/views/variant-form.jsp").forward(req, resp);
            return;
        }

        if ("products".equals(page)) {

            String keyword = req.getParameter("keyword");
            String thuongHieu = req.getParameter("thuongHieu");
            String chatLieu = req.getParameter("chatLieu");
            String trangThai = req.getParameter("trangThai");

            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(req.getParameter("page"));
            } catch (Exception ignored) {}
            int pageSize = 5;   // số sản phẩm mỗi trang

            int total = productDAO.countSearch(keyword, thuongHieu, chatLieu, trangThai);
            int totalPages = (int) Math.ceil(total / (double) pageSize);

            if (pageNum < 1) pageNum = 1;
            if (totalPages > 0 && pageNum > totalPages) pageNum = totalPages;

            req.setAttribute("products", productDAO.search(keyword, thuongHieu, chatLieu, trangThai, pageNum, pageSize));
            req.setAttribute("listThuongHieu", productDAO.getThuongHieu());
            req.setAttribute("listChatLieu", productDAO.getChatLieu());
            req.setAttribute("currentPage", pageNum);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("totalItems", total);
        }

        // ========== DANH SÁCH BIẾN THỂ ==========
        if ("variants".equals(page)) {
            String idSP = req.getParameter("idSanPham");
            String keyword = req.getParameter("keyword");
            String idMau = req.getParameter("mauSac");
            String idSize = req.getParameter("kichThuoc");

            Integer idSanPham = null;
            if (idSP != null && !idSP.isEmpty()) {
                idSanPham = Integer.parseInt(idSP);
                req.setAttribute("idSanPham", idSP);

                // Lấy tên sản phẩm
                for (Map<String, Object> sp : variantDAO.getSanPhamList()) {
                    if (((Number) sp.get("id")).intValue() == idSanPham) {
                        req.setAttribute("tenSanPham", sp.get("ten"));
                        break;
                    }
                }
            }

            int pageNum = 1;
            try {
                pageNum = Integer.parseInt(req.getParameter("page"));
            } catch (Exception ignored) {}
            int pageSize = 5;

            int total = variantDAO.countVariants(idSanPham, keyword, idMau, idSize);
            int totalPages = (int) Math.ceil(total / (double) pageSize);
            if (pageNum < 1) pageNum = 1;
            if (totalPages > 0 && pageNum > totalPages) pageNum = totalPages;

            req.setAttribute("variants", variantDAO.searchVariants(idSanPham, keyword, idMau, idSize, pageNum, pageSize));
            req.setAttribute("listMauSac", variantDAO.getMauSac());
            req.setAttribute("listKichThuoc", variantDAO.getKichThuoc());
            req.setAttribute("currentPage", pageNum);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("totalItems", total);
        }
        // ========== DANH SÁCH NHÂN VIÊN ==========
        if ("employees".equals(page)) {

            String keyword = req.getParameter("keyword");
            String vaiTro = req.getParameter("vaiTro");
            String trangThai = req.getParameter("trangThai");

            int pageNum = 1;

            try {
                pageNum = Integer.parseInt(req.getParameter("page"));
            } catch (Exception ignored) {}

            int pageSize = 5;

            int total = employeeDAO.countSearch(
                    keyword, vaiTro, trangThai);

            int totalPages = (int) Math.ceil(
                    total / (double) pageSize);

            if (pageNum < 1) pageNum = 1;

            if (totalPages > 0 && pageNum > totalPages) {
                pageNum = totalPages;
            }

            req.setAttribute("employees",
                    employeeDAO.search(
                            keyword, vaiTro, trangThai,
                            pageNum, pageSize));

            req.setAttribute("currentPage", pageNum);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("totalItems", total);

            req.setAttribute("keyword", keyword);
            req.setAttribute("vaiTro", vaiTro);
            req.setAttribute("trangThai", trangThai);
        }

        // Forward sang JSP tương ứng
        req.getRequestDispatcher("/views/" + page + ".jsp").forward(req, resp);
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String path = req.getServletPath();
        // ========== XÓA NHÂN VIÊN ==========
        if ("/employees".equals(path)
                && "delete".equals(req.getParameter("action"))) {

            try {

                int id = Integer.parseInt(req.getParameter("id"));

                if (id <= 0) {
                    resp.sendError(400, "ID không hợp lệ");
                    return;
                }

                employeeDAO.delete(id);

                resp.sendRedirect(
                        req.getContextPath() + "/employees"
                );

            } catch (NumberFormatException e) {

                resp.sendError(400, "ID nhân viên không hợp lệ");

            } catch (Exception e) {

                log("Lỗi xóa nhân viên", e);

                resp.sendError(
                        500,
                        "Không thể xóa nhân viên"
                );
            }

            return;
        }


        // ========== LƯU SẢN PHẨM ==========
        if ("/product-form".equals(path)) {
            String action = req.getParameter("action");
            String ten = req.getParameter("ten");
            int idThuongHieu = Integer.parseInt(req.getParameter("idThuongHieu"));
            int idChatLieu = Integer.parseInt(req.getParameter("idChatLieu"));

            if ("insert".equals(action)) {
                productDAO.insert(ten, idThuongHieu, idChatLieu);
            } else if ("update".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                productDAO.update(id, ten, idThuongHieu, idChatLieu);
            }
            resp.sendRedirect(req.getContextPath() + "/products");
            return;
        }

// ========== LƯU NHÂN VIÊN ==========
        if ("/employee-form".equals(path)) {

            req.setCharacterEncoding("UTF-8");

            String action = req.getParameter("action");

            String hoTen = req.getParameter("hoTen");
            String ngaySinh = req.getParameter("ngaySinh");
            String sdt = req.getParameter("sdt");
            String email = req.getParameter("email");
            String matKhau = req.getParameter("matKhau");
            String chucVu = req.getParameter("chucVu");
            String vaiTro = req.getParameter("vaiTro");

            if (hoTen == null || hoTen.trim().isEmpty()
                    || ngaySinh == null || ngaySinh.isEmpty()
                    || sdt == null || sdt.trim().isEmpty()
                    || email == null || email.trim().isEmpty()
                    || chucVu == null || chucVu.isEmpty()
                    || vaiTro == null || vaiTro.isEmpty()) {

                resp.sendError(400, "Vui lòng nhập đầy đủ thông tin nhân viên");
                return;
            }

            try {
                int gioiTinh = Integer.parseInt(
                        req.getParameter("gioiTinh"));

                int trangThai = Integer.parseInt(
                        req.getParameter("trangThai"));

                boolean success = false;

                if ("insert".equals(action)) {

                    if (matKhau == null || matKhau.trim().isEmpty()) {
                        resp.sendError(400, "Mật khẩu không được để trống");
                        return;
                    }

                    success = employeeDAO.insert(
                            hoTen.trim(),
                            ngaySinh,
                            sdt.trim(),
                            email.trim(),
                            gioiTinh,
                            matKhau,
                            chucVu,
                            vaiTro,
                            trangThai
                    );

                } else if ("update".equals(action)) {

                    String idRaw = req.getParameter("id");

                    if (idRaw == null || idRaw.isEmpty()) {
                        resp.sendError(400, "Thiếu ID nhân viên");
                        return;
                    }

                    int id = Integer.parseInt(idRaw);

                    success = employeeDAO.update(
                            id,
                            hoTen.trim(),
                            ngaySinh,
                            sdt.trim(),
                            email.trim(),
                            gioiTinh,
                            matKhau,
                            chucVu,
                            vaiTro,
                            trangThai
                    );

                } else {
                    resp.sendError(400, "Hành động không hợp lệ");
                    return;
                }

                if (success) {
                    resp.sendRedirect(
                            req.getContextPath() + "/employees?success=1");
                } else {
                    resp.sendError(500, "Không thể lưu nhân viên. Kiểm tra lỗi SQL Server.");
                }

            } catch (NumberFormatException e) {
                resp.sendError(400, "Giới tính, trạng thái hoặc ID không hợp lệ");
            }

            return;
        }


        // ========== LƯU BIẾN THỂ ==========
        if ("/variant-form".equals(path)) {
            String action = req.getParameter("action");
            int idSanPham = Integer.parseInt(req.getParameter("idSanPham"));
            int idMauSac = Integer.parseInt(req.getParameter("idMauSac"));
            int idKichThuoc = Integer.parseInt(req.getParameter("idKichThuoc"));
            double gia = Double.parseDouble(req.getParameter("gia"));
            int soLuong = Integer.parseInt(req.getParameter("soLuong"));
            String moTa = req.getParameter("moTa");

            if ("insert".equals(action)) {
                variantDAO.insertVariant(idSanPham, idMauSac, idKichThuoc, gia, soLuong, moTa);
            } else if ("update".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                variantDAO.updateVariant(id, idSanPham, idMauSac, idKichThuoc, gia, soLuong, moTa);
            }
            resp.sendRedirect(req.getContextPath() + "/variants?idSanPham=" + idSanPham);
            return;
        }

        // fallback
        resp.sendRedirect(req.getContextPath() + "/products");
    }
}