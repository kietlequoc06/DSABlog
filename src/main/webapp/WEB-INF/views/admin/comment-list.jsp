<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Quản lý bình luận"/>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <%@ include file="/WEB-INF/views/layout/head.jspf" %>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/layout/header.jspf" %>

        <main class="container py-4">
            <div class="mb-4">
                <h1 class="h3 fw-bold mb-1">Quản lý bình luận</h1>
                <p class="text-body-secondary small mb-0">
                    Ẩn bình luận không phù hợp khỏi trang công khai, hoặc hiện lại bình luận đã ẩn.
                </p>
            </div>

            <c:choose>
                <c:when test="${empty comments}">
                    <div class="alert alert-info text-center py-4">
                        Chưa có bình luận nào trên hệ thống.
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="card shadow-sm border-0">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0 comment-table">
                                <colgroup>
                                    <col style="width: 30%;">
                                    <col style="width: 10%;">
                                    <col style="width: 30%;">
                                    <col style="width: 8%;">
                                    <col style="width: 12%;">
                                    <col style="width: 10%;">
                                </colgroup>
                                <thead class="table-light">
                                    <tr>
                                        <th scope="col">Bài viết</th>
                                        <th scope="col">Người gửi</th>
                                        <th scope="col">Nội dung</th>
                                        <th scope="col">Trạng thái</th>
                                        <th scope="col">Ngày gửi</th>
                                        <th scope="col" class="text-end" style="min-width: 150px;">Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="cmt" items="${comments}">
                                        <tr class="${cmt.hidden ? 'table-secondary' : ''}">
                                            <td>
                                                <a href="<c:url value='/post'><c:param name='id' value='${cmt.postId}'/></c:url>#comments-section"
                                                   class="fw-semibold text-decoration-none" target="_blank">
                                                    <c:out value="${cmt.postTitle}"/>
                                                </a>
                                            </td>
                                            <td class="small"><c:out value="${cmt.userName}"/></td>
                                            <td class="small text-start">
                                                <div class="comment-content">
                                                    <c:out value="${cmt.content}"/>
                                                </div>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${cmt.hidden}">
                                                        <span class="badge bg-secondary">Đã ẩn</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-success">Công khai</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="small text-body-secondary">
                                                <fmt:formatDate value="${cmt.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                            </td>
                                            <td class="text-end">
                                                <div class="d-inline-flex gap-1">
                                                    <c:choose>
                                                        <c:when test="${cmt.hidden}">
                                                            <form method="post" action="<c:url value='/comment/unhide'/>" class="d-inline">
                                                                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                                                <input type="hidden" name="commentId" value="${cmt.id}"/>
                                                                <input type="hidden" name="postId" value="${cmt.postId}"/>
                                                                <input type="hidden" name="redirect" value="admin"/>
                                                                <button type="submit" class="btn btn-sm btn-outline-success"
                                                                        title="Hiển thị lại bình luận">Hiện</button>
                                                            </form>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <form method="post" action="<c:url value='/comment/hide'/>" class="d-inline">
                                                                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                                                <input type="hidden" name="commentId" value="${cmt.id}"/>
                                                                <input type="hidden" name="postId" value="${cmt.postId}"/>
                                                                <input type="hidden" name="redirect" value="admin"/>
                                                                <button type="submit" class="btn btn-sm btn-outline-warning"
                                                                        title="Ẩn bình luận khỏi người xem công khai"
                                                                        onclick="return confirm('Bạn có chắc muốn ẩn bình luận này?');">Ẩn</button>
                                                            </form>
                                                        </c:otherwise>
                                                    </c:choose>
                                                    <form method="post" action="<c:url value='/comment/delete'/>" class="d-inline">
                                                        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                                        <input type="hidden" name="commentId" value="${cmt.id}"/>
                                                        <input type="hidden" name="postId" value="${cmt.postId}"/>
                                                        <input type="hidden" name="redirect" value="admin"/>
                                                        <button type="submit" class="btn btn-sm btn-outline-danger"
                                                                title="Xóa vĩnh viễn bình luận"
                                                                onclick="return confirm('Bạn có chắc chắn muốn xóa vĩnh viễn bình luận này?');">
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
