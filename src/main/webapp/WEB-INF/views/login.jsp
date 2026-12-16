<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng nhập"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<%@ include file="/WEB-INF/views/layout/header.jspf" %>

<main class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
            <div class="card shadow-sm border-0">
                <div class="card-body p-4">
                    <h1 class="h4 card-title fw-bold text-center mb-4">Đăng nhập tài khoản</h1>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2 small" role="alert">
                            <c:out value="${error}"/>
                        </div>
                    </c:if>

                    <form method="post" action="<c:url value='/login'/>">
                        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>

                        <c:if test="${not empty returnUrl}">
                            <input type="hidden" name="returnUrl" value="<c:out value='${returnUrl}'/>"/>
                        </c:if>

                        <div class="mb-3">
                            <label for="email" class="form-label small fw-semibold">Địa chỉ Email</label>
                            <input type="email" class="form-control" id="email" name="email"
                                   placeholder="name@example.com" value="<c:out value='${email}'/>" required autofocus>
                        </div>

                        <div class="mb-3">
                            <label for="password" class="form-label small fw-semibold">Mật khẩu</label>
                            <input type="password" class="form-control" id="password" name="password"
                                   placeholder="Nhập mật khẩu" required>
                        </div>

                        <div class="d-grid mt-4">
                            <button type="submit" class="btn btn-primary">Đăng nhập</button>
                        </div>
                    </form>

                    <div class="text-center mt-3 small text-body-secondary">
                        Chưa có tài khoản?
                        <a href="<c:url value='/register'/>" class="text-decoration-none">Đăng ký ngay</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
</body>
</html>
