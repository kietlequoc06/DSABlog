<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Trang chủ"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<main class="container py-4">
    <section class="py-4">
        <h1 class="display-6 fw-bold">Học cấu trúc dữ liệu và giải thuật</h1>
        <p class="lead text-body-secondary mb-0">
            Giải thích từng bước, kèm code và độ phức tạp.
        </p>
    </section>

    <h2 class="h4 mb-3">Bài viết mới nhất</h2>

    <c:choose>
        <c:when test="${empty latestPosts}">
            <div class="alert alert-info">Chưa có bài viết nào.</div>
        </c:when>
        <c:otherwise>
            <div class="row row-cols-1 row-cols-md-2 g-3">
                <c:forEach var="p" items="${latestPosts}">
                    <div class="col">
                        <div class="card h-100 shadow-sm post-card">
                            <div class="card-body">
                                <div class="d-flex flex-wrap gap-2 mb-2">
                                    <span class="badge text-bg-primary"><c:out value="${p.categoryName}"/></span>
                                    <c:if test="${not empty p.difficulty}">
                                        <span class="badge difficulty-${p.difficulty}">
                                            <c:choose>
                                                <c:when test="${p.difficulty == 'EASY'}">Dễ</c:when>
                                                <c:when test="${p.difficulty == 'MEDIUM'}">Trung bình</c:when>
                                                <c:otherwise>Khó</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </c:if>
                                </div>

                                <h3 class="h5 card-title">
                                    <a class="stretched-link text-decoration-none"
                                       href="<c:url value='/post'><c:param name='id' value='${p.id}'/></c:url>">
                                        <c:out value="${p.title}"/>
                                    </a>
                                </h3>

                                <c:if test="${not empty p.timeComplexity or not empty p.spaceComplexity}">
                                    <p class="mb-2 small">
                                        <c:if test="${not empty p.timeComplexity}">
                                            Thời gian: <code><c:out value="${p.timeComplexity}"/></code>
                                        </c:if>
                                        <c:if test="${not empty p.spaceComplexity}">
                                            &middot; Không gian: <code><c:out value="${p.spaceComplexity}"/></code>
                                        </c:if>
                                    </p>
                                </c:if>

                                <p class="card-text text-body-secondary small mb-0">
                                    <c:out value="${p.authorName}"/>
                                    &middot; <fmt:formatDate value="${p.createdAt}" pattern="dd/MM/yyyy"/>
                                    &middot; <c:out value="${p.viewCount}"/> lượt xem
                                </p>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>

            <div class="mt-4">
                <a class="btn btn-primary" href="<c:url value='/posts'/>">Xem tất cả bài viết</a>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
</body>
</html>
