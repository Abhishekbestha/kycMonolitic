// Get the video element and the canvas
var video_3 = document.getElementById('recordedVideo_6');
var canvas3 = document.getElementById('canvas_6');
var context3 = canvas3.getContext('2d');
var photo3 = document.getElementById('photo3');
var imageBase64 = "";
let mediaRecorder_3;

$(document).ready(function () {
    // getlogos() now called automatically by getTxnDetails()
});

document.addEventListener('DOMContentLoaded', function () {
    const toggleLinkSelfie = document.getElementById('6toggleLink');
    const instructionsListSelfie = document.getElementById('instructions-list-selfie');
    const hiddenItems = instructionsListSelfie.querySelectorAll('li.hidden');
    let isExpanded = false;

    hiddenItems.forEach(item => {
        item.style.display = 'none';
    });

    const secondItem = instructionsListSelfie.children[1];
    secondItem.appendChild(toggleLinkSelfie);

    toggleLinkSelfie.addEventListener('click', function (e) {
        e.preventDefault();

        if (isExpanded) {
            hiddenItems.forEach(item => {
                item.style.display = 'none';
            });

            const secondItem = instructionsListSelfie.children[1];
            secondItem.appendChild(toggleLinkSelfie);
            toggleLinkSelfie.textContent = '...more';
        } else {
            hiddenItems.forEach(item => {
                item.style.display = 'list-item';
            });

            const lastItem = instructionsListSelfie.lastElementChild;
            lastItem.appendChild(toggleLinkSelfie);
            toggleLinkSelfie.textContent = '...less';
        }

        isExpanded = !isExpanded;
    });
});

$("#btnSelfiIntiate_6").click(function () {
    initiateSelfi();
});

// Get access to the camera
async function initiateSelfi() {
    if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
        navigator.mediaDevices.getUserMedia({ video: true }).then(function (stream) {
            video_3.srcObject = stream;
            video_3.play();
            $("#btnSelfiIntiate_6").hide();
            $("#btnSelfiCapture_6").show();
        });
    }
}

// Function to stop camera
function stopCamera() {
    if (video_3.srcObject) {
        const tracks = video_3.srcObject.getTracks();
        tracks.forEach(track => track.stop());
        video_3.srcObject = null;
    }
}

// Trigger photo capture
document.getElementById('btnSelfiCapture_6').addEventListener('click', function () {
    context3.drawImage(video_3, 0, 0, 640, 480);
    var dataURL = canvas3.toDataURL('image/png');
    photo3.src = dataURL;
    imageBase64 = dataURL;

    stopCamera();

    $("#recordedVideo_6").hide();
    $("#btnSelfiCapture_6").hide();
    $("#photo3").show();
    $("#btnSelfiRecapture_6").show();
});

$("#btnContinue_6SelfiCapture").click(function () {
    if (SelfiCapture_Validate()) {
        var details = SelfiCapture_Assign();
        SelfiCapture_Process(details, this);
    }
})

function SelfiCapture_Validate() {
    if (imageBase64 == "") {
        toastrmessg("error", "Click on Start Selfie Capture");
        return false;
    }
    else {
        return true;
    }
}

function SelfiCapture_Assign() {
    var details = {};
    details.ImgBase64 = imageBase64;
    return details;
}

function SelfiCapture_Process(details) {
    var originalText = $("#btnContinue_6SelfiCapture").html();
    $("#btnContinue_6SelfiCapture").html($.loadSpinner());
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    $("#livelinessMessage_6").addClass("livelinessCheck-inprogress");
    let txn = $("#txn").val();
    $.ajax({
        type: "POST",
        url: "web/proceedLivenessSelfie",
        data: details,
        headers: { "Authorization": $('#txn').val() },
        crossDomain: true,
        cache: false,
        async: true,
        dataType: "json",
        success: function (response) {
            $("#livelinessMessage_6").removeClass("livelinessCheck-inprogress");
            $("#btnContinue_6SelfiCapture").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            }
            else {
                toastrmessg("error", response.message);
            }
        },
        error: function (errResponse) {
            //$("#livelinessMessage_6").fadeOut();
            $("#livelinessMessage_6").removeClass("livelinessCheck-inprogress");
            $("#btnContinue_6SelfiCapture").html(originalText);
        },complete(jqXHR, textStatus) {
            //$("#livelinessMessage_6").fadeOut();
            $("#livelinessMessage_6").removeClass("livelinessCheck-inprogress");
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });
}

$("#btnSelfiRecapture_6").click(function () {
    initiateSelfi();
    $("#recordedVideo_6").show();
    $("#btnSelfiCapture_6").show();
    $("#photo3").hide();
    $("#btnSelfiRecapture_6").hide();
});