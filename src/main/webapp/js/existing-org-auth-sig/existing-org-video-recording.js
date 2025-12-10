const video = document.getElementById('videoCapture_5');
const recodredVideo = document.getElementById('recordedVideo_5');
const startRecordingButton = document.getElementById('startButton_5');
const stopRecordingButton = document.getElementById('stopButton_5');
const proceedButton = document.getElementById('proceedButton');
const timermainBoxElement = document.getElementById('ei-timerBlock');
const timerBoxElement = document.getElementById('timerBox_5');
const timerElement = document.getElementById('timer_5');
const playButton = document.getElementById('playButton_5');
var LivelinessCheckmsg = "checking liveness"
let mediaRecorder;
let recordedChunks = [];
let countdownTime = 15;
let videoblob;
var base64data = "";
var videoData = "";
let encVideoCode = "";
let videoOtp = "";

$(document).ready(function () {
    initProgressBar(5, 3);
    getlogos();
    prePopulateData();
    initialize();
    // Disable Next button initially
    $("#btnContinue_5VideoRecording").prop("disabled", true);
});

// Handle Record Again button click
$("#recordAgainBtn").on('click', function() {
    // Reset video data
    videoData = "";
    base64data = "";
    videoblob = null;
    vrStatus = false;

    // Disable Next button when recording again
    $("#btnContinue_5VideoRecording").prop("disabled", true);

    // Hide recorded video and show live camera
    $("#RecordedVideo_5").hide();
    $("#CaptureVideo_5").show();
    $("#recordAgainBtn").hide();

    // Reset UI elements
    $("#elp-videoInstructionHeading, #startButton_5").show();
    $("#elp-videoInstructionCard").removeClass("top-5").addClass("translate-middle-y top-50");
    $("#Block_5VideoRecording .screen-overlay").fadeIn();
    $("#startButton_5").trigger("click");
});

document.addEventListener('DOMContentLoaded', function () {
    const toggleLinkVideo = document.getElementById('5toggleLink');
    const instructionsList = document.getElementById('instructions-list-video');

    // Only initialize toggle functionality if the element exists
    if (toggleLinkVideo && instructionsList) {
        let isExpanded = false;

        // Place the toggle link in the second <li>
        const secondItem = instructionsList.children[2];
        if (secondItem) {
            secondItem.appendChild(toggleLinkVideo);

            toggleLinkVideo.addEventListener('click', function (e) {
                e.preventDefault();

                const hiddenItems = instructionsList.querySelectorAll('li.hidden');

                if (isExpanded) {
                    // Collapse: re-add .hidden class
                    instructionsList.querySelectorAll('li').forEach((item, index) => {
                        if (index > 2) item.classList.add('hidden');
                    });

                    // Move link back to second item
                    secondItem.appendChild(toggleLinkVideo);
                    toggleLinkVideo.textContent = '...more';
                } else {
                    // Expand: remove .hidden class
                    hiddenItems.forEach(item => item.classList.remove('hidden'));

                    // Move link to last <li>
                    instructionsList.lastElementChild.appendChild(toggleLinkVideo);
                    toggleLinkVideo.textContent = '...less';
                }

                isExpanded = !isExpanded;
            });
        }
    }
});


// async function initialize() {
//     try {
//         $(".CaptureVideo").show();
//         const stream = await navigator.mediaDevices.getUserMedia({video: {facingMode: 'user'}});
//         video.srcObject = stream;
//     } catch (e) {
//         if (e.message == 'Device in use') {
//             $(".CaptureVideo").hide();
//             $("#LivlelinessErrMsg_5").html(decode_HTML("<div class='DeviceUse'><h4>" + err_CameraInUse + "</h4><p>" + errdesc_CameraInUse + "</p></div>").show());
//         }
//     }
// }

let cameraCheckInterval = null;
let lastFrameTime = 0;
let isRecording = false;
let currentStream = null;

async function initialize() {
    try {
        $("#CaptureVideo_5").hide();
        $(".CaptureVideo").hide();
        disableStartButton();

        const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "user" } });
        if (!stream) throw new Error("No camera stream found");

        currentStream = stream;
        video.srcObject = stream;

        await new Promise((resolve) => {
            video.onloadedmetadata = () => {
                video.play().then(() => setTimeout(resolve, 500));
            };
        });

        // Start monitoring the live camera feed
        monitorCameraActivity(video, false);

    } catch (e) {
        console.error("Camera initialization failed:", e);
        stopStream(video.srcObject);
        $(".CaptureVideo").hide();
        disableStartButton();
        //showCameraError(e);
    }
}

// 🧠 Detect if video frames are updating (and handle shutter close)
function monitorCameraActivity(video, duringRecording = false) {
    if (cameraCheckInterval) clearInterval(cameraCheckInterval);

    const canvas = document.createElement("canvas");
    const ctx = canvas.getContext("2d");
    let lastHash = null;
    let noChangeCount = 0;
    let initialized = false;
    let stableFrameCount = 0;

    cameraCheckInterval = setInterval(() => {
        if (!video || video.readyState < 2) return;

        canvas.width = video.videoWidth;
        canvas.height = video.videoHeight;
        ctx.drawImage(video, 0, 0, canvas.width, canvas.height);

        const frame = ctx.getImageData(0, 0, canvas.width, canvas.height).data;

        // 🔦 Quick brightness check (detect black screen)
        let brightness = 0;
        for (let i = 0; i < frame.length; i += 400) { // skip pixels for speed
            brightness += frame[i];
        }
        brightness = brightness / (frame.length / 400);

        // If brightness too low, consider shutter closed
        if (brightness < 10) {
            if (duringRecording) {
                console.warn("Camera shutter closed during recording — stopping now.");
                handleShutterClosedDuringRecording();
            } else {
                disableStartButton();
                initialized = false;
            }
            return;
        }

        // Frame hash comparison
        let hash = 0;
        for (let i = 0; i < frame.length; i += 50) {
            hash = (hash + frame[i]) % 10000;
        }

        if (hash === lastHash) {
            noChangeCount++;
        } else {
            noChangeCount = 0;
            lastHash = hash;
        }

        // After few stable frames, consider initialized
        if (!initialized && ++stableFrameCount >= 2) initialized = true;

        // 🧠 Decision logic
        if (initialized) {
            if (noChangeCount >= 2) {
                if (duringRecording) {
                    console.warn("Camera frozen during recording — stopping now.");
                    handleShutterClosedDuringRecording();
                } else {
                    disableStartButton();
                }
            } else if (!duringRecording) {
                enableStartButton();
            }
        } else {
            disableStartButton(); // during warm-up
        }
    }, 300);
}


function disableStartButton() {
    $("#startButton_5")
        .addClass("disabled")
        .attr("aria-disabled", "true")
        .css({ "pointer-events": "none", "opacity": "0.6" });
}

function enableStartButton() {
    $("#startButton_5")
        .removeClass("disabled")
        .attr("aria-disabled", "false")
        .css({ "pointer-events": "auto", "opacity": "1" });
}

function stopStream(stream) {
    if (stream) stream.getTracks().forEach(track => track.stop());
}

// function showCameraError(e) {
//     $("#LivlelinessErrMsg_5").html(`
//     <div class='DeviceUse'>
//       <h4>Camera not accessible</h4>
//       <p>Please allow camera access or check if another app is using it.</p>
//     </div>
//   `).show();
// }


startRecordingButton.addEventListener('click', () => {
    vrStatus = false;
    $("#CaptureVideo_5").show();
    $("#RecordedVideo_5").hide();
    startRecording();
    $("#LivlelinessErrMsg_5").hide();
    $("#elp-videoInstructionHeading, #startButton_5, #playButton_5").slideUp();
    $("#elp-videoInstructionTagline").addClass("text-white fs-8");
    $("#elp-videoInstructionCard").removeClass("translate-middle-y").addClass("top-5");

    // Reset messages to initial state
    $("#elp-videoInstructionTagline").removeClass("display-none");
    $("#elp-videoInstructionFront, #elp-videoInstructionBack").addClass("display-none");
});

stopRecordingButton.addEventListener('click', () => {
    stopRecording();
    startRecordingButton.disabled = false;
    stopRecordingButton.disabled = true;
});

recodredVideo.addEventListener('ended', () => {
    if (recodredVideo.paused == true) {

        $("#elp-videoPlayCard")
            .addClass("display-none")
            .removeClass("d-flex");

        // Show only heading + instruction card
        $("#elp-videoInstructionHeading, #elp-videoInstructionCard").slideDown();

        // Hide START button completely
        $("#startButton_5").hide();

        $("#elp-videoInstructionCard").removeClass("top-5").addClass("translate-middle-y top-50");
        $("#Block_5VideoRecording .screen-overlay").fadeIn();
    }
});



$("body").on('click', '#btnContinue_5VideoRecording', function () {
    if (videoRecording_Validate()) {
        SaveCapturedVideo(this);
    }
});

$("body").on('click', '#pauseRecordedVideo_5', function () {

    recodredVideo.pause();
    recodredVideo.currentTime = 0;

    // Hide play card
    $("#elp-videoPlayCard").hide();
    $("#elp-videoPlayCard").removeClass("d-flex");
    // Show intro/instruction but hide start button
    $("#elp-videoInstructionHeading, #elp-videoInstructionCard").slideDown();
    $("#startButton_5").hide();

    $("#Block_5VideoRecording .screen-overlay").fadeIn();
});


function videoRecording_Validate() {
    // Check if video has been recorded
    if (!videoData || videoData == "") {
        toastrmessg("error", "Click on Start Recording");
        return false;
    }

    // Validate video data format
    if (!videoData.startsWith("data:video/")) {
        toastrmessg("error", "Invalid video format");
        return false;
    }

    // Check if base64 marker exists
    if (!videoData.includes(";base64,")) {
        toastrmessg("error", "Video data must be properly encoded");
        return false;
    }

    // Validate video data size (max ~70MB for base64)
    var maxSizeInBytes = 70 * 1024 * 1024; // 70MB
    if (videoData.length > maxSizeInBytes) {
        toastrmessg("error", "Video size exceeds maximum limit");
        return false;
    }

    // Validate minimum size (at least 10KB)
    var minSizeInBytes = 10 * 1024; // 10KB
    var base64Content = videoData.split(',')[1];
    if (!base64Content || base64Content.length < minSizeInBytes) {
        toastrmessg("error", "Video is too small to be valid");
        return false;
    }

    // Validate video OTP format (digit-digit-digit)
    if (!videoOtp || videoOtp.trim() === '') {
        toastrmessg("error", "Video OTP is missing");
        return false;
    }

    var videoOtpRegex = /^[0-9]-[0-9]-[0-9]$/;
    if (!videoOtpRegex.test(videoOtp.trim())) {
        toastrmessg("error", "Invalid video OTP format");
        return false;
    }

    // Validate encrypted video code
    if (!encVideoCode || encVideoCode.trim() === '') {
        toastrmessg("error", "Video code is missing");
        return false;
    }

    if (encVideoCode.trim().length < 16) {
        toastrmessg("error", "Invalid video code");
        return false;
    }

    // Validate encrypted code format (base64-like characters)
    var encCodeRegex = /^[A-Za-z0-9+/=_-]+$/;
    if (!encCodeRegex.test(encVideoCode.trim())) {
        toastrmessg("error", "Invalid video code format");
        return false;
    }

    return true;
}

$("body").on('click', '#playButton_5', function () {
    $("#startButton_5").hide();
    $("#Block_5VideoRecording .screen-overlay").fadeOut();
    $("#elp-videoPlayCard").slideDown();
    $("#elp-videoPlayCard")
        .removeClass("display-none")
        .addClass("d-flex");
    $("#elp-videoInstructionCard").slideUp();
    recodredVideo.play();
});

// async function startRecording() {
//     timermainBoxElement.style.display = 'block';
//     timerBoxElement.style.display = 'block';
//     $("#playButton_5, #startButton_5").hide();
//     $("#Block_5VideoRecording .screen-overlay").fadeOut();
//     const stream = await navigator.mediaDevices.getUserMedia({video: {facingMode: 'user'}});
//     video.srcObject = stream;
//     mediaRecorder = new MediaRecorder(stream);
//     mediaRecorder.ondataavailable = (event) => {
//         if (event.data.size > 0) {
//             recordedChunks.push(event.data);
//         }
//     };
//
//     mediaRecorder.onstop = () => {
//         const blob = new Blob(recordedChunks, {type: 'video/mp4'});
//         videoblob = blob;
//         var reader = new FileReader();
//         reader.readAsDataURL(videoblob);
//         reader.onloadend = function () {
//             videoData = reader.result;
//             base64data = videoData.split(',');
//         };
//         const url = URL.createObjectURL(blob);
//         recodredVideo.src = url;
//         recordedChunks = [];
//         $("#playButton_5, #startButton_5").show();
//         $("#elp-videoInstructionHeading, #elp-videoInstructionCard").slideDown();
//         $("#elp-videoInstructionCard").removeClass("top-5").addClass("translate-middle-y top-50");
//         $("#Block_5VideoRecording .screen-overlay").fadeIn();
//         $("#CaptureVideo_5").hide();
//         $("#btnUploadVideo").show();
//         $("#RecordedVideo_5").show();
//     };
//     mediaRecorder.start();
//     updateTimer(countdownTime);
// }

async function startRecording() {
    try {
        // Disable Next button during recording
        $("#btnContinue_5VideoRecording").prop("disabled", true);

        timermainBoxElement.style.display = 'block';
        timerBoxElement.style.display = 'block';
        $("#playButton_5, #startButton_5").hide();
        $("#Block_5VideoRecording .screen-overlay").fadeOut();

        const stream = currentStream || await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'user' } });
        currentStream = stream;
        video.srcObject = stream;

        recordedChunks = [];
        mediaRecorder = new MediaRecorder(stream);

        mediaRecorder.ondataavailable = (event) => {
            if (event.data.size > 0) {
                recordedChunks.push(event.data);
            }
        };

        mediaRecorder.onstop = () => {
            const blob = new Blob(recordedChunks, { type: 'video/mp4' });
            videoblob = blob;
            const url = URL.createObjectURL(blob);
            recodredVideo.src = url;

            // Convert blob to base64
            var reader = new FileReader();
            reader.readAsDataURL(videoblob);
            reader.onloadend = function () {
                videoData = reader.result;
                base64data = videoData.split(',')[1]; // Get the base64 part after the comma
            };

            recordedChunks = [];
            $("#playButton_5, #recordAgainBtn").show();
            $("#elp-videoInstructionHeading, #elp-videoInstructionCard").slideDown();
            $("#elp-videoInstructionCard").removeClass("top-5").addClass("translate-middle-y top-50");
            $("#Block_5VideoRecording .screen-overlay").fadeIn();
            $("#CaptureVideo_5").hide();
            $("#btnUploadVideo").show();
            $("#RecordedVideo_5").show();
        };

        mediaRecorder.start();
        isRecording = true;
        updateTimer(countdownTime);

        // 🔍 Start monitoring shutter during recording
        monitorCameraActivity(video, true);

    } catch (err) {
        console.error("Error during recording:", err);
        handleShutterClosedDuringRecording();
    }
}

// 🚫 Handle shutter close while recording
function handleShutterClosedDuringRecording() {
    if (isRecording && mediaRecorder && mediaRecorder.state === "recording") {
        mediaRecorder.stop();
    }

    isRecording = false;
    clearInterval(cameraCheckInterval);
    stopStream(currentStream);
    resetTimerUI();
    resetUIAfterFailure();
}

// ⏱ Reset timer display
function resetTimerUI() {
    if (typeof resetTimer === "function") {
        resetTimer();
    }
    timermainBoxElement.style.display = 'none';
    timerBoxElement.style.display = 'none';
}

// ♻️ Reset UI state
function resetUIAfterFailure() {
    $("#btnUploadVideo, #RecordedVideo_5").hide();
    $("#CaptureVideo_5").hide();
    $(".CaptureVideo").hide();
    disableStartButton();
    // Keep Next button disabled on failure
    $("#btnContinue_5VideoRecording").prop("disabled", true);
    initialize(); // Re-check camera and enable if available
}

function stopRecording() {
    mediaRecorder.stop();
    $("#startButton_5").removeAttr('disabled');
}

function updateTimer(countdown) {
    // Format timer display
    const formattedTime = countdown < 10 ? "00:0" + countdown : "00:" + countdown;
    timerElement.textContent = formattedTime;

    const timerInterval = setInterval(() => {
        countdown--;

        // Update message based on countdown value
        if (countdown === 10) {
            // Switch to front page message
            $("#elp-videoInstructionTagline").addClass("display-none");
            $("#elp-videoInstructionFront").removeClass("display-none");
        } else if (countdown === 5) {
            // Switch to back page message
            $("#elp-videoInstructionFront").addClass("display-none");
            $("#elp-videoInstructionBack").removeClass("display-none");
        }

        if (countdown <= 0) {
            clearInterval(timerInterval);
            $("#btnUploadVideo").removeAttr("disabled");
            timerBoxElement.style.display = 'none';
            timermainBoxElement.style.display = 'none';
            mediaRecorder.stop();
            startRecordingButton.disabled = false;
            vrStatus = true;

            // Enable Next button after successful recording
            $("#btnContinue_5VideoRecording").prop("disabled", false);

            // Reset messages to initial state
            $("#elp-videoInstructionTagline").removeClass("display-none");
            $("#elp-videoInstructionFront, #elp-videoInstructionBack").addClass("display-none");

            // Stop the camera stream
            if (currentStream) {
                currentStream.getTracks().forEach(track => track.stop());
                currentStream = null;
            }
            // Clear the video element source
            video.srcObject = null;
        }

        // Update timer display
        const formattedTime = countdown < 10 ? "00:0" + countdown : "00:" + countdown;
        timerElement.textContent = formattedTime;
    }, 1000);
}

function SaveCapturedVideo() {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#btnContinue_5VideoRecording").html();
    $("#btnContinue_5VideoRecording").html($.loadSpinner());
    ShowHidePleaseWait('Y');
    let txn = $("#txn").val();
    $.ajax({
        type: "POST",
        url: "web/existingVideoRecordingForOrgAuth",
        contentType: "application/json",
        data: JSON.stringify({ data: videoData, encVideoCode: encVideoCode, videoOtp: videoOtp }),
        headers: { "Authorization": $('#txn').val() },
        dataType: "json",
        success: function (response) {
            $("#btnUploadVideo").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (errResponse) {
            recordedChunks = [];
            $("#noVideoAvailable").show();
        }, complete(jqXHR, textStatus) {
            $("#btnContinue_5VideoRecording").html(originalText);
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });

    function ShowHidePleaseWait(flag) {
        if (flag == 'Y') $('#DivLoading').css("display", "block");
        else $('#DivLoading').css("display", "none");
    }
}

function prePopulateData(){
    const txnref = getQueryParam('txnref');
    $.ajax({
        url: "web/loadUserData",
        type: "POST",
        headers: { "Authorization": $('#txn').val() },
        contentType: "application/json",
        data: JSON.stringify({ "txnref": txnref }),
        dataType: "json",
        success: function (response) {
            if (response.status) {
                $("#applicant_name").text(getValueOrDash(response?.details?.additionalDetails?.applicantName));
                $("#video_otp").text(getValueOrDash(response?.details?.additionalDetails?.videoOtp));
                $("#name_applicant").text(getValueOrDash(response?.details?.additionalDetails?.applicantName));
                $("#video_code").text(getValueOrDash(response?.details?.additionalDetails?.videoOtp));
                encVideoCode = response?.details?.additionalDetails?.encVideoCode;
                videoOtp = response?.details?.additionalDetails?.videoOtp;
            } else {
                showMsg($("#msgSubmit"), $("#errCommonMsg"), response.message);
            }
        },
        error: function (xhr, status, error) {
            console.error("Error:", error);
            showMsg($("#msgSubmit"), $("#errCommonMsg"), "Failed to verify.");
        }
    });
}

function prePopulate(response) {
    try {
        // Extract the finalJson from the response
        const finalJson = response?.details?.additionalDetails?.finalJson;

        if (!finalJson) {
            console.warn("No finalJson found in response");
            return;
        }

        // Get FileDetails array
        const fileDetails = finalJson?.FileDetails;

        if (!fileDetails || !Array.isArray(fileDetails) || fileDetails.length === 0) {
            console.warn("No FileDetails found in response");
            return;
        }

        // Find active video_recording file
        const activeVideo = fileDetails.find(doc =>
            doc.IsActiveStatus === "1" &&
            doc.Identifier === "video_recording"
        );

        if (!activeVideo) {
            console.log("No active video recording found");
            return;
        }

        console.log("Found active video recording:", activeVideo);

        // Fetch and populate video from database
        if (activeVideo.Value) {
            getDoc(activeVideo.Value, null)
                .done(function(blob) {
                    // Stop current camera stream if running
                    if (currentStream) {
                        currentStream.getTracks().forEach(track => track.stop());
                        currentStream = null;
                    }
                    video.srcObject = null;

                    // Stop camera monitoring
                    if (cameraCheckInterval) {
                        clearInterval(cameraCheckInterval);
                    }

                    // Convert blob to object URL for video playback
                    const videoUrl = URL.createObjectURL(blob);
                    recodredVideo.src = videoUrl;

                    // Also convert blob to base64 for submission
                    const reader = new FileReader();
                    reader.onloadend = function() {
                        videoData = reader.result;
                        base64data = videoData.split(',')[1];

                        // Mark recording as complete
                        vrStatus = true;

                        // Hide camera capture and show recorded video
                        $("#CaptureVideo_5").hide();
                        $("#RecordedVideo_5").show();

                        // Update UI to show recorded state
                        $("#elp-videoInstructionHeading").show();
                        $("#startButton_5").hide();
                        $("#playButton_5").show();
                        $("#recordAgainBtn").show();
                        $("#elp-videoInstructionCard").removeClass("top-5").addClass("translate-middle-y top-50");

                        // Enable Next button since video is already recorded
                        $("#btnContinue_5VideoRecording").prop("disabled", false);

                        console.log("Video pre-populated successfully");
                    };
                    reader.readAsDataURL(blob);
                })
                .fail(function(xhr) {
                    console.error('Failed to load video recording');
                    console.error('Error details:', xhr.responseText);
                });
        }

    } catch (error) {
        console.error("Error pre-populating video recording:", error);
    }
}
