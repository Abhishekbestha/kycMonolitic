<%-- Created by IntelliJ IDEA. User: 21701 Date: 9/23/2025 Time: 12:19 PM To change this template use File | Settings |
    File Templates. --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>

<head>
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>Track Application | LankaPay</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/jquery-ui/jquery-ui.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/international-telephone-input.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/cropper/css/cropper.min.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/plugins/pagination/css/simplePagination.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery-ui/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/cropper/scripts/cropper.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/pagination/js/jquery.simplePagination.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
</head>

<body>
<header>
    <nav class="navbar navbar-expand-lg bg-white border-bottom fixed-top">
        <div class="container">
            <a class="navbar-brand p-0 m-0 d-inline-flex align-items-center" href="#">
                <img src="${pageContext.request.contextPath}/images/logo-templates/e4a1efd2760249b79b08d014cbcb8d9c.svg"
                     id="rightlogo" class="logoImg object-fit-contain me-2" width="40" height="40">
                <span class="border-start border-secondary ps-2 font-medium elp-text-primary">
                                Track Application Status
                            </span>
            </a>
            <div>
                <a href="#" class="elp-text-primary ps-2" id="logout">
                    <i class="fa-solid fa-right-from-bracket rotate-180"></i>
                    Logout
                </a>
            </div>
        </div>
    </nav>
</header>
<main class="container elp-login-section pt-4">
    <div class="row">
        <div class="col-12 mb-2">
            <h6 class="elp-stepsTitle elp-text-primary fs-5 mb-1">
                Welcome Back, Applicant
            </h6>
            <p class="fs-8 text-muted" style="display: none">
                Your active Digital Signature Application -
                <span class="font-semibold"></span>
            </p>
        </div>
    </div>
    <!-- Tabs -->
    <ul class="row nav nav-tabs border-bottom-0 px-6px mb-3" id="myTab" role="tablist">
        <li class="col-6 col-md-5 col-lg-4 d-flex nav-item px-6px " role="presentation">
            <button type="button"
                    class="elp-nav-link active w-100 text-start p-12px elp-rounded-base border bg-transparent flex-grow-1"
                    id="current-tab" data-bs-toggle="tab" data-bs-target="#current" role="tab">
                <%-- <span
                    class="d-block fs-6 font-medium elp-text-primary elp-nav-border mb-2 pb-2 mt-1">Active
                    Applications</span>--%>
                <div class="d-flex flex-row align-items-center justify-content-between">
                    <span class="fw-semibold elp-text-primary">Current Application</span>
                    <span class="d-block fs-8">
                    <strong class="me-1">Status:</strong>
                    <span class="badge bg-warning py-6px px-12px rounded-3 fs-9 font-semibold text-dark elp-box-shadow">Pending</span>
                </span>
                </div>

                <div class="d-block mt-4 w-100">
                    <div class="progress position-relative" style="height: 15px; border-radius: 5px;">
                        <div class="progress-bar rounded-3"
                             style="width:0%" role="progressbar"
                             aria-valuenow="0"
                             aria-valuemin="0"
                             aria-valuemax="100">
                        </div>
                        <span class="position-absolute w-100 text-center fs-8 font-semibold"
                              style="top: 50%; left: 0; transform: translateY(-50%); z-index: 10; color: #333;"
                              id="progress-percentage-overlay">0%</span>
                    </div>
                </div>
            </button>
        </li>
        <li class="col-6 col-md-5 col-lg-4 d-flex nav-item px-6px" role="presentation">
            <button type="button"
                    class="elp-nav-link w-100 text-start p-12px elp-rounded-base border bg-transparent flex-grow-1"
                    id="active-tab" data-bs-toggle="tab" data-bs-target="#active" role="tab">
                <%-- <span
                    class="elp-nav-border d-block fs-6 font-medium elp-text-primary mb-2 pb-2 mt-1">--%>
                    <div class="fw-semibold text-center elp-text-primary mb-2">Active Applications</div>
                    <div class="d-flex justify-content-around align-items-center">
                        <div>
                            <div class="h5 mb-0 text-primary" id="activeKycCount">0</div>
                            <small class="text-muted">KYC</small>
                        </div>
                        <div class="mx-3 divider-line"></div>
                        <div>
                            <div class="h5 mb-0 text-primary" id="activePlansCount">0</div>
                            <small class="text-muted">eSign</small>
                        </div>
                    </div>

            </button>
        </li>
        <li class="col-6 col-md-5 col-lg-4 d-flex nav-item px-6px" role="presentation">
            <button type="button"
                    class="elp-nav-link w-100 text-start p-12px elp-rounded-base border bg-transparent flex-grow-1"
                    id="historical-tab" data-bs-toggle="tab" data-bs-target="#historical" role="tab">
                <%-- <span
                    class="elp-nav-border d-block fs-6 font-medium elp-text-primary mb-2 pb-2 mt-1">--%>
                    <div class="fw-semibold text-center elp-text-primary mb-2">Historical Applications</div>
                    <div class="d-flex justify-content-around align-items-center">
                        <div>
                            <div class="h5 mb-0 text-primary" id="historicalKycCount">0</div>
                            <small class="text-muted">KYC</small>
                        </div>
                        <div class="mx-3 divider-line" ></div>
                        <div>
                            <div class="h5 mb-0 text-primary" id="historicalPlansCount">0</div>
                            <small class="text-muted">eSign</small>
                        </div>
                    </div>
            </button>
        </li>
    </ul>
    <!-- Tab Contents -->
    <div class="tab-content" id="myTabContent">
        <!-- Current Application -->
        <div class="tab-pane fade show active" id="current" role="tabpanel">
            <div class="" id="applicant-info-div">
                <div class="border-bottom elp-border-primary d-flex justify-content-between align-items-center py-12px mb-12px">
                    <h6 class="font-medium elp-text-primary fs-5 mb-0">Current Application</h6>
                    <button id="listInfoback" class="border-0 bg-transparent font-medium elp-text-primary">
                        <i class="fa-solid fa-arrow-left"></i>
                        Back
                    </button>
                </div>
                <div class="section trackOrder enrolmentBg dscPanelIndex enrolPanel" id="autoHeight">
                    <div id="Body_validPage" class="row">
                        <div class="col-12 user-section mb-4">
                            <div class="border elp-rounded-base">
                                <div class="border-bottom elp-border-primary d-flex justify-content-between align-items-center px-12px py-3 mb-12px">
                                    <h6 class="font-medium elp-text-primary fs-6 mb-0">Applicant Information
                                    </h6>
                                </div>
                                <div class="row trackOrder px-12px pt-2">
                                    <div class="col-12 col-md-3 mb-3">
                                                    <span class="fs-8 text-muted d-block">
                                                        Application No
                                                    </span>
                                        <span class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100" id="applicantNo">
                                                    </span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3">
                                                    <span class="fs-8 text-muted d-block">
                                                        Name
                                                    </span>
                                        <span class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantName">
                                                    </span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3">
                                                    <span class="fs-8 text-muted d-block">
                                                        Email
                                                    </span>
                                        <span class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantEmailID">
                                                    </span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3">
                                                    <span class="fs-8 text-muted d-block">
                                                        Mobile
                                                    </span>
                                        <span class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantNumber">
                                                    </span>
                                    </div>

                                    <div class="col-12 col-md-3 mb-3">
                                                    <span class="fs-8 text-muted d-block">
                                                        NIC
                                                    </span>
                                        <span
                                                class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantPan">
                                                    </span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3">
                                                    <span class="fs-8 text-muted d-block">
                                                        KYC Type
                                                    </span>
                                        <span
                                                class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantKycType">
                                                    </span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3">
                                                    <span class="fs-8 text-muted d-block">
                                                        User Role
                                                    </span>
                                        <span
                                                class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantUserRole">
                                                    </span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3 display-none" id="CertificateDiv">
                                                    <span class="fs-8 text-muted d-block">
                                                        Certificate
                                                    </span>
                                        <span
                                                class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantCertificate"></span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3" id="orgDetailsDiv">
                                                    <span class="fs-8 text-muted d-block">
                                                        Organization Name
                                                    </span>
                                        <span
                                                class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantOrgName"></span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3" id="orgTypeDiv">
                                                    <span class="fs-8 text-muted d-block">
                                                        Organization Type
                                                    </span>
                                        <span
                                                class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="applicantOrgType"></span>
                                    </div>
                                    <div class="col-12 col-md-3 mb-3" id="usernameDiv">
                                                    <span class="fs-8 text-muted d-block">
                                                        Username
                                                    </span>
                                        <span
                                                class="fs-7 font-medium text-ellipsis overflow-hidden d-block mw-100"
                                                id="username"></span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="row">
                    <div class="col-12 col-md-7 kycInfo mb-4" id="RefundDiv">
                        <div class="border elp-rounded-base">
                            <div class="border-bottom elp-border-primary px-12px py-3">
                                <div class="row align-items-center">
                                    <div class="col-12 col-md-6">
                                        <h6 class="font-medium elp-text-primary fs-6 mb-0">
                                            KYC Enrollment Info
                                        </h6>
                                    </div>
                                    <div
                                            class="col-12 col-md-6 d-flex align-items-center justify-content-end gap-3">
                                        <div id="continueKYCDiv"
                                             class="display-none">
                                            <a href="javascript:"
                                               class="border-0 bg-transparent font-medium elp-text-primary  fs-10 pe-3"
                                               id="continueKYCBtn">Continue KYC</a>
                                        </div>
                                        <div id="cancelKYCDiv" class="border-end border-secondary display-none">
                                            <a href="javascript:" class="text-danger font-medium fs-8 pe-3"
                                               id="cancelKYCBtn">
                                                Cancel KYC
                                            </a>
                                        </div>
                                        <div class="border-end border-secondary display-none" id="refundBtn"
                                             style="display:none;">
                                            <a href="javascript:" id="btnRecheck"
                                               onclick="cancelDSCApplication()"
                                               class="text-danger font-medium fs-8 pe-3">
                                                Reject Application
                                                <i class="fa-solid fa-circle-info"></i>
                                            </a>
                                        </div>
                                        <div class="border-end border-secondary display-none"
                                             style="display:none;">
                                            <a href="javascript:" class="elp-text-primary font-medium fs-8"
                                               id="viewKYCHistory">
                                                KYC History
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="row trackOrder px-12px pt-2">
                                <div class="col-12 timeline pt-1" id="actionGridSpan"></div>
                            </div>
                        </div>
                    </div>

                    <div class="col-12 col-md-5 kycInfo mb-4">
                        <div class="border elp-rounded-base">
                            <div class="border-bottom elp-border-primary px-12px py-3">
                                <div class="row align-items-center">
                                    <div class="col-12">
                                        <h6 class="font-medium elp-text-primary fs-6 mb-0">
                                            Approval / Downloads
                                        </h6>
                                    </div>
                                </div>
                            </div>
                            <div class="row trackOrder px-12px pt-2">
                                <div class="col-12 timeline" id="approvalHtmlContent"></div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <%-- <div class="display-none table-responsive elp-border elp-rounded-base elp-box-shadow" --%>
            <%-- id="applicant-list-div">--%>
            <%-- <table class="table mb-0">--%>
            <%-- <thead>--%>
            <%-- <tr>--%>
            <%-- <th>Application No</th>--%>
            <%-- <th>KYC Type</th>--%>
            <%-- <th>User Role</th>--%>
            <%-- <th>Organization</th>--%>
            <%-- <th>Status</th>--%>
            <%-- <th>Valid From</th>--%>
            <%-- <th>Valid Till</th>--%>
            <%-- <th>Action</th>--%>
            <%-- </tr>--%>
            <%-- </thead>--%>
            <%-- <tbody
                id="applicationTableBody">
                </tbody>--%>
            <%-- </table>--%>
            <%-- </div>--%>

        </div>

        <!-- Active Applications -->
        <div class="tab-pane fade" id="active" role="tabpanel">
            <div class="border-bottom elp-border-primary py-12px mb-12px">
                <h6 class="font-medium elp-text-primary fs-5 mb-0">KYC Accounts</h6>
            </div>
            <div class="table-responsive elp-border elp-rounded-base elp-box-shadow mb-3"
                 id="applicant-list-div">

                <table class="table mb-0">
                    <thead>
                    <tr>
                        <th>Application No</th>
                        <th>KYC Type</th>
                        <th>User Role</th>
                        <th>Organization</th>
                        <th>Status</th>
                        <th>Valid From</th>
                        <th>Valid Till</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody id="applicationTableBody"></tbody>
                </table>
                <div class="d-flex align-items-center justify-content-end p-2">
                    <div id="kycAccountsPagination" class="pb-0"></div>
                </div>
            </div>

            <div class="border-bottom elp-border-primary py-12px mb-12px">
                <h6 class="font-medium elp-text-primary fs-5 mb-0">Active Plans</h6>
            </div>
            <div class="table-responsive elp-border elp-rounded-base elp-box-shadow mb-3">
                <p id="noActivePlans" class="p-2 mb-0">No Active Plans.</p>
                <table id="activePlans" class="table mb-0">
                    <thead>
                    <tr>
                        <th>Application No</th>
                        <th>Plan Description</th>
                        <%-- <th>Plan Type</th>--%>
                        <th>KYC Type</th>
                        <th>Organization Name</th>
                        <th>Payment Status</th>
                        <th>Valid From</th>
                        <th>Valid To</th>
                    </tr>
                    </thead>
                    <tbody>
                    <!-- Data will be populated dynamically via JavaScript -->
                    </tbody>
                </table>
                <div class="d-flex justify-content-end align-items-center p-2">
                    <div id="activePlansPagination" class="pb-0"></div>
                </div>
            </div>


        </div>

        <!-- Historical Applications -->
        <div class="tab-pane fade" id="historical" role="tabpanel">
            <div class="border-bottom elp-border-primary py-12px mb-12px">
                <h6 class="font-medium elp-text-primary fs-5 mb-0">KYC Accounts</h6>
            </div>
            <div class="table-responsive elp-border elp-rounded-base elp-box-shadow mb-3"
                 id="applicant-historical-list-div">
                <p id="noHistoricalAccounts" class="p-2 mb-0">No Historical KYC Accounts Found</p>
                <table id="historicalAccountsTable" class="table mb-0 display-none">
                    <thead>
                    <tr>
                        <th>Application No</th>
                        <th>KYC Type</th>
                        <th>Role</th>
                        <th>Organization Name</th>
                        <th>Status</th>
                        <th>Created Date</th>
                        <th>Expiry Date</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody id="historicalAccountsTableBody">
                    <!-- Data will be populated dynamically via JavaScript -->
                    </tbody>
                </table>
                <div class="d-flex justify-content-end align-items-center p-2">
                    <div id="historicalAccountsPagination" class="pb-0"></div>
                </div>
            </div>
            <div class="border-bottom elp-border-primary py-12px mb-12px">
                <h6 class="font-medium elp-text-primary fs-5 mb-0">Historical Plans</h6>
            </div>
            <div class="table-responsive elp-border elp-rounded-base elp-box-shadow">
                <p id="noHistoricalPlan" class="p-2 mb-0">No Historical Plans.</p>
                <table id="historicalPlan" class="table display-none">
                    <thead>
                    <tr>
                        <th>Application No</th>
                        <th>Plan Description</th>
                        <%-- <th>Plan Type</th>--%>
                        <th>KYC Type</th>
                        <th>Organization Name</th>
                        <th>Payment Status</th>
                        <th>Valid From</th>
                        <th>Valid To</th>
                    </tr>
                    </thead>
                    <tbody id="historicalPlansTableBody">
                    <!-- Data will be populated dynamically via JavaScript -->
                    </tbody>
                </table>
                <div class="d-flex justify-content-end align-items-center p-2">
                    <div id="historicalPlansPagination" class="pb-0"></div>
                </div>
            </div>
        </div>

    </div>
</main>

<!-- Reupload Modal -->
<div class="modal fade" id="reuploadModal" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1"
     aria-labelledby="reuploadModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-header">
                <h1 class="modal-title fs-5" id="reuploadModalLabel">Reupload Document</h1>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <form id="reuploadForm">
                    <input type="hidden" id="reuploadType" value="">
                    <div id="reuploadFormContent">
                        <!-- Dynamic content will be populated by JavaScript -->
                    </div>
                </form>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-tertiary px-4 fs-7"
                        data-bs-dismiss="modal">Cancel
                </button>
                <button type="button" class="btn btn-primary px-4 fs-7" id="reuploadModalSubmitBtn"
                        onclick="handleReupload()">Submit
                </button>
            </div>
        </div>
    </div>
</div>

<!-- Video Recording Instructions Offcanvas -->
<div class="offcanvas offcanvas-end mx-12px my-12px elp-rounded-base" data-bs-backdrop="static"
     tabindex="-1" id="elp-videoRecordInstructionsOC_Track" aria-labelledby="videoRecordInstructionsLabel">
    <div class="offcanvas-header">
        <h5 class="offcanvas-title" id="videoRecordInstructionsLabel">Guidelines</h5>
        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Close"></button>
    </div>
    <div class="offcanvas-body">
        <div class="row">
            <div class="col-12">
                <!-- Recording message -->
                <p
                        class="text-danger font-medium bg-danger bg-opacity-10 p-12px elp-rounded-base lh-sm fs-8 mb-4">
                    When your video recording has started, please follow the instructions below.
                </p>

                <!-- Instruction to read -->
                <div class="mb-3 fs-8 d-flex align-items-center gap-2">
                    <button type="button" class="btn btn-light btn-sm py-1 fs-8 rounded-3">
                        Read
                    </button>
                    <p class="mb-0">
                        <strong class="text-dark" id="track_name_applicant"></strong>, applied for
                        <strong class="text-dark">eSign</strong> with LankaPay.
                        <span class="d-block">
                                        <span class="font-bold elp-text-primary" id="track_video_code"></span>
                                        is the Code for this Video.
                                    </span>
                    </p>
                </div>

                <!-- Instruction to show -->
                <div class="mb-3 fs-8 d-flex align-items-center gap-2">
                    <button type="button" class="btn btn-light btn-sm py-1 fs-8 rounded-3">
                        Show
                    </button>
                    <p class="mb-0">
                        <strong>Identical Proof</strong>
                    </p>
                </div>
            </div>
            <div class="">
                <ul class="instructions-list fs-8 ps-4" id="instructions-list-video-track">
                    <li>Use a device with a good-quality camera. If you don't have a working camera in your
                        Desktop/Laptop, please connect an external camera and allow this application to
                        access your
                        webcam.
                    </li>
                    <li>Some laptops have a physical shutter that you can toggle back and forth across the
                        lens. Before
                        capturing a video, check the camera lens and make sure the shutter is open.
                    </li>
                    <li>Ensure proper lighting to illuminate your face clearly and do not sit in a position
                        where the
                        bright light is shining at you.
                    </li>
                    <li>Position the camera at eye level for a natural and clear view of your face and
                        ensure your face
                        is well-centered and takes up a significant portion of the frame. Ensure that you
                        are the only
                        person in the frame, avoid backlight and avoid placing your face too close to the
                        edges of the
                        frame.
                    </li>
                    <li>Make sure there are no objects, such as hands or other items, obstructing your face
                        during the
                        recording and keep the area in front of the camera clear to avoid any unintentional
                        blockage.
                    </li>
                    <li>Keep the recording device stable to avoid shaky footage. Minimize movement during
                        the recording
                        to ensure a clear and steady video. Avoid accessories that might obstruct facial
                        features (e.g.,
                        sunglasses) and wear clothing that doesn't cover your face.
                    </li>
                    <li>Preview the video before submission to ensure clarity and check for any issues like
                        poor
                        lighting, unclear visuals, or background distractions.
                    </li>
                </ul>
            </div>
        </div>
    </div>
</div>

<!-- Continue KYC Modal -->
<div class="modal fade" id="continueKycModal" data-bs-backdrop="static" data-bs-keyboard="false"
     tabindex="-1" aria-labelledby="reuploadModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-header">
                <h1 class="modal-title fs-5" id="continueKycModalLabel">Continue Kyc</h1>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <p>
                    You will be redirected to continue your KYC process. Do you want to proceed?
                </p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-tertiary px-4 fs-7"
                        data-bs-dismiss="modal">Cancel
                </button>
                <button type="button" id="continueKycProceedBtn"
                        class="btn btn-primary px-4 fs-7">Proceed
                </button>
            </div>
        </div>
    </div>
</div>

<!-- logout Modal -->
<div class="modal fade" id="logoutModal" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1"
     aria-labelledby="reuploadModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-lg modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-header">
                <h1 class="modal-title fs-5" id="logoutModalLabel">Continue Kyc</h1>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <p>
                    Are you sure you want to logout?
                </p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-tertiary px-4 fs-7"
                        data-bs-dismiss="modal">Cancel
                </button>
                <button type="button" id="logoutModalProceedBtn"
                        class="btn btn-primary px-4 fs-7">Proceed
                </button>
            </div>
        </div>
    </div>
</div>

</body>
<input type="hidden" id="txn">
<input type="hidden" id="currentEncId">
<script src="${pageContext.request.contextPath}/js/track-status/track-application.js"></script>
</html>
