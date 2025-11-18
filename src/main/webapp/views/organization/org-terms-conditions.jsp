<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/22/2025
  Time: 2:33 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="author" content="eMudhra Limited">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>Download Terms & Conditions file, Sign & Upload Documents | LankaPay</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/cropper/css/cropper.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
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
                    <div class="col-12 mb-2 text-center">
                        <h2 class="elp-stepsTitle">
                            Download & Sign Terms and Conditions
                        </h2>
                        <p>
                            Download, sign, and return the document in accordance with the instructions provided.
                        </p>
                    </div>
                    <form id="addressProofForm">
                        <div class="row">
                            <div class="col-12 mb-12px">
                                <div class="row justify-content-center">
                                    <!-- Aadhaar-specific warning content -->
                                    <div class="col-12 px-6px" id="aadhaarGuidelinesWarning">
                                        <div class="alert bg-body-tertiary alert-dismissible border fade show pe-3 mb-12px" role="alert">
                                            <div class="border-bottom pb-2 mb-2">
                                                <p class="fs-7 mb-0 font-semibold">
                                                    Document Upload Guidelines
                                                </p>
                                            </div>
                                            <ul class="fs-8 mb-0 ps-3">
                                                <li class="mb-1 lh-1">
                                                    <strong>Prepare files:</strong>
                                                    Merge multi-page documents into a single PDF and ensure they are clear and legible.
                                                </li>
                                                <li class="lh-1">
                                                    <strong>File requirements:</strong>
                                                    PDF, JPG, or PNG formats only, with a maximum size of 5MB per file.
                                                </li>
                                            </ul>
                                        </div>
                                    </div>

                                    <div class="col-12 col-md-6 px-6px upload-field mb-12px">
                                        <label class="elp-form-label">
                                            Download Terms & Conditions Agreement
                                            <span class="text-danger">*</span>
                                        </label>
                                        <div>
                                            <div class="elp-border elp-rounded-base elp-box-shadow pt-3 pb-12px border-bottom-0 rounded-bottom-0">
                                                <div class="text-success px-12px">
                                                    <p class="fs-8 lh-sm mb-3">Download the agreement &
                                                        <span class="d-block">
                                                        have it duly signed by the authorized signatory.
                                                    </span>
                                                    </p>
                                                </div>
                                                <div class="bg-light border border-light-subtle p-2 elp-rounded-base mx-12px d-flex align-items-center gap-2">
                                                    <img src="${pageContext.request.contextPath}/images/pdf-icon.svg" width="24">
                                                    <div class="file-info">
                                                        <p class="font-semibold fs-8 mb-0">Terms & Conditions Agreement.pdf
                                                        </p>
                                                        <p class="text-muted mb-1 fs-9 mb-0">
                                                            523kb
                                                        </p>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                        <button type="button" class="btn btn-outline-tertiary w-100 fs-7 rounded-top-0" id="btn_doc_template">
                                            <i class="fa-solid fa-download me-1"></i>
                                            Download
                                        </button>
                                    </div>

                                    <div class="col-12 col-md-6" id="upload-lang-docs">
                                        <label for="fileUploadPlaceholderText" class="elp-form-label">
                                            Upload Document
                                            <span class="text-danger">*</span>
                                        </label>
                                        <div id="uploadBox">
                                            <div class="elp-filePreviewBox elp-box-shadow elp-border-dashed border-dark-subtle bg-light-subtle px-3 py-5 cursor-pointer elp-rounded-base display-flex flex-column justify-content-center align-items-center">
                                                <img src="${pageContext.request.contextPath}/images/icons/upload-documents-grey.svg" width="40">
                                                <span id="fileUploadPlaceholderText">Upload your signed T & C Agreement here</span>
                                                <input type="file" id="iptFileInput" name="org_terms_conditions_doc" accept=".pdf" data-upload='true' class="display-none" />
                                            </div>
                                            <span class="fs-8 text-secondary">
                                                <i class="fa-solid fa-info-circle"></i>
                                                Kindly submit the document in PDF format, not exceeding 5MB.
                                            </span>
                                        </div>

                                        <div id="previewContainer" class="elp-filePreviewBox elp-border elp-rounded-base mt-2 position-relative elp-box-shadow display-none">
                                            <div class="d-flex justify-content-between p-12px">
                                                <div class="d-flex align-items-center gap-2">
                                                    <div class="elp-uploaded-image elp-border border-light-subtle rounded d-flex flex-column justify-content-center align-items-center">
                                                        <img id="aadhaarXmlPreviewImage"
                                                             src="${pageContext.request.contextPath}/images/pdf-icon.svg"
                                                             class="object-fit-contain"
                                                             alt="Uploaded File Type"
                                                             width="36">
                                                    </div>
                                                    <div class="file-info d-flex flex-column">
                                                        <span id="fileInfo" class="mb-0 me-3 d-inline-block text-break fs-8"></span>
                                                        <span id="fileSize" class="mb-0 fs-8 text-secondary fs-9"></span>
                                                    </div>
                                                </div>
                                                <div class="d-flex align-items-center justify-content-between gap-2">
                                                    <div class="d-flex align-items-center">
                                                        <button
                                                                type="button"
                                                                class="remove-btn btn btn-outline-tertiary elp-border rounded-3 px-10px py-2"
                                                                id="removeBtn"
                                                                data-bs-toggle="tooltip"
                                                                data-bs-placement="top"
                                                                data-bs-title="Remove file">
                                                            <i class="fa-solid fa-xmark-circle fs-7"></i>
                                                        </button>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                        <span class="fs-7 text-danger display-none" id="uploadFrontImgFileInput_error"></span>
                                        <input type="hidden" id="uploadFrontImgFile" value="">
                                    </div>
                                </div>
                            </div>
                        </div>
                    </form>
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
                        <a href="org-mandate" class="text-decoration-underline font-medium fs-7">Back</a>
                        <div class="d-flex align-items-center gap-2">
                            <a class="btn btn-primary px-4 fs-7" id="btn_proceed_org_terms">Next</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </footer>
    <!-- Footer End -->

<input type="hidden" id="txn">
<input type="hidden" id="block">
<script>
    let totalPagesForProgress = "";
    let currentPageForProgress = "";
</script>
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/organization/org-terms-conditions.js"></script>
</body>
</html>

