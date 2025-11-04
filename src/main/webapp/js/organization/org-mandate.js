// File size limit in bytes (5MB)
const MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
const MIN_FILE_SIZE = 10 * 1024; // 10KB

document.addEventListener("DOMContentLoaded", function () {
    initProgressBar(10, 4);
    const iptFileInput = document.getElementById("iptFileInput");
    const uploadBox = document.getElementById("uploadBox");
    const previewContainer = document.getElementById("previewContainer");
    const fileInfo = document.getElementById("fileInfo");
    const fileSize = document.getElementById("fileSize");
    const fileUploadPlaceholderText = document.getElementById("fileUploadPlaceholderText");
    const removeBtn = document.getElementById("removeBtn");

    uploadBox.addEventListener("click", function () {
        iptFileInput.click();
    });

    iptFileInput.addEventListener("change", function (event) {
        const file = event.target.files[0];

        if (file) {
            // Validate file type
            if (file.type !== 'application/pdf') {
                toastrmessg("error", "Only PDF files are allowed");
                iptFileInput.value = "";
                return;
            }

            // Validate file size (5MB limit)
            if (file.size > MAX_FILE_SIZE) {
                toastrmessg("error", "File size must not exceed 5 MB");
                iptFileInput.value = "";
                return;
            }

            // Validate minimum file size (10KB)
            if (file.size < MIN_FILE_SIZE) {
                toastrmessg("error", "File size is too small. Please upload a valid document (minimum 10KB)");
                iptFileInput.value = "";
                return;
            }

            const reader = new FileReader();
            reader.onload = function (e) {
                // aadhaarXmlPreviewImage.src = e.target.result;
                fileInfo.textContent = `${file.name}`;
                fileSize.textContent = `${(file.size / 1024).toFixed(2)}kb`;
                fileUploadPlaceholderText.textContent = "";
                previewContainer.style.display = "block";
            };
            reader.readAsDataURL(file);
        }
    });

    removeBtn.addEventListener("click", function () {
        iptFileInput.value = "";
        previewContainer.style.display = "none";
        fileInfo.textContent = "";
        fileSize.textContent = "";
        fileUploadPlaceholderText.textContent = "Upload Agreement here";
    });
});

$(document).ready(function () {
    $("#iptFileInput").change(function () {
        assignInputs();
    });

    // $("#verifyBtn").click(function () {
    //     assignOfflineAadhaarInputs();
    //     if (validateOfflineAadhaarInputs()) {
    //         // verifyAadhaarXML();
    //     }
    // });

    $("#removeBtn").click(function () {
        resetUpload();
    });

    $("#btnProceedOfflineAadhaar").click(function () {
        // if ($(this).is('[disabled]')) {
        //     event.preventDefault();
        //     return false;
        // }
        proceedDocSubmit();
    });

});

function assignInputs() {
    let fileInput = $("#iptFileInput")[0];
    if (fileInput.files.length > 0) {
        let file = fileInput.files[0];

        // Validations are already handled in the change event listener above
        $("#fileInfo").text(file.name);
        $("#fileSize").text((file.size / 1024).toFixed(2) + " KB");

        $("#previewContainer").show();
        $("#fileUploadPlaceholderText").hide();
        $(".ei-filePreviewBox").addClass("upload-view");
        $("#uploadBox").hide();
    }
}

function validateInputs() {
    let fileInput = $("#iptFileInput")[0];
    let shareCode = $("#iptAadhaarXmlShareCode").val().trim();
    let file = fileInput.files[0];

    if (!file) {
        showMsg($("#errmsgZipXml"), $("#iptFileInput"), "Zip file cannot be empty!");
        return false;
    }

    let fileName = file.name.toLowerCase();
    if (!fileName.endsWith(".zip")) {
        showMsg($("#errmsgZipXml"), $("#iptFileInput"), "Only ZIP files are allowed!");
        return false;
    }

    if (shareCode.length !== 4) {
        showMsg($("#errmsgAadhaarXml"), $("#iptAadhaarXmlShareCode"), "Share code must be 4 digits!");
        return false;
    }
    return true;
}

function resetUpload() {
    $("#iptFileInput").val("");
    $("#fileInfo").text("");
    $("#fileSize").text("");
    $("#previewContainer").hide();
    $("#fileUploadPlaceholderText").show();
    $(".ei-filePreviewBox").removeClass("upload-view");
    $("#uploadBox").show();
}

function downloadPdf() {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#btn_doc_template").html();
    $("#btn_doc_template").html($.loadSpinner());
    $.ajax({
        url: 'web/loadOrgMandateDoc',
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        // data: JSON.stringify(appInfo),
        dataType: "json",
        success: function (response) {
            $("#btn_doc_template").html(originalText);
            if (response.status) {
                if(!response?.details?.additionalDetails?.boardResolutionTemplate) return toastrmessg("error", "No Template found.");
                const byteCharacters = atob(response?.details?.additionalDetails?.boardResolutionTemplate);
                const byteNumbers = new Array(byteCharacters.length);
                for (let i = 0; i < byteCharacters.length; i++) {
                    byteNumbers[i] = byteCharacters.charCodeAt(i);
                }
                const byteArray = new Uint8Array(byteNumbers);
                const blob = new Blob([byteArray], { type: "application/pdf" });
                const link = document.createElement("a");
                link.href = URL.createObjectURL(blob);
                link.download = "document.pdf";
                link.click();
                URL.revokeObjectURL(link.href);
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (error) {
            $("#btn_doc_template").html(originalText);
            toastrmessg("error", error.message);
        },
        complete() {
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });
}

$(document).ready(function () {
    getlogos();
    $("#btn_doc_template").click(function () {
        downloadPdf();
    });
    $("#btn_procced_org_mandate").click(function () {
        submitDocs();
    });
});

function submitDocs() {
    const url = "web/submitOrgMandateDoc";
    const formData = new FormData();
    const input = document.getElementById("iptFileInput");

    // Validate file is uploaded (mandatory)
    if (!input.files || input.files.length === 0) {
        toastrmessg("error", "Upload Document is required. Please upload the signed document");
        return;
    }

    const file = input.files[0];

    // Validate file type
    if (file.type !== 'application/pdf') {
        toastrmessg("error", "Upload Document must be a PDF file");
        return;
    }

    // Validate file size (5MB limit)
    if (file.size > MAX_FILE_SIZE) {
        toastrmessg("error", "Upload Document file size must not exceed 5 MB");
        return;
    }

    // Validate minimum file size (10KB)
    if (file.size < MIN_FILE_SIZE) {
        toastrmessg("error", "Upload Document file size is too small. Please upload a valid document (minimum 10KB)");
        return;
    }

    formData.append(input.name, file);

    $.ajax({
        url: url,
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        data: formData,
        processData: false,
        contentType: false,
        success: function (response) {
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (xhr, status, error) {
            console.error("Upload error:", error);
            toastrmessg("error", "An error occurred while uploading the document");
        }
    });
}
