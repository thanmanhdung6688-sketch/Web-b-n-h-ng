<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="_layout.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<style>
    .filter-panel {
        background: #fff;
        border-radius: 12px;
        border: 1px solid #e5e7eb;
        margin-bottom: 20px;
        overflow: hidden;
    }

    .filter-header {
        background: #1e3a5f;
        color: #fff;
        padding: 12px 20px;
        font-weight: 600;
    }

    .filter-body {
        padding: 20px;
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 16px;
    }

    .filter-body label {
        font-size: 13px;
        color: #6b7280;
        margin-bottom: 6px;
        display: block;
    }

    .filter-body input,
    .filter-body select {
        width: 100%;
        box-sizing: border-box;
        padding: 9px 12px;
        border: 1px solid #d1d5db;
        border-radius: 8px;
        background: #fff;
        font-size: 13px;
    }

    .filter-body input:focus,
    .filter-body select:focus {
        outline: none;
        border-color: #2563eb;
        box-shadow: 0 0 0 3px rgba(37, 99, 235, .1);
    }

    .filter-actions {
        grid-column: 1/-1;
        display: flex;
        justify-content: flex-end;
        gap: 10px;
    }

    .btn-outline {
        background: #fff;
        border: 1px solid #d1d5db;
        padding: 8px 16px;
        border-radius: 8px;
        cursor: pointer;
        text-decoration: none;
        color: #374151;
        font-size: 13px;
    }

    .btn-filter {
        background: #2563eb;
        color: #fff;
        border: none;
        padding: 8px 16px;
        border-radius: 8px;
        cursor: pointer;
    }

    .table-card {
        background: #fff;
        border-radius: 12px;
        border: 1px solid #e5e7eb;
        overflow: hidden;
    }

    .table-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px 20px;
        border-bottom: 1px solid #e5e7eb;
    }

    .table-header h3 {
        margin: 0;
        font-size: 16px;
        color: #1e293b;
    }

    .btn-add {
        background: #2563eb;
        color: #fff !important;
        padding: 8px 16px;
        border-radius: 8px;
        text-decoration: none;
        font-size: 13px;
    }

    .employee-table-wrap {
        overflow-x: auto;
    }

    .employee-table {
        width: 100%;
        border-collapse: collapse;
        white-space: nowrap;
    }

    .employee-table thead {
        background: #f8fafc;
        color: #64748b;
    }

    .employee-table th,
    .employee-table td {
        padding: 12px 16px;
        text-align: left;
        font-size: 13px;
    }

    .employee-table tbody tr {
        border-bottom: 1px solid #f3f4f6;
    }

    .employee-table tbody tr:hover {
        background: #f0f7ff;
    }

    .badge-active {
        background: #dcfce7;
        color: #16a34a;
        padding: 4px 10px;
        border-radius: 20px;
        font-size: 12px;
        font-weight: 600;
    }

    .badge-inactive {
        background: #fee2e2;
        color: #dc2626;
        padding: 4px 10px;
        border-radius: 20px;
        font-size: 12px;
        font-weight: 600;
    }

    .role-admin {
        background: #dbeafe;
        color: #1d4ed8;
        padding: 4px 10px;
        border-radius: 20px;
        font-size: 12px;
    }

    .role-staff {
        background: #f1f5f9;
        color: #475569;
        padding: 4px 10px;
        border-radius: 20px;
        font-size: 12px;
    }

    .employee-code {
        color: #2563eb;
        font-weight: 600;
    }

    .action-links a {
        margin-right: 12px;
        text-decoration: none;
        font-size: 13px;
        color: #2563eb;
    }

    .action-links a:hover {
        text-decoration: underline;
    }

    .action-links .delete-link {
        color: #dc2626;
    }

    .pagination-bar {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px 20px;
    }

    .pagination {
        display: flex;
        align-items: center;
        gap: 6px;
    }

    .page-btn {
        min-width: 34px;
        height: 34px;
        display: flex;
        align-items: center;
        justify-content: center;
        border: 1px solid #d1d5db;
        border-radius: 8px;
        text-decoration: none;
        color: #374151;
        font-size: 13px;
    }

    .page-btn.active {
        background: #2563eb;
        border-color: #2563eb;
        color: #fff;
    }

    .page-btn.disabled {
        color: #c0c4cc;
        border-color: #e5e7eb;
        cursor: not-allowed;
    }

    .alert-success {
        background: #dcfce7;
        color: #15803d;
        border: 1px solid #bbf7d0;
        border-radius: 8px;
        padding: 12px 16px;
        margin-bottom: 16px;
        font-size: 14px;
    }

    @media (max-width: 768px) {
        .filter-body {
            grid-template-columns: 1fr;
        }
    }
</style>

<!-- Tiêu đề -->
<div class="section-heading">
    <div>
        <h2>Danh sách nhân viên</h2>
        <p class="muted">
            Quản lý hệ thống / Nhân viên
        </p>
    </div>
</div>

<!-- Thông báo -->
<c:if test="${param.success == '1'}">
    <div class="alert-success" id="successMessage">
        ✓ Lưu thông tin nhân viên thành công!
    </div>
</c:if>

<!-- Bộ lọc tìm kiếm -->
<div class="filter-panel">

    <div class="filter-header">
        ▼ Bộ lọc tìm kiếm
    </div>

    <form method="get"
          action="${pageContext.request.contextPath}/employees">

        <div class="filter-body">

            <!-- Tìm kiếm -->
            <div>
                <label>Tìm kiếm</label>

                <input type="text"
                       name="keyword"
                       value="<c:out value='${param.keyword}'/>"
                       placeholder="Tên, email, số điện thoại...">
            </div>

            <!-- Vai trò -->
            <div>
                <label>Vai trò</label>

                <select name="vaiTro">
                    <option value="">Tất cả</option>

                    <option value="ADMIN"
                    ${param.vaiTro == 'ADMIN' ? 'selected' : ''}>
                        Quản lý
                    </option>

                    <option value="STAFF"
                    ${param.vaiTro == 'STAFF' ? 'selected' : ''}>
                        Nhân viên
                    </option>
                </select>
            </div>

            <!-- Trạng thái -->
            <div>
                <label>Trạng thái</label>

                <select name="trangThai">
                    <option value="">Tất cả</option>

                    <option value="1"
                    ${param.trangThai == '1' ? 'selected' : ''}>
                        Đang hoạt động
                    </option>

                    <option value="0"
                    ${param.trangThai == '0' ? 'selected' : ''}>
                        Ngừng hoạt động
                    </option>
                </select>
            </div>

            <!-- Nút bộ lọc -->
            <div class="filter-actions">

                <a href="${pageContext.request.contextPath}/employees"
                   class="btn-outline">
                    Đặt lại
                </a>

                <button type="submit" class="btn-filter">
                    Lọc dữ liệu
                </button>

            </div>
        </div>
    </form>
</div>

<!-- Danh sách nhân viên -->
<div class="table-card">

    <div class="table-header">

        <h3>Danh sách nhân viên hệ thống</h3>

        <a href="${pageContext.request.contextPath}/employee-form"
           class="btn-add">
            ＋ Thêm nhân viên mới
        </a>

    </div>

    <div class="employee-table-wrap">

        <table class="employee-table">

            <thead>
            <tr>
                <th>STT</th>
                <th>Mã NV</th>
                <th>Họ và tên</th>
                <th>Số điện thoại</th>
                <th>Email</th>
                <th>Chức vụ</th>
                <th>Vai trò</th>
                <th>Trạng thái</th>
                <th>Hành động</th>
            </tr>
            </thead>

            <tbody>

            <c:choose>

                <c:when test="${empty employees}">

                    <tr>
                        <td colspan="9"
                            style="text-align:center;
                                   padding:40px;
                                   color:#9ca3af">

                            Không tìm thấy nhân viên nào.

                        </td>
                    </tr>

                </c:when>

                <c:otherwise>

                    <c:forEach items="${employees}"
                               var="nv"
                               varStatus="loop">

                        <tr>

                            <td>
                                    ${(currentPage - 1) * 5 + loop.index + 1}
                            </td>

                            <td class="employee-code">
                                NV${nv.id < 10 ? '0' : ''}${nv.id}
                            </td>

                            <td>
                                <strong>
                                    <c:out value="${nv.hoTen}"/>
                                </strong>
                            </td>

                            <td>
                                <c:out value="${nv.sdt}"/>
                            </td>

                            <td>
                                <c:out value="${nv.email}"/>
                            </td>

                            <td>
                                <c:out value="${nv.chucVu}"/>
                            </td>

                            <!-- Vai trò -->
                            <td>

                                <c:choose>

                                    <c:when test="${nv.vaiTro == 'ADMIN'}">

                                        <span class="role-admin">
                                            Quản lý
                                        </span>

                                    </c:when>

                                    <c:otherwise>

                                        <span class="role-staff">
                                            <c:out value="${nv.vaiTro == 'STAFF'
                                                ? 'Nhân viên' : nv.vaiTro}"/>
                                        </span>

                                    </c:otherwise>

                                </c:choose>

                            </td>

                            <!-- Trạng thái -->
                            <td>

                                <c:choose>

                                    <c:when test="${nv.trangThai == 1}">

                                        <span class="badge-active">
                                            Đang hoạt động
                                        </span>

                                    </c:when>

                                    <c:otherwise>

                                        <span class="badge-inactive">
                                            Ngừng hoạt động
                                        </span>

                                    </c:otherwise>

                                </c:choose>

                            </td>

                            <!-- Hành động -->
                            <td class="action-links">

                                <c:url var="editUrl"
                                       value="/employee-form">

                                    <c:param name="action" value="edit"/>
                                    <c:param name="id" value="${nv.id}"/>

                                </c:url>

                                <a href="${editUrl}">
                                    Sửa
                                </a>

                                <form method="post"
                                      action="${pageContext.request.contextPath}/employees"
                                      style="display:inline"
                                      onsubmit="return confirm('Bạn có chắc chắn muốn xóa nhân viên này?')">

                                    <input type="hidden"
                                           name="action"
                                           value="delete">

                                    <input type="hidden"
                                           name="id"
                                           value="${nv.id}">

                                    <button type="submit"
                                            style="border:none;
                                                   background:none;
                                                   color:#dc2626;
                                                   cursor:pointer;
                                                   padding:0;
                                                   font-size:13px">
                                        Xóa
                                    </button>

                                </form>

                            </td>

                        </tr>

                    </c:forEach>

                </c:otherwise>

            </c:choose>

            </tbody>

        </table>

    </div>

</div>

<!-- Phân trang -->
<div class="pagination-bar">

    <div style="color:#6b7280;font-size:13px;min-width:140px">

        Tổng số:
        <strong>${totalItems}</strong>
        nhân viên

    </div>

    <c:if test="${totalPages > 1}">

        <div class="pagination">

            <!-- Trang trước -->
            <c:choose>

                <c:when test="${currentPage > 1}">

                    <c:url var="prevUrl" value="/employees">
                        <c:param name="page" value="${currentPage - 1}"/>
                        <c:param name="keyword" value="${param.keyword}"/>
                        <c:param name="vaiTro" value="${param.vaiTro}"/>
                        <c:param name="trangThai" value="${param.trangThai}"/>
                    </c:url>

                    <a href="${prevUrl}" class="page-btn">
                        ‹
                    </a>

                </c:when>

                <c:otherwise>
                    <span class="page-btn disabled">‹</span>
                </c:otherwise>

            </c:choose>

            <!-- Số trang -->
            <c:forEach begin="1" end="${totalPages}" var="i">

                <c:url var="pageUrl" value="/employees">
                    <c:param name="page" value="${i}"/>
                    <c:param name="keyword" value="${param.keyword}"/>
                    <c:param name="vaiTro" value="${param.vaiTro}"/>
                    <c:param name="trangThai" value="${param.trangThai}"/>
                </c:url>

                <a href="${pageUrl}"
                   class="page-btn ${i == currentPage ? 'active' : ''}">

                        ${i}

                </a>

            </c:forEach>

            <!-- Trang sau -->
            <c:choose>

                <c:when test="${currentPage < totalPages}">

                    <c:url var="nextUrl" value="/employees">
                        <c:param name="page" value="${currentPage + 1}"/>
                        <c:param name="keyword" value="${param.keyword}"/>
                        <c:param name="vaiTro" value="${param.vaiTro}"/>
                        <c:param name="trangThai" value="${param.trangThai}"/>
                    </c:url>

                    <a href="${nextUrl}" class="page-btn">
                        ›
                    </a>

                </c:when>

                <c:otherwise>
                    <span class="page-btn disabled">›</span>
                </c:otherwise>

            </c:choose>

        </div>

    </c:if>

    <div style="min-width:140px"></div>

</div>

<script>
    setTimeout(function () {
        const message = document.getElementById("successMessage");

        if (message) {
            message.remove();
        }
    }, 4000);
</script>

<%@ include file="_footer.jspf" %>