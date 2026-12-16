<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Không tìm thấy trang"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<main class="container py-5 text-center">
    <p class="display-1 fw-bold text-body-secondary mb-0">404</p>
    <h1 class="h3 mb-3">Không tìm thấy trang bạn yêu cầu</h1>
    <p class="text-body-secondary">Địa chỉ bài viết hoặc đường dẫn bạn truy cập không tồn tại hoặc đã bị gỡ bỏ.</p>
    <a class="btn btn-primary" href="<c:url value='/'/>">Về trang chủ</a>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
</body>
</html>
