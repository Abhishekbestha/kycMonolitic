<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 9/1/2025
  Time: 2:36 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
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
                                    <h5 class="ei-stepsTitle">Video Recording</h5>
                                </div>
                                <form>
                                    <div class="row">
                                        <div class="col-12">
                                            <div class="row">
                                                <div class="col-12 col-lg-6 mb-3">
                                                    <div class="row justify-content-center px-12px">
                                                        <div class="col-12 col-lg-10 px-0 bg-body-secondary rounded ei-videoBlock position-relative">
                                                            <div id="CaptureVideo_5" class="media-wrapper">
                                                                <video id="videoCapture_5" autoplay
                                                                       class="w-100 rounded-top" playsinline></video>
                                                            </div>
                                                            <div id="RecordedVideo_5"
                                                                 class="RecordedVideo media-wrapper overflow-hidden ei-video display-none">
                                                                <video id="recordedVideo_5" class="w-100 rounded"
                                                                       playsinline></video>
                                                            </div>
                                                            <div class="recordBtn position-absolute top-50 translate-middle-y w-100 text-center">
                                                                <button type="button" id="startButton_5"
                                                                        class="btn btn-light border-light rounded-pill px-3 text-muted text-nowrap shadow fs-7">
                                                                    <i class="fa-solid fa-video-camera"></i>
                                                                    Start Recording
                                                                </button>
                                                                <button type="button" id="recordAgainBtn"
                                                                        class="btn btn-outline-tertiary border-white bg-white text-muted text-nowrap display-none">
                                                                    <i class="fa-solid fa-video-camera"></i>
                                                                    Record Again
                                                                </button>
                                                                <button id="playButton_5" type="button"
                                                                        class="btn btn-primary btnPlay display-none">
                                                                    <i class="fa-solid fa-play"></i>
                                                                    Play
                                                                </button>
                                                            </div>
                                                            <button type="button" id="stopButton_5"
                                                                    class="btn btn-orange display-none"
                                                                    disabled="disabled">
                                                                <i class="fa fa-stop"></i>
                                                            </button>
                                                            <%--                                                            <span id="timerBox_5"--%>
                                                            <%--                                                                  class="timerBox ei-text-primary px-2 p-1 text-end display-none">--%>
                                                            <%--                                                                <span id="timer_5"></span>--%>
                                                            <%--                                                            </span>--%>
                                                            <%--                                                            <span class="timerBox ei-text-primary px-2 p-1 text-end display-none" id="timerBox_5">--%>
                                                            <%--  <label class="font-medium mb-0 fs-8 text-muted">Recording Time:</label>--%>
                                                            <%--  <span id="timer_5"></span>--%>
                                                            <%--</span>--%>
                                                        </div>
                                                        <div class="col-12 col-lg-10 px-0 rounded bg-body-tertiary position-relative display-none"
                                                             id="ei-timerBlock">
                                                            <span class="timerBox ei-text-primary px-2 p-1 text-end d-flex justify-content-end align-items-center gap-1 display-none"
                                                                  id="timerBox_5">
                                                                <!-- Left horizontal line -->
                                                                <span class="flex-grow-1 border-top"
                                                                      style="height: 1px;"></span>
                                                                <span id="timer_5"></span>
                                                                <!-- Right horizontal line -->
                                                                <span class="flex-grow-1 border-top"
                                                                      style="height: 1px;"></span>
                                                            </span>
                                                        </div>

                                                    </div>
                                                </div>
                                                <div class="col-12 col-lg-6">
                                                    <%--                                                    <div class="border rounded overflow-hidden mb-3">--%>
                                                    <%--                                                        <p class="bg-body-tertiary font-medium p-12px mb-3 rounded-bottom-0">--%>
                                                    <%--                                                            Read--%>
                                                    <%--                                                        </p>--%>
                                                    <%--                                                        <p class="px-12px pb-1 mb-0">--%>
                                                    <%--                                                            My Name is--%>
                                                    <%--                                                            <span class="font-medium"></span>.--%>
                                                    <%--                                                        </p>--%>
                                                    <%--                                                        <p class="px-12px pb-12px pt-0 mb-0">--%>
                                                    <%--                                                            My code is--%>
                                                    <%--                                                            <span class="font-medium"></span>--%>
                                                    <%--                                                        </p>--%>
                                                    <%--                                                    </div>--%>
                                                    <div class="border rounded overflow-hidden">
                                                        <p class="bg-body-tertiary font-medium p-12px mb-0 rounded-bottom-0">
                                                            Instructions
                                                        </p>
                                                        <ul class="pe-3 py-12px instructions-list"
                                                            id="instructions-list-video">
                                                            <li>Use a device with a good-quality camera. If you don't
                                                                have a working camera in your Desktop/Laptop, please
                                                                connect an external camera and allow this application to
                                                                access your webcam.
                                                            </li>
                                                            <li>Some laptops have a physical shutter that you can toggle
                                                                back and forth across the lens. Before capturing a
                                                                video, check the camera lens and make sure the shutter
                                                                is open.
                                                            </li>
                                                            <li>
                                                                Ensure proper lighting to illuminate your face clearly
                                                                and do not sit in a position where the bright light is
                                                                shining at you.
                                                            </li>
                                                            <li class="hidden">
                                                                Position the camera at eye level for a natural and clear
                                                                view of your face and ensure your face is well-centered
                                                                and takes up a significant portion of the frame. Ensure
                                                                that you are the only person in the frame, avoid
                                                                backlight and avoid placing your face too close to the
                                                                edges of the frame.
                                                            </li>
                                                            <li class="hidden">Make sure there are no objects, such as
                                                                hands or other items, obstructing your face during the
                                                                recording and keep the area in front of the camera clear
                                                                to avoid any unintentional blockage.
                                                            </li>
                                                            <li class="hidden">Keep the recording device stable to avoid
                                                                shaky footage. Minimize movement during the recording to
                                                                ensure a clear and steady video. Avoid accessories that
                                                                might obstruct facial features (e.g., sunglasses) and
                                                                wear clothing that doesn't cover your face.
                                                            </li>
                                                            <li class="hidden">Preview the video before submission to
                                                                ensure clarity and check for any issues like poor
                                                                lighting, unclear visuals, or background distractions.
                                                            </li>
                                                        </ul>
                                                        <a href="#" class="toggle-link" id="5toggleLink">...more</a>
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
                        <a href="" id="btnBack_5VideoRecording" class="text-decoration-underline font-medium fs-7">Back</a>
                        <a class="btn btn-primary" id="btnContinue_5VideoRecording">Next</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<input type="hidden" id="txn" value="">
<input type="hidden" id="block" value="">
<script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
<script src="${pageContext.request.contextPath}/plugins/intl-tel-input/js/intlTelInput.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/includes/liveness-video-recording.js"></script>
</body>
</html>