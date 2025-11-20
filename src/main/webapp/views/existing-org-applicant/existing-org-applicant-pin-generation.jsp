<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/26/2024
  Time: 3:26 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    if (null == session) {
        response.sendRedirect("/index");
    }
%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>PIN Generation | LankaPay</title>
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
    <main class="elp-main-section container-fluid p-4">
        <div class="row justify-content-center">
            <div class="col-12 col-md-9 col-lg-7">
                <div class="row">
                    <div class="col-12 mb-12px text-center">
                        <h2 class="elp-stepsTitle">Personal Details & Credential Configuration</h2>
                    </div>
                    <div class="col-12" id="instructions-list-pan">
                        <div class="row bg-light-subtle border border-light-subtle p-12px elp-box-shadow elp-rounded-base mb-12px">
                            <h5 class="font-medium py-2 px-6px mb-0 elp-text-primary mb-0 fs-18">
                                Applicant Details
                            </h5>
                            <div class="col-12 col-md-6 my-6px">
                                <div class="row">
                                    <div class="col-6 col-lg-5 px-6px">
                                        <strong>Applicant Name</strong>
                                    </div>
                                    <div class="col-6 col-lg-7 px-6px">
                                        <p id="applicant_name" class="text-muted mb-0">name</p>
                                    </div>
                                </div>
                            </div>
                            <div class="col-12 col-sm-6 my-6px">
                                <div class="row">
                                    <div class="col-6 col-lg-5 px-6px">
                                        <strong>Mobile</strong>
                                    </div>
                                    <div class="col-6 col-lg-7 px-6px">
                                        <p id="applicant_mobile" class="text-muted mb-0">mobile</p>
                                    </div>
                                </div>
                            </div>
                            <div class="col-12 col-sm-6 my-6px">
                                <div class="row">
                                    <div class="col-6 col-lg-5 px-6px">
                                        <strong>Email ID</strong>
                                    </div>
                                    <div class="col-6 col-lg-7 px-6px d-flex align-items-center">
                                        <p id="applicant_email" class="text-muted mb-0">email id</p>
                                        <i id="editEmailIcon" class="fa fa-edit ms-2 text-primary d-none" style="cursor: pointer; display: none !important;"></i>
                                    </div>
                                </div>
                            </div>
<%--                            <div class="col-12 col-sm-6 my-6px">--%>
<%--                                <div class="row">--%>
<%--                                    <div class="col-6 col-lg-5 px-6px">--%>
<%--                                        <strong>NIC</strong>--%>
<%--                                    </div>--%>
<%--                                    <div class="col-6 col-lg-7 px-6px">--%>
<%--                                        <p id="applicant_nic" class="text-muted mb-0">nic</p>--%>
<%--                                    </div>--%>
<%--                                </div>--%>
<%--                            </div>--%>
<%--                            <div class="col-12 col-sm-6 my-6px">--%>
<%--                                <div class="row">--%>
<%--                                    <div class="col-6 col-lg-5 px-6px">--%>
<%--                                        <strong>Date of Birth</strong>--%>
<%--                                    </div>--%>
<%--                                    <div class="col-6 col-lg-7 px-6px">--%>
<%--                                        <p id="applicant_dob" class="text-muted mb-0">dob</p>--%>
<%--                                    </div>--%>
<%--                                </div>--%>
<%--                            </div>--%>
                        </div>
                        <div class="row bg-light-subtle border border-light-subtle p-12px elp-box-shadow elp-rounded-base">
                            <div class="col-12" id="users_credential">
                                <div class="row">
                                    <h5 class="font-medium py-2 px-6px mb-0 elp-text-primary mb-0 fs-18">
                                        Setup User Credentials
                                    </h5>
                                    <form>
                                        <div class="row">
                                            <div class="col-12 mb-12px px-6px">
                                                <label for="username" class="elp-form-label">
                                                    Username
                                                    <span class="text-danger">*</span>
                                                    <i class="fa fa-info-circle text-secondary ms-1" data-bs-toggle="tooltip" data-bs-placement="top" title="Alphanumeric characters only, minimum 4 characters, maximum 20 characters" style="cursor: help;"></i>
                                                </label>
                                                <div class="position-relative">
                                                    <input type="text" class="form-control ps-32px py-10px" id="username" placeholder="Enter your username" pattern="[A-Za-z0-9]*" maxlength="30" title="Only letters and numbers are allowed" autocomplete="off" />
<%--                                                    <input type="text" class="form-control ps-32px py-10px" id="username" placeholder="Enter your username" inputmode="numeric" pattern="\d*" accept="">--%>
                                                    <i class="fa-solid fa-user position-absolute top-50 translate-middle-y p-12px text-secondary"></i>
                                                </div>
                                            </div>
                                            <div class="col-12 col-sm-6 mb-12px px-6px">
                                                <label for="pin" class="elp-form-label">
                                                    Enter PIN
                                                    <span class="text-danger">*</span>
                                                    <i class="fa fa-info-circle text-secondary ms-1" data-bs-toggle="tooltip" data-bs-placement="top" title="Must be exactly 6 numeric digits (0-9)" style="cursor: help;"></i>
                                                </label>
                                                <div class="position-relative">
                                                    <i class="fa-solid fa-lock position-absolute top-50 translate-middle-y p-12px text-secondary"></i>
                                                    <input type="password" class="form-control ps-32px py-10px" id="pin" placeholder="Enter your PIN" maxlength="6"  inputmode="numeric" pattern="\d*" autocomplete="off">
                                                    <i id="toggleSetupPin" class="fa-solid fa-eye position-absolute top-50 end-0 translate-middle-y me-2 cursor-pointer text-secondary display-none"></i>
                                                </div>
                                            </div>
                                            <div class="col-md-6 col-sm-6 mb-12px px-6px">
                                                <label for="confirm_pin" class="elp-form-label">
                                                    Confirm PIN
                                                    <span class="text-danger">*</span>
                                                </label>
                                                <div class="position-relative">
                                                    <i class="fa-solid fa-lock position-absolute top-50 translate-middle-y p-12px text-secondary"></i>
                                                    <input type="password" class="form-control ps-32px py-10px" id="confirm_pin" placeholder="Confirm your PIN" maxlength="6" autocomplete="off">
                                                    <i id="toggleSetupConfirmPin" class="fa-solid fa-eye position-absolute top-50 end-0 translate-middle-y me-2 cursor-pointer text-secondary display-none"></i>
                                                </div>
                                            </div>
                                            <span class="fs-7 text-danger text-center display-none" id="errCommonMsg"></span>
<%--                                            <div class="col-12 d-flex justify-content-end px-6px">--%>
<%--                                                <a type="submit" id="pin_submit_btn" class="btn btn-primary px-5 w-100">Submit</a>--%>
<%--                                            </div>--%>
                                        </div>
                                    </form>
                                </div>
                            </div>
                        </div>
                    </div>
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
                <div class="col-12 d-flex justify-content-between align-items-center">
                    <a href="existing-org-applicant-video-recording" class="text-decoration-underline font-medium fs-7">Back</a>
                    <div class="d-flex align-items-center gap-2">
                        <a class="btn btn-primary px-4 fs-7" id="pin_submit_btn">Next</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</footer>

<%--    <!-- Read Instruction Modal Starts -->--%>
<%--    <div class="modal fade" id="readInstructionsModal" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1"--%>
<%--         aria-labelledby="readInstructionsModalLabel">--%>
<%--        <div class="modal-dialog modal-fullscreen-md-down modal-dialog-scrollable modal-lg">--%>
<%--            <div class="modal-content">--%>
<%--                <div class="modal-header">--%>
<%--                    <h1 class="modal-title fs-5" id="readInstructionsModalLabel">Instructions</h1>--%>
<%--                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>--%>
<%--                </div>--%>
<%--                <div class="modal-body" id="instructionsModalBody">--%>
<%--                    &lt;%&ndash;                <jsp:include page="<%= instructionsPagePath %>"/>&ndash;%&gt;--%>
<%--                    <p>test</p>--%>
<%--                </div>--%>
<%--                <div class="modal-footer">--%>
<%--                    <button type="button" class="btn btn-primary" id="acceptInstructionsBtn">Understood</button>--%>
<%--                </div>--%>
<%--            </div>--%>
<%--        </div>--%>
<%--    </div>--%>
<input type="hidden" id="txn">
<input type="hidden" id="block">
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/existing-org-applicant/existing-org-applicant-pin-generation.js"></script>
<script>
    let mobileVerifyCheck = '';

    // Initialize Bootstrap tooltips
    $(document).ready(function() {
        var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
        var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
            return new bootstrap.Tooltip(tooltipTriggerEl);
        });
    });
</script>
</body>
</html>
