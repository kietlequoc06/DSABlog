<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="${isNew ? 'Viết bài mới' : 'Chỉnh sửa bài viết'}"/>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <%@ include file="/WEB-INF/views/layout/head.jspf" %>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/layout/header.jspf" %>

        <main class="container py-4">
            <div class="row justify-content-center">
                <div class="col-lg-10">
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <h1 class="h3 fw-bold mb-0">
                            <c:out value="${isNew ? 'Viết bài mới' : 'Chỉnh sửa bài viết'}"/>
                        </h1>
                        <a href="<c:url value='/admin/posts'/>" class="btn btn-outline-secondary btn-sm">
                            &larr; Về danh sách bài viết
                        </a>
                    </div>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2 small" role="alert">
                            <c:out value="${error}"/>
                        </div>
                    </c:if>

                    <div class="card shadow-sm border-0">
                        <div class="card-body p-4">
                            <c:url var="formAction" value="${isNew ? '/admin/posts/new' : '/admin/posts/edit'}"/>
                            <form method="post" action="${formAction}">
                                <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>
                                <c:if test="${not isNew}">
                                    <input type="hidden" name="id" value="${post.id}"/>
                                </c:if>

                                <%-- Tiêu đề --%>
                                <div class="mb-3">
                                    <label for="postTitle" class="form-label fw-semibold">
                                        Tiêu đề bài viết <span class="text-danger">*</span>
                                    </label>
                                    <input type="text" class="form-control" id="postTitle" name="title"
                                           placeholder="Ví dụ: Two Sum: giải bằng HashMap"
                                           maxlength="150" value="<c:out value='${post.title}'/>" required autofocus>
                                    <div class="form-text">Tối đa 150 ký tự.</div>
                                </div>

                                <%-- Danh mục & Độ khó --%>
                                <div class="row g-3 mb-3">
                                    <div class="col-md-6">
                                        <label for="postCategory" class="form-label fw-semibold">
                                            Danh mục <span class="text-danger">*</span>
                                        </label>
                                        <select class="form-select" id="postCategory" name="categoryId" required>
                                            <option value="">-- Chọn danh mục --</option>
                                            <c:forEach var="cat" items="${categories}">
                                                <option value="${cat.id}" ${cat.id == post.categoryId ? 'selected' : ''}>
                                                    <c:out value="${cat.name}"/>
                                                </option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-md-6">
                                        <label for="postDifficulty" class="form-label fw-semibold">Độ khó</label>
                                        <select class="form-select" id="postDifficulty" name="difficulty">
                                            <option value="">-- Bài lý thuyết (không áp dụng) --</option>
                                            <option value="EASY" ${post.difficulty == 'EASY' ? 'selected' : ''}>Dễ (EASY)</option>
                                            <option value="MEDIUM" ${post.difficulty == 'MEDIUM' ? 'selected' : ''}>Trung bình (MEDIUM)</option>
                                            <option value="HARD" ${post.difficulty == 'HARD' ? 'selected' : ''}>Khó (HARD)</option>
                                        </select>
                                    </div>
                                </div>

                                <%-- Độ phức tạp & Link đề bài --%>
                                <div class="row g-3 mb-3">
                                    <div class="col-md-3">
                                        <label for="postTime" class="form-label fw-semibold small">Độ phức tạp thời gian</label>
                                        <input type="text" class="form-control form-control-sm" id="postTime" name="timeComplexity"
                                               placeholder="Ví dụ: O(n log n)" maxlength="50"
                                               value="<c:out value='${post.timeComplexity}'/>">
                                    </div>
                                    <div class="col-md-3">
                                        <label for="postSpace" class="form-label fw-semibold small">Độ phức tạp không gian</label>
                                        <input type="text" class="form-control form-control-sm" id="postSpace" name="spaceComplexity"
                                               placeholder="Ví dụ: O(1)" maxlength="50"
                                               value="<c:out value='${post.spaceComplexity}'/>">
                                    </div>
                                    <div class="col-md-6">
                                        <label for="postUrl" class="form-label fw-semibold small">Link đề bài gốc (nếu có)</label>
                                        <input type="url" class="form-control form-control-sm" id="postUrl" name="problemUrl"
                                               placeholder="https://leetcode.com/problems/..." maxlength="500"
                                               value="<c:out value='${post.problemUrl}'/>">
                                    </div>
                                </div>

                                <%-- Nội dung Markdown --%>
                                <div class="mb-4">
                                    <label for="postContent" class="form-label fw-semibold">
                                        Nội dung bài viết (Markdown) <span class="text-danger">*</span>
                                    </label>
                                    <textarea class="form-control font-monospace" id="postContent" name="content"
                                              rows="15" placeholder="Soạn thảo nội dung theo định dạng Markdown..." required><c:out value='${post.content}'/></textarea>
                                    <div class="form-text">
                                        Hỗ trợ tiêu đề (#, ##), danh sách, bảng Markdown, và khối code (```java ... ```).
                                    </div>
                                </div>

                                <div class="d-flex gap-2 justify-content-end">
                                    <a href="<c:url value='/admin/posts'/>" class="btn btn-outline-secondary">Hủy bỏ</a>
                                    <button type="submit" class="btn btn-primary px-4">
                                        <c:out value="${isNew ? 'Đăng bài viết' : 'Lưu thay đổi'}"/>
                                    </button>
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
