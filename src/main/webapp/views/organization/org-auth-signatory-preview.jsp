<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 9/24/2024
  Time: 2:55 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="author" content="eMudhra Limited">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>KYC - LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/intlTelInput.css" rel="stylesheet">
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
</head>
<body>
<div class="col-12 p-0">
    <nav class="navbar headerHeight">
        <div class="container-fluid container-xxxl px-0 px-md-12px">
            <a class="navbar-brand font-semibold fs-4" href="javascript:void(0);">
                <img alt="" src="" class="logoImg object-fit-contain" id="leftlogo"
                     style="width: 120px;">
            </a>
            <div class="d-flex align-items-center gap-2">
                <a class="navbar-brand font-semibold fs-4 me-0" href="javascript:void(0);">
                    <img alt="" src="" id="rightlogo"
                         class="logoImg object-fit-contain"
                         style="width: 100px; height: 40px">
                </a>
            </div>
        </div>
    </nav>
</div>
<div class="container-fluid" id="Block_12Digilocker">
    <div class="row">
        <div class="col-12 h-100 minBodyHeight">
            <div class="container-fluid container-xxxl px-0 px-md-12px">
                <div class="row justify-content-center">
                    <div class="col-12 col-lg-8 my-4">
                        <div class="container px-0 px-md-12px">
                            <div class="row">
                                <div class="col-12 mb-2">
                                    <h5 class="ei-stepsTitle">
                                        Authorize signatory Enrollment
                                    </h5>
                                </div>
                                <form>
                                    <div class="row">
                                        <div class="col-12 mb-4 mb-lg-0">
                                            <div class="row">
                                                <div class="col-12 border-bottom py-12px mb-3">
                                                    <label class="text-black fs-6 font-semibold">
                                                        Personal Details
                                                    </label>
                                                </div>

                                                <div class="col-12 col-md-12 mt-3">
                                                    <div class="row">
                                                        <div class="col-6 col-md-3 mb-12px">
                                                            <label class="form-label ps-0 font-semibold">
                                                                Name
                                                            </label>
                                                            <p class="mb-0" id="">
                                                            </p>
                                                        </div>
                                                        <div class="col-6 col-md-3 mb-12px">
                                                            <label class="form-label ps-0 font-semibold">
                                                                Org Id
                                                            </label>
                                                            <p class="mb-0" id="org-id">
                                                            </p>
                                                        </div>
                                                        <div class="col-6 col-md-3 mb-12px">
                                                            <label class="form-label ps-0 font-semibold">
                                                                Date of Birth
                                                            </label>
                                                            <p class="mb-0" id="dob">
                                                            </p>
                                                        </div>
                                                        <div class="col-6 col-md-3 mb-12px">
                                                            <label class="form-label ps-0 font-semibold">
                                                                Gender
                                                            </label>
                                                            <p class="mb-0" id="gender1">
                                                            </p>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                        <div class="col-12 border-bottom py-12px mb-3">
                                            <label class="text-black fs-6 font-semibold">
                                                Address Details
                                            </label>
                                        </div>
                                        <div class="col-12">
                                            <div class="row">
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        House Number
                                                    </label>
                                                    <p class="mb-0" id="house1">
                                                        House Number
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        Street
                                                    </label>
                                                    <p class="mb-0" id="street1">
                                                        Street
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        Landmark
                                                    </label>
                                                    <p class="mb-0" id="landmark1">
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        Locality
                                                    </label>
                                                    <p class="mb-0" id="locality1">
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        Sub-District
                                                    </label>
                                                    <p class="mb-0" id="subDistrict1">
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        District
                                                    </label>
                                                    <p class="mb-0" id="district1">
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        State
                                                    </label>
                                                    <p class="mb-0" id="state1">
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        Country
                                                    </label>
                                                    <p class="mb-0" id="country1">
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        PIN Code
                                                    </label>
                                                    <p class="mb-0" id="pin1">
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        VTC
                                                    </label>
                                                    <p class="mb-0" id="vtc1">
                                                    </p>
                                                </div>
                                                <div class="col-6 col-md-3 mb-12px d-flex flex-column">
                                                    <label class="form-label ps-0 font-semibold">
                                                        Post Office
                                                    </label>
                                                    <p class="mb-0" id="postOffice1">
                                                    </p>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <footer class="p-0 position-fixed bottom-0 z-99">
            <div class="footer-section bg-body-tertiary py-12px px-md-12px">
                <div class="container-fluid container-xxxl">
                    <div class="row">
                        <div class="col-12 d-flex justify-content-between align-items-center">
                            <a href="" class="text-decoration-underline font-medium fs-7">Back</a>
                            <div class="d-flex align-items-center gap-2">
                                <a class="btn btn-primary" id="btn_proccess_org_auth_preview">Next</a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </footer>
    </div>
</div>
<input type="hidden" id="txn">
<input type="hidden" id="block">
<script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/intlTelInput.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/organization/org-auth-signatory-preview.js"></script>
</body>
</html>