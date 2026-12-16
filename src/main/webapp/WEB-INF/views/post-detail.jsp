<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${post.title}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/highlight.js@11.11.1/styles/github.min.css">
</head>
<body>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<main class="container py-4">
    <div class="row justify-content-center">
        <div class="col-lg-9">
            <%-- Điều hướng quay lại --%>
            <div class="mb-3">
                <a href="<c:url value='/posts'/>" class="text-decoration-none text-body-secondary small">
                    &larr; Quay lại danh sách bài viết
                </a>
            </div>

            <%-- Thông tin đầu bài --%>
            <article class="border-bottom pb-4 mb-4">
                <div class="d-flex flex-wrap gap-2 mb-2">
                    <span class="badge text-bg-primary"><c:out value="${post.categoryName}"/></span>
                    <c:if test="${not empty post.difficulty}">
                        <span class="badge difficulty-${post.difficulty}">
                            <c:choose>
                                <c:when test="${post.difficulty == 'EASY'}">Dễ</c:when>
                                <c:when test="${post.difficulty == 'MEDIUM'}">Trung bình</c:when>
                                <c:otherwise>Khó</c:otherwise>
                            </c:choose>
                        </span>
                    </c:if>
                </div>

                <h1 class="display-6 fw-bold mb-3"><c:out value="${post.title}"/></h1>

                <div class="text-body-secondary small d-flex flex-wrap gap-3 align-items-center mb-3">
                    <span>Tác giả: <strong><c:out value="${post.authorName}"/></strong></span>
                    <span>&middot;</span>
                    <span>Ngày đăng: <fmt:formatDate value="${post.createdAt}" pattern="dd/MM/yyyy"/></span>
                    <span>&middot;</span>
                    <span><c:out value="${post.viewCount}"/> lượt xem</span>
                </div>

                <c:if test="${not empty post.timeComplexity or not empty post.spaceComplexity}">
                    <div class="p-3 bg-light rounded mb-3 small">
                        <div class="row g-2">
                            <c:if test="${not empty post.timeComplexity}">
                                <div class="col-sm-6">
                                    <span class="text-secondary">Độ phức tạp thời gian:</span>
                                    <code><c:out value="${post.timeComplexity}"/></code>
                                </div>
                            </c:if>
                            <c:if test="${not empty post.spaceComplexity}">
                                <div class="col-sm-6">
                                    <span class="text-secondary">Độ phức tạp không gian:</span>
                                    <code><c:out value="${post.spaceComplexity}"/></code>
                                </div>
                            </c:if>
                        </div>
                    </div>
                </c:if>

                <%-- Link đề bài gốc: chỉ chấp nhận http:// hoặc https:// để tránh tấn công javascript: --%>
                <c:if test="${not empty post.problemUrl and (post.problemUrl.startsWith('http://') or post.problemUrl.startsWith('https://'))}">
                    <div class="mb-3">
                        <a href="<c:out value='${post.problemUrl}'/>" target="_blank" rel="noopener noreferrer"
                           class="btn btn-outline-primary btn-sm">
                            Xem đề bài gốc &nearr;
                        </a>
                    </div>
                </c:if>

                <%-- Nội dung bài viết (Markdown thô được escape qua c:out trong textarea ẩn) --%>
                <textarea id="raw-markdown" hidden><c:out value="${post.content}"/></textarea>
                <div id="post-content" class="post-content pt-3">
                    <%-- Sẽ được parse và sanitize bằng JavaScript --%>
                </div>
            </article>

            <%-- Khu vực bình luận (hoàn thiện ở Bước 6) --%>
            <section id="comments-section" class="mt-4">
                <h2 class="h4 mb-3">Bình luận</h2>

                <c:choose>
                    <c:when test="${empty comments}">
                        <p class="text-body-secondary small fst-italic mb-3">Chưa có bình luận nào. Hãy là người đầu tiên!</p>
                    </c:when>
                    <c:otherwise>
                        <div class="d-flex flex-column gap-3 mb-4">
                            <c:forEach var="c" items="${comments}">
                                <div class="card shadow-sm border-0 ${c.hidden ? 'border-warning-subtle bg-warning-subtle' : 'bg-light-subtle'}">
                                    <div class="card-body py-2 px-3">
                                        <div class="d-flex justify-content-between align-items-center mb-1">
                                            <div class="d-flex align-items-center gap-2">
                                                <span class="fw-semibold small"><c:out value="${c.userName}"/></span>
                                                <c:if test="${c.hidden}">
                                                    <span class="badge bg-secondary">Đã ẩn</span>
                                                </c:if>
                                            </div>
                                            <div class="d-flex align-items-center gap-2">
                                                <span class="text-secondary small">
                                                    <fmt:formatDate value="${c.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                                </span>
                                                <%-- ADMIN hoặc tác giả bài viết: ẩn / hiện bình luận --%>
                                                <c:if test="${canModerateComments}">
                                                    <c:choose>
                                                        <c:when test="${c.hidden}">
                                                            <form method="post" action="<c:url value='/comment/unhide'/>" class="d-inline">
                                                                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                                                <input type="hidden" name="commentId" value="${c.id}"/>
                                                                <input type="hidden" name="postId" value="${post.id}"/>
                                                                <button type="submit" class="btn btn-link btn-sm text-success p-0 text-decoration-none">
                                                                    Hiện
                                                                </button>
                                                            </form>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <form method="post" action="<c:url value='/comment/hide'/>" class="d-inline">
                                                                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                                                <input type="hidden" name="commentId" value="${c.id}"/>
                                                                <input type="hidden" name="postId" value="${post.id}"/>
                                                                <button type="submit" class="btn btn-link btn-sm text-warning p-0 text-decoration-none"
                                                                        onclick="return confirm('Bạn có chắc muốn ẩn bình luận này?');">
                                                                    Ẩn
                                                                </button>
                                                            </form>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </c:if>
                                                <%-- Quyền xóa bình luận: ADMIN, tác giả bài viết hoặc chính người viết bình luận --%>
                                                <c:if test="${not empty sessionScope.loggedUser and (sessionScope.loggedUser.admin or sessionScope.loggedUser.id == post.authorId or sessionScope.loggedUser.id == c.userId)}">
                                                    <form method="post" action="<c:url value='/comment/delete'/>" class="d-inline">
                                                        <input type="hidden" name="commentId" value="${c.id}"/>
                                                        <input type="hidden" name="postId" value="${post.id}"/>
                                                        <c:if test="${not empty sessionScope.csrfToken}">
                                                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                                                        </c:if>
                                                        <button type="submit" class="btn btn-link btn-sm text-danger p-0 text-decoration-none"
                                                                onclick="return confirm('Bạn có chắc chắn muốn xóa vĩnh viễn bình luận này?');">
                                                            Xóa
                                                        </button>
                                                    </form>
                                                </c:if>
                                            </div>
                                        </div>
                                        <p class="mb-0 text-break" style="white-space: pre-wrap;"><c:out value="${c.content}"/></p>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>

                <%-- Form gửi bình luận --%>
                <c:choose>
                    <c:when test="${not empty sessionScope.loggedUser}">
                        <div class="card shadow-sm border-0">
                            <div class="card-body">
                                <h3 class="h6 mb-2">Để lại bình luận của bạn</h3>
                                <form method="post" action="<c:url value='/comment'/>">
                                    <input type="hidden" name="postId" value="${post.id}"/>
                                    <c:if test="${not empty sessionScope.csrfToken}">
                                        <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>"/>
                                    </c:if>
                                    <div class="mb-3">
                                        <textarea class="form-control" name="content" rows="3" maxlength="2000"
                                                  placeholder="Chia sẻ suy nghĩ của bạn về bài viết..." required></textarea>
                                    </div>
                                    <button type="submit" class="btn btn-primary btn-sm">Gửi bình luận</button>
                                </form>
                            </div>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="alert alert-light border small">
                            Vui lòng <a href="<c:url value='/login'><c:param name='returnUrl' value='/post?id=${post.id}'/></c:url>">đăng nhập</a> để tham gia bình luận.
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>

<%-- Thư viện render Markdown client-side: pin phiên bản cụ thể từ CDN --%>
<script src="https://cdn.jsdelivr.net/npm/marked@15.0.7/marked.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/dompurify@3.2.4/dist/purify.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/highlight.js@11.11.1/highlight.min.js"></script>
<script>
    document.addEventListener('DOMContentLoaded', function () {
        const rawEl = document.getElementById('raw-markdown');
        if (!rawEl) return;
        const raw = rawEl.value;

        // Cấu hình marked để hỗ trợ bảng và gfm
        marked.setOptions({
            gfm: true,
            breaks: true
        });

        // 1. Parse Markdown sang HTML
        const dirtyHtml = marked.parse(raw);
        // 2. Làm sạch bằng DOMPurify để chống triệt để XSS
        const cleanHtml = DOMPurify.sanitize(dirtyHtml);
        // 3. Gán vào DOM
        const container = document.getElementById('post-content');
        container.innerHTML = cleanHtml;

        // 4. Highlight cú pháp code blocks (Java, ...)
        container.querySelectorAll('pre code').forEach(function (block) {
            hljs.highlightElement(block);
        });
    });
</script>
</body>
</html>
