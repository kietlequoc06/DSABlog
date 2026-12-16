<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Không có quyền truy cập"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<main class="container py-5 text-center">
    <p class="display-1 fw-bold text-danger mb-0">403</p>
    <h1 class="h3 mb-3">Truy cập bị từ chối</h1>
    <p class="text-body-secondary">Bạn không có quyền truy cập vào trang này, hoặc yêu cầu bảo mật không hợp lệ.</p>
    <a class="btn btn-primary" href="<c:url value='/'/>">Về trang chủ</a>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
</body>
</html>
