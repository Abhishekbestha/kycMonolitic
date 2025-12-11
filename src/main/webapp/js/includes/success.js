let redirectURL;
let txnToShare;
let kycTxnToShare;

// PrePopulate function required by common.js
function prePopulate(response) {
    // No pre-population needed for success page
    console.log('Success page loaded');
}

$(document).ready(function () {
    loadSuccessInit();
});

function startCountdown() {
    // Additional validation before starting countdown
    if (!redirectURL || redirectURL.trim() === '') {
        console.error("Cannot start countdown: Redirect URL is empty or null");
        return;
    }

    var timeLeft = 5; // Starting seconds
    var $timer = $('#timer');
    var countdown = setInterval(function() {
        timeLeft--;
        $timer.text(timeLeft);
        if (timeLeft <= 0) {
            clearInterval(countdown);

            // Validate redirectURL before posting form
            if (redirectURL && redirectURL.trim() !== '') {
                const data = {
                    txn : txnToShare,
                    kycTxn : kycTxnToShare
                }
                postForm(redirectURL, data);
            } else {
                console.error("Cannot redirect: Redirect URL is empty or null");
            }

            // const form = document.createElement("form");
            // form.method = "POST";
            // form.action = redirectURL;
            //
            // const nameInput = document.createElement("input");
            // nameInput.type = "hidden";
            // nameInput.name = "txn";
            // nameInput.value = txn;
            //
            // form.appendChild(nameInput);
            // document.body.appendChild(form);
            // form.submit();

        }
    }, 1000);
}

function loadSuccessInit() {
    $.ajax({
        url: 'web/successInit',
        type: 'POST',
        data: '',
        headers: { "Authorization": $('#txn').val() },
        dataType: 'json',
        success: function (response) {
            if (response.status) {
                $("#redirectPage").val(response.message);
                redirectURL = response.message;
                txnToShare = response?.details?.additionalDetails?.txnToShare;
                kycTxnToShare = response?.details?.additionalDetails?.kycTxnToShare;

                // Check if redirectURL is valid
                if (redirectURL && redirectURL.trim() !== '') {
                    // redirectURL is valid, show full message with timer and start countdown
                    $('#successMessage').removeClass('d-none');
                    startCountdown();
                } else {
                    // redirectURL is empty, show simple message without timer
                    console.warn("Redirect URL is empty or null. Countdown will not start.");
                    $('#messageText').text('Your request has been processed successfully.');
                    $('#timerDisplay').hide();
                    $('#messageEnd').hide();
                    $('#successMessage').removeClass('d-none');
                }
            } else {
                toastrmessg(response.message);
            }
        },
        error: function (xhr, status, error) {
            console.error("Request failed", error);
            toastrmessg("error", error);
        }
    });
}