<%--
  Created by IntelliJ IDEA.
  User: 23596
  Date: 02-04-2025
  Time: 14:08
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="author" content="eMudhra Limited">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lankapaytitle.png">
    <title>Upload Documents | LankaPay</title>

    <link href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/plugins/cropper/css/cropper.min.css">

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/cropper/scripts/cropper.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
    <script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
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
                        <h5 class="offcanvas-title" id="offcanvasNavbarLabel">Offcanvas</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Close"></button>
                    </div>
                    <div class="offcanvas-body">
                        <div class="container-fluid">
                            <div class="row justify-content-center justify-content-lg-end">
                                <div class="col-7 d-lg-flex align-items-lg-center justify-content-lg-end">
                                    <div>
                                        <ul class="navbar-nav justify-content-lg-end flex-grow-1 pe-3 text-center">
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
            <div class="col-12 col-md-9">
                <div class="row">
                    <div class="col-12 mb-3 text-center">
                        <h2 class="elp-stepsTitle">Help Us Verify Your Identity</h2>
                        <p>Help us maintain a secure platform by confirming your identity information</p>
                    </div>
                    <form id="addressProofForm">
                        <div class="row px-6px">
                            <div class="col-12 col-sm-6 col-lg-4 px-6px mb-12px">
                                <label for="proofOfAddress" class="elp-form-label">
                                    Proof Of Address
                                    <span class="text-danger">*</span>
                                </label>
                                <select class="form-select" id="proofOfAddress" required>
                                    <option value="" disabled>Select Proof Of Address</option>
                                    <option value="passport">Passport</option>
                                    <option value="nic_proof">NIC</option>
                                    <option value="voters" class="display-none">Voters Identity Card</option>
                                    <option value="aadhaar" class="display-none">Aadhaar Card</option>
                                </select>
                                <span class="fs-7 text-danger display-none" id="msgproofOfAddress"></span>
                            </div>

                            <div class="col-12 col-sm-6 col-lg-4 px-6px mb-12px display-none" id="identityNumberContainer">
                                <label for="identityNumber" class="elp-form-label">
                                    Identity Number
                                    <span class="text-danger">*</span>
                                </label>
                                <input type="text" class="form-control text-uppercase" id="identityNumber" placeholder="Enter your ID">
                                <span class="fs-7 text-danger display-none" id="msgidentityNumberContainer"></span>
                            </div>

                            <div class="col-12 col-sm-6 col-lg-4 px-6px mb-12px display-none" id="expiryDateContainer">
                                <label for="expiryDate" class="elp-form-label">
                                    Expiry Date
                                    <span class="text-danger">*</span>
                                </label>
                                <div class="position-relative">
                                    <input type="text" class="form-control" id="expiryDate" placeholder="DD-MM-YYYY">
                                    <i class="fa-solid fa-calendar position-absolute top-50 end-0 translate-middle-y me-12px"></i>
                                </div>
                                <span class="fs-7 text-danger display-none" id="msgexpiryDateContainer"></span>
                            </div>

                            <!-- Upload images section - FIXED LAYOUT HERE -->
                            <div class="col-12">
                                <div class="row">
                                    <!-- Aadhaar-specific warning content -->
                                    <div class="display-none col-12" id="aadhaarGuidelinesWarning">
                                        <div class="alert bg-body-tertiary alert-dismissible border fade show pe-3" role="alert">
                                            <div class="border-bottom pb-2 mb-12px">
                                                <p class="fs-7 mb-0 font-semibold">
                                                    Aadhaar Upload Guidelines
                                                </p>
                                            </div>
                                            <ol class="fs-8 mb-0 ps-3">
                                                <li class="mb-1">
                                                    Kindly ensure clear Aadhaar image with readable QR code is uploaded.
                                                </li>
                                                <li class="mb-1">
                                                    Please check if Aadhaar no is properly masked on front and reverse side at all places after uploading.
                                                </li>
                                            </ol>
                                        </div>
                                    </div>
                                    <!-- Upload Front Image -->
                                    <div class="col-12 col-md-6 px-6px mb-12px display-none" id="uploadFrontContainer">
                                        <label for="frontImage" class="elp-form-label">
                                            Upload Front Image
                                            <span class="text-danger">*</span>
                                        </label>
                                        <div id="uploadFrontImgUploadBox" class="elp-box-shadow elp-border-dashed border-dark-subtle bg-light-subtle px-3 py-5 cursor-pointer elp-rounded-base display-flex flex-column justify-content-center align-items-center">
                                            <img src="${pageContext.request.contextPath}/images/icons/upload-documents-grey.svg" width="40">
                                            <span>Click to upload file</span>
                                            <input type="file" id="frontImage" accept="image/jpeg,image/png" class="display-none">
                                        </div>
                                        <div class="elp-filePreviewBox elp-border elp-rounded-base mt-2 position-relative elp-box-shadow display-none" id="uploadFrontImgContainer">
                                            <div class="d-flex justify-content-between p-12px">
                                                <img id="uploadFrontImgPreviewImage" src=""
                                                     class="elp-uploaded-image mw-100 h-auto rounded object-fit-contain image-thumb border border-light-subtle"
                                                     alt="Uploaded File Preview">
                                                <div>
                                                    <span class="mb-0 me-3 d-inline-block text-break fs-8" id="uploadFrontImgFileInfo"></span>
                                                    <span class="mb-0 fs-8 text-secondary fs-9" id="uploadFrontImgFileSize"></span>
                                                </div>
                                                <!--Download-->
                                                <div class="d-flex align-items-center justify-content-between gap-2">

                                                    <div class="d-flex align-items-center">
                                                        <button
                                                                type="button"
                                                                class="btn btn-outline-tertiary elp-border border-end-0 rounded-3 rounded-end-0 px-10px py-2"
                                                                id="uploadFrontImgDwnldBtn"
                                                                data-bs-toggle="tooltip"
                                                                data-bs-placement="top"
                                                                data-bs-title="Download file">
                                                            <i class="fa-solid fa-download fs-7"></i>
                                                        </button>
                                                        <button
                                                                type="button"
                                                                class="btn btn-outline-tertiary elp-border border-end-0 rounded-0 display-none px-10px py-2"
                                                                id="uploadFrontImgEditBtn"
                                                                data-bs-toggle="tooltip"
                                                                data-bs-placement="top"
                                                                data-bs-title="Edit file">
                                                            <i class="fa-solid fa-pen-to-square fs-7"></i>
                                                        </button>
                                                        <button
                                                                type="button"
                                                                class="btn btn-outline-tertiary elp-border rounded-3 rounded-start-0 display-none px-10px py-2"
                                                                id="uploadFrontImgRemoveBtn"
                                                                data-bs-toggle="tooltip"
                                                                data-bs-placement="top"
                                                                data-bs-title="Remove file">
                                                            <i class="fa-solid fa-xmark-circle fs-7"></i>
                                                        </button>
                                                    </div>
                                                </div>
                                                <!--End-->
                                            </div>
                                        </div>
                                        <span class="fs-8 text-secondary">
                                            <i class="fa-solid fa-info-circle"></i>
                                            Upload image in JPEG or PNG format with less than 5 Mb.
                                        </span>
                                        <span class="fs-7 text-danger display-none" id="uploadFrontImgFileInput_error"></span>
                                        <input type="hidden" id="uploadFrontImgFile"  value="">
                                    </div>

                                    <!-- Upload Back Image - POSITIONED SIDE BY SIDE WITH FRONT IMAGE -->
                                    <div class="col-12 col-md-6 px-6px mb-12px display-none" id="uploadBackContainer">
                                        <label for="backImage" class="elp-form-label">
                                            Upload Back Image
                                            <span class="text-danger">*</span>
                                        </label>
                                        <div
                                                class="elp-box-shadow elp-border-dashed border-dark-subtle bg-light-subtle px-3 py-5 cursor-pointer elp-rounded-base display-flex flex-column justify-content-center align-items-center"
                                                id="uploadBackImgUploadBox">
                                            <img src="${pageContext.request.contextPath}/images/icons/upload-documents-grey.svg" width="40">
                                            <span>Click to upload file</span>
                                            <input type="file" id="backImage" accept="image/jpeg,image/png" class="display-none">
                                        </div>
                                        <div class="elp-filePreviewBox elp-border elp-rounded-base mt-2 position-relative elp-box-shadow display-none" id="uploadBackImgPreviewContainer">
                                            <div class="d-flex justify-content-between p-12px">
                                                <img id="uploadBackImgPreviewImage" src=""
                                                     class="elp-uploaded-image object-fit-contain elp-border rounded-3 image-thumb"
                                                     alt="Uploaded File Preview">
                                                <div>
                                                    <span class="mb-0 me-3 d-inline-block text-break fs-8" id="uploadBackImgFileInfo"></span>
                                                    <span class="mb-0 fs-8 text-secondary fs-9" id="uploadBackImgFileSize"></span>
                                                </div>
                                                <!--Download-->
                                                <div class="d-flex align-items-center justify-content-between gap-2">
                                                    <div class="d-flex align-items-center">
                                                        <button
                                                                type="button"
                                                                class="btn btn-outline-tertiary border border-end-0 rounded rounded-start rounded-end-0 px-3"
                                                                id="uploadBackImgDwnldBtn"
                                                                data-bs-toggle="tooltip"
                                                                data-bs-placement="top"
                                                                data-bs-title="Download">
                                                            <i class="fa-solid fa-download fs-7"></i>
                                                        </button>
                                                        <button
                                                                type="button"
                                                                class="btn btn-outline-tertiary border border-end-0 rounded-0 display-none px-3"
                                                                id="uploadBackImgEditBtn"
                                                                data-bs-toggle="tooltip"
                                                                data-bs-placement="top"
                                                                data-bs-title="Edit">
                                                            <i class="fa-solid fa-pen-to-square fs-7"></i>
                                                        </button>
                                                        <button
                                                                type="button"
                                                                class="btn btn-outline-tertiary border rounded rounded-start-0 display-none px-3"
                                                                id="uploadBackImgRemoveBtn"
                                                                data-bs-toggle="tooltip"
                                                                data-bs-placement="top"
                                                                data-bs-title="Remove">
                                                            <i class="fa-solid fa-xmark-circle fs-7"></i>
                                                        </button>
                                                    </div>
                                                </div>
                                                <!--end-->
                                            </div>
                                        </div>
                                        <span class="fs-8 text-secondary">
                                            <i class="fa-solid fa-info-circle"></i>
                                            Upload image in JPEG or PNG format with less than 5 Mb.
                                        </span>
                                        <span class="fs-7 text-danger display-none" id="uploadBackImgFileInput_error"></span>
                                        <input type="hidden" id="hdnuploadBackImgFile" value="">
                                    </div>
                                    <span class="fs-7 text-danger display-none" id="common_error"></span>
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
<%--                        <a href="" class="text-decoration-underline font-medium fs-7">Back</a>--%>
                        <div class="d-flex align-items-center gap-2">
                            <a class="btn btn-primary fs-7 px-4" id="btnProcessProofOfAddrDetails">Next</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </footer>
    <!-- Footer End -->
    <!--ImgViewerModal-->
    <div class="modal fade" id="cropperModal" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="cropperModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-lg modal-dialog-centered modal-dialog-scrollable">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title">Edit Image</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="col-md-12">
                        <div class="row">
                            <div class="col-12 col-md-8">
                                <div class="row">

                                    <!-- Cropper Section -->
                                    <div class="col-12">
                                        <div id="cropperSection">
                                            <img id="cropImage" src="" alt="To Crop">
                                        </div>
                                    </div>
                                    <!-- Preview Section -->
                                    <div class="col-12 display-none" id="previewSection">
                                        <h6>Preview</h6>
                                        <div id="preview-container" class="elp-previewContainer mb-2"></div>
                                    </div>
                                </div>
                            </div>
                            <div class="col-12 col-md-4 ps-md-4">
                                <label class="elp-form-label text-start text-muted font-semibold d-block mb-2 ps-0">
                                    Zoom Image
                                </label>
                                <div class="d-flex justify-content-start gap-2 mb-3">
                                    <button
                                            type="button"
                                            class="btn btn-outline-tertiary py-1 px-10px rounded-circle"
                                            onclick="zoom(0.1)"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Zoom In">
                                        <i class="fa-solid fa-magnifying-glass-plus fs-8"></i>
                                    </button>
                                    <button
                                            type="button"
                                            class="btn btn-outline-tertiary py-1 px-10px rounded-circle"
                                            onclick="zoom(-0.1)"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Zoom Out">
                                        <i class="fa-solid fa-magnifying-glass-minus fs-8"></i>
                                    </button>
                                </div>
                                <label class="elp-form-label text-start text-muted font-semibold d-block mb-2 ps-0">
                                    Pan Image
                                </label>
                                <div class="d-flex justify-content-start gap-2 mb-3">
                                    <button
                                            type="button"
                                            class="btn btn-outline-tertiary elp-imgEditorOptions rounded-circle"
                                            onclick="pan(10,0)"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Pan Right">
                                        <i class="fa-solid fa-arrow-right fs-8"></i>
                                    </button>
                                    <button
                                            type="button"
                                            class="btn btn-outline-tertiary elp-imgEditorOptions rounded-circle"
                                            onclick="pan(-10,0)"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Pan Left">
                                        <i class="fa-solid fa-arrow-left fs-8"></i>
                                    </button>
                                    <button
                                            type="button"
                                            class="btn btn-outline-tertiary elp-imgEditorOptions rounded-circle"
                                            onclick="pan(0,-10)"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Pan Up">
                                        <i class="fa-solid fa-arrow-up fs-8"></i>
                                    </button>
                                    <button
                                            type="button"
                                            class="btn btn-outline-tertiary elp-imgEditorOptions rounded-circle"
                                            onclick="pan(0,10)"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Pan Down">
                                        <i class="fa-solid fa-arrow-down fs-8"></i>
                                    </button>
                                </div>
                                <div class="row">
                                    <div class="col-6">
                                        <label class="elp-form-label text-start text-muted font-semibold d-block mb-2 ps-0">
                                            Flip Image
                                        </label>
                                        <div class="d-flex justify-content-start gap-2 mb-3">
                                            <button
                                                    type="button"
                                                    class="btn btn-outline-tertiary elp-imgEditorOptions rounded-circle"
                                                    onclick="flipX()"
                                                    data-bs-toggle="tooltip"
                                                    data-bs-placement="top"
                                                    data-bs-title="Flip Vertical">
                                                <img src="${pageContext.request.contextPath}/images/icons/flip-horizontal.svg" width="14">
                                            </button>
                                            <button
                                                    type="button"
                                                    class="btn btn-outline-tertiary elp-imgEditorOptions rounded-circle"
                                                    onclick="flipY()"
                                                    data-bs-toggle="tooltip"
                                                    data-bs-placement="top"
                                                    data-bs-title="Flip Horizontal">
                                                <img src="${pageContext.request.contextPath}/images/icons/flip-vertical.svg" width="14">
                                            </button>
                                        </div>
                                    </div>
                                    <div class="col-6">
                                        <label class="elp-form-label text-start text-muted font-semibold d-block mb-2 ps-0">
                                            Rotate Image
                                        </label>
                                        <div class="mb-3">
                                            <button
                                                    type="button"
                                                    class="btn btn-outline-tertiary elp-imgEditorOptions rounded-circle"
                                                    onclick="rotate(90)"
                                                    data-bs-toggle="tooltip"
                                                    data-bs-placement="top"
                                                    data-bs-title="Rotate 90deg">
                                                <i class="fa-solid fa-arrow-rotate-left fs-8"></i>
                                            </button>
                                        </div>
                                    </div>
                                </div>
                                <label class="elp-form-label text-start text-muted font-semibold d-block mb-2 ps-0">
                                    More Options
                                </label>
                                <div class="d-flex flex-wrap gap-2">
                                    <button
                                            type="button"
                                            class="btn btn-outline-tertiary rounded-circle px-6px px-10px"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Reset Changes"
                                            id="resetChanges"
                                    >
                                        <i class="fa-solid fa-rotate fs-8"></i>
                                    </button>
                                    <button
                                            type="button"
                                            class="btn btn-outline-tertiary rounded-circle px-6px px-10px"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Preview Image"
                                            onclick="previewImage()"
                                    >
                                        <i class="fa-solid fa-eye fs-8"></i>
                                    </button>
                                </div>

                            </div>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-outline-tertiary" data-bs-dismiss="modal">
                        Cancel
                    </button>
                    <button type="button" class="btn btn-primary" id="saveBtn">
                        Save
                    </button>
                </div>
            </div>
        </div>
    </div>
    <!--ImgViewer end Modal-->

<input type="hidden" id="txn">
<input type="hidden" id="block">
<input type="hidden" id="currentPageName" value="standalone-proof-of-address">
<script>
    let totalPagesForProgress = '';
    let currentPageForProgress = '';
    const existingDocuments = {
        FrontImage: "",
        BackImage: "",
        DocumentType: "",
        IdentityNumber: "",
        ExpiryDate: ""
    };
    // console.log("existingDocuments:", existingDocuments);
</script>

<script>
    document.addEventListener("DOMContentLoaded", function () {
        const frontImgInput = document.getElementById("uploadFrontImgFile");
        const backImgInput = document.getElementById("hdnuploadBackImgFile");

        if (frontImgInput) {
            frontImgInput.value = existingDocuments.FrontImage || "";
            // console.log("Updated Front Image:", frontImgInput.value);
        } else {
            // console.error("Element #uploadFrontImgFile not found.");
        }

        if (backImgInput) {
            backImgInput.value = existingDocuments.BackImage || "";
            // console.log("Updated Back Image:", backImgInput.value);
        } else {
            // console.error("Element #hdnuploadBackImgFile not found.");
        }
    });
</script>
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/image-viewer-plugin.js"></script>
<script src="${pageContext.request.contextPath}/js/existing-org-applicant/existing-org-applicant-docs.js"></script>
</body>
</html>
