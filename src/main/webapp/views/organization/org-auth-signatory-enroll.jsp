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
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lankapaytitle.png">
    <title>Authorize Signatory Enrollment | LankaPay</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/province.js"></script>
</head>
<body>
<header>
    <nav class="navbar navbar-expand-lg bg-white border-bottom">
        <div class="container-fluid">
            <a class="navbar-brand p-0 m-0" href="#">
                <img src="${pageContext.request.contextPath}/images/logotemplates/e4a1efd2760249b79b08d014cbcb8d9c.svg"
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
                <div class="col-12 mb-2 text-center">
                    <h2 class="elp-stepsTitle">
                        Authorize Signatory Enrollment
                    </h2>
                    <p>
                        Fill in your identification, contact, and address details to proceed with signatory enrollment."
                    </p>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="fullname" class="elp-form-label">
                        Full Name
                        <span class="text-danger">*</span>
                    </label>
                    <input class="form-control" type="text" name="" value="" id="fullname"
                           placeholder="Enter your full name" required>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label class="elp-form-label">
                        Gender
                        <span class="text-danger">*</span>
                    </label>
                    <div class="d-flex p-2px elp-rounded-base elp-border">
                        <div class="col-4 form-check ps-0 text-center mb-0">
                            <input class="form-check-input elp-radio-input d-none" type="radio" name="gender" id="male"
                                   value="Male" checked="">
                            <label class="form-check-label h-100 d-block elp-rounded-base cursor-pointer py-12px mt-0"
                                   for="male">
                                Male
                            </label>
                        </div>
                        <div class="col-4 form-check ps-0 text-center mb-0">
                            <input class="form-check-input elp-radio-input d-none" type="radio" name="gender"
                                   id="female" value="Female">
                            <label class="form-check-label h-100 d-block elp-rounded-base cursor-pointer py-12px mt-0"
                                   for="female">
                                Female
                            </label>
                        </div>
                        <div class="col-4 form-check ps-0 text-center mb-0">
                            <input class="form-check-input elp-radio-input d-none" type="radio" name="gender"
                                   id="others" value="Others">
                            <label class="form-check-label h-100 d-block elp-rounded-base cursor-pointer py-12px mt-0"
                                   for="others">
                                Others
                            </label>
                        </div>
                    </div>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="txtDateOfBirth_1" class="elp-form-label">
                        Date of Birth
                        <span class="text-danger">*</span>
                    </label>
                     <div class="position-relative">
                         <input id="txtDateOfBirth_1" type="text" class="form-control"
                                placeholder="DD/MM/YYYY" required>
                         <i class="fa-solid fa-calendar position-absolute top-50 end-0 translate-middle-y me-2"></i>
                     </div>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="nic_number" class="elp-form-label">
                        NIC Number
                        <span class="text-danger">*</span>
                    </label>
                    <input class="form-control" type="text" name="" value="" id="nic_number"
                           placeholder="Enter your NIC number" required>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="emp_id" class="elp-form-label">
                        Employee ID
                        <span class="text-danger">*</span>
                    </label>
                    <input class="form-control" type="text" name="" value="" id="emp_id"
                           placeholder="Enter your employee Id" required>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="emp_designation" class="elp-form-label">
                        Employee Designation
                        <span class="text-danger">*</span>
                    </label>
                    <input class="form-control" type="text" name="" value="" id="emp_designation"
                           placeholder="Enter your employee Id" required>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="mobile_number" class="elp-form-label">
                        Mobile Number
                        <span class="text-danger">*</span>
                    </label>
                    <input class="form-control" type="text" value="" id="mobile_number" required disabled>
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="emailID" class="elp-form-label">
                        Email ID
                        <span class="text-danger">*</span>
                    </label>
                    <input class="form-control" type="text" value="" id="emailID" required placeholder="" disabled>
                </div>
            </div>
            <hr style=" opacity: 0.05;" class="mb-0">
            <div class="row px-6px mt-3">
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="addressline1" class="elp-form-label">
                        Address Line 1
                        <span class="text-danger">*</span>
                    </label>
                    <input class="form-control" type="text" value="" id="addressline1" required
                           placeholder="Enter your address">
                </div>
                <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">
                    <label for="addressline2" class="elp-form-label">
                        Address Line 2
                        <span class="text-danger">*</span>
                    </label>
                    <input class="form-control" type="text" value="" id="addressline2" required
                           placeholder="Enter your address">
                </div>
                <%--                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">--%>
                <%--                        <label for="province" class="elp-form-label">--%>
                <%--                            Province--%>
                <%--                            <span class="text-danger">*</span>--%>
                <%--                        </label>--%>
                <%--                        <select class="form-select" id="province" required onchange="showUploadFields()">--%>
                <%--                            <option value="" selected>Select Province</option>--%>
                <%--                        </select>--%>
                <%--                        <span class="fs-7 text-danger display-none" id="msgproofOfAddress"></span>--%>
                <%--                    </div>--%>
                <%--                    <div class="col-12 col-md-6 col-lg-4 px-6px mb-12px">--%>
                <%--                        <label for="postalcode" class="elp-form-label">--%>
                <%--                            Postal Code--%>
                <%--                            <span class="text-danger">*</span>--%>
                <%--                        </label>--%>
                <%--                        <input class="form-control" type="text" value="" id="postalcode" placeholder="Enter postal code" required>--%>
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
                <div class="col-12 col-md-6 col-lg-4  px-6px mb-12px" id="stateDiv">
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
    </div>
</main>
<!-- Footer Start -->
<footer class="p-0 position-fixed bottom-0 z-99 w-100">
    <div class="progress-container p-0">
        <div class="progress-track"></div>
        <div class="progress-fill" id="progressFill"></div>
        <div class="progress-segment step"></div>
    </div>
    <div class="footer-section bg-body-tertiary py-12px px-md-12px">
        <div class="container-fluid container-xxxl">
            <div class="row">
                <div class="col-12 d-flex justify-content-between align-items-center">
                    <a href="org-terms-conditions" class="text-decoration-underline font-medium fs-7">Back</a>
                    <div class="d-flex align-items-center gap-2">
                        <a class="btn btn-primary px-4 fs-7" id="btn_proceed_org_auth_enroll">Next</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</footer>
<!-- Footer End -->

<input type="hidden" id="txn">
<input type="hidden" id="block">

<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/organization/org-auth-signatory-enroll.js"></script>
</body>
</html>
