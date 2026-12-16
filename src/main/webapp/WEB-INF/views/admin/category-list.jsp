<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Quản lý danh mục"/>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <%@ include file="/WEB-INF/views/layout/head.jspf" %>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/layout/header.jspf" %>

        <main class="container py-4">
            <div class="mb-4">
                <h1 class="h3 fw-bold mb-1">Quản lý danh mục chủ đề</h1>
                <p class="text-body-secondary small mb-0">Thêm, sửa thông tin hoặc xóa danh mục (chỉ khi không còn bài viết).</p>
            </div>

            <div class="row g-4">
                <%-- Bảng danh sách danh mục --%>
                <div class="col-lg-7">
                    <div class="card shadow-sm border-0">
                        <div class="card-header bg-body-tertiary fw-semibold">
                            Danh sách danh mục hiện có
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th scope="col" style="width: 30%;">Tên danh mục</th>
                                        <th scope="col">Mô tả</th>
                                        <th scope="col" class="text-center" style="width: 15%;">Số bài</th>
                                        <th scope="col" class="text-end" style="width: 25%;">Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="cat" items="${categories}">
                                        <tr class="${not empty editingCategory and editingCategory.id == cat.id ? 'table-primary' : ''}">
                                            <td class="fw-semibold">
                                                <c:out value="${cat.name}"/>
                                            </td>
                                            <td class="small text-body-secondary">
                                                <c:out value="${cat.description}"/>
                                            </td>
                                            <td class="text-center">
                                                <span class="badge text-bg-light border"><c:out value="${cat.postCount}"/></span>
                                            </td>
                                            <td class="text-end">
                                                <div class="d-inline-flex gap-1">
                                                    <a href="<c:url value='/admin/category'><c:param name='editId' value='${cat.id}'/></c:url>"
                                                       class="btn btn-sm btn-outline-primary">Sửa</a>

                                                        <form method="post" action="<c:url value='/admin/category'/>" class="d-inline">
                                                        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                                        <input type="hidden" name="action" value="delete"/>
                                                        <input type="hidden" name="id" value="${cat.id}"/>
                                                        <button type="submit" class="btn btn-sm btn-outline-danger"
                                                                ${cat.postCount > 0 ? 'title="Không thể xóa khi còn bài viết"' : ''}
                                                                onclick="return confirm('Bạn có chắc muốn xóa danh mục này?');">
                                                            Xóa
                                                        </button>
                                                    </form>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <%-- Form thêm mới hoặc cập nhật danh mục --%>
                <div class="col-lg-5">
                    <div class="card shadow-sm border-0 sticky-top" style="top: 1rem;">
                        <div class="card-header bg-body-tertiary fw-semibold">
                            <c:out value="${not empty editingCategory ? 'Chỉnh sửa danh mục' : 'Thêm danh mục mới'}"/>
                        </div>
                        <div class="card-body p-3">
                            <form method="post" action="<c:url value='/admin/category'/>">
                                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                <input type="hidden" name="action" value="${not empty editingCategory ? 'update' : 'create'}"/>
                                <c:if test="${not empty editingCategory}">
                                    <input type="hidden" name="id" value="${editingCategory.id}"/>
                                </c:if>

                                <div class="mb-3">
                                    <label for="catName" class="form-label fw-semibold small">
                                        Tên danh mục <span class="text-danger">*</span>
                                    </label>
                                    <input type="text" class="form-control" id="catName" name="name"
                                           placeholder="Ví dụ: Hash Table" maxlength="50"
                                           value="<c:out value='${editingCategory.name}'/>" required autofocus>
                                    <div class="form-text">Tối đa 50 ký tự, không được trùng lặp.</div>
                                </div>

                                <div class="mb-3">
                                    <label for="catDesc" class="form-label fw-semibold small">Mô tả tóm tắt</label>
                                    <textarea class="form-control" id="catDesc" name="description" rows="3"
                                              placeholder="Mô tả nội dung của danh mục..." maxlength="250"><c:out value='${editingCategory.description}'/></textarea>
                                    <div class="form-text">Tối đa 250 ký tự.</div>
                                </div>

                                <div class="d-flex gap-2">
                                    <button type="submit" class="btn btn-primary btn-sm flex-grow-1">
                                        <c:out value="${not empty editingCategory ? 'Lưu thay đổi' : 'Thêm danh mục'}"/>
                                    </button>
                                    <c:if test="${not empty editingCategory}">
                                        <a href="<c:url value='/admin/category'/>" class="btn btn-outline-secondary btn-sm">
                                            Hủy sửa
                                        </a>
                                    </c:if>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </main>

        <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
    </body>
</html>
