var numberRegex = /^[0-9]+$/;
var mobileRegex = /^\+?([0-9]{1,3})?[-. ]?(\([0-9]{1,3}\)|[0-9]{1,3})[-. ]?([0-9]{3,4})[-. ]?([0-9]{3,4})$/;
var emailRegex = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,6}$/;

$(document).ready(function () {
    getlogos();
    initializeIntlTelInput();
    const toggleIcon = document.querySelector('#togglePassword');
    const passwordInput = document.getElementById('txtPhoneNumberOtp');

    toggleIcon.addEventListener('click', function () {
        const isPassword = passwordInput.type === 'password';
        passwordInput.type = isPassword ? 'text' : 'password';
        this.classList.toggle('fa-eye');
        this.classList.toggle('fa-eye-slash');
    });

    prePopulateData();
});

function initializeIntlTelInput() {
    const input = document.querySelector("#txtPhoneNumber");
    if (input) {
        window.intlTelInput(input, {
            initialCountry: "in",
            strictMode: true,
            separateDialCode: true,
        });
        console.log("intlTelInput initialized successfully!");
    } else {
        console.error("Error: #txtPhoneNumber input field not found!");
    }
}

$("#txtPhoneNumber, #txtMobileOTP_2, #txtEmailOTP_2").on("input", function () {
    this.value = this.value.replace(/\D/g, '');
});

$("#btnGetOtp").click(function () {
    if (Validate_MobileOTP()) {
        getMobileOtp("#btnGetOtp", Assign_MobileOTP());
    }
});

$(document).on("click", "#btnResendOtp", function (e) {
    e.preventDefault();
    if (!$(this).prop("disabled") && Validate_MobileOTP()) {
        getMobileOtp("#btnResendOtp", Assign_MobileOTP());
    }
});
function Validate_MobileOTP() {
    var mobileNo = $.trim($('#txtPhoneNumber').val());
    if (mobileNo === '' || !mobileRegex.test(mobileNo)) {
        toastrmessg("error", "Enter mobile number.");
    } else {
        return true;
    }
}
function Assign_MobileOTP() {
    var details = {};
    details.isdCode = $('.iti__selected-dial-code').text().replace('+', '');
    details.mobileNo = $('#txtPhoneNumber').val().trim();
    details.txn = $("#txn").val();
    return details;
}
function getMobileOtp(buttonSelector, appInfo) {
    const $button = $(buttonSelector);
    const originalText = $button.html();

    // Show loader
    $button.html($.loadSpinner()).prop("disabled", true);

    $.ajax({
        url: "web/lankapaySendSmsOTP",
        type: "POST",
        headers: { "Authorization": $('#txn').val() },
        contentType: "application/json",
        data: JSON.stringify(appInfo),
        dataType: "json",
        success: function () {
            if (buttonSelector === "#btnGetOtp") {
                $("#btnGetOtp").hide();
                $("#btnResendOtp").show();
            }
            $button.html(originalText).prop("disabled", false);

            $("#txtPhoneNumberOtpWrap").removeClass('d-none');
            $("#btnGetOtp").addClass('d-none');
            $("#btnSubmitPhoneNumberDetails").removeClass('d-none');
            $("#btnResendOtp").show();

            // $("#txtPhoneNumberOtpWrap").slideDown();
            // $("#btnSubmitPhoneNumberDetails").slideDown();
            showMsg($("#msgOtpEnable"), $("#txtPhoneNumber"), "OTP Sent Successfully!");
            $('#txtPhoneNumber').prop('disabled', true);

            startOtpCountdown($("#btnResendOtp"));
        },
        error: function () {
            $button.html(originalText).prop("disabled", false);
            showMsg($("#msgOtpEnable"), $("#txtPhoneNumber"), "Failed to send OTP.");
        }
    });
}
function startOtpCountdown(resendButton) {
    let countdownTime = 5;
    resendButton
        .prop('disabled', true)
        .css("pointer-events", "none")
        .addClass("disabled")
        .text(`Resend OTP in ${countdownTime}s`);

    const countdownInterval = setInterval(() => {
        countdownTime--;

        if (countdownTime > 0) {
            resendButton.text(`Resend OTP in ${countdownTime}s`);
        } else {
            clearInterval(countdownInterval);
            resendButton
                .prop('disabled', false)
                .css("pointer-events", "auto")
                .removeClass("disabled")
                .text("Resend OTP");
        }
    }, 1000);
}

$(document).on("click", "#chkReadInstructions", function (e) {
    e.preventDefault();
    $("#readInstructionsModal").modal('show');
});

$(document).on("click", "#acceptInstructionsBtn", function () {
    $("#readInstructionsModal").modal("hide");
    $("#chkReadInstructions").prop('checked', true);
    $("#btnGetOtp").prop("disabled", false);
});

function verifyInfo() {
    if (mobileVerifyCheck) {
        const mobileOTP = $("#txtPhoneNumberOtp").val();
        if (!mobileOTP) return showMsg($("#errmsgPhoneNumberOtp"), $("#txtPhoneNumberOtp"), "Phone number OTP cannot be empty"), false;
        if (!/^[0-9]+$/.test(mobileOTP)) return showMsg($("#errmsgPhoneNumberOtp"), $("#txtPhoneNumberOtp"), "Invalid Mobile OTP"), false;
    }

    //  Mobile Number Validation
    const mobileNumber = $("#txtPhoneNumber").val().trim();

    if (!mobileNumber) {
        return showMsg($("#errmsgPhoneNumber"), $("#txtPhoneNumber"), "Mobile number cannot be empty"), false;
    }

    // if (mobileNumber.includes(" ")) {
    //     return showMsg($("#errmsgPhoneNumber"), $("#txtPhoneNumber"), "Mobile number should not contain spaces"), false;
    // }

    let cleanedMobileNumber = mobileNumber.replace(/\s+/g, '');
    if (!/^[0-9]{10}$/.test(cleanedMobileNumber.trim())) {
        return showMsg($("#errmsgPhoneNumber"), $("#txtPhoneNumber"), "Mobile number must be exactly 10 digits and numeric only"), false;
    }

    if (!/^[6-9]/.test(mobileNumber)) {
        return showMsg($("#errmsgPhoneNumber"), $("#txtPhoneNumber"), "Mobile number must start with digits 6-9"), false;
    }

    // Email ID Validation
    const email = $("#txtEmailId").val().trim();
    const emailRegex = /^[^\s@]{1,64}@[a-zA-Z0-9-]+\.(com|in|co\.in)$/;
    const specialCharRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.(com|in|co\.in)$/;

    if (!email) {
        return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID cannot be empty"), false;
    }

    if (email.length > 100) {
        return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID must not exceed 100 characters"), false;
    }

    if (email.includes(" ")) {
        return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID should not contain spaces"), false;
    }

    if ((email.match(/@/g) || []).length !== 1) {
        return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID must contain exactly one '@'"), false;
    }

    if (!specialCharRegex.test(email)) {
        return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Invalid Email ID format"), false;
    }

    // Validate Instructions checkbox
    if (!$("#chkReadInstructions").is(":checked")) {
        return showMsg($("#errmsgPhoneNumberOtp"), $("#txtPhoneNumberOtp"), "Please read and accept the instructions."), false;
    }

    return true;
}

function assignVerifyInfo() {
    return {
        mobileNumber: $("#txtPhoneNumber").val().replace(/\s/g, ''),
        emailID: $("#txtEmailId").val().replace(/\s/g, ''),
        mobileOtp: $("#txtPhoneNumberOtp").val(),
        branchCode: $("#txtBranchCode").val(),
        employeeCode: $("#txtEmployeeCode").val(),
        txn: $("#txn").val()
    };
}

function proccedVerifyInfo(appInfo) {
    const $btnSubmit = $("#btnSubmitPhoneNumberDetails");
    const originalText = $btnSubmit.html();
    $btnSubmit.html($.loadSpinner());
    $.ajax({
        url: "web/lankapayProccedVerifyInfo",
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        data: JSON.stringify(appInfo),
        dataType: "json",
        success: function (response) {
            $btnSubmit.html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                showMsg($("#msgSubmit"), $("#errCommonMsg"), response.message);
            }
        },
        error: function (xhr, status, error) {
            $btnSubmit.html(originalText);
            console.error("Error:", error);
            showMsg($("#msgSubmit"), $("#errCommonMsg"), "Failed to verify.");
        }
    });
}

$("#btnSubmitPhoneNumberDetails").on("click", function () {
    if (verifyInfo()) {
        proccedVerifyInfo(assignVerifyInfo());
    }
});

function prePopulateData(){
    $.ajax({
        url: "web/loadContactPage",
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        data: "",
        dataType: "json",
        success: function (response) {
            if (response.status) {
                $("#txtPhoneNumber").val(response?.details?.additionalDetails?.mobileNumber);
                $("#txtEmailId").val(response?.details?.additionalDetails?.emailId);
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
