<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/26/2024
  Time: 3:29 PM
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
    <title>KYC - LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/intlTelInput.css" rel="stylesheet">
    <link href="//netdna.bootstrapcdn.com/font-awesome/3.2.1/css/font-awesome.css" rel="stylesheet">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
</head>
<body>
<div class="container-fluid" id="Block_12Digilocker">
    <div class="row">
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
        <div class="col-12 h-100 minBodyHeight">
            <div class="container-fluid container-xxxl px-0 px-md-12px">
                <div class="row justify-content-center">
                    <div class="col-12 col-lg-8 my-3">
                        <div class="container px-0 px-md-12px">
                            <div class="row">
                                <div class="col-12 mb-2">
                                    <h5 class="ei-stepsTitle">
                                        Authorised Signatory Proof
                                    </h5>
                                </div>
                                <div class="col-12 mb-1" id="aadhaarGuidelinesWarning">
                                    <div class="alert bg-body-tertiary alert-dismissible border fade show pe-3" role="alert">
                                        <div class="border-bottom pb-2 mb-12px">
                                            <p class="fs-7 mb-0 font-semibold">
                                                Upload Guidelines
                                            </p>
                                        </div>
                                        <ol class="fs-8 mb-0 ps-3">
                                            <li class="mb-1">
                                                Please upload only .jpg, .pdf, .png, .jpeg files.
                                            </li>
                                            <li class="mb-1">
                                                Please upload a file size less than 300kb.
                                            </li>
                                        </ol>
                                    </div>
                                </div>

                                <div class="col-12 col-md-6 my-12px">
                                    <div class="tab-pane" id="Manual" role="tabpanel" aria-labelledby="Manual-tab">
                                        <!-- Content for Manual -->
                                        <div class="dropzone-wrapper ei-filePreviewBox border rounded position-relative mb-1 d-flex flex-column align-items-center justify-content-center" id="manualSection">
                                            <div id="signature-preview" class="upload-area d-flex align-items-center justify-content-center my-3" style="cursor: pointer;">
                                                <span class="icon"><i class="fa fa-cloud-upload"></i></span>
                                                <img id="signature-image_8" src="" class="img-fluid" style="display: none;">
                                            </div>

                                            <!-- Hidden File Input -->
                                            <input type="file" id="fileProofOfProofOfAuthSignatory" name="proof_of_auth_signatory" data-upload="true" class="d-none" accept=".pdf">
                                            <div class="dropzone-desc d-flex flex-column align-items-center">
                                                <span><a href="javascript:void(0);">click to upload file.</a></span>
                                            </div>
                                            <div class="preview-zone" id="AddressFileDetails_1" style="display: none;">
                                                <div class="d-flex align-items-center justify-content-center mt-4">
                                                    <span class="icon">
                                                        <img id="fileTypeIcon_13" src="" alt="File Icon" style="max-height: 75px; display: none;" />
                                                    </span>
                                                </div>
                                                <div class="d-flex justify-content-between p-2">
                                                    <div class="preview-body">
                                                        <div id="AddressFileName">Your file will appear here</div>
                                                    </div>
                                                    <button type="button" class="" id="remove-preview" data-target="Address">
                                                        <i class="fa fa-times"></i>
                                                    </button>
                                                </div>
                                            </div>
                                        </div>
                                        <%--                                        <span class="fs-8 text-secondary">--%>
                                        <%--                                                            <i class="fa-solid fa-info-circle"></i>--%>
                                        <%--                                                             Please upload only .jpg, .pdf, .png, .jpeg files--%>
                                        <%--                                                        </span>--%>
                                    </div>
                                </div>
                                <%--                                <div class="col-md-6 col-xl-6 d-flex flex-column justify-content-center align-items-center">--%>
                                <%--                                    <img src="images/docs_upload.jpg" alt="Banner" class="img-fluid">--%>
                                <%--                                </div>--%>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <div class="p-0 position-fixed bottom-0 z-99">
            <%--                    <div class="progress-container p-0">--%>
            <%--                        <div class="progress-track"></div>--%>
            <%--                        <div class="progress-fill" id="progressFill"></div>--%>

            <%--                        <div class="progress-segment step"></div>--%>

            <%--                    </div>--%>
            <footer class="footer-section bg-body-tertiary py-12px px-md-12px">
                <div class="container-fluid container-xxxl">
                    <div class="row">
                        <div class="col-12 d-flex justify-content-between align-items-center">
                            <a href="" class="text-decoration-underline font-medium fs-7" id="proof_submit_btn_prev">Back</a>
                            <div class="d-flex align-items-center gap-2">
                                <a class="btn btn-primary" id="proof_submit_btn">Next</a>
                            </div>
                        </div>
                    </div>
                </div>
            </footer>
        </div>
    </div>
</div>
<input type="hidden" id="txn">
<input type="hidden" id="block">
<script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/intlTelInput.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/existing-org-auth-sig/existing-org-authsignatory-doc-proof.js"></script>
</body>
</html>
