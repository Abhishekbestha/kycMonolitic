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
    <title>Organization Selection | LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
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
                    <img src="${pageContext.request.contextPath}/images/logotemplates/e4a1efd2760249b79b08d014cbcb8d9c.svg" id="rightlogo" class="logoImg object-fit-contain" width="40" height="40">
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
                        <h2 class="elp-stepsTitle">Select Your Organization Type</h2>
                        <p>
                            Choose the option that best describes your entity for an accurate and smooth registration.
                        </p>
                    </div>
                    <div class="col-12">
                        <div class="row justify-content-center">
                            <div class="col-12 col-md-8 col-lg-5" id="orgTypesContainer"></div>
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
                        <a href="" class="text-decoration-underline font-medium fs-7">Back</a>
                        <div class="d-flex align-items-center gap-2">
                            <a class="btn btn-primary px-4 fs-7" id="btn_procced_org_selection">Next</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </footer>


<%--                                <div class="col-12 col-md-6">--%>
<%--                                    <div class="container-fluid px-0 px-md-12px">--%>
<%--                                        <div class="row px-0 px-md-12px">--%>
<%--                                            <div class="col-12 px-0" id="startNewKycWrap">--%>
<%--                                                <div class="row">--%>

<%--                                                    <div class="col-12 mt-2 mb-3" id="startNewKycOptionsWrap">--%>
<%--                                                        <div class="row align-items-center px-12px">--%>

<%--                                                                <div class="form-check mb-3 ei-newKycOption-wrap ps-0 border rounded position-relative">--%>
<%--&lt;%&ndash;                                                            <span class="badge text-white ei-bg-primary px-12px position-absolute font-medium recommended-badge">&ndash;%&gt;--%>
<%--&lt;%&ndash;                                                                Recommended&ndash;%&gt;--%>
<%--&lt;%&ndash;                                                                <i class="fa-solid fa-thumbs-up"></i>&ndash;%&gt;--%>
<%--&lt;%&ndash;                                                            </span>&ndash;%&gt;--%>
<%--                                                                    <input class="form-check-input ei-newKycOption-input d-none"--%>
<%--                                                                           type="radio" name="createKycOptions" id="kycDigiLocker"--%>
<%--                                                                           value="roc">--%>
<%--                                                                    <label class="form-check-label d-block p-12px"--%>
<%--                                                                           for="kycDigiLocker">--%>
<%--                                                                        ROC Registered Company--%>
<%--                                                                    </label>--%>
<%--                                                                    <i class="fa fa-landmark ei-newKycOption-img me-2" aria-hidden="true"></i>--%>
<%--                                                                </div>--%>
<%--                                                                <div class="form-check mb-3 ei-newKycOption-wrap ps-0 border rounded position-relative">--%>
<%--                                                                    <input class="form-check-input ei-newKycOption-input d-none"--%>
<%--                                                                           type="radio" name="createKycOptions" id="partnership"--%>
<%--                                                                           value="partnership">--%>
<%--                                                                    <label class="form-check-label d-block p-12px"--%>
<%--                                                                           for="partnership">--%>
<%--                                                                        Partnership--%>
<%--                                                                    </label>--%>
<%--                                                                    <i class="fa fa-handshake ei-newKycOption-img me-2" aria-hidden="true"></i>--%>
<%--                                                                    &lt;%&ndash;                                                                    <img src="assets/logos/aadhar-logo.svg" width="50"&ndash;%&gt;--%>
<%--                                                                    &lt;%&ndash;                                                                         class="ei-newKycOption-img">&ndash;%&gt;--%>
<%--                                                                </div>--%>
<%--                                                                <div class="form-check mb-3 ei-newKycOption-wrap ps-0 border rounded position-relative">--%>
<%--                                                                    <input class="form-check-input ei-newKycOption-input d-none"--%>
<%--                                                                           type="radio" name="createKycOptions" id="kycAadhaarXml"--%>
<%--                                                                           value="sole">--%>
<%--                                                                    <label class="form-check-label d-block p-12px"--%>
<%--                                                                           for="kycAadhaarXml">--%>
<%--                                                                        Sole Proprietorship--%>
<%--                                                                    </label>--%>
<%--                                                                    <i class="fa fa-user-tie ei-newKycOption-img me-2" aria-hidden="true"></i>--%>
<%--&lt;%&ndash;                                                                    <img src="assets/logos/aadhar-logo.svg" width="50"&ndash;%&gt;--%>
<%--&lt;%&ndash;                                                                         class="ei-newKycOption-img">&ndash;%&gt;--%>
<%--                                                                </div>--%>
<%--                                                                <div class="form-check mb-3 ei-newKycOption-wrap ps-0 border rounded position-relative">--%>
<%--                                                                    <input class="form-check-input ei-newKycOption-input d-none"--%>
<%--                                                                           type="radio" name="createKycOptions"--%>
<%--                                                                           id="kycDocumentUpload" value="govt">--%>
<%--                                                                    <label class="form-check-label d-block p-12px"--%>
<%--                                                                           for="kycDocumentUpload">--%>
<%--                                                                        Government / Non-Governmental Organization--%>
<%--                                                                    </label>--%>
<%--                                                                    <i class="fa fa-people-group ei-newKycOption-img me-2" aria-hidden="true"></i>--%>
<%--&lt;%&ndash;                                                                    <img src="assets/icons/upload-documents.svg" width="30"&ndash;%&gt;--%>
<%--&lt;%&ndash;                                                                         class="ei-newKycOption-img">&ndash;%&gt;--%>
<%--                                                                </div>--%>
<%--                                                            </div>--%>
<%--                                                        </div>--%>
<%--                                                    </div>--%>
<%--                                                </div>--%>
<%--                                            </div>--%>
<%--                                        </div>--%>
<%--                                    </div>--%>
<%--                                </div>--%>

<%--                            </div>--%>
<%--                        </div>--%>
<%--                    </div>--%>
<%--                </div>--%>
<%--            </div>--%>
<%--        </div>--%>
<input type="hidden" id="txn">
<input type="hidden" id="block">

<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/organization/org-selection.js"></script>
</body>
</html>
