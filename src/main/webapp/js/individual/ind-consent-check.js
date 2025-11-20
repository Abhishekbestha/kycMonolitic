// PrePopulate function required by common.js
function prePopulate(response) {
    // No pre-population needed for consent page
    // This function exists to prevent errors from common.js
    console.log('Consent page loaded');
}

$(document).ready(function() {
    initProgressBar(5, 5);
    $.ajax({
        url: 'web/loadConsentPdfForInd',
        method: 'GET',
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        dataType: "json",
        success: function(response) {
            let base64Data = response?.details?.additionalDetails?.pdfB64;
            if (base64Data && base64Data.trim() !== '') {
                const pdfSrc = `data:application/pdf;base64,${base64Data}`;

                // Force reflow before setting src
                setTimeout(() => {
                    $('#pdf_viewer').attr('src', pdfSrc);
                }, 50);

            } else {
                $('#consent_area').html(
                    `<div class="text-center text-danger">⚠️ No PDF data found.</div>`
                );
            }
        },
        error: function(err) {

            $('#consent_area').html(
                `<div class="text-center text-danger">❌ Failed to load PDF.</div>`
            );
        }
    });

    $('#proceedInfo').addClass('disabled');

    $('#consentCheck').change(function() {
        if ($(this).is(':checked')) {
            $('#proceedInfo').removeClass('disabled').off('click.disabled'); // enable
        } else {
            $('#proceedInfo').addClass('disabled').on('click.disabled', function(e){
                e.preventDefault(); // disable click
            });
        }
    });
});

$("#proceedInfo").off('click').on("click", function (e) {
    if (Validate_AppInfo()) {
        submitConsent(this);
    }
});

function Validate_AppInfo() {
    const consent = document.getElementById("consentCheck");
    if (!consent.checked) {
        toastrmessg("error", "Please agree to the consent before proceeding");
        return false;
    }
    return true;
}

function submitConsent() {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#proceedInfo").html();
    $("#proceedInfo").html($.loadSpinner());
    $.ajax({
        url: 'web/submitConsentPageForInd',
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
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