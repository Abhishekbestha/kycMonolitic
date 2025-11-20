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
    <title>KYC - LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/intlTelInput.css" rel="stylesheet">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
</head>
<body>

<div class="container-fluid">
    <div class="row justify-content-center">
        <div class="col-12 p-0">
            <nav class="navbar headerHeight">
                <div class="container-fluid container-xxxl px-0 px-md-12px">
                    <a class="navbar-brand font-semibold fs-4" href="javascript:void(0);">
                        <img alt="" src="" class="logoImg object-fit-contain" id="leftlogo" style="width: 120px;">
                    </a>
                    <div class="d-flex align-items-center gap-2">
                        <a class="navbar-brand font-semibold fs-4 me-0" href="javascript:void(0);">
                            <img src="" id="rightlogo" class="logoImg object-fit-contain" style="width: 100px; height: 40px">
                        </a>
                    </div>
                </div>
            </nav>
        </div>

        <div class="ei-standaloneLoginWrap col-12 col-md-6 col-lg-4 d-flex flex-column justify-content-center align-items-center">
            <div id="contactVerificationProgress"
                 class="ei-panVerificationWrap d-flex justify-content-center align-items-center"
                 style="display: none !important;">
                <div class="col-12 shadow-sm bg-white p-3 d-flex align-items-center" role="alert">
                    <div class="spinner-border text-primary me-2" role="status" aria-hidden="true"></div>
                    <div>Contact verification is in progress...</div>
                </div>
            </div>
            <div class="row px-12px" id="blockContactVerification">
                <div class="col-12 border rounded-3 shadow-sm p-3 bg-body-tertiary">
                    <div class="col-12 my-3">
                        <h2 class="fs-3 font-semibold"> Welcome! </h2>
                    </div>
                    <div class="col-12 my-3" style="display: none">
                        <label for="org_id" class="form-label"> Organization Id </label>
                        <input type="text" id="org_id" required value=""
                               class="form-control bg-body-tertiary rounded-bottom-0" autocomplete="off">
                        <span class="fs-7 text-danger display-none" id="errorgId"></span>
                    </div>
                    <div class="col-12 my-3">
                        <label for="txtPhoneNumber" class="form-label"> Phone Number </label>
                        <input type="tel" id="txtPhoneNumber" class="bg-body-tertiary rounded-bottom-0" required
                               maxlength="10" pattern="\d{10}" inputmode="numeric" autocomplete="off"
                               placeholder="81234 56789" data-intl-tel-input-id="1" style="padding-left: 78px;">
                        <span class="fs-7 text-danger display-none" id="errmsgPhoneNumber"></span>
                    </div>
                    <div class="col-12 my-3">
                        <label for="txtEmailId" class="form-label">Email ID</label>
                        <input type="text" id="txtEmailId" required value=""
                               class="form-control bg-body-tertiary rounded-bottom-0" autocomplete="off">
                        <span class="fs-7 text-danger display-none" id="errmsgEmailId"></span>
                    </div>
                    <div class="col-12 my-3 d-none" id="txtPhoneNumberOtpWrap">
                        <label for="txtPhoneNumberOtp" class="form-label"> Phone OTP </label>
                        <div class="d-flex align-items-center gap-3 mb-1">
                            <div class="position-relative">
                                <input type="password" class="form-control bg-body-tertiary rounded-bottom-0"
                                       id="txtPhoneNumberOtp"
                                       required autocomplete="off"
                                       maxlength="6" pattern="[0-9]{6}" inputmode="numeric"
                                       oninput="this.value = this.value.replace(/\D/g, '')">
                                <i id="togglePassword"
                                   class="fa-solid fa-eye position-absolute top-50 end-0 translate-middle-y p-2 cursor-pointer text-body-tertiary"></i>
                            </div>
                            <a id="btnResendOtp"
                               class="btn btn-outline-tertiary bg-body-tertiary addnominee display-none">Resend OTP</a>
                        </div>
                    </div>
                    <div class="form-check mt-3">
                        <input class="form-check-input" type="checkbox" value="" id="chkReadInstructions">
                        <label class="form-check-label ms-1" for="chkReadInstructions"> Read the instructions </label>
                    </div>
                    <div class="col-12 mt-3">
                        <button id="btnGetOtp" class="btn btn-primary w-100 addnominee">Get OTP</button>
                        <button class="btn btn-primary w-100 d-none" id="btnSubmitPhoneNumberDetails">Submit</button>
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
    </div>
</div>

<!-- Read Instruction Modal Starts -->
<div class="modal fade" id="readInstructionsModal" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1"
     aria-labelledby="readInstructionsModalLabel">
    <div class="modal-dialog modal-fullscreen-md-down modal-dialog-scrollable modal-lg">
        <div class="modal-content">
            <div class="modal-header">
                <h1 class="modal-title fs-5" id="readInstructionsModalLabel">Instructions</h1>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body" id="instructionsModalBody">
                <p class="font-semibold fs-6">Please keep below documents ready</p>
                <ol class="list-group-numbered ps-0">
                    <li class="list-group-item mb-2">
                        <strong>PAN - Original and clear scanned image</strong>. JPEG & PNG Format. Size up to 5 MB. Capture your photo with PAN
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Signature on white paper - Clear scanned image</strong>. JPEG & PNG Format. Size up to 64KB
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Cancelled Cheque leaf - Scanned image</strong>. IFSC and account no should be clearly visible. JPEG & PNG Format. Size up to 5 MB
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Bank Statement [latest 6 months]</strong>- Can be used in lieu of Cheque or as income proof. IFSC and Account no should be clearly visible. Should not be password protected. PDF Format. Size up to 20MB
                    </li>
                    <li class="list-group-item mb-2">
                        <strong>Voter ID or Driving License or Aadhaar Card or Passport</strong> in case DigiLocker KYC is not done - Clear scanned image of both sides. Ensure Driving License and Passport are valid for at least 30 days from today. JPEG & PNG Format. Size up to 5 MB
                    </li>
                    <li class="list-group-item mb-2">
                        <span class="fw-bold">Other information-</span>
                        <ol type="a">
                            <li>Please enter a valid email ID and mobile no. Preferably the same as updated in Aadhaar.</li>
                            <li>Mobile should be accessible as OTP will be sent on the mobile no entered.</li>
                            <li>Ensure PAN is active and seeded with Aadhaar.</li>
                            <li>Keep Aadhaar details handy for e-sign. If the mobile no linked to Aadhaar is different, please ensure you can access the OTP sent on this number.</li>
                            <li>Please ensure an internet connection is strong.</li>
                            <li>Please keep the camera on to capture a real-time photo. In case of video KYC, please ensure your voice is audible.</li>
                            <li>Ensure the device location is on and you are within the boundaries of India.</li>
                            <li>Ensure bank details entered are valid and the name as per bank record matches the name as per PAN provided by the Income Tax Dept. This will help in paperless verification.</li>
                            <li>Ensure the name as per PAN and Aadhaar matches.</li>
                        </ol>
                    </li>
                    <li class="list-group-item mb-2">In case of DigiLocker KYC, kindly unlock your Aadhaar if it is locked before starting the KYC.</li>
                    <li class="list-group-item mb-2">Kindly ensure a clear Aadhaar image with a readable QR code is uploaded.</li>
                    <li class="list-group-item mb-2">Please check if Aadhaar no is properly masked on the front and reverse sides at all places after uploading.</li>
                    <li class="list-group-item mb-2">In case you face any problem, the helpline details are mentioned on the footer of every page.</li>
                </ol>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-primary" id="acceptInstructionsBtn">Understood</button>
            </div>
        </div>
    </div>
</div>
<input type="hidden" id="txn">
<input type="hidden" id="block">
<script src="${pageContext.request.contextPath}/plugins/jquery/scripts/jquery-3.4.1.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/bootstrap/scripts/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/intlTelInput.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/lankapay-contact-verify.js"></script>
<script>
    let mobileVerifyCheck = '';
</script>
</body>
</html>
