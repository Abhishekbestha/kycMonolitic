$(document).ready(function () {
    prePopulateData();
});

// Real-time filtering for username field
$('#txt_name').on('input', function () {
    let value = $(this).val();
    // Allow only alphanumeric characters, underscores, and hyphens
    value = value.replace(/[^a-zA-Z0-9_-]/g, '');
    // Limit to 30 characters
    if (value.length > 30) {
        value = value.slice(0, 30);
    }
    $(this).val(value);
});

// Restrict PIN fields to numeric input only
document.querySelectorAll("#txt_nic, #txtAddressLine1_1").forEach(input => {
    input.addEventListener("input", function () {
        this.value = this.value.replace(/[^0-9]/g, "");
    });
});

function prePopulateData() {
    const txnref = $('#txn').val();
    $.ajax({
        url: "web/loadUserDataForPin",
        type: "POST",
        contentType: "application/json",
        headers: {"Authorization": txnref},
        data: JSON.stringify({"txnref": txnref}),
        dataType: "json",
        success: function (response) {
            if (response.status) {
                if (response?.details?.additionalDetails?.applicantUsername) {
                    $("#txt_name").val(response?.details?.additionalDetails?.applicantUsername);
                    $('#txt_name').prop('disabled', true);
                }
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

$("#proceedInfo").off('click').on("click", function (e) {
    if (validatePinGeneration()) {
        resetPin();
    }
});

function validatePinGeneration() {
    // Username Validation
    const username = $.trim($('#txt_name').val());

    if (!username || username === '') {
        toastrmessg('error', "Username cannot be empty");
        return false;
    }

    if (username.length < 4) {
        toastrmessg('error', "Username must be at least 4 characters long");
        return false;
    }

    if (username.length > 30) {
        toastrmessg('error', "Username must not exceed 30 characters");
        return false;
    }

    // // Check if starts with a letter
    // if (!/^[a-zA-Z]/.test(username)) {
    //     toastrmessg('error', "Username must start with a letter");
    //     return false;
    // }

    // Validate format - letters, numbers, underscores, hyphens only
    var usernameRegex = /^[a-zA-Z0-9][a-zA-Z0-9_-]*[a-zA-Z0-9]$/;
    if (!usernameRegex.test(username)) {
        toastrmessg('error', "Username can only contain letters, numbers, underscores, and hyphens, and cannot start or end with symbols.");
        return false;
    }

    // Check for consecutive special characters
    if (/[_-]{2,}/.test(username)) {
        toastrmessg('error', "Username cannot contain consecutive special characters");
        return false;
    }

    // PIN Validation
    const pin = $.trim($('#txt_nic').val());

    if (!pin || pin === '') {
        toastrmessg('error', "PIN cannot be empty");
        return false;
    }

    // Check if contains only digits
    if (!/^[0-9]+$/.test(pin)) {
        toastrmessg('error', "PIN must contain only digits");
        return false;
    }

    // Check length - must be exactly 6 digits
    if (pin.length !== 6) {
        toastrmessg('error', "PIN must be exactly 6 digits");
        return false;
    }

    // Check for all same digits (e.g., 111111, 000000)
    if (/^(\d)\1{5}$/.test(pin)) {
        toastrmessg('error', "PIN cannot have all same digits");
        return false;
    }

    // Check for sequential ascending digits (e.g., 123456)
    var isSequential = true;
    for (var i = 0; i < pin.length - 1; i++) {
        if (parseInt(pin[i + 1]) !== parseInt(pin[i]) + 1) {
            isSequential = false;
            break;
        }
    }
    if (isSequential) {
        toastrmessg('error', "PIN cannot be sequential");
        return false;
    }

    // Check for sequential descending digits (e.g., 654321)
    isSequential = true;
    for (var i = 0; i < pin.length - 1; i++) {
        if (parseInt(pin[i + 1]) !== parseInt(pin[i]) - 1) {
            isSequential = false;
            break;
        }
    }
    if (isSequential) {
        toastrmessg('error', "PIN cannot be sequential");
        return false;
    }

    // Confirm PIN Validation
    const confirmPin = $.trim($('#txtAddressLine1_1').val());

    if (!confirmPin || confirmPin === '') {
        toastrmessg('error', "Confirm PIN cannot be empty");
        return false;
    }

    // Check if PINs match
    if (pin !== confirmPin) {
        toastrmessg('error', "PINs do not match");
        return false;
    }

    return true;
}

// Real-time PIN match validation
document.getElementById("txtAddressLine1_1").addEventListener("input", function () {
    if (this.value.length === 6 && document.getElementById("txt_nic").value.length === 6) {
        const pin = document.getElementById("txt_nic").value;
        const confirmPin = this.value;
        if (pin !== confirmPin) {
            toastrmessg('error', "PINs do not match");
        }
    }
});

function resetPin() {
    const appInfo = {
        username: $('#txt_name').val(),
        pin: $('#txt_nic').val()
    };
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#proceedInfo").html();
    $("#proceedInfo").html($.loadSpinner());
    $.ajax({
        url: 'web/updateUserPin',
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        data: JSON.stringify(appInfo),
        dataType: "json",
        success: function (response) {
            $("#proceedInfo").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (error) {
            $("#proceedInfo").html(originalText);
            toastrmessg("error", error.message);
        },
        complete() {
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });
}