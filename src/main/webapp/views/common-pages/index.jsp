<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/26/2024
  Time: 3:26 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>Login | LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/intlTelInput.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/intlTelInput.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
</head>
<body>
<header>
    <nav class="navbar navbar-expand-lg bg-white border-bottom fixed-top">
        <div class="container-fluid">
            <a class="navbar-brand p-0 m-0" href="#">
<%--                <img src="${pageContext.request.contextPath}/images/logo-templates/e4a1efd2760249b79b08d014cbcb8d9c.svg" id="rightlogo" class="logoImg object-fit-contain" width="40" height="40">--%>
                <img id="rightlogo" class="logoImg object-fit-contain" width="40" height="40">
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="offcanvas" data-bs-target="#offcanvasNavbar"
                    aria-controls="offcanvasNavbar" aria-label="Toggle navigation">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="offcanvas offcanvas-end" tabindex="-1" id="offcanvasNavbar"
                 aria-labelledby="offcanvasNavbarLabel">
                <div class="offcanvas-header">
                    <h5 class="offcanvas-title" id="offcanvasNavbarLabel">Offcanvas</h5>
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
<main class="elp-login-section container-fluid d-flex">
    <div class="row flex-grow-1 justify-content-center align-items-center">

        <div id="pageLoader"></div>

        <div id="login_div" class="login-card-container d-flex justify-content-center align-items-center p-3" style="display: none !important;">

            <div class="login-card shadow-lg p-4 rounded-4" id="blockContactVerification">
                <div class="login-header-block text-center rounded-3">
                    <h3 class="welcome fw-semibold mb-2">Login to your Account</h3>
                    <p class="privacy text-muted mb-0">Enter your credentials to access your account</p>
                </div>

                <!-- Divider -->
                <hr class="divider my-3">
                <div class="col-12 display-none">
                    <label for="org_name" class="elp-form-label">Organization Name</label>
                    <input type="text" id="org_name" required value="" class="form-control" autocomplete="off" disabled>
                    <span class="fs-7 text-danger display-none" id="errorgId"></span>
                </div>
                <div class="col-12 display-none">
                    <label for="username" class="elp-form-label">Username</label>
                    <input type="text" id="username" required="" value="" class="form-control" autocomplete="off"
                           disabled="">
                    <span class="fs-7 text-danger display-none" id="errUsernameId"></span>
                </div>
                <div class="col-12 my-3">
                    <label for="txtPhoneNumber" class="form-label fw-medium">
                        Phone Number
                    </label>
                    <input type="tel" id="txtPhoneNumber" class="form-control py-2" required
                           maxlength="10" pattern="\d{10}" inputmode="numeric" autocomplete="off"
                           placeholder="81234 56789" data-intl-tel-input-id="1">
                    <span class="fs-7 text-danger display-none" id="errmsgPhoneNumber"></span>
                </div>
                <div class="col-12 my-3">
                    <label for="txtEmailId" class="form-label fw-medium">Email ID</label>
                    <input
                            type="text" id="txtEmailId" required value=""
                            class="form-control p-2" autocomplete="off" placeholder="Enter your email Id">
                    <span class="fs-7 text-danger display-none" id="errmsgEmailId"></span>
                </div>
                <div class="col-12 my-3 display-none" id="txtPhoneNumberOtpWrap">
                    <label for="txtPhoneNumberOtp" class="elp-form-label"> Phone OTP </label>
                    <div class="d-flex align-items-center gap-3 mb-1">
                        <div class="position-relative d-flex flex-grow-1">
                            <input type="password" class="form-control"
                                   id="txtPhoneNumberOtp"
                                   maxlength="6" pattern="[0-9]{6}" inputmode="numeric"
                                   placeholder="Enter OTP" autocomplete="off"
                                   oninput="this.value = this.value.replace(/\D/g, '')" required>
                            <i id="togglePassword"
                               class="fa-solid fa-eye position-absolute top-50 end-0 translate-middle-y me-2 cursor-pointer text-body-tertiary"></i>
                        </div>
                        <a id="btnResendOtp" class="btn btn-outline-tertiary addnominee white_btn display-none p-2">Resend
                            OTP</a>
                    </div>
                </div>
                <div class="form-check mt-3">
                    <input class="form-check-input" type="checkbox" value="" id="chkReadInstructions">
                    <label class="form-check-label ms-1 cursor-pointer" for="chkReadInstructions"> Read the
                        instructions </label>
                </div>
                <div class="col-12 col-md-12 align-items-center justify-content-center mt-3">
                    <button id="btnGetOtp" class="btn btn-primary w-100 rounded-4 addnominee white_btn p-2">
                        <i class="fa-solid fa-arrow-right transition-arrow"></i>
                        Get OTP
                    </button>
                    <%--                        <button id="btnGetOtp" class="w-100 rounded-4 addnominee white_btn p-2">Get OTP</button>--%>
                    <button class="btn btn-primary w-100 rounded-4 display-none white_btn p-2"
                            id="btnSubmitPhoneNumberDetails">Submit
                    </button>
                </div>
                <div class="col-12 d-flex align-items-center justify-content-center mt-2">
                    <span class="fs-7 text-danger text-center display-none" id="errmsgPhoneNumberOtp"></span>
                    <span class="fs-7 text-success text-center display-none" id="msgOtpEnable"></span>
                    <span class="fs-7 text-danger text-center display-none" id="msgSubmit"></span>
                    <span class="fs-7 text-danger text-center display-none" id="errCommonMsg"></span>
                </div>


            </div>
        </div>
    </div>
</main>
<!-- Read Instruction Modal Starts -->
<div class="modal fade" id="readInstructionsModal" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1"
     aria-labelledby="readInstructionsModalLabel">
    <div class="modal-dialog modal-fullscreen-md-down modal-dialog-scrollable modal-lg">
        <div class="modal-content">
            <div class="modal-header">
                <h1 class="modal-title fs-5" id="readInstructionsModalLabel">Instructions</h1>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body display-none" id="instructionsModalBodyAll">
                <p class="font-semibold fs-6">Please keep the below documents and information ready for your
                    enrollment:</p>
                <ol class="list-group-numbered ps-0">
                    <li class="list-group-item mb-2">
                        <strong>Identity Proof (Either NIC or Passport)
                            National Identity Card (NIC): </strong>A clear, scanned image of both the front and back
                        sides.
                        Accepted formats: JPEG, PNG.
                        Maximum file size: 2 MB.
                        Please also be prepared to capture a real-time photo of yourself holding your NIC.
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Passport: </strong>A clear, scanned image of the main photo page.
                        Must be valid for at least 30 days from today.
                        Accepted formats: JPEG, PNG.
                        Maximum file size: 2 MB.
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Contact Details: </strong>Please provide a valid email address and a mobile number that
                        you can access immediately. An OTP (One-Time Password) will be sent to this mobile number for
                        verification.
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Name Consistency: </strong>Ensure the name you enter matches as name on your NIC or
                        Passport. This is crucial for successful paperless verification.
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Device &amp; Connectivity: </strong>A stable internet connection is required throughout
                        the process.
                        You will need to have your device's camera turned on to capture a live photo. For video
                        verification, please ensure your microphone is working and your voice is clear.
                    </li>
                </ol>
                <p>Please enable location services on your device and ensure you are within the boundaries of Sri
                    Lanka.</p>
            </div>
            <div class="modal-body display-none" id="instructionsModalBodyTrack">
                <p class="font-semibold fs-6">Welcome back! Please log in to view the current status of your application
                    for DSC (Digital Signature Certificate) or eSign enrollment.</p>
                <ol class="list-group-numbered ps-0">
                    <li class="list-group-item mb-2">
                        <strong>Next Steps:</strong></li>
                    <li class="list-group-item mb-2">
                        <strong>Pending: </strong>If your application is still being processed, the portal will display
                        the current stage of review.
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Discrepancy: </strong>In case any additional information or document correction is
                        needed from your end, you will find the specific requirements and instructions here.
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Approved/Rejected: </strong>You will be able to see the final decision on your
                        application.
                    </li>
                </ol>
                <p>Should you face any issues logging in or have any questions regarding your application's status,
                    please refer to the helpline details mentioned in the footer of this page.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-primary" id="acceptInstructionsBtn">Understood</button>
            </div>
        </div>
    </div>
</div>

<%--            <div id="contactVerificationProgress"--%>
<%--                 class="ei-panVerificationWrap d-flex justify-content-center align-items-center"--%>
<%--                 style="display: none !important;">--%>
<%--                <div class="col-12 shadow-sm bg-white p-3 d-flex align-items-center" role="alert">--%>
<%--                    <div class="spinner-border text-primary me-2" role="status" aria-hidden="true"></div>--%>
<%--                    <div>Contact verification is in progress...</div>--%>
<%--                </div>--%>
<%--            </div>--%>

<input type="hidden" id="txn">
<input type="hidden" id="block">
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/index.js"></script>
<script>
    let mobileVerifyCheck = '';
</script>
</body>
</html>

