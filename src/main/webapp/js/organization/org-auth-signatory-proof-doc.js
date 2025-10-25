const maxSize = 2 * 1024 * 1024;
const allowedExtensions = ['pdf'];
const AddressUpload = document.getElementById('fileProofOfProofOfAuthSignatory');
const AddressFileDetails = document.getElementById('AddressFileDetails_1');
const AddressFileUpload = document.getElementById('fileProofOfProofOfAuthSignatory');
const AddressFileName = document.getElementById('AddressFileName');
const originalText = $("#proof_submit_btn").html();

$(document).ready(function () {
    getlogos();
});

function initPOI() {
    $("#proof_submit_btn").on("click", (e) => {
        if (validateDocsPOI()) {
            processDocDataPOI(e.target);
        }
    });

    // Handle file selection
    if (AddressFileUpload) {
        AddressFileUpload.addEventListener('change', (event) => {
            handleFileSelect(event, AddressFileDetails, AddressFileName);
        });
    }
}

window.addEventListener('load', initPOI);

function validateDocsPOI() {
    const proofOfAddressFile = $("#fileProofOfProofOfAuthSignatory").prop('files')[0];
    if (!proofOfAddressFile) {
        toastrmessg("error", "Please upload a valid Proof of Address document to proceed.");
        return false;
    }
    if (!isValidSize(proofOfAddressFile, maxSize)) {
        toastrmessg("error", "File size too large. Please ensure the file is smaller than 2 MB.");
        return false;
    }
    return true;
}


function processDocDataPOI(data) {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    $("#proof_submit_btn").html($.loadSpinner());

    const formData = new FormData();
    const input = document.getElementById("fileProofOfProofOfAuthSignatory");

    if (input.files.length > 0) {
        formData.append(input.name, input.files[0]);
    } else {
        alert("No file selected to upload.");
        return;
    }

    $.ajax({
        url: "web/submitAuthSigProof",
        type: "Post",
        data: formData,
        enctype: 'multipart/form-data',
        contentType: false,
        processData: false,
        dataType: "json",
        headers: {"Authorization": $('#txn').val()},
        success: function (response) {
            $("#proof_submit_btn").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (xhr, status, error) {
            $("#proof_submit_btn").html(originalText);
            toastrmessg("error", error.message);
        },
        complete: () => $(".action-back").removeClass("disabled-link").css("pointer-events", ""),
    });
}

$(document).on("click", ".dropzone-wrapper", function (e) {
    if (e.target.tagName.toLowerCase() !== 'input') {
        console.log("Dropzone clicked...");
        $('#fileProofOfProofOfAuthSignatory').trigger('click');
    }
});

$(document).on("change", "#fileProofOfProofOfAuthSignatory", function (e) {
    const file = e.target.files[0];
    if (!file) return;

    const fileName = file.name.toLowerCase();
    const previewZone = $('#AddressFileDetails_1');
    const iconImg = $('#AddressFileDetails_1 .icon img');
    const dropzoneWrapper = $(this).closest('.ei-filePreviewBox');
    dropzoneWrapper.find('#signature-preview, .dropzone-desc').addClass('d-none');
    dropzoneWrapper.find('.preview-zone').removeClass('d-none');
    previewZone.show();

    let iconPath = 'assets/icons/file-icon.png'; // default fallback

    if (fileName.endsWith('.jpg') || fileName.endsWith('.jpeg')) {
        iconPath = 'images/jpg-icon.svg';
    } else if (fileName.endsWith('.png')) {
        iconPath = 'images/png-icon.svg';
    } else if (fileName.endsWith('.svg')) {
        iconPath = 'images/svg-icon.svg';
    } else if (fileName.endsWith('.pdf')) {
        iconPath = 'images/pdf-icon.svg';
    }

    iconImg.attr('src', iconPath).show();
    const fileSizeInKB = (file.size / 1024).toFixed(2);
    const fileLabelHTML = `
        <span class="file-name pe-1">${file.name}</span>
        <span class="file-size">(${fileSizeInKB} KB)</span>
    `;
    $('#AddressFileName').html(fileLabelHTML);
});

$(document).on("click", "#remove-preview", function (e) {
    e.stopPropagation();
    const dropzoneWrapper = $(this).closest('.ei-filePreviewBox');
    dropzoneWrapper.find('.preview-zone').addClass('d-none');
    dropzoneWrapper.find('#signature-preview, .dropzone-desc').removeClass('d-none');
    $('#AddressFileDetails_1').hide();
    $('#AddressFileName').html('Your file will appear here');
    $('#fileProofOfProofOfAuthSignatory').val(''); // reset file input
    $('#fileIcon_13 i')
        .removeClass()
        .addClass('fa fa-file-image-o')
        .css('color', '#ff8b00'); // default back to image icon
});

