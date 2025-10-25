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
let encVideoCode = "";
let videoOtp = "";

$(document).ready(function () {
    getlogos();
    prePopulateData();
});

document.addEventListener('DOMContentLoaded', function () {
    const toggleLinkVideo = document.getElementById('5toggleLink');
    const instructionsList = document.getElementById('instructions-list-video');
    let isExpanded = false;

    // Place the toggle link in the second <li>
    const secondItem = instructionsList.children[2];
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
});


async function initialize() {
    try {
        $(".CaptureVideo").show();
        const stream = await navigator.mediaDevices.getUserMedia({video: {facingMode: 'user'}});
        video.srcObject = stream;
    } catch (e) {
        if (e.message == 'Device in use') {
            $(".CaptureVideo").hide();
            $("#LivlelinessErrMsg_5").html(decode_HTML("<div class='DeviceUse'><h4>" + err_CameraInUse + "</h4><p>" + errdesc_CameraInUse + "</p></div>").show());
        }
    }
}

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
        $("#elp-videoPlayCard").hide();
        $("#elp-videoInstructionHeading, #elp-videoInstructionCard, #startButton_5").slideDown();
        $("#elp-videoInstructionCard").removeClass("top-5").addClass("translate-middle-y top-50");
        $("#Block_5VideoRecording .screen-overlay").fadeIn();
    }
});

$("body").on('click', '#btnContinue_5VideoRecording', function () {
    if (videoRecording_Validate()) {
        SaveCapturedVideo(this);
    }
});

function videoRecording_Validate() {
    // Check if video data exists
    if (base64data == "" || !videoData) {
        toastrmessg("error", "Please record a video before proceeding");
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
    $("#elp-videoInstructionCard").slideUp();
    recodredVideo.play();
});

async function startRecording() {
    timermainBoxElement.style.display = 'block';
    timerBoxElement.style.display = 'block';
    $("#playButton_5, #startButton_5").hide();
    $("#Block_5VideoRecording .screen-overlay").fadeOut();
    const stream = await navigator.mediaDevices.getUserMedia({video: {facingMode: 'user'}});
    video.srcObject = stream;
    mediaRecorder = new MediaRecorder(stream);
    mediaRecorder.ondataavailable = (event) => {
        if (event.data.size > 0) {
            recordedChunks.push(event.data);
        }
    };

    mediaRecorder.onstop = () => {
        const blob = new Blob(recordedChunks, {type: 'video/mp4'});
        videoblob = blob;
        var reader = new FileReader();
        reader.readAsDataURL(videoblob);
        reader.onloadend = function () {
            videoData = reader.result;
            base64data = videoData.split(',');
        };
        const url = URL.createObjectURL(blob);
        recodredVideo.src = url;
        recordedChunks = [];
        $("#playButton_5, #startButton_5").show();
        $("#elp-videoInstructionHeading, #elp-videoInstructionCard").slideDown();
        $("#elp-videoInstructionCard").removeClass("top-5").addClass("translate-middle-y top-50");
        $("#Block_5VideoRecording .screen-overlay").fadeIn();
        $("#CaptureVideo_5").hide();
        $("#btnUploadVideo").show();
        $("#RecordedVideo_5").show();
    };
    mediaRecorder.start();
    updateTimer(countdownTime);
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

            // Reset messages to initial state
            $("#elp-videoInstructionTagline").removeClass("display-none");
            $("#elp-videoInstructionFront, #elp-videoInstructionBack").addClass("display-none");

            // Stop the camera stream
            if (mediaRecorder.stream) {
                const tracks = mediaRecorder.stream.getTracks();
                tracks.forEach(track => track.stop());
            }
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
        url: "web/proceedVideoRecordingForInd",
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