<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/26/2024
  Time: 6:03 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta http-equiv="Permissions-Policy" content="camera=(self), microphone=(self)">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>KYC - LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/intl-tel-input/css/intlTelInput.css" rel="stylesheet">
    <script src="${pageContext.request.contextPath}/js/includes/toast.js"></script>
</head>
<body>
<div class="container-fluid" id="Block_5VideoRecording">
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
                <div class="col-12 col-lg-10 my-4">
                    <div class="container px-0 px-md-12px">
                        <div class="row">
                            <div class="col-12 mb-3">
                                <h5 class="ei-stepsTitle">Selfi Capture</h5>
                            </div>
                            <form>
                                <div class="row">
                                    <div class="col-12">
                                        <div class="row">
                                            <div class="col-12 col-lg-5">
                                                <div class="box recording-box ei-captureImage bg-body-secondary rounded">
                                                    <div class="form-heading">
                                                        <div class="col-sm-12 order-first order-sm-last">
                                                            <div class="liveCaptureSection">
                                                                <div class="CaptureVideo">
                                                                    <div id="CaptureSelfi_5" class="RecordedVideo media-wrapper" @*style="display:none;"*@>
                                                                        <video id="recordedVideo_6" playsinline></video>
                                                                        <canvas id="canvas_6" width="640" height="480" style="display:none;"></canvas>
                                                                        <img id="photo3" src="" alt="" style="display:none">
                                                                    </div>
                                                                </div>
                                                                <div class="livelinessCheck" id="livelinessMessage_6">Image liveliness is in progress...</div>
                                                                <div id="LivlelinessErrMsg_6" class="text-danger LivlelinessErrMsg" style="display:none"></div>
                                                            </div>
                                                        </div>
                                                    </div>
                                                    <div class="screen-overlay"></div>
                                                    <div class="recordBtn position-absolute top-50 translate-middle-y w-100 text-center">
                                                        <button type="button" id="btnSelfiIntiate_6" class="btn btn-light border-light rounded-pill px-3 text-muted text-nowrap shadow fs-7"><i class="fa fa-camera"></i> Start Selfi Capture</button>
                                                        <button type="button" id="btnSelfiCapture_6" class="btn btn-light border-light rounded-pill px-3 text-muted text-nowrap shadow fs-7" style="display:none"><i class="fa fa-camera"></i> Capture </button>
                                                        <button type="button" id="btnSelfiRecapture_6" class="btn btn-light border-light rounded-pill px-3 text-muted text-nowrap shadow fs-7" style="display:none"><i class="fa fa-repeat"></i> Capture Again</button>
                                                    </div>
                                                </div>
                                            </div>
                                            <div class="col-12 col-lg-7">
                                                <div class="border rounded overflow-hidden">
                                                    <p class="bg-body-tertiary font-medium p-12px mb-0 rounded-bottom-0">
                                                        Instructions
                                                    </p>
                                                    <ul class="pe-3 py-12px instructions-list" id="instructions-list-selfie">
                                                        <li class="active">
                                                            Use a device with a good-quality camera. If you don't have a working camera in your Desktop/Laptop, please connect an external camera and allow this application to access your webcam.
                                                        </li>
                                                        <li>
                                                            Some laptops have a physical shutter that you can toggle back and forth across the lens. Before capturing a selfie, check the camera lens and make sure the shutter is open.</li>
                                                        <li class="hidden">Ensure proper lighting to illuminate your face clearly and do not sit in a position where the bright light is shining at you.</li>
                                                        <li class="hidden">Position the camera at eye level for a natural and clear view of your face and ensure your face is well-centered and takes up a significant portion of the frame. Ensure that you are the only person in the frame, avoid backlight and avoid placing your face too close to the edges of the frame.</li>
                                                        <li class="hidden">Make sure there are no objects, such as hands or other items, obstructing your face during the recording and keep the area in front of the camera clear to avoid any unintentional blockage.</li>
                                                    </ul>
                                                    <a href="#" class="toggle-link" id="6toggleLink">...more</a>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="livelinessCheck" id="livelinessMessage_5"><span class="livelinessCheck-text">Video liveliness is in progress...</span></div>
                                    <div id="LivlelinessErrMsg_5" class="text-danger LivlelinessErrMsg" style="display:none"></div>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <!-- Footer Start -->
    <div class="position-fixed bottom-0 z-99 footer-section bg-body-tertiary py-12px px-md-12px">
        <div class="container-fluid container-xxxl">
            <div class="row">
                <div class="col-12 d-flex justify-content-between align-items-center">
                    <a href="" id="btnBack_6SelfiCapture" class="text-decoration-underline font-medium fs-7">Back</a>
                    <a class="btn btn-primary" id="btnContinue_6SelfiCapture">Next</a>
                </div>
            </div>
        </div>
    </div>
    </div>
</div>

<input type="hidden" id="txn">
<input type="hidden" id="block">
<script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/intlTelInput.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/utils.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/selfie-capture.js"></script>
</body>
</html>