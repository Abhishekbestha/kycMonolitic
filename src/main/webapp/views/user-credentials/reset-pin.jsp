<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 10/14/2025
  Time: 10:50 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="author" content="eMudhra Limited">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>User Credentials | LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/intlTelInput.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
</head>
<body>
<header>
    <nav class="navbar navbar-expand-lg bg-white border-bottom">
        <div class="container-fluid">
            <a class="navbar-brand p-0 m-0" href="#">
                <img src="${pageContext.request.contextPath}/images/logo-templates/e4a1efd2760249b79b08d014cbcb8d9c.svg"
                     id="rightlogo" class="logoImg object-fit-contain" width="40" height="40">
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="offcanvas" data-bs-target="#offcanvasNavbar"
                    aria-controls="offcanvasNavbar" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="offcanvas offcanvas-end" tabindex="-1" id="offcanvasNavbar"
                 aria-labelledby="offcanvasNavbarLabel">
                <div class="offcanvas-header">
                    <h5 class="offcanvas-title" id="offcanvasNavbarLabel">Lankapay</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Close"></button>
                </div>
                <div class="offcanvas-body">
                    <div class="container-fluid">
                        <div class="row justify-content-end">
                            <div class="col-7 d-flex align-items-center justify-content-end">
                                <div>
                                    <ul class="navbar-nav justify-content-end flex-grow-1 pe-3">
                                        <li class="nav-item">
                                            <a class="nav-link text-dark-subtle font-medium" target="_blank"
                                               href="https://www.lankapay.net/en/for-you">Personal</a>
                                        </li>
                                        <span class="px-1 d-none d-lg-block">
                                            <sup class="mt-12px d-block fs-5 lh-1">.</sup>
                                        </span>
                                        <li class="nav-item">
                                            <a class="nav-link text-dark-subtle font-medium" target="_blank"
                                               href="https://www.lankapay.net/en/for-business">Business</a>
                                        </li>
                                        <span class="px-1 d-none d-lg-block">
                                            <sup class="mt-12px d-block fs-5 lh-1">.</sup>
                                        </span>
                                        <li class="nav-item">
                                            <a class="nav-link text-dark-subtle font-medium" target="_blank"
                                               href="https://www.lankapay.net/en/about-us">About Us</a>
                                        </li>
                                    </ul>
                                </div>
                                <div>
                                    <a type="button" class="btn btn-outline-tertiary py-2 fs-8"
                                       href="https://www.lankapay.net/en/contact-us">
                                        Contact us
                                    </a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </nav>
</header>
<main class="elp-main-section container-fluid pt-4">
    <div class="row justify-content-center">
        <div class="col-12 col-md-10 col-xl-9">
            <div class="row px-6px">
                <div class="col-12 mb-3 text-center">
                    <h2 class="elp-stepsTitle">Set Your Security PIN</h2>
                    <p>Create a PIN to protect your account and authorize transactions</p>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="txt_name" class="elp-form-label"> User Name </label>
                    <input class="form-control" type="text" name="Name" value="" id="txt_name" maxlength="80"
                           placeholder="Enter your username" required autocomplete="off">
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="txt_nic" class="elp-form-label">
                        PIN
                        <span class="text-danger">*</span>
                        <i class="fa fa-info-circle text-primary ms-1" data-bs-toggle="tooltip" data-bs-placement="top"
                           title="Must be exactly 6 numeric digits (0-9)" style="cursor: help;"></i>
                    </label>
                    <input class="form-control" type="password" value="" id="txt_nic" maxlength="6"
                           placeholder="Enter your PIN" required inputmode="numeric" pattern="\d*" autocomplete="off">
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="txtAddressLine1_1" class="elp-form-label">
                        Confirm PIN
                        <span class="text-danger">*</span>
                        <i class="fa fa-info-circle text-primary ms-1" data-bs-toggle="tooltip" data-bs-placement="top"
                           title="Must be exactly 6 numeric digits (0-9)" style="cursor: help;"></i>
                    </label>
                    <div class="position-relative">
                        <input id="txtAddressLine1_1" type="password" class="form-control"
                               placeholder="Re-Enter your PIN" maxlength="6" name="repin" required inputmode="numeric"
                               pattern="\d*" autocomplete="off">
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>
<footer class="p-0 position-fixed bottom-0 z-99 w-100">
    <div class="footer-section bg-body-tertiary py-12px px-md-12px">
        <div class="container-fluid container-xxxl">
            <div class="row">
                <div class="col-12 d-flex justify-content-between align-items-center">
                    <a href="" class="text-decoration-underline font-medium fs-7">Back</a>
                    <div class="d-flex align-items-center gap-2">
                        <a class="btn btn-primary px-4 fs-7" id="proceedInfo">Next</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</footer>
<input type="hidden" id="txn">
<input type="hidden" id="block">

<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/user-credentials/reset-pin.js"></script>
<script>
    // Initialize Bootstrap tooltips
    $(document).ready(function () {
        var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
        var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
            return new bootstrap.Tooltip(tooltipTriggerEl);
        });
    });
</script>
</body>
</html>
