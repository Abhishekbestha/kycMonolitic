<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/26/2024
  Time: 3:23 PM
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
    <title>Organization Enrollment | LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/intlTelInput.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/intlTelInput.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/province.js"></script>
</head>
<body>
    <header>
        <nav class="navbar navbar-expand-lg bg-white border-bottom">
            <div class="container-fluid">
                <a class="navbar-brand p-0 m-0" href="#">
                    <img src="${pageContext.request.contextPath}/images/logo-templates/e4a1efd2760249b79b08d014cbcb8d9c.svg" id="rightlogo" class="logoImg object-fit-contain" width="40" height="40">
                </a>
                <button class="navbar-toggler" type="button" data-bs-toggle="offcanvas" data-bs-target="#offcanvasNavbar" aria-controls="offcanvasNavbar" aria-label="Toggle navigation">
                    <span class="navbar-toggler-icon"></span>
                </button>
                <div class="offcanvas offcanvas-end" tabindex="-1" id="offcanvasNavbar" aria-labelledby="offcanvasNavbarLabel">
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
                                                <a class="nav-link text-dark-subtle font-medium" target="_blank" href="https://www.lankapay.net/en/for-you">Personal</a>
                                            </li>
                                            <span class="px-1 d-none d-lg-block">
                                                <sup class="mt-12px d-block fs-5 lh-1">.</sup>
                                            </span>
                                            <li class="nav-item">
                                                <a class="nav-link text-dark-subtle font-medium" target="_blank" href="https://www.lankapay.net/en/for-business">Business</a>
                                            </li>
                                            <span class="px-1 d-none d-lg-block">
                                                <sup class="mt-12px d-block fs-5 lh-1">.</sup>
                                            </span>
                                            <li class="nav-item">
                                                <a class="nav-link text-dark-subtle font-medium" target="_blank" href="https://www.lankapay.net/en/about-us">About Us</a>
                                            </li>
                                        </ul>
                                    </div>
                                    <div>
                                        <a type="button" class="btn btn-outline-tertiary py-2 fs-8" href="https://www.lankapay.net/en/contact-us">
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
                        <h2 class="elp-stepsTitle">Organization Enrollment</h2>
                        <p>Help us maintain a secure platform by confirming your organization information</p>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="org_name" class="elp-form-label">
                            Organization Name
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" name="" value="" id="org_name" maxlength="200" placeholder="Enter organization name" required>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="org_regno" class="elp-form-label">
                            Organization Registration No
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" value="" id="org_regno" maxlength="50"  placeholder="Enter Organization Registration no" required>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px" style="display:none;">
                        <label for="org_tin" class="elp-form-label">
                            TIN
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" value="" id="org_tin" maxlength="20"  placeholder="Enter TIN" required>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px" style="display:none;">
                        <label for="org_vat" class="elp-form-label">
                            VAT
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" value="" id="org_vat" maxlength="20"  placeholder="Enter VAT" required>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px" style="display:none;">
                        <label for="org_br_number" class="elp-form-label">
                            BR Number
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" value="" id="org_br_number" maxlength="30"  placeholder="Enter BR Number" required>
                    </div>
                </div>
                <hr style=" opacity: 0.05;" class="mb-0">
                <div class="row px-6px mt-3">
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="org_address" class="elp-form-label">
                            Address Line 1
                            <span class="text-danger">*</span>
                        </label>
                        <input class="form-control" type="text" value="" id="org_address" maxlength="500"  placeholder="Enter organization address" required>
                    </div>

                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="txtAddressLine2_1" class="elp-form-label">
                            Address Line 2
                        </label>
                        <div class="position-relative">
                            <input id="txtAddressLine2_1" type="text" class="form-control" placeholder="Enter your address" maxlength="500" name="AddressLine1" required>
                        </div>
                    </div>
<%--                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">--%>
<%--                        <label for="org_state" class="elp-form-label">--%>
<%--                            State--%>
<%--                            <span class="text-danger">*</span>--%>
<%--                        </label>--%>
<%--                        <select class="form-select" id="org_state" required onchange="showUploadFields()">--%>
<%--                            <option value="" selected>Select State</option>--%>
<%--                        </select>--%>
<%--                        <span class="fs-7 text-danger display-none" id="msgproofOfAddress"></span>--%>
<%--                    </div>--%>
<%--                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">--%>
<%--                        <label for="org_city" class="elp-form-label">--%>
<%--                            City--%>
<%--                            <span class="text-danger">*</span>--%>
<%--                        </label>--%>
<%--                        <input class="form-control" type="text" value="" id="org_city" maxlength="100"  placeholder="Enter your city name" required>--%>
<%--                    </div>--%>
<%--                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">--%>
<%--                        <label for="org_pin_code" class="elp-form-label">--%>
<%--                            Zip Code--%>
<%--                            <span class="text-danger">*</span>--%>
<%--                        </label>--%>
<%--                        <input class="form-control" type="text" value="" id="org_pin_code" maxlength="10" placeholder="Enter Zip code" required>--%>
<%--                    </div>--%>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="country_slt" class="elp-form-label fields-font">
                            Country
                            <span class="text-danger">*</span>
                        </label>
                        <div class="eSctr-box eSctr-select">
                        <select name="country" id="country_slt" class="form-select" autocomplete="off">
                            <option value="">Loading countries...</option>
                        </select>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px" id="stateDiv">
                        <label for="state_slt" class="elp-form-label fields-font">
                            State/Province
                            <span class="text-danger">*</span>
                        </label>
                        <div class="eSctr-box eSctr-select">
                            <select name="state" id="state_slt" class="form-select" autocomplete="off">
                                <option value="">Select Province</option>
                            </select>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                        <label for="pincode_slt" class="elp-form-label fields-font">
                            Postal Code / Zip Code
                            <span class="text-danger">*</span>
                        </label>
                        <div class="eSctr-box eSctr-select">
                            <select name="pincode_slt" id="pincode_slt" class="form-select" autocomplete="off"
                                    disabled>
                                <option value="">Select Postal Code</option>
                            </select>
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px" id="cityDiv">
                        <label for="city_txt" class="elp-form-label fields-font">
                            City
                            <span class="text-danger">*</span>
                        </label>
                        <div class="eSctr-box">
                            <input name="city" id="city_txt" placeholder="City" type="text"
                                   class="form-control">
                        </div>
                    </div>
                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px display-none" id="billingCityDiv">
                </div>
            </div>
        </div>
    </main>
    <footer class="p-0 position-fixed bottom-0 z-99 w-100">
        <div class="progress-container p-0">
            <div class="progress-track"></div>
            <div class="progress-fill" id="progressFill"></div>
            <div class="progress-segment step"></div>
        </div>
        <div class="footer-section bg-body-tertiary py-12px px-md-12px">
            <div class="container-fluid container-xxxl">
                <div class="row">
                    <div class="col-12 d-flex justify-content-end align-items-center">
<%--                        <a href="" class="text-decoration-underline font-medium fs-7">Back</a>--%>
                        <div class="d-flex align-items-center gap-2">
                            <a class="btn btn-primary px-4 fs-7" id="btn_proceed_org_enroll">Next</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </footer>

<input type="hidden" id="txn">
<input type="hidden" id="block">
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/organization/org-enroll.js"></script>
</body>
</html>
