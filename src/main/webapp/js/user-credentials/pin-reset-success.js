let redirectURL;
let txn;
$(document).ready(function () {
    // loadSuccessInit();
    // getlogos() now called automatically by getTxnDetails()
});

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
                txn = response?.details?.additionalDetails?.txnToShare;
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