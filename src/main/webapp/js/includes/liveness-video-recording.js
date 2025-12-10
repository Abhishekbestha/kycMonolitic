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
let countdownTime = 5;
let videoblob;
var base64data = "";

$(document).ready(function () {
    // getlogos() now called automatically by getTxnDetails()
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
    $("#startButton_5").removeClass("btn-orange").addClass("btn-grey").attr('disabled', 'disabled');
    $("#LivlelinessErrMsg_5").hide();


    $("#startButton_5").hide();
    $("#playButton_5").hide();
});

stopRecordingButton.addEventListener('click', () => {
    stopRecording();
    startRecordingButton.disabled = false;
    stopRecordingButton.disabled = true;
});

recodredVideo.addEventListener('ended', () => {
    if (recodredVideo.paused == true) {
        $("#playButton_5").html('<i class="fa fa-play"></i> Play').removeAttr('disabled');
        $("#startButton_5").show();
        $("#Block_5VideoRecording .screen-overlay").fadeIn();
    }
});

$("body").on('click', '#btnContinue_5VideoRecording', function () {
    if (videoRecording_Validate()) {
        SaveCapturedVideo(this);
    }
});

function videoRecording_Validate() {
    if (base64data == "") {
        toastrmessg("error", "Click on Start Recording");
        return false;
    } else {
        return true;
    }
}

$("body").on('click', '#playButton_5', function () {
    $("#startButton_5").hide();
    $("#Block_5VideoRecording .screen-overlay").fadeOut();
    $("#playButton_5").attr('disabled', 'disabled').html('<i class="fa fa-pasue"></i> Playing');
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
        //$("#playButton_5, #startButton_5").removeAttr('style');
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
    timerElement.textContent = "00:0" + countdown;
    const timerInterval = setInterval(() => {
        countdown--;
        if (countdown <= 0) {
            clearInterval(timerInterval);
            $("#btnUploadVideo").removeAttr("disabled");
            timerBoxElement.style.display = 'none';
            timermainBoxElement.style.display = 'none';
            mediaRecorder.stop();
            startRecordingButton.disabled = false;
            vrStatus = true;

            // Stop the camera stream
            if (mediaRecorder.stream) {
                const tracks = mediaRecorder.stream.getTracks();
                tracks.forEach(track => track.stop());
            }
        }
        timerElement.textContent = "00:0" + countdown;
    }, 1000);
}

function SaveCapturedVideo() {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#btnContinue_5VideoRecording").html();
    $("#btnContinue_5VideoRecording").html($.loadSpinner());
    ShowHidePleaseWait('Y');
    $("#livelinessMessage_5").addClass("livelinessCheck-inprogress");
    let txn = $("#txn").val();
    $.ajax({
        type: "POST",
        url: "web/proceedLivenessVideo",
        contentType: "application/json",
        data: JSON.stringify({ data: videoData }),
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
            $("#livelinessMessage_5").removeClass("livelinessCheck-inprogress");
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });

    function ShowHidePleaseWait(flag) {
        if (flag == 'Y') $('#DivLoading').css("display", "block");
        else $('#DivLoading').css("display", "none");
    }
}
