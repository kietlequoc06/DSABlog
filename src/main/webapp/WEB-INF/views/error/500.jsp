<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Có lỗi xảy ra"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<main class="container py-5 text-center">
    <p class="display-1 fw-bold text-body-secondary mb-0">500</p>
    <h1 class="h3 mb-3">Có lỗi xảy ra phía máy chủ</h1>
    <%-- Cố ý không in chi tiết lỗi ra cho người dùng. Nguyên nhân nằm trong log của Tomcat. --%>
    <p class="text-body-secondary">Vui lòng thử lại sau.</p>
    <a class="btn btn-primary" href="<c:url value='/'/>">Về trang chủ</a>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
</body>
</html>
