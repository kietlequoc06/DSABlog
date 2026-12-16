<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Thống kê hệ thống"/>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <%@ include file="/WEB-INF/views/layout/head.jspf" %>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/layout/header.jspf" %>

        <main class="container py-4">
            <div class="mb-4">
                <h1 class="h3 fw-bold mb-1">Thống kê hoạt động</h1>
                <p class="text-body-secondary small mb-0">Tổng quan số liệu bài viết, bình luận và tương tác.</p>
            </div>

            <%-- Hàng thẻ số liệu tổng quan --%>
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card shadow-sm border-0 bg-primary-subtle text-primary-emphasis">
                        <div class="card-body py-3">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <div class="small fw-semibold text-uppercase">Tổng số bài viết</div>
                                    <div class="display-6 fw-bold"><c:out value="${totalPosts}"/></div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card shadow-sm border-0 bg-success-subtle text-success-emphasis">
                        <div class="card-body py-3">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <div class="small fw-semibold text-uppercase">Tổng số bình luận</div>
                                    <div class="display-6 fw-bold"><c:out value="${totalComments}"/></div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card shadow-sm border-0 bg-info-subtle text-info-emphasis">
                        <div class="card-body py-3">
                            <div class="d-flex justify-content-between align-items-center">
                                <div>
                                    <div class="small fw-semibold text-uppercase">Người dùng đã đăng ký</div>
                                    <div class="display-6 fw-bold"><c:out value="${totalUsers}"/></div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row g-4">
                <%-- Bảng số bài viết theo danh mục --%>
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 h-100">
                        <div class="card-header bg-body-tertiary fw-semibold">
                            Phân bổ bài viết theo danh mục
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th scope="col">Tên danh mục</th>
                                        <th scope="col" class="text-end">Số lượng bài</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="c" items="${categories}">
                                        <tr>
                                            <td>
                                                <div class="fw-semibold"><c:out value="${c.name}"/></div>
                                                <div class="small text-body-secondary"><c:out value="${c.description}"/></div>
                                            </td>
                                            <td class="text-end">
                                                <span class="badge text-bg-primary fs-6"><c:out value="${c.postCount}"/></span>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <%-- Bảng top 5 bài viết nhiều lượt xem nhất --%>
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 h-100">
                        <div class="card-header bg-body-tertiary fw-semibold">
                            Top 5 bài viết được xem nhiều nhất
                        </div>
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light">
                                    <tr>
                                        <th scope="col">Tiêu đề</th>
                                        <th scope="col">Danh mục</th>
                                        <th scope="col" class="text-end">Lượt xem</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="p" items="${topPosts}">
                                        <tr>
                                            <td>
                                                <a href="<c:url value='/post'><c:param name='id' value='${p.id}'/></c:url>"
                                                   class="fw-semibold text-decoration-none" target="_blank">
                                                    <c:out value="${p.title}"/>
                                                </a>
                                                <div class="small text-body-secondary">
                                                    Tác giả: <c:out value="${p.authorName}"/>
                                                </div>
                                            </td>
                                            <td>
                                                <span class="badge text-bg-light border"><c:out value="${p.categoryName}"/></span>
                                            </td>
                                            <td class="text-end fw-bold">
                                                <fmt:formatNumber value="${p.viewCount}"/>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </main>

        <%@ include file="/WEB-INF/views/layout/footer.jspf" %>
    </body>
</html>
