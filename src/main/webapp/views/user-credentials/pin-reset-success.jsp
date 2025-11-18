<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 6/9/2025
  Time: 11:49 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>User Credentials | LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/jquery-ui/jquery-ui.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/intlTelInput.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery-ui/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/intlTelInput.js"></script>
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
                    <h5 class="offcanvas-title" id="offcanvasNavbarLabel">LankaPay</h5>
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
<main class="elp-info-section container-fluid d-flex flex-column justify-content-center">
    <div class="row justify-content-center">
        <div class="col-12 col-sm-8 col-lg-6">
            <div class="bg-light-subtle border border-light-subtle rounded-4 elp-box-shadow py-4">
                <div class="row flex-column-reverse flex-md-row align-items-center">
                    <div class="col-12 col-md-8">
                        <div class="px-12px">
                            <div class="px-1 py-2 bg-success bg-opacity-10 rounded-circle d-inline-flex flex-column justify-content-center">
                                <i class="fa-solid fa-circle-check fs-1 text-success d-flex justify-content-center"></i>
                            </div>
                            <h5 class="ei-stepsTitle my-12px text-success">PIN has been updated.</h5>
                        </div>

                    </div>
                    <div class="col-12 col-md-4 d-none d-md-flex justify-content-start justify-content-md-end">
                        <img src="${pageContext.request.contextPath}/images/success.svg" width="150"
                             class="mb-2 mb-md-0">
                    </div>
                </div>
            </div>
        </div>
    </div>
</main>
</body>
<input type="hidden" id="txn">
<input type="hidden" id="block">
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/user-credentials/pin-reset-success.js"></script>
</html>