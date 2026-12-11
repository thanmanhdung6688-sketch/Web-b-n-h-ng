<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="_layout.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<style>
    .form-card {
        background: #fff;
        border-radius: 12px;
        border: 1px solid #e5e7eb;
        margin-bottom: 20px;
        overflow: hidden;
    }

    .form-card-header {
        background: #1e3a5f;
        color: #fff;
        padding: 14px 20px;
        font-weight: 600;
    }

    .form-card-body {
        padding: 24px;
    }

    .form-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 20px;
    }

    .form-group label {
        display: block;
        font-size: 13px;
        color: #6b7280;
        margin-bottom: 6px;
    }

    .form-group label span {
        color: #ef4444;
    }

    .form-group input,
    .form-group select {
        width: 100%;
        box-sizing: border-box;
        padding: 10px 12px;
        border: 1px solid #d1d5db;
        border-radius: 8px;
        font-size: 14px;
        background: #fff;
    }

    .form-group input:focus,
    .form-group select:focus {
        outline: none;
        border-color: #2563eb;
        box-shadow: 0 0 0 3px rgba(37, 99, 235, .15);
    }

    .form-actions {
        display: flex;
        justify-content: flex-end;
        gap: 12px;
        margin-top: 8px;
    }

    .btn-cancel {
        background: #fff;
        border: 1px solid #d1d5db;
        padding: 10px 20px;
        border-radius: 8px;
        text-decoration: none;
        color: #374151;
    }

    .btn-submit {
        background: #2563eb;
        color: #fff;
        border: none;
        padding: 10px 24px;
        border-radius: 8px;
        cursor: pointer;
        font-weight: 500;
    }

    .btn-submit:hover {
        background: #1d4ed8;
    }

    .form-note {
        color: #9ca3af;
        font-size: 12px;
        margin-top: 6px;
    }

    .password-wrapper {
        position: relative;
    }

    .password-wrapper input {
        padding-right: 65px;
    }

    .toggle-password {
        position: absolute;
        right: 12px;
        top: 50%;
        transform: translateY(-50%);
        background: none;
        border: none;
        color: #2563eb;
        cursor: pointer;
        font-size: 12px;
    }

    @media (max-width: 768px) {
        .form-grid {
            grid-template-columns: 1fr;
        }
    }
</style>

<!-- Tiêu đề -->
<div class="section-heading">

    <div>

        <h2>
            ${empty nv ? 'Thêm nhân viên mới' : 'Cập nhật nhân viên'}
        </h2>

        <p class="muted">

            Quản lý hệ thống / Nhân viên /
            ${empty nv ? 'Thêm mới' : 'Chỉnh sửa'}

        </p>

    </div>

    <a href="${pageContext.request.contextPath}/employees"
       class="btn">

        ← Quay lại danh sách

    </a>

</div>

<form method="post"
      action="${pageContext.request.contextPath}/employee-form">

    <!-- Phân biệt thêm và sửa -->
    <input type="hidden"
           name="action"
           value="${empty nv ? 'insert' : 'update'}">

    <c:if test="${not empty nv}">

        <input type="hidden"
               name="id"
               value="${nv.id}">

    </c:if>

    <!-- Thông tin cá nhân -->
    <div class="form-card">

        <div class="form-card-header">
            1. THÔNG TIN CÁ NHÂN
        </div>

        <div class="form-card-body">

            <div class="form-grid">

                <!-- Mã nhân viên -->
                <c:if test="${not empty nv}">

                    <div class="form-group">

                        <label>Mã nhân viên</label>

                        <input type="text"
                               value="NV${nv.id < 10 ? '0' : ''}${nv.id}"
                               readonly
                               style="background:#f9fafb">

                    </div>

                </c:if>

                <!-- Họ tên -->
                <div class="form-group">

                    <label>
                        Họ và tên <span>*</span>
                    </label>

                    <input type="text"
                           name="hoTen"
                           value="<c:out value='${nv.hoTen}'/>"
                           required
                           placeholder="Nhập họ và tên nhân viên">

                </div>

                <!-- Ngày sinh -->
                <div class="form-group">

                    <label>
                        Ngày sinh <span>*</span>
                    </label>

                    <input type="date"
                           id="ngaySinh"
                           name="ngaySinh"
                           value="<c:out value='${nv.ngaySinh}'/>"
                           required>

                </div>

                <!-- Giới tính -->
                <div class="form-group">

                    <label>
                        Giới tính <span>*</span>
                    </label>

                    <select name="gioiTinh" required>

                        <option value="1"
                        ${empty nv or nv.gioiTinh == 1
                                ? 'selected' : ''}>
                            Nam
                        </option>

                        <option value="0"
                        ${not empty nv and nv.gioiTinh == 0
                                ? 'selected' : ''}>
                            Nữ
                        </option>

                    </select>

                </div>

                <!-- Số điện thoại -->
                <div class="form-group">

                    <label>
                        Số điện thoại <span>*</span>
                    </label>

                    <input type="tel"
                           name="sdt"
                           value="<c:out value='${nv.sdt}'/>"
                           pattern="0[0-9]{9}"
                           maxlength="10"
                           required
                           title="Số điện thoại gồm 10 số, bắt đầu bằng 0"
                           placeholder="Ví dụ: 0987654321">

                </div>

                <!-- Email -->
                <div class="form-group">

                    <label>
                        Email <span>*</span>
                    </label>

                    <input type="email"
                           name="email"
                           value="<c:out value='${nv.email}'/>"
                           required
                           placeholder="example@gmail.com">

                </div>

            </div>

        </div>

    </div>

    <!-- Thông tin tài khoản -->
    <div class="form-card">

        <div class="form-card-header">
            2. TÀI KHOẢN VÀ PHÂN QUYỀN
        </div>

        <div class="form-card-body">

            <div class="form-grid">

                <!-- Mật khẩu -->
                <div class="form-group">

                    <label>
                        Mật khẩu

                        <c:if test="${empty nv}">
                            <span>*</span>
                        </c:if>
                    </label>

                    <div class="password-wrapper">

                        <input type="password"
                               id="matKhau"
                               name="matKhau"
                               minlength="6"
                               autocomplete="new-password"
                        ${empty nv ? 'required' : ''}
                               placeholder="${empty nv
                                   ? 'Nhập mật khẩu'
                                   : 'Để trống nếu không thay đổi'}">

                        <button type="button"
                                class="toggle-password"
                                onclick="togglePassword(this)">
                            Hiện
                        </button>

                    </div>

                    <c:if test="${not empty nv}">
                        <div class="form-note">
                            Để trống nếu muốn giữ nguyên mật khẩu cũ.
                        </div>
                    </c:if>

                </div>

                <!-- Chức vụ -->
                <div class="form-group">

                    <label>
                        Chức vụ <span>*</span>
                    </label>

                    <input type="text"
                           name="chucVu"
                           value="<c:out value='${nv.chucVu}'/>"
                           required
                           placeholder="Ví dụ: Nhân viên bán hàng">

                </div>

                <!-- Vai trò -->
                <div class="form-group">

                    <label>
                        Vai trò <span>*</span>
                    </label>

                    <select name="vaiTro" required>

                        <option value="">-- Chọn vai trò --</option>

                        <option value="ADMIN"
                        ${nv.vaiTro == 'ADMIN' ? 'selected' : ''}>
                            Quản lý
                        </option>

                        <option value="STAFF"
                        ${empty nv or nv.vaiTro == 'STAFF'
                                ? 'selected' : ''}>
                            Nhân viên
                        </option>

                    </select>

                </div>

                <!-- Trạng thái -->
                <div class="form-group">

                    <label>
                        Trạng thái <span>*</span>
                    </label>

                    <select name="trangThai" required>

                        <option value="1"
                        ${empty nv or nv.trangThai == 1
                                ? 'selected' : ''}>
                            Đang hoạt động
                        </option>

                        <option value="0"
                        ${not empty nv and nv.trangThai == 0
                                ? 'selected' : ''}>
                            Ngừng hoạt động
                        </option>

                    </select>

                </div>

            </div>

        </div>

    </div>

    <!-- Nút lưu -->
    <div class="form-actions">

        <a href="${pageContext.request.contextPath}/employees"
           class="btn-cancel">

            Hủy bỏ

        </a>

        <button type="submit" class="btn-submit">

            ${empty nv
                    ? 'Xác nhận tạo nhân viên'
                    : 'Cập nhật nhân viên'}

        </button>

    </div>

</form>

<script>
    function togglePassword(button) {

        const password = document.getElementById("matKhau");

        if (password.type === "password") {
            password.type = "text";
            button.textContent = "Ẩn";
        } else {
            password.type = "password";
            button.textContent = "Hiện";
        }
    }

    const today = new Date();

    const maxDate =
        today.getFullYear() + "-" +
        String(today.getMonth() + 1).padStart(2, "0") + "-" +
        String(today.getDate()).padStart(2, "0");

    document.getElementById("ngaySinh").max = maxDate;
</script>

<%@ include file="_footer.jspf" %>
