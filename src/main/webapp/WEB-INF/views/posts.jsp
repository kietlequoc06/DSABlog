<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Danh sách bài viết"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<main class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
        <h1 class="h3 fw-bold mb-0">Tất cả bài viết</h1>
        <span class="text-body-secondary small">Tìm thấy <strong><c:out value="${totalPosts}"/></strong> bài viết</span>
    </div>

    <%-- Form tìm kiếm và lọc --%>
    <div class="card mb-4 bg-light-subtle shadow-sm border-0">
        <div class="card-body">
            <form method="get" action="<c:url value='/posts'/>" class="row g-3 align-items-end">
                <div class="col-md-5">
                    <label for="searchQuery" class="form-label small fw-semibold">Tìm kiếm theo tiêu đề</label>
                    <input type="text" class="form-control" id="searchQuery" name="q"
                           placeholder="Nhập từ khóa..." value="<c:out value='${keyword}'/>">
                </div>
                <div class="col-md-3">
                    <label for="filterCategory" class="form-label small fw-semibold">Danh mục</label>
                    <select class="form-select" id="filterCategory" name="category">
                        <option value="">-- Tất cả danh mục --</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}" ${cat.id == selectedCategory ? 'selected' : ''}>
                                <c:out value="${cat.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label for="filterDifficulty" class="form-label small fw-semibold">Độ khó</label>
                    <select class="form-select" id="filterDifficulty" name="difficulty">
                        <option value="">-- Tất cả --</option>
                        <option value="EASY" ${selectedDifficulty == 'EASY' ? 'selected' : ''}>Dễ</option>
                        <option value="MEDIUM" ${selectedDifficulty == 'MEDIUM' ? 'selected' : ''}>Trung bình</option>
                        <option value="HARD" ${selectedDifficulty == 'HARD' ? 'selected' : ''}>Khó</option>
                    </select>
                </div>
                <div class="col-md-2 d-flex gap-2">
                    <button type="submit" class="btn btn-primary flex-grow-1">Lọc</button>
                    <a href="<c:url value='/posts'/>" class="btn btn-outline-secondary">Đặt lại</a>
                </div>
            </form>
        </div>
    </div>

    <%-- Danh sách bài viết --%>
    <c:choose>
        <c:when test="${empty posts}">
            <div class="alert alert-info py-4 text-center">
                <p class="mb-0">Không tìm thấy bài viết nào phù hợp với bộ lọc.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row row-cols-1 row-cols-md-2 g-3">
                <c:forEach var="p" items="${posts}">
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

                                <h2 class="h5 card-title">
                                    <a class="stretched-link text-decoration-none"
                                       href="<c:url value='/post'><c:param name='id' value='${p.id}'/></c:url>">
                                        <c:out value="${p.title}"/>
                                    </a>
                                </h2>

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

            <%-- Phân trang (giữ nguyên tham số lọc) --%>
            <c:if test="${totalPages > 1}">
                <nav class="mt-4" aria-label="Phân trang bài viết">
                    <ul class="pagination justify-content-center">
                        <%-- Trang trước --%>
                        <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                            <c:url var="prevUrl" value="/posts">
                                <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                                <c:if test="${not empty selectedCategory}"><c:param name="category" value="${selectedCategory}"/></c:if>
                                <c:if test="${not empty selectedDifficulty}"><c:param name="difficulty" value="${selectedDifficulty}"/></c:if>
                                <c:param name="page" value="${currentPage - 1}"/>
                            </c:url>
                            <a class="page-link" href="${prevUrl}" aria-label="Trang trước">&laquo; Trước</a>
                        </li>

                        <%-- Các trang --%>
                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <c:url var="pageItemUrl" value="/posts">
                                <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                                <c:if test="${not empty selectedCategory}"><c:param name="category" value="${selectedCategory}"/></c:if>
                                <c:if test="${not empty selectedDifficulty}"><c:param name="difficulty" value="${selectedDifficulty}"/></c:if>
                                <c:param name="page" value="${i}"/>
                            </c:url>
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="${pageItemUrl}">${i}</a>
                            </li>
                        </c:forEach>

                        <%-- Trang sau --%>
                        <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                            <c:url var="nextUrl" value="/posts">
                                <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                                <c:if test="${not empty selectedCategory}"><c:param name="category" value="${selectedCategory}"/></c:if>
                                <c:if test="${not empty selectedDifficulty}"><c:param name="difficulty" value="${selectedDifficulty}"/></c:if>
                                <c:param name="page" value="${currentPage + 1}"/>
                            </c:url>
                            <a class="page-link" href="${nextUrl}" aria-label="Trang sau">Sau &raquo;</a>
                        </li>
                    </ul>
                </nav>
            </c:if>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
</body>
</html>
