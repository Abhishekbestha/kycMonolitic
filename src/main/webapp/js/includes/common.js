$(document).ready(function () {
    dynamicSigningSectionHt();
    $(window).resize(function () {
        dynamicSigningSectionHt();
    });

    // Temporarily disable country_slt field
    $('#country_slt').prop('disabled', true);
});

function dynamicSigningSectionHt() {
    let windowHt = $(window).height();
    let HeaderHt = $(".header-section").innerHeight();
    let StepsHt = $(".steps-main").innerHeight();
    let FooterHt = $(".footer-section").innerHeight();
    $(".signing-section").css("min-height", windowHt - (HeaderHt + StepsHt + FooterHt + 2));
}

$.loadingBlockHide = function () {
    $('div#loading_block').remove();
};

function getPageName(url) {
    let index = url.lastIndexOf("/") + 1;
    let filenameWithExtension = url.substr(index);
    let filename = filenameWithExtension.split(".")[0];
    return filename;
}

$.loadingBlockShow = function (opts) {
    let defaults = {
        imgPath: '../Images/loading.gif',
        imgStyle: {
            width: 'auto',
            textAlign: 'center',
            marginTop: '20%'
        },
        text: opts == "" ? 'Loading...' : opts,
        style: {
            position: 'fixed',
            width: '100%',
            height: '100%',
            color: 'rgba(255,255,255)',
            background: 'rgba(0, 0, 0, .8)',
            left: 0,
            top: 0,
            zIndex: 10000
        }
    };
    $.extend(defaults, opts);
    $.loadingBlockHide();
    let loadingBlock = $('<div>', {
        id: 'loading_block',
        css: defaults.style
    });
    let loadingImg = $('<img>', {
        src: defaults.imgPath,
        css: defaults.imgStyle
    });
    let loadingText = $('<div>', {
        text: defaults.text,
        css: {textAlign: 'center', marginTop: '20px'}
    });
    loadingBlock.append(loadingImg).append(loadingText);
    $('body').append(loadingBlock);
};

$.loadingBlockHide = function () {
    $('div#loading_block').remove();
};

$.loadSpinner = function () {
    return '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>';
}

$('.remove-preview').click(function () {
    const target = $(this).data('target');
    if (target === 'identity') {
        identityFileDetails.style.display = 'none';
        identityFileName.textContent = 'Your file will appear here';
        identityUpload.value = '';
    } else if (target === 'address') {
        addressFileDetails.style.display = 'none';
        addressFileName.textContent = 'Your file will appear here';
        addressUpload.value = '';
    }
});

function handleFileSelect(event, fileDetailsElement, fileNameElement) {
    const file = event.target.files[0];
    if (file) {
        fileNameElement.textContent = file.name;
        fileDetailsElement.style.display = 'block';
    }
}

function isValidExtensions(file, allowedExtensions) {
    let fileExtension = file.name.split('.').pop().toLowerCase();
    if ($.inArray(fileExtension, allowedExtensions) === -1) {
        return false;
    } else {
        return true;
    }
}

function isValidSize(file, maxSize) {
    if (file.size > maxSize) {
        return false;
    }
    return true;
}

function allowNumericInput(selector) {
    $(selector).keypress(function (e) {
        let key = e.which || e.keyCode;
        if (!(key >= 48 && key <= 57) && key !== 8 && key !== 46) {
            e.preventDefault();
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

function getlogos() {
    const txnValue = $('#txn').val();

    // Check if txn value exists
    if (!txnValue || txnValue.trim() === '') {
        console.error('Transaction token is missing. Cannot fetch logos.');
        return;
    }

    // Check if at least rightlogo element exists
    if ($('#rightlogo').length === 0) {
        console.warn('No logo elements found on this page. Skipping logo load.');
        return;
    }

    $.ajax({
        url: 'web/getLogos',
        type: "Post",
        headers: {"Authorization": txnValue},
        dataType: "json",
        success: function (result) {
            if (result.status) {
                const leftLogoId = result?.details?.additionalDetails?.leftLogoTemplateID;
                const rightLogoId = result?.details?.additionalDetails?.rightLogoTemplateID;

                // Update left logo only if element exists
                if ($('#leftlogo').length > 0 && leftLogoId) {
                    const leftImg = $('#leftlogo');
                    leftImg.attr('src', 'images/logo-templates/' + leftLogoId + '.svg');
                    // Ensure image is visible after src is set
                    leftImg.on('load', function() {
                        $(this).css({'opacity': '1', 'visibility': 'visible'});
                    });
                }

                // Update right logo only if element exists
                if ($('#rightlogo').length > 0 && rightLogoId) {
                    const rightImg = $('#rightlogo');
                    rightImg.attr('src', 'images/logo-templates/' + rightLogoId + '.svg');
                    // Ensure image is visible after src is set
                    rightImg.on('load', function() {
                        $(this).css({'opacity': '1', 'visibility': 'visible'});
                    });
                }
            }
        },
        error: function (error) {
            console.error('Error fetching logos:', error);
            // Silent fail - don't disrupt user experience
        }
    });
}

document.addEventListener("DOMContentLoaded", function () {
    if (window.name) {
        try {
            // Validate JSON first
            let data;
            try {
                data = JSON.parse(window.name);
            } catch (err) {
                console.error("window.name is not valid JSON:", window.name);
                window.location.href = 'contact-admin-page';
                return;
            }

            // Validate required keys
            if (data && data.txn) {
                const txnInput = document.getElementById("txn");
                if (txnInput) {
                    txnInput.value = data.txn;
                }
            }
            getTxnDetails();
        } catch (e) {
            console.error("Unexpected error", e);
            window.location.href = 'contact-admin-page';
        }
    }

});

function postForm(url, data) {
    const form = document.createElement("form");
    form.method = "POST";
    form.action = url;

    // Add data as hidden inputs
    for (const key in data) {
        if (data.hasOwnProperty(key)) {
            const input = document.createElement("input");
            input.type = "hidden";
            input.name = key;
            input.value = data[key];
            form.appendChild(input);
        }
    }

    document.body.appendChild(form);
    form.submit();
}

function getValueOrDash(value) {
    return value && value.trim() ? value : '-';
}

function setupPasswordToggle(inputId, toggleId) {
    let input = $('#' + inputId);
    let toggleIcon = $('#' + toggleId);

    // Show/hide eye icon when typing
    input.on('input', function () {
        if (input.val().length > 0) {
            toggleIcon.show();
        } else {
            toggleIcon.hide();
            input.attr('type', 'password');
            toggleIcon.removeClass('fa-eye-slash').addClass('fa-eye');
        }
    });

    // Show eye icon when focusing (if there's content)
    input.on('focus', function () {
        if (input.val().length > 0) {
            toggleIcon.show();
        }
    });

    // Hide eye icon when losing focus
    input.on('blur', function () {
        toggleIcon.hide();
        input.attr('type', 'password');
        toggleIcon.removeClass('fa-eye-slash').addClass('fa-eye');
    });

    // Prevent losing focus when clicking eye icon
    toggleIcon.on('mousedown', function (e) {
        e.preventDefault();
    });

    // Toggle password visibility when clicking eye icon
    toggleIcon.on('click', function () {
        // Save current cursor position
        let cursorPosition = input[0].selectionStart;

        if (input.attr('type') === 'password') {
            input.attr('type', 'text');
            toggleIcon.removeClass('fa-eye').addClass('fa-eye-slash');
        } else {
            input.attr('type', 'password');
            toggleIcon.removeClass('fa-eye-slash').addClass('fa-eye');
        }

        // Restore focus and cursor position
        setTimeout(function () {
            input.focus();
            input[0].setSelectionRange(cursorPosition, cursorPosition);
        }, 0);
    });
}

function editEmail() {
    const editIcon = document.getElementById('editEmailIcon');
    const newEditIcon = editIcon.cloneNode(true);
    editIcon.parentNode.replaceChild(newEditIcon, editIcon);
    newEditIcon.addEventListener('click', function () {
        // Find the current <p> or <input> dynamically every time
        const container = this.closest('.col-6.col-lg-7');
        const p = container.querySelector('#applicant_email');
        const input = container.querySelector('#emailInput');

        if (this.classList.contains('fa-edit')) {
            // Switch to input mode
            const currentText = p.textContent.trim();
            const newInput = document.createElement('input');
            newInput.type = 'email';
            newInput.value = currentText;
            newInput.className = 'form-control form-control-sm fs-8 p-0 ps-2';
            newInput.id = 'emailInput';
            newInput.placeholder = 'Enter email address';
            p.replaceWith(newInput);

            // Focus on the input
            newInput.focus();

            this.classList.remove('fa-edit', 'text-primary');
            this.classList.add('fa-save', 'text-success');

        } else if (this.classList.contains('fa-save')) {
            // Validate email
            const updatedText = input.value.trim();

            if (!updatedText) {
                toastrmessg('error', 'Email cannot be empty');
                return;
            }

            // Basic email validation
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(updatedText)) {
                toastrmessg('error', 'Please enter a valid email address');
                return;
            }

            // Switch back to paragraph mode
            const newP = document.createElement('p');
            newP.id = 'applicant_email';
            newP.className = 'text-muted mb-0';
            newP.textContent = updatedText;
            input.replaceWith(newP);

            this.classList.remove('fa-save', 'text-success');
            this.classList.add('fa-edit', 'text-primary');

            // Call AJAX updateEmail() here
            updateEmail(updatedText);
            $('#editEmailIcon').addClass('d-none').hide();
        }
    });
}

function preCheckEmailVerify(txnref) {
    $.ajax({
        url: "web/checkEmail",
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        data: JSON.stringify({"txnref": txnref}),
        dataType: "json",
        success: function (response) {
            if (response.status) {
                // emailVerifyStatus = true means email IS verified (cannot edit - hide icon)
                // emailVerifyStatus = false means email is NOT verified (can edit - show icon)
                if (response?.details?.additionalDetails?.emailVerifyStatus) {
                    $('#editEmailIcon').addClass('d-none').hide();  // Email verified - hide icon
                } else {
                    $('#editEmailIcon').removeClass('d-none').show();  // Email not verified - show icon
                }
            }
        },
        error: function (xhr, status, error) {
            console.error("Error:", error);
        }
    });
}

function updateEmail(emailId) {
    const txnref = getQueryParam('txnref');
    $.ajax({
        url: "web/updateEmail",
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        data: JSON.stringify({"emailId": emailId, "txnref": txnref}),
        dataType: "json",
        success: function (response) {
            if (response.status) {
                toastrmessg("success", response.message);
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (xhr, status, error) {
            console.error("Error:", error);
            toastrmessg("error", "Failed to update email");
        }
    });
}

function initProgressBar(totalSteps, currentStep) {
    let $container = $(".progress-container");
    let $template = $container.find(".progress-segment").first();
    $container.find(".progress-segment").remove();
    for (let i = 0; i < totalSteps; i++) {
        $template.clone().appendTo($container);
    }
    updateProgressBar(totalSteps, currentStep);
}

function updateProgressBar(totalSteps, currentStep) {
    let percent = (currentStep / totalSteps) * 100;
    $("#progressFill").css("width", percent + "%");
    $(".progress-container .progress-segment").each(function(index){
        $(this).toggleClass("active", index < currentStep);
    });
}

// ============================================================================
// Session Timeout Management - Automatically initialized on authenticated pages
// ============================================================================
$(document).ready(function() {
    // Initialize session timeout monitoring
    initializeSessionTimeout();
});

/**
 * Initialize session timeout monitoring for authenticated pages
 */
function initializeSessionTimeout() {
    // Check if we're on a page that requires session timeout monitoring
    const currentPage = window.location.pathname.toLowerCase();

    // Pages that should NOT have session timeout
    const skipPages = [
        '/index',
        '/login',
        '/reset-pin',
        '/pin-reset-success',
        '/email-verified',
        '/contact-admin-page',
        '/error-'
    ];

    // Check if current page should be skipped
    const shouldSkip = skipPages.some(page => currentPage.includes(page));

    // Only initialize if:
    // 1. Not on a skip page
    // 2. Transaction token exists and has value
    if (!shouldSkip && $('#txn').length && $('#txn').val()) {
        // Load session timeout modal if not already present
        if ($('#sessionTimeoutModal').length === 0) {
            loadSessionTimeoutModal();
        }

        // Load session timeout script if not already loaded
        loadSessionTimeoutScript();
    }
}

/**
 * Dynamically load session timeout modal into the page
 */
function loadSessionTimeoutModal() {
    const modalHtml = `
    <!-- Session Timeout Modal (Loaded by common.js) -->
    <div class="modal fade" id="sessionTimeoutModal" tabindex="-1" aria-labelledby="sessionTimeoutModalLabel" aria-hidden="true" data-bs-backdrop="static" data-bs-keyboard="false">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content shadow-lg border-0">
                <div class="modal-header bg-warning bg-opacity-10 border-0 pb-0">
                    <h5 class="modal-title d-flex align-items-center text-warning" id="sessionTimeoutModalLabel">
                        <i class="fa fa-exclamation-triangle me-2 fs-4"></i>
                        <span>Session Timeout Warning</span>
                    </h5>
                </div>
                <div class="modal-body px-4 py-4">
                    <div class="text-center mb-3">
                        <div class="timeout-icon mb-3">
                            <i class="fa fa-clock-o text-warning" style="font-size: 3rem;"></i>
                        </div>
                        <p class="mb-2 text-dark fw-medium">Your session is about to expire due to inactivity.</p>
                        <p class="text-muted mb-3">Would you like to continue your session?</p>
                        <div class="alert alert-warning d-inline-block px-4 py-2 mb-0">
                            <span class="fw-bold">Time remaining: </span>
                            <span id="sessionCountdown" class="fw-bold text-danger fs-5">2:00</span>
                        </div>
                    </div>
                </div>
                <div class="modal-footer border-0 pt-0 pb-4 px-4 justify-content-center">
                    <button type="button" class="btn btn-outline-secondary px-4 py-2" id="logoutSessionBtn">
                        <i class="fa fa-sign-out me-1"></i> No, Logout
                    </button>
                    <button type="button" class="btn btn-primary px-4 py-2" id="continueSessionBtn">
                        <i class="fa fa-refresh me-1"></i> Continue
                    </button>
                </div>
            </div>
        </div>
    </div>`;

    // Append modal to body
    $('body').append(modalHtml);

    // Load CSS if not already loaded
    loadSessionTimeoutCSS();
}

/**
 * Load session timeout CSS dynamically
 */
function loadSessionTimeoutCSS() {
    // Check if CSS is already loaded
    if ($('link[href*="session-timeout.css"]').length === 0) {
        // Get the context path from any existing script tag
        let contextPath = '';
        const commonJsScript = $('script[src*="common.js"]');
        if (commonJsScript.length > 0) {
            contextPath = commonJsScript.attr('src').replace('/js/includes/common.js', '');
        } else {
            // Fallback: try to get from other resources
            const anyScript = $('script[src]').first();
            if (anyScript.length > 0) {
                const src = anyScript.attr('src');
                contextPath = src.substring(0, src.indexOf('/js/') || src.indexOf('/plugins/'));
            }
        }

        // Append CSS link
        $('head').append('<link rel="stylesheet" type="text/css" href="' + contextPath + '/css/session-timeout.css">');
    }
}

/**
 * Load and initialize session timeout JavaScript
 */
function loadSessionTimeoutScript() {
    // Check if SessionTimeout is already defined
    if (typeof SessionTimeout !== 'undefined') {
        // Already loaded, just initialize
        if (SessionTimeout.init) {
            SessionTimeout.init();
        }
        return;
    }

    // Get context path
    let contextPath = '';
    const commonJsScript = $('script[src*="common.js"]');
    if (commonJsScript.length > 0) {
        contextPath = commonJsScript.attr('src').replace('/js/includes/common.js', '');
    }

    // Load the script dynamically
    $.getScript(contextPath + '/js/includes/session-timeout.js')
        .done(function() {
            // Script loaded successfully, initialize
            if (typeof SessionTimeout !== 'undefined' && SessionTimeout.init) {
                SessionTimeout.init();
                console.log('Session timeout monitoring initialized');
            }
        })
        .fail(function(jqxhr, settings, exception) {
            console.error('Failed to load session-timeout.js:', exception);
        });
}

function getTxnDetails() {
    return new Promise((resolve, reject) => {
        $.ajax({
            url: "web/fetchTxnDetails",
            type: "POST",
            headers: { "Authorization": $('#txn').val() },
            success: function (response) {
                if (response.status) {
                    // $('#prevStepbtn').attr('href', response.details.stepDetails.prevStep);
                    // $('#totalPagesForProgress').val(response.details.stepDetails.numberOfStepCount);
                    // $('#currentPageForProgress').val(response.details.stepDetails.currentStepCount);
                    prePopulate(response);

                    // Auto-load logos after transaction details are fetched
                    if ($('#rightlogo').length > 0) {
                        getlogos();
                    }

                    resolve();
                } else {
                    showMsg($("#msgCommon"), $("#msgCommon"), response.message);
                    reject("Transaction details failed");
                }
            },
            error: function (xhr, status, error) {
                console.error("Error:", error);
                showMsg($("#msgCommon"), $("#msgCommon"), "An error occurred: " + error);
                reject(error);
            }
        });
    });
}

function getDoc(imagePath, id) {
    return $.ajax({
        url: 'web/getImageBytes',
        method: 'POST',
        data: {x: imagePath},
        headers: {
            "Authorization": $('#txn').val()
        },
        xhr: function () {
            const xhr = new XMLHttpRequest();
            xhr.responseType = 'blob';
            return xhr;
        },
        success: function (blob) {
            const imageObjectUrl = URL.createObjectURL(blob);
            if (id && id.attr) {
                id.attr('src', imageObjectUrl);
            }
        },
        error: function (xhr, status, error) {
            console.error('Failed to load image:', error);
            console.error('Status:', xhr.status);
            console.error('Response:', xhr.responseText);
            if (id && id.attr) {
                id.attr('alt', 'Image not found or failed to load');
            }
        }
    });
}

/**
 * Disable ISD country code dropdown (intl-tel-input plugin)
 * Temporary utility function to prevent country selection
 */
function disableIsdCountryDropdown() {
    // Disable the country dropdown
    $('.iti__flag-container').css({
        'pointer-events': 'none',
        'opacity': '0.6',
        'cursor': 'not-allowed'
    });

    // Prevent dropdown from opening
    $('.iti__selected-flag').prop('disabled', true).attr('aria-disabled', 'true');
    $('.iti__country-list').hide();

    console.log('ISD country dropdown disabled');
}

/**
 * Enable ISD country code dropdown (intl-tel-input plugin)
 * Re-enables the country selection dropdown
 */
function enableIsdCountryDropdown() {
    // Re-enable the country dropdown
    $('.iti__flag-container').css({
        'pointer-events': 'auto',
        'opacity': '1',
        'cursor': 'pointer'
    });

    // Re-enable dropdown functionality
    $('.iti__selected-flag').prop('disabled', false).attr('aria-disabled', 'false');

    console.log('ISD country dropdown enabled');
}
