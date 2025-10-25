var numberRegex = /^[0-9]+$/;
var mobileRegex = /^[0-9]{10}$/;
var emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;

$(document).ready(function () {
    getlogos();
    $('#txtMobileNo11').on('input', function () {
        this.value = this.value.replace(/[^0-9]/g, '');
    });
});

document.addEventListener("DOMContentLoaded", function () {
    if (window.name) {
        try {
            const data = JSON.parse(window.name);
            if (data.shareCode) {
                document.getElementById("shareCode").value = data.shareCode;
            }
        } catch (e) {
            console.error("Invalid JSON in window.name", e);
        }
    }
});

$("#btnContinue_11AadhaarApplicantVerification").off('click').on("click", function (e) {
    if (Validate_AadhaarVerificationInfo()) {
        var appInfo = Assign_AadhaarVerificationInfo();
        Process_AadhaarVerificationInfo(appInfo, this);
    }
});

function Validate_AadhaarVerificationInfo() {
    var mobileNo = $.trim($('#txtMobileNo11').val());
    var mobileOTP = $("#txtMobileOTP11").val();
    var emailOTP = $("#txtEmailOTP11").val();
    var emailID = $.trim($('#txtEmailID11').val());
    if (mobileOTP === '') {
        toastrmessg("error", "Enter the mobile OTP");
    } else if (mobileNo === '' || !mobileRegex.test(mobileNo)) {
        toastrmessg("error", "enter the right mobile number");
    } else if (!numberRegex.test(mobileOTP)) {
        toastrmessg("error", "enter the right mobile otp");
    } else if (emailID === '' || !emailRegex.test(emailID)) {
        toastrmessg("error", "enter the right email");
    } else if (emailOTP === '') {
        toastrmessg("error", "enter the email opt");
    } else if (!numberRegex.test(emailOTP)) {
        toastrmessg("error", "enter the valid email otp");
    } else {
        return true;
    }
}

function Assign_AadhaarVerificationInfo() {
    var aadhaarverificationInfo = {};
    aadhaarverificationInfo.MobileOTP = $.trim($("#txtMobileOTP11").val());
    aadhaarverificationInfo.EmailOTP = $.trim($("#txtEmailOTP11").val());
    aadhaarverificationInfo.txn = $.trim($("#txn").val());
    return aadhaarverificationInfo;
}

function Process_AadhaarVerificationInfo(data) {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#btnContinue_11AadhaarApplicantVerification").html();
    $("#btnContinue_11AadhaarApplicantVerification").html($.loadSpinner());
    $.ajax({
        url: 'web/proceedOAVerifyInfo',
        type: "Post",
        crossDomain: true,
        cache: false,
        async: true,
        contentType: 'application/json',
        dataType: "json",
        data: JSON.stringify(data),
        success: function (response) {
            $("#btnContinue_11AadhaarApplicantVerification").html(originalText);
            if (response.status) {
                window.location.href = response.message;
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (error) {
            $("#btnContinue_11AadhaarApplicantVerification").html(originalText);
            toastrmessg("error", +error.message);
        },complete(jqXHR, textStatus) {
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });
}

function Validate_EmailOTP() {
    var emailID = $.trim($('#txtEmailID11').val());
    if (emailID === '' || !emailRegex.test(emailID)) {
        toastrmessg("error", emailIDError);
    } else {
        return true;
    }
}

function Assign_EmailOTP() {
    var details = {};
    details.emailId = $('#txtEmailID11').val().trim();
    details.txn = $('#txn').val();
    return details;
}

function Process_EmailOTP(data, btn, timerElement) {
    $("#btnBack_11AadhaarApplication").addClass("disabled-link").css("pointer-events", "none");
    $("#btnContinue_11AadhaarApplicantVerification").addClass("disabled-link").css("pointer-events", "none");

    var originalText = $("#btnEmailOTP11").html();
    $("#btnEmailOTP11").html($.loadSpinner());
    //$("#blockEmailOTP11").hide();
    $("#blockEmailOTP11 #txtEmailOTP11").attr("disabled", true);
    $.ajax({
        url: 'web/sendEmailOTP',
        type: "Post",
        data: data,
        headers: { "Authorization": $('#txn').val() },
        success: function (response) {
            response = JSON.parse(response);
            $("#btnEmailOTP11").html(originalText);
            if (response.status) {
                //$("#blockEmailOTP11").show();
                $("#blockEmailOTP11 #txtEmailOTP11").attr("disabled", false);
                toastrmessg("success", response.message);
                disableButton(btn, timerElement);
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (error) {
            $("#btnEmailOTP11").html(originalText);
            toastrmessg("error", error.message);
        },complete(jqXHR, textStatus) {
            $("#btnBack_11AadhaarApplication").removeClass("disabled-link").css("pointer-events", "");
            $("#btnContinue_11AadhaarApplicantVerification").removeClass("disabled-link").css("pointer-events", "");
        }
    });
}

$("#btnMobileOTP11").click(function () {
    if (Validate_MobileOTP()) {
        var timerElement = $('#mobileOtpTimer11');
        var data = Assign_MobileOTP();
        Process_MobileOTP(data, $(this), timerElement);
    }
});

function Validate_MobileOTP() {
    var mobileNo = $.trim($('#txtMobileNo11').val());
    if (mobileNo === '' || !mobileRegex.test(mobileNo)) {
        toastrmessg("error", "Invalid mobile Number");
    } else {
        return true;
    }
}

function Assign_MobileOTP() {
    var details = {};
    details.mobileNumber = $('#txtMobileNo11').val().trim();
    details.txn =  $('#txn').val();
    return details;
}

function Process_MobileOTP(data, btn, timerElement) {
    var originalText = $("#btnMobileOTP11").html();
    $("#btnMobileOTP11").html($.loadSpinner());
    $("#blockMobileOTP11 #txtMobileOTP11").attr("disabled", true);
    $("#btnBack_11AadhaarApplication").addClass("disabled-link").css("pointer-events", "none");
    $("#btnContinue_11AadhaarApplicantVerification").addClass("disabled-link").css("pointer-events", "none");

    $.ajax({
        url: 'web/sendSmsOTP',
        type: "Post",
        data: data,
        headers: { "Authorization": $('#txn').val() },
        success: function (response) {
            response = JSON.parse(response);
            $("#btnMobileOTP11").html(originalText);
            if (response.status) {
                //$("#blockMobileOTP11").show();
                $("#blockMobileOTP11 #txtMobileOTP11").attr("disabled", false);
                toastrmessg("success", response.message);
                disableButton(btn, timerElement);

            } else {
                toastrmessg("error", response.message);

            }
        },
        error: function (error) {
            $("#btnMobileOTP11").html(originalText);
            toastrmessg("error", error.message);

        },complete(jqXHR, textStatus) {
            $("#btnBack_11AadhaarApplication").removeClass("disabled-link").css("pointer-events", "");
            $("#btnContinue_11AadhaarApplicantVerification").removeClass("disabled-link").css("pointer-events", "");

        }
    });
}

function disableButton(btn, timerElement) {
    timerElement.show();
    var count = 30;
    timerElement.text('Resend OTP in (' + count + 's)');
    var countdown = setInterval(function () {
        count--;
        timerElement.text('Resend OTP in (' + count + 's)');
        if (count === 0) {
            clearInterval(countdown);
            timerElement.text('');
            timerElement.hide();
            btn.prop('disabled', false);
        }
    }, 1000);
    btn.prop('disabled', true);
}