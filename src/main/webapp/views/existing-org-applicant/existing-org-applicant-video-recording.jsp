<%--
  Created by IntelliJ IDEA.
  User: 21701
  Date: 8/26/2024
  Time: 3:29 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="shortcut icon" href="${pageContext.request.contextPath}/images/lanka_pay_title.png">
    <title>Video Recording | LankaPay</title>
    <link href="${pageContext.request.contextPath}/plugins/jquery/css/jquery-ui.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/bootstrap/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/plugins/font-awesome/css/font-awesome.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">

    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/jquery/js/jquery-ui.min.js"></script>
    <script src="${pageContext.request.contextPath}/plugins/bootstrap/js/bootstrap.min.js"></script>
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

<main class="elp-main-section container-fluid pt-4" id="Block_5VideoRecording">
    <div class="row justify-content-center">
        <div class="col-12 col-md-9">
            <div class="row">
                <div class="col-12 mb-3 text-center">
                    <h2 class="elp-stepsTitle">Video Recording</h2>
                </div>
                <div class="col-12">
                    <form>
                        <div class="row">
                            <div class="col-12">
                                <div class="row justify-content-center">
                                    <div class="col-12 col-lg-8 mb-3">
                                        <div class="row justify-content-center px-12px">
                                            <div class="col-12">
                                                <div class="bg-dark text-white elp-rounded-base elp-videoBlock position-relative">
                                                    <div id="CaptureVideo_5" class="media-wrapper">
                                                        <video id="videoCapture_5" autoplay class="w-100 elp-videoBlock" playsinline></video>
                                                    </div>
                                                    <div id="RecordedVideo_5" class="RecordedVideo media-wrapper overflow-hidden display-none">
                                                        <video id="recordedVideo_5" class="w-100 rounded elp-videoBlock" playsinline></video>
                                                    </div>
<%--                                                    <div class="d-flex justify-content-center">--%>
<%--                                                        <div class="glass-card display-none position-absolute top-5 p-2" id="elp-videoPlayCard">--%>
<%--                                                            <p class="text-center fs-8 font-medium mb-0">Playing your recorded video</p>--%>
<%--                                                        </div>--%>
<%--                                                    </div>--%>
                                                    <div class="d-flex justify-content-center">
                                                        <div class="glass-card display-none position-absolute top-5 p-2 align-items-center"
                                                             id="elp-videoPlayCard"
                                                             style="gap: 6px;">

                                                            <!-- Pause Icon -->
                                                            <span id="pauseRecordedVideo_5"
                                                                  style="cursor:pointer; font-size:18px; line-height:1;">
            ⏸️
        </span>

                                                            <!-- Text -->
                                                            <p class="fs-8 font-medium mb-0" style="line-height:1;">
                                                                Playing your recorded video
                                                            </p>

                                                        </div>
                                                    </div>


                                                    <div class="position-absolute top-50 translate-middle-y w-100" id="elp-videoInstructionCard">
                                                        <div class="d-flex justify-content-center">
                                                            <div class="glass-card">
                                                                <div class="d-flex flex-row-reverse align-items-center gap-1">
                                                                    <div class="d-flex justify-content-end">
                                                                        <div class="elp-videoTimer display-none" id="ei-timerBlock">
                                                                            <span id="timerBox_5" class="timerBox display-none">
                                                                                <span class="glass-button d-block mb-2 w-auto p-2 fs-8 rounded-3 text-nowrap">
                                                                                    <i class="fa-solid fa-circle text-danger"></i>
                                                                                    <span id="timer_5"></span>
                                                                                </span>
                                                                            </span>
                                                                        </div>
                                                                    </div>
                                                                    <div class="d-flex flex-column text-white">
                                                                        <h3 class="card-title my-2 font-medium" id="elp-videoInstructionHeading">
                                                                            Show your Id &amp; Read Aloud
                                                                        </h3>
                                                                        <p class="card-text mb-0 fs-8" id="elp-videoInstructionTagline">
                                                                            I <strong id="applicant_name"></strong>, am applying for eSign with LankaPay.
                                                                            <br>
                                                                            <strong id="video_otp"></strong> is the code for this video.
                                                                        </p>
                                                                        <p class="card-text mb-0 fs-8 display-none" id="elp-videoInstructionFront">
                                                                            Show the front page of your ID document
                                                                        </p>
                                                                        <p class="card-text mb-0 fs-8 display-none" id="elp-videoInstructionBack">
                                                                            Show the back page of your ID document
                                                                        </p>
                                                                    </div>
                                                                </div>
                                                                <div class="d-flex gap-2 align-items-center">
                                                                    <button type="button" id="startButton_5" class="glass-button mt-3 text-nowrap">
                                                                        <i class="fa-solid fa-video-camera"></i>
                                                                        Start Recording
                                                                    </button>
                                                                    <button id="playButton_5" type="button" class="glass-button display-none mt-3 text-nowrap">
                                                                        <i class="fa-solid fa-play"></i>
                                                                        Play
                                                                    </button>
                                                                    <button type="button" id="recordAgainBtn" class="glass-button display-none mt-3 text-nowrap">
                                                                        <i class="fa-solid fa-video-camera"></i>
                                                                        Record Again
                                                                    </button>
                                                                    <button type="button" id="stopButton_5" class="glass-button display-none mt-3 text-nowrap" disabled="disabled">
                                                                        <i class="fa-solid fa-stop"></i>
                                                                    </button>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </div>
<%--                                                    <div>--%>
<%--                                                        <button type="button" id="recordAgainBtn" class="btn btn-outline-tertiary border-white bg-white text-muted text-nowrap display-none">--%>
<%--                                                            <i class="fa-solid fa-video-camera"></i>--%>
<%--                                                            Record Again--%>
<%--                                                        </button>--%>

<%--                                                    </div>--%>
<%--                                                    <button type="button" id="stopButton_5" class="btn btn-orange display-none" disabled="disabled">--%>
<%--                                                        <i class="fa-solid fa-stop"></i>--%>
<%--                                                    </button>--%>
                                                </div>
                                            </div>
                                            <div class="col-12">
                                                <button class="btn btn-outline-tertiary mt-12px w-100" type="button" data-bs-toggle="offcanvas" data-bs-target="#elp-videoRecordInstructionsOC" aria-controls="elp-videoRecordInstructionsOC">
                                                    Read Video Guidelines
                                                </button>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div id="LivlelinessErrMsg_5" class="text-danger LivlelinessErrMsg display-none"></div>
                        </div>
                    </form>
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
                    <a id="btnBack_5VideoRecording" href="existing-org-applicant-docs" class="text-decoration-underline font-medium fs-7">Back</a>
                    <div class="d-flex align-items-center gap-2">
                        <a class="btn btn-primary fs-7 px-4" id="btnContinue_5VideoRecording">Next</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</footer>
<!-- Video Recording Instructions Offcanvas Starts -->
<div class="offcanvas offcanvas-end mx-12px my-12px elp-rounded-base" data-bs-backdrop="static" tabindex="-1" id="elp-videoRecordInstructionsOC" aria-labelledby="staticBackdropLabel">
    <div class="offcanvas-header">
        <h5 class="offcanvas-title" id="staticBackdropLabel">Guidelines</h5>
        <button type="button" class="btn-close" data-bs-dismiss="offcanvas" aria-label="Close"></button>
    </div>
    <div class="offcanvas-body">
        <div class="row">
            <div class="col-12">
                <!-- Recording message -->
                <p class="text-danger font-medium bg-danger bg-opacity-10 p-12px elp-rounded-base lh-sm fs-8 mb-4">
                    When your video recording has started, please follow the instructions below.
                </p>

                <!-- Instruction to read -->
                <div class="mb-3 fs-8 d-flex align-items-center gap-2">
                    <button type="button" class="btn btn-light btn-sm py-1 fs-8 rounded-3">
                        Read
                    </button>
                    <p class="mb-0">
                        <strong class="text-dark" id="name_applicant"></strong>, applied for
                        <strong class="text-dark">eSign</strong> with LankaPay.
                        <span class="d-block">
                            <span class="font-bold elp-text-primary" id="video_code"></span>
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

                <!-- Note -->
                <%--                <p class="elp-text-primary font-medium bg-primary bg-opacity-10 p-12px elp-rounded-base lh-sm fs-8 mb-3">--%>
                <%--                    Note: When holding ID and documents, please refer the--%>
                <%--                    image below.--%>
                <%--                </p>--%>

                <!-- Example images -->
                <%--                <div class="d-flex justify-content-center gap-4 my-3">--%>
                <%--                    <img src="${pageContext.request.contextPath}/images/video_docs_1.png"--%>
                <%--                         alt="Holding ID Card" width="90" height="90"--%>
                <%--                         class="border rounded">--%>
                <%--                    <img src="${pageContext.request.contextPath}/images/video_docs_2.png"--%>
                <%--                         alt="Holding Document" width="90" height="90"--%>
                <%--                         class="border rounded">--%>
                <%--                </div>--%>
            </div>
            <div class="">
                <ul class="instructions-list fs-8 ps-4" id="instructions-list-video">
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
                    <li>
                        Position the camera at eye level for a natural and clear
                        view of your face and ensure your face is well-centered
                        and takes up a significant portion of the frame. Ensure
                        that you are the only person in the frame, avoid
                        backlight and avoid placing your face too close to the
                        edges of the frame.
                    </li>
                    <li>Make sure there are no objects, such as
                        hands or other items, obstructing your face during the
                        recording and keep the area in front of the camera clear
                        to avoid any unintentional blockage.
                    </li>
                    <li>Keep the recording device stable to avoid
                        shaky footage. Minimize movement during the recording to
                        ensure a clear and steady video. Avoid accessories that
                        might obstruct facial features (e.g., sunglasses) and
                        wear clothing that doesn't cover your face.
                    </li>
                    <li>Preview the video before submission to
                        ensure clarity and check for any issues like poor
                        lighting, unclear visuals, or background distractions.
                    </li>
                </ul>
            </div>

        </div>
    </div>
</div>
<!-- Video Recording Instructions Offcanvas Ends -->
<input type="hidden" id="txn" value="">
<input type="hidden" id="block" value="">
<script src="${pageContext.request.contextPath}/js/includes/common.js"></script>
<script src="${pageContext.request.contextPath}/js/existing-org-applicant/existing-org-applicant-video-recording.js"></script>
</body>
</html>
