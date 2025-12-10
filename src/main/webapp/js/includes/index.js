$(document).ready(function () {
    pageLoader();
    // $("#intro_page").hide();
    prePopulateData();
    initializeIntlTelInput();

    const toggleIcon = document.querySelector('#togglePassword');
    const passwordInput = document.getElementById('txtPhoneNumberOtp');

    toggleIcon.addEventListener('click', function () {
        const isPassword = passwordInput.type === 'password';
        passwordInput.type = isPassword ? 'text' : 'password';
        this.classList.toggle('fa-eye');
        this.classList.toggle('fa-eye-slash');
    });
});

function pageLoader() {
    $(function () {
        $('#pageLoader').css({
            'display': 'flex',
            'justify-content': 'center',
            'align-items': 'center',
            'margin': '0',
            'font-family': 'Arial, sans-serif'
        }).append(
            $('<div>', {
                id: 'redirectMessage',
                text: 'Loading ...'
            }).css({
                'font-size': '14px',
                'color': '#333',
                'background-color': '#ffffff',
                'padding': '20px 40px',
                'border-radius': '8px',
                'box-shadow': '0 4px 8px rgba(0, 0, 0, 0.1)',
                'text-align': 'center'
            })
        );
        $('#login_div').hide();
    });
}

function initializeIntlTelInput() {
    const input = document.querySelector("#txtPhoneNumber");
    if (input) {
        window.itiInstance = window.intlTelInput(input, {
            // initialCountry: "in",
            initialCountry: "lk",
            strictMode: true,
            separateDialCode: true,
        });
        console.log("intlTelInput initialized successfully!");
        disableIsdCountryDropdown();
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

    // Check if mobile number is empty
    if (mobileNo === '') {
        toastrmessg("error", "Mobile number cannot be empty.");
        return false;
    }

    // Remove all spaces for validation
    var cleanedMobileNumber = mobileNo.replace(/\s+/g, '');

    // Check if contains only digits
    if (!/^[0-9]+$/.test(cleanedMobileNumber)) {
        toastrmessg("error", "Mobile number must contain only digits.");
        return false;
    }

    // Check if exactly 10 digits
    if (cleanedMobileNumber.length !== 10) {
        toastrmessg("error", "Mobile number must be exactly 10 digits.");
        return false;
    }

    // Check if starts with 6-9
    if (!/^[6-9]/.test(cleanedMobileNumber)) {
        toastrmessg("error", "Mobile number must start with digits 6-9.");
        return false;
    }

    // Validate Email field if it's visible
    // Email field is required for workflow codes: h38ah1o1, d90re4s1, 688fcb77, 2fdfga1c
    if ($("#txtEmailId").is(":visible")) {
        var email = $.trim($('#txtEmailId').val());

        // Check if email is empty
        if (email === '') {
            toastrmessg("error", "Email ID cannot be empty.");
            return false;
        }

        // Basic email format validation
        var emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
        if (!emailRegex.test(email)) {
            toastrmessg("error", "Please enter a valid Email ID.");
            return false;
        }
    }

    return true;
}

function Assign_MobileOTP() {
    var details = {};
    details.isdCode = $('.iti__selected-dial-code').text().replace('+', '');
    details.mobileNo = $('#txtPhoneNumber').val().trim();
    details.username = $('#username').val().trim();
    details.txn = $("#txn").val();
    return details;
}

function getMobileOtp(buttonSelector, appInfo) {
    const $button = $(buttonSelector);
    const originalText = $button.html();

    // Show loader
    $button.html($.loadSpinner()).prop("disabled", true);

    $.ajax({
        url: "sendSmsOTP",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(appInfo),
        dataType: "json",
        success: function (response) {
            $button.html(originalText).prop("disabled", false);
            if (!response?.status) {
                showMsg($("#msgSubmit"), $("#errCommonMsg"), response?.message);
                return;
            }
            if (buttonSelector === "#btnGetOtp") {
                $("#btnGetOtp").hide();
                $("#btnResendOtp").show();
            }

            $("#txtPhoneNumberOtpWrap").removeClass('display-none');
            $("#btnGetOtp").addClass('display-none');
            $("#btnSubmitPhoneNumberDetails").removeClass('display-none');
            $("#btnResendOtp").show();

            // Disable mobile number and email fields after OTP is sent
            $("#txtPhoneNumber").prop("disabled", true);
            $("#txtEmailId").prop("disabled", true);

            // $("#txtPhoneNumberOtpWrap").slideDown();
            // $("#btnSubmitPhoneNumberDetails").slideDown();
            showMsg($("#msgOtpEnable"), $("#txtPhoneNumber"), "OTP Sent Successfully!");

            startOtpCountdown($("#btnResendOtp"));
        },
        error: function () {
            $button.html(originalText).prop("disabled", false);
            showMsg($("#msgSubmit"), $("#errCommonMsg"), "Failed to send OTP.");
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
    // OTP Validation (if mobile verification is required)
    if (mobileVerifyCheck) {
        const mobileOTP = $("#txtPhoneNumberOtp").val();

        if (!mobileOTP || mobileOTP.trim() === '') {
            return showMsg($("#errmsgPhoneNumberOtp"), $("#txtPhoneNumberOtp"), "Phone number OTP cannot be empty"), false;
        }

        const trimmedOTP = mobileOTP.trim();

        // Check if OTP contains only digits
        if (!/^[0-9]+$/.test(trimmedOTP)) {
            return showMsg($("#errmsgPhoneNumberOtp"), $("#txtPhoneNumberOtp"), "Invalid Mobile OTP"), false;
        }

        // Check if OTP is exactly 6 digits
        if (trimmedOTP.length !== 6) {
            return showMsg($("#errmsgPhoneNumberOtp"), $("#txtPhoneNumberOtp"), "OTP must be exactly 6 digits"), false;
        }
    }

    // Mobile Number Validation
    const mobileNumber = $("#txtPhoneNumber").val();

    if (!mobileNumber || mobileNumber.trim() === '') {
        return showMsg($("#errmsgPhoneNumber"), $("#txtPhoneNumber"), "Mobile number cannot be empty"), false;
    }

    // Remove all spaces for validation
    let cleanedMobileNumber = mobileNumber.replace(/\s+/g, '');

    // Check if contains only digits
    if (!/^[0-9]+$/.test(cleanedMobileNumber)) {
        return showMsg($("#errmsgPhoneNumber"), $("#txtPhoneNumber"), "Mobile number must contain only digits"), false;
    }

    // Check if exactly 10 digits
    if (cleanedMobileNumber.length !== 10) {
        return showMsg($("#errmsgPhoneNumber"), $("#txtPhoneNumber"), "Mobile number must be exactly 10 digits"), false;
    }

    // Check if starts with 6-9 (Indian mobile number format)
    if (!/^[6-9][0-9]{9}$/.test(cleanedMobileNumber)) {
        return showMsg($("#errmsgPhoneNumber"), $("#txtPhoneNumber"), "Mobile number must start with digits 6-9"), false;
    }

    // Email ID Validation
    if ($("#txtEmailId").is(":visible")) {
        const email = $("#txtEmailId").val();

        if (!email || email.trim() === '') {
            return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID cannot be empty"), false;
        }

        const trimmedEmail = email.trim();

        // Check length
        if (trimmedEmail.length > 100) {
            return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID must not exceed 100 characters"), false;
        }

        // Check for spaces
        if (trimmedEmail.includes(" ")) {
            return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID should not contain spaces"), false;
        }

        // Check for exactly one '@'
        const atCount = (trimmedEmail.match(/@/g) || []).length;
        if (atCount === 0) {
            return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID must contain '@' symbol"), false;
        }
        if (atCount !== 1) {
            return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID must contain exactly one '@'"), false;
        }

        // Split email to validate local part
        const emailParts = trimmedEmail.split('@');
        if (emailParts.length !== 2 || !emailParts[0] || !emailParts[1]) {
            return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Invalid Email ID format"), false;
        }

        const localPart = emailParts[0];
        if (localPart.length > 64) {
            return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Email ID local part must not exceed 64 characters"), false;
        }

        // Validate complete email format
        // Allows: alphanumeric, dot, underscore, percent, plus, hyphen before @
        // Domain must end with .com, .in, or .co.in
        const emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.(com|in|co\.in)$/;
        if (!emailRegex.test(trimmedEmail)) {
            return showMsg($("#errmsgEmailId"), $("#txtEmailId"), "Invalid Email ID format"), false;
        }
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
        emailId: $("#txtEmailId").val().replace(/\s/g, ''),
        mobileOtp: $("#txtPhoneNumberOtp").val(),
        branchCode: $("#txtBranchCode").val(),
        employeeCode: $("#txtEmployeeCode").val(),
        orgName: $("#org_name").val(),
        txn: $("#txn").val()
    };
}

function proceedVerifyInfo(appInfo) {
    const $btnSubmit = $("#btnSubmitPhoneNumberDetails");
    const originalText = $btnSubmit.html();
    $btnSubmit.html($.loadSpinner());
    $.ajax({
        url: "indexVerifyInfo",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(appInfo),
        dataType: "json",
        success: function (response) {
            $btnSubmit.html(originalText);
            if (response.status) {
                window.name = JSON.stringify({
                    txn: response?.details?.additionalDetails?.txn,
                });
                if (response?.details?.additionalDetails?.userName) {
                    if (response?.details?.additionalDetails?.infoEnable) {
                        toastrmessg("success", response?.details?.redirectionDetails?.nextPage);
                    } else {
                        toastrmessg("error", response?.details?.additionalDetails?.userName, response?.details?.redirectionDetails?.nextPage);
                    }
                }
                if (response?.details?.additionalDetails?.orgMsg) {
                    if (response?.details?.additionalDetails?.infoEnable) {
                        toastrmessg("success", response.message, response?.details?.redirectionDetails?.nextPage);
                    } else {
                        toastrmessg("error", response?.details?.additionalDetails?.orgMsg, response?.details?.redirectionDetails?.nextPage);
                    }
                } else {
                    const data = {
                        txn: encodeURIComponent(response?.details?.additionalDetails?.txnToSendRedirect),
                        kycTxn: encodeURIComponent(response?.details?.additionalDetails?.txn)
                    };
                    postForm(response?.details?.redirectionDetails?.nextPage, data);
                }
            } else {
                if (!response?.details?.additionalDetails?.txnToSendRedirect) {
                    toastrmessg("error", response.message);
                } else {
                    if (response?.details?.additionalDetails?.infoEnable) {
                        toastrmessg("success", response.message, response?.details?.redirectionDetails?.nextPage + '?txn=' + encodeURIComponent(response?.details?.additionalDetails?.txnToSendRedirect) + '&kycTxn=' + encodeURIComponent(response?.details?.additionalDetails?.txn));
                    } else {
                        toastrmessg("error", response.message, response?.details?.redirectionDetails?.nextPage + '?txn=' + encodeURIComponent(response?.details?.additionalDetails?.txnToSendRedirect) + '&kycTxn=' + encodeURIComponent(response?.details?.additionalDetails?.txn));
                    }
                }
                // showMsg($("#msgSubmit"), $("#errCommonMsg"), response.message);
            }
        },
        error: function (xhr, status, error) {
            $btnSubmit.html(originalText);
            toastrmessg("error", "Failed to verify.");
        }
    });
}

$("#btnSubmitPhoneNumberDetails").on("click", function () {
    if (verifyInfo()) {
        proceedVerifyInfo(assignVerifyInfo());
    }
});

function prePopulateData() {
    const txnref = getQueryParam('txnref');
    $.ajax({
        url: "loadIndexPage",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify({"txnref": txnref}),
        dataType: "json",
        success: function (response) {
            if (response.status) {
                window.name = "";
                if (response?.details?.redirectionDetails?.nextPage) {
                    window.name = JSON.stringify({
                        txn: response?.details?.additionalDetails?.txn,
                    });
                    const data = {
                        txn: encodeURIComponent(response?.details?.additionalDetails?.txnToSendRedirect),
                        kycTxn: encodeURIComponent(response?.details?.additionalDetails?.txn)
                    };
                    postForm(response?.details?.redirectionDetails?.nextPage, data);
                } else {
                    $('#pageLoader').hide();
                    $('#login_div').attr('style', 'display: flex !important; justify-content: center; align-items: center;');
                }
                if (response?.details?.additionalDetails?.mobileNumber) {
                    $("#txtPhoneNumber").val(response?.details?.additionalDetails?.mobileNumber);
                    $('#txtPhoneNumber').prop('disabled', true);
                }
                if (response?.details?.additionalDetails?.emailId) {
                    $("#txtEmailId").val(response?.details?.additionalDetails?.emailId);
                    $('#txtEmailId').prop('disabled', true);
                }
                if (response?.details?.additionalDetails?.isdCode) {
                    // Set the ISD code in the intl-tel-input dropdown
                    const isdCode = response.details.additionalDetails.isdCode;
                    // Wait a bit for intlTelInput to be fully initialized
                    setTimeout(() => {
                        if (window.itiInstance) {
                            // Remove '+' if present
                            const dialCode = isdCode.replace('+', '');
                            console.log("Attempting to set country with dial code:", dialCode);

                            // Map dial codes to ISO2 country codes for intl-tel-input v24+
                            const dialCodeToCountry = {
                                '1': 'us', '7': 'ru', '20': 'eg', '27': 'za', '30': 'gr', '31': 'nl',
                                '32': 'be', '33': 'fr', '34': 'es', '36': 'hu', '39': 'it', '40': 'ro',
                                '41': 'ch', '43': 'at', '44': 'gb', '45': 'dk', '46': 'se', '47': 'no',
                                '48': 'pl', '49': 'de', '51': 'pe', '52': 'mx', '53': 'cu', '54': 'ar',
                                '55': 'br', '56': 'cl', '57': 'co', '58': 've', '60': 'my', '61': 'au',
                                '62': 'id', '63': 'ph', '64': 'nz', '65': 'sg', '66': 'th', '81': 'jp',
                                '82': 'kr', '84': 'vn', '86': 'cn', '90': 'tr', '91': 'in', '92': 'pk',
                                '93': 'af', '94': 'lk', '95': 'mm', '98': 'ir', '212': 'ma', '213': 'dz',
                                '216': 'tn', '218': 'ly', '220': 'gm', '221': 'sn', '222': 'mr', '223': 'ml',
                                '224': 'gn', '225': 'ci', '226': 'bf', '227': 'ne', '228': 'tg', '229': 'bj',
                                '230': 'mu', '231': 'lr', '232': 'sl', '233': 'gh', '234': 'ng', '235': 'td',
                                '236': 'cf', '237': 'cm', '238': 'cv', '239': 'st', '240': 'gq', '241': 'ga',
                                '242': 'cg', '243': 'cd', '244': 'ao', '245': 'gw', '246': 'io', '248': 'sc',
                                '249': 'sd', '250': 'rw', '251': 'et', '252': 'so', '253': 'dj', '254': 'ke',
                                '255': 'tz', '256': 'ug', '257': 'bi', '258': 'mz', '260': 'zm', '261': 'mg',
                                '262': 're', '263': 'zw', '264': 'na', '265': 'mw', '266': 'ls', '267': 'bw',
                                '268': 'sz', '269': 'km', '290': 'sh', '291': 'er', '297': 'aw', '298': 'fo',
                                '299': 'gl', '350': 'gi', '351': 'pt', '352': 'lu', '353': 'ie', '354': 'is',
                                '355': 'al', '356': 'mt', '357': 'cy', '358': 'fi', '359': 'bg', '370': 'lt',
                                '371': 'lv', '372': 'ee', '373': 'md', '374': 'am', '375': 'by', '376': 'ad',
                                '377': 'mc', '378': 'sm', '380': 'ua', '381': 'rs', '382': 'me', '383': 'xk',
                                '385': 'hr', '386': 'si', '387': 'ba', '389': 'mk', '420': 'cz', '421': 'sk',
                                '423': 'li', '500': 'fk', '501': 'bz', '502': 'gt', '503': 'sv', '504': 'hn',
                                '505': 'ni', '506': 'cr', '507': 'pa', '508': 'pm', '509': 'ht', '590': 'gp',
                                '591': 'bo', '592': 'gy', '593': 'ec', '594': 'gf', '595': 'py', '596': 'mq',
                                '597': 'sr', '598': 'uy', '599': 'cw', '670': 'tl', '672': 'nf', '673': 'bn',
                                '674': 'nr', '675': 'pg', '676': 'to', '677': 'sb', '678': 'vu', '679': 'fj',
                                '680': 'pw', '681': 'wf', '682': 'ck', '683': 'nu', '685': 'ws', '686': 'ki',
                                '687': 'nc', '688': 'tv', '689': 'pf', '690': 'tk', '691': 'fm', '692': 'mh',
                                '850': 'kp', '852': 'hk', '853': 'mo', '855': 'kh', '856': 'la', '880': 'bd',
                                '886': 'tw', '960': 'mv', '961': 'lb', '962': 'jo', '963': 'sy', '964': 'iq',
                                '965': 'kw', '966': 'sa', '967': 'ye', '968': 'om', '970': 'ps', '971': 'ae',
                                '972': 'il', '973': 'bh', '974': 'qa', '975': 'bt', '976': 'mn', '977': 'np',
                                '992': 'tj', '993': 'tm', '994': 'az', '995': 'ge', '996': 'kg', '998': 'uz'
                            };

                            const countryCode = dialCodeToCountry[dialCode];
                            if (countryCode) {
                                console.log("Setting country to:", countryCode);
                                window.itiInstance.setCountry(countryCode);
                            } else {
                                console.warn("Country not found for dial code:", dialCode);
                            }
                        } else {
                            console.error("intlTelInput instance not found");
                        }
                    }, 100);
                }
                $("#txn").val(response?.details?.additionalDetails?.txn);
                if (response?.details?.additionalDetails?.orgNameEnable) {
                    $("#org_name").val(response?.details?.additionalDetails?.orgName).closest("div").show();
                }
                if (response?.details?.additionalDetails?.userName) {
                    $("#username").val(response?.details?.additionalDetails?.userName).closest("div").show();
                }
                if (response?.details?.additionalDetails?.hideEmail) {
                    $('label[for="txtEmailId"]').hide();
                    $("#txtEmailId").hide();
                }
                if (response?.details?.additionalDetails?.commonInst) {
                    $("#instructionsModalBodyAll").show();
                    $("#instructionsModalBodyTrack").hide();
                } else if (response?.details?.additionalDetails?.trackApplicationInst) {
                    $("#instructionsModalBodyTrack").show();
                    $("#instructionsModalBodyAll").hide();
                }
                if (response?.details?.additionalDetails?.orgMsg) {
                    if (response?.details?.additionalDetails?.infoEnable) {
                        toastrmessg("success", response.message, response?.details?.redirectionDetails?.nextPage);
                    } else {
                        toastrmessg("error", response?.details?.additionalDetails?.orgMsg, response?.details?.redirectionDetails?.nextPage);
                    }
                }
            } else {
                if (!response?.details?.additionalDetails?.txnToSendRedirect) {
                    toastrmessg("error", response.message);
                } else {
                    if (response?.details?.additionalDetails?.infoEnable) {
                        toastrmessg("success", response.message, response?.details?.redirectionDetails?.nextPage + '?txn=' + encodeURIComponent(response?.details?.additionalDetails?.txnToSendRedirect) + '&kycTxn=' + encodeURIComponent(response?.details?.additionalDetails?.txn));
                    } else {
                        toastrmessg("error", response.message, response?.details?.redirectionDetails?.nextPage + '?txn=' + encodeURIComponent(response?.details?.additionalDetails?.txnToSendRedirect) + '&kycTxn=' + encodeURIComponent(response?.details?.additionalDetails?.txn));
                    }
                }
            }

            // Load logos from response (for index page only)
            if (response?.details?.additionalDetails?.rightLogoTemplateID) {
                const rightImg = $('#rightlogo');
                rightImg.attr('src', 'images/logo-templates/' +
                    response.details.additionalDetails.rightLogoTemplateID + '.svg');
                rightImg.on('load', function() {
                    $(this).css({'opacity': '1', 'visibility': 'visible'});
                });
            }

            if (response?.details?.additionalDetails?.leftLogoTemplateID) {
                const leftImg = $('#leftlogo');
                leftImg.attr('src', 'images/logo-templates/' +
                    response.details.additionalDetails.leftLogoTemplateID + '.svg');
                leftImg.on('load', function() {
                    $(this).css({'opacity': '1', 'visibility': 'visible'});
                });
            }
        },
        error: function (xhr, status, error) {
            console.error("Error:", error);
            showMsg($("#msgSubmit"), $("#errCommonMsg"), "Failed to verify.");
        }
    });
}

function getQueryParam(param) {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(param);
}

function showMsg(errorCTRL, focusCTRL, message) {
    errorCTRL.text(message).removeClass("display-none").show();
    if (focusCTRL.length) {
        focusCTRL.focus();
    }
    setTimeout(function () {
        errorCTRL.fadeOut();
    }, 5000);
    return false;
}

$.loadSpinner = function () {
    return '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>';
}
