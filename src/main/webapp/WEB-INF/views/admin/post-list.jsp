<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Quản lý bài viết"/>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <%@ include file="/WEB-INF/views/layout/head.jspf" %>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/layout/header.jspf" %>

        <main class="container py-4">
            <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
                <div>
                    <h1 class="h3 fw-bold mb-1">Quản lý bài viết</h1>
                    <p class="text-body-secondary small mb-0">
                        <c:choose>
                            <c:when test="${sessionScope.loggedUser.admin}">
                                Xem và quản lý tất cả bài viết trên hệ thống.
                            </c:when>
                            <c:otherwise>
                                Danh sách các bài viết do bạn biên soạn.
                            </c:otherwise>
                        </c:choose>
                    </p>
                </div>
                <div>
                    <a href="<c:url value='/admin/posts/new'/>" class="btn btn-primary">
                        + Viết bài mới
                    </a>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty posts}">
                    <div class="alert alert-info text-center py-4">
                        Chưa có bài viết nào. Hãy bấm <strong>+ Viết bài mới</strong> để bắt đầu.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="card shadow-sm border-0">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th scope="col" style="width: 35%;">Tiêu đề</th>
                                        <th scope="col">Danh mục</th>
                                        <th scope="col">Độ khó</th>
                                            <c:if test="${sessionScope.loggedUser.admin}">
                                            <th scope="col">Tác giả</th>
                                            </c:if>
                                        <th scope="col">Trạng thái</th>
                                        <th scope="col" class="text-end">Lượt xem</th>
                                        <th scope="col">Ngày tạo</th>
                                        <th scope="col" class="text-end" style="min-width: 150px;">Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="p" items="${posts}">
                                        <tr>
                                            <td>
                                                <a href="<c:url value='/post'><c:param name='id' value='${p.id}'/></c:url>"
                                                   class="fw-semibold text-decoration-none" target="_blank" title="Xem trước bài viết">
                                                    <c:out value="${p.title}"/>
                                                </a>
                                            </td>
                                            <td>
                                                <span class="badge text-bg-light border"><c:out value="${p.categoryName}"/></span>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${p.difficulty == 'EASY'}">
                                                        <span class="badge difficulty-EASY">Dễ</span>
                                                    </c:when>
                                                    <c:when test="${p.difficulty == 'MEDIUM'}">
                                                        <span class="badge difficulty-MEDIUM">Trung bình</span>
                                                    </c:when>
                                                    <c:when test="${p.difficulty == 'HARD'}">
                                                        <span class="badge difficulty-HARD">Khó</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-body-secondary small">Lý thuyết</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <c:if test="${sessionScope.loggedUser.admin}">
                                                <td class="small"><c:out value="${p.authorName}"/></td>
                                            </c:if>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${p.hidden}">
                                                        <span class="badge bg-secondary">Đã ẩn</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-success">Công khai</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-end small"><fmt:formatNumber value="${p.viewCount}"/></td>
                                            <td class="small text-body-secondary">
                                                <fmt:formatDate value="${p.createdAt}" pattern="dd/MM/yyyy"/>
                                            </td>
                                            <td class="text-end">
                                                <div class="d-inline-flex gap-1">
                                                    <a href="<c:url value='/admin/posts/edit'><c:param name='id' value='${p.id}'/></c:url>"
                                                       class="btn btn-sm btn-outline-primary">Sửa</a>

                                                        <form method="post" action="<c:url value='/admin/posts/toggle-hidden'/>" class="d-inline">
                                                        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                                        <input type="hidden" name="id" value="${p.id}"/>
                                                        <c:choose>
                                                            <c:when test="${p.hidden}">
                                                                <button type="submit" class="btn btn-sm btn-outline-success"
                                                                        title="Hiển thị lại bài viết">Hiện</button>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <button type="submit" class="btn btn-sm btn-outline-warning"
                                                                        title="Ẩn bài viết khỏi người xem công khai"
                                                                        onclick="return confirm('Bạn có chắc muốn ẩn bài viết này?');">Ẩn</button>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </form>

                                                    <form method="post" action="<c:url value='/admin/posts/delete'/>" class="d-inline">
                                                        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                                        <input type="hidden" name="id" value="${p.id}"/>
                                                        <button type="submit" class="btn btn-sm btn-outline-danger"
                                                                title="Xóa vĩnh viễn bài viết"
                                                                onclick="return confirm('Bạn có chắc chắn muốn xóa bài viết này không? Hành động này sẽ xóa cả các bình luận liên quan và không thể hoàn tác.');">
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
                </c:otherwise>
            </c:choose>
        </main>

        <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
    </body>
</html>
