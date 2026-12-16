<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Đăng ký tài khoản"/>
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
                    <h1 class="h4 card-title fw-bold text-center mb-4">Tạo tài khoản mới</h1>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2 small" role="alert">
                            <c:out value="${error}"/>
                        </div>
                    </c:if>

                    <form method="post" action="<c:url value='/register'/>">
                        <%@ include file="/WEB-INF/views/layout/csrf.jspf" %>

                        <div class="mb-3">
                            <label for="name" class="form-label small fw-semibold">Họ và tên</label>
                            <input type="text" class="form-control" id="name" name="name"
                                   placeholder="Nguyễn Văn A" maxlength="100"
                                   value="<c:out value='${name}'/>" required autofocus>
                        </div>

                        <div class="mb-3">
                            <label for="email" class="form-label small fw-semibold">Địa chỉ Email</label>
                            <input type="email" class="form-control" id="email" name="email"
                                   placeholder="name@example.com" maxlength="255"
                                   value="<c:out value='${email}'/>" required>
                        </div>

                        <div class="mb-3">
                            <label for="password" class="form-label small fw-semibold">Mật khẩu (tối thiểu 8 ký tự)</label>
                            <input type="password" class="form-control" id="password" name="password"
                                   placeholder="Nhập ít nhất 8 ký tự" minlength="8" required>
                        </div>

                        <div class="mb-3">
                            <label for="confirmPassword" class="form-label small fw-semibold">Nhập lại mật khẩu</label>
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                                   placeholder="Nhập lại chính xác mật khẩu" minlength="8" required>
                        </div>

                        <div class="d-grid mt-4">
                            <button type="submit" class="btn btn-primary">Đăng ký</button>
                        </div>
                    </form>

                    <div class="text-center mt-3 small text-body-secondary">
                        Đã có tài khoản?
                        <a href="<c:url value='/login'/>" class="text-decoration-none">Đăng nhập</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/views/layout/footer.jspf" %>
</body>
</html>
