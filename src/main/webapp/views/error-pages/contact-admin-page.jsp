<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 22-07-2025
  Time: 15:57
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="author" content="eMudhra Limited">
    <title>Instigo | Contact Admin</title>
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
</head>
<body>

<div class="container-fluid">
    <div class="row">
        <!-- Headers Starts -->
        <div class="col-12">
            <nav class="navbar headerHeight">
                <div class="container-fluid container-xxxl px-0 px-md-12px">
                    <a class="navbar-brand font-semibold fs-4" href="javascript:void(0);">
                        <img alt="eMudhra" src="${pageContext.request.contextPath}/images/emudhra-logo.png" class="logoImg object-fit-contain" style="width: 150px;">
                    </a>
                    <div class="d-flex align-items-center gap-2">
                        <div class="position-relative" style="display: none">
                            <select class="form-select form-selectLanguage font-regular rounded-pill fs-8">
                                <option>EN</option>
                            </select>
                            <i class="fa-solid fa-globe fs-6 position-absolute ei-globe-icon text-secondary"></i>
                        </div>
<%--                        <a class="navbar-brand font-semibold fs-4 me-0" href="javascript:void(0);">--%>
<%--                            <img alt="eMudhra" id="rightLogo" class="logoImg object-fit-contain" style="width: 150px;">--%>
<%--                        </a>--%>
                    </div>
                </div>
            </nav>
        </div>

        <!-- Headers Ends -->
        <div class="container d-flex justify-content-center align-items-center mt-4">
            <div class="card shadow p-4 rounded-4 text-center" style="width: 800px;">
                <img src="${pageContext.request.contextPath}/images/contact-admin.png" alt="Support" class="mx-auto mb-2" width="300">
                <h5 class="fw-semibold">Need Help? Contact Administrator</h5>
                <p class="mb-3">
                    We're here to help. If you have any issues, feel free to reach out.
                </p>

                <!-- Email + Phone with icons -->
                <div class="d-flex flex-column gap-2 align-items-center">
                    <div class="d-flex align-items-center text-muted">
                        <i class="fa-solid fa-envelope me-2"></i> support@xyz.com
                    </div>
                    <div class="d-flex align-items-center text-muted">
                        <i class="fa-solid fa-phone me-2">
                        </i> +91 22 11111111
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<input type="hidden" id="txnref">
<input type="hidden" id="currentPageName" value="contact-admin-page">
</body>
</html>
