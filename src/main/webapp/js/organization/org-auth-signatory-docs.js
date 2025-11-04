// Date of Birth Initialisation
$("#expiryDate").datepicker({
    dateFormat: "dd-mm-yy",
    changeMonth: true,
    changeYear: true,
    yearRange: "1900:2100",
    minDate: 0,
    showAnim: "fadeIn",
});

$(window).on("pageshow", function(event) {
    if (event.originalEvent.persisted || performance.getEntriesByType("navigation")[0].type === "back_forward") {
        // Page restored from browser cache
        $('#proofOfAddress').prop('selectedIndex', 0);
    } else {
        // Normal page load
        $('#proofOfAddress').prop('selectedIndex', 0);
    }
});

$(document).ready(function () {
    initProgressBar(10, 7);
    getlogos();
    $('#proofOfAddress').prop('selectedIndex', 0);
    // Real-time validation for identity number based on document type
    $('#identityNumber').on('input', function () {
        let value = $(this).val().toUpperCase();
        // Remove all non-alphanumeric characters
        value = value.replace(/[^A-Z0-9]/g, '');
        $(this).val(value);
        // Validate passport number (8–9 alphanumeric characters)
        const regex = /^[A-Z0-9]{8,9}$/;

        const selectedProof = $('#proofOfAddress').val();

        if (selectedProof === "nic_proof") {
            // For NIC: allow only alphanumeric, max 12 characters
            value = value.replace(/[^0-9A-Z]/g, '');
            if (value.length > 12) {
                value = value.slice(0, 12);
            }
        } else if (selectedProof === "passport") {
            // For Passport: allow only alphanumeric, max 9 characters
            value = value.replace(/[^A-Z0-9]/g, '');
            if (value.length > 9) {
                value = value.slice(0, 9);
            }
        }
        $(this).val(value);
    });

    $('#expiryDate').on('change', function () {
        var dateInput = $(this).val().trim();
        let day, month, year;

        if (dateInput.includes('-')) {
            const parts = dateInput.split('-');
            if (parts[0].length === 4) {
                // Format: YYYY-MM-DD
                year = parts[0];
                month = parts[1];
                day = parts[2];
            } else {
                // Format: DD-MM-YYYY
                day = parts[0];
                month = parts[1];
                year = parts[2];
            }
        } else if (dateInput.includes('/')) {
            const parts = dateInput.split('/');
            if (parts[0].length === 4) {
                // Format: YYYY/MM/DD
                year = parts[0];
                month = parts[1];
                day = parts[2];
            } else {
                // Format: DD/MM/YYYY
                day = parts[0];
                month = parts[1];
                year = parts[2];
            }
        }

        // Pad day and month to 2 digits
        if (day && month && year) {
            day = ('0' + parseInt(day, 10)).slice(-2);
            month = ('0' + parseInt(month, 10)).slice(-2);
            $(this).val(`${day}-${month}-${year}`);
        } else {
            alert("Invalid date format");
            $(this).val('');
        }
    });
});

document.addEventListener("DOMContentLoaded", function () {
    let previousSelection = "";

    // Initialize image editor
    initImageEditor();

    function bindExistingDocument(fileType, previewImageId, fileInfoId, fileSizeId, placeholderTextId, previewContainerId, hiddenFieldId) {
        const url = existingDocuments[fileType];
        if (url && url !== "") {
            const previewContainer = document.getElementById(previewContainerId);
            if (previewContainer) {
                previewContainer.innerHTML = `
                <div class="d-flex flex-column justify-content-between h-100 p-12px">
                    <div class="ei-filePreview text-center" data-image-src="${url}">
                        <img id="${previewImageId}" src="${url}" 
                             class="ei-uploaded-image mw-100 h-auto rounded object-fit-contain p-1 image-thumb" 
                             alt="Existing File Preview">
                    </div>
                    <div class="d-flex align-items-center justify-content-between mt-2">
                        <div>
                            <span class="mb-0 me-2" id="${fileInfoId}">Existing File</span>
                            <span class="mb-0 fs-8 text-secondary" id="${fileSizeId}"></span>
                        </div>
                        <div class="d-flex align-items-center">
                            <button type="button" class="btn btn-outline-tertiary border border-end-0 rounded rounded-start rounded-end-0 px-3" id="${previewImageId.replace('PreviewImage', 'DwnldBtn')}" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Download">
                                <i class="fa-solid fa-download fs-7"></i>
                            </button>
                            <button
                                    type="button"
                                    class="btn btn-outline-tertiary border border-end-0 rounded-0 px-3"
                                    id="${previewImageId.replace('PreviewImage', 'EditBtn')}"
                                    data-bs-toggle="tooltip"
                                    data-bs-placement="top"
                                    data-bs-title="Edit">
                                  <i class="fa-solid fa-pen-to-square fs-7"></i>
                                </button>
                                <button
                                    type="button"
                                    class="btn btn-outline-tertiary border rounded rounded-start-0 px-3"
                                    id="${previewImageId.replace('PreviewImage', 'RemoveBtn')}"
                                    data-bs-toggle="tooltip"
                                    data-bs-placement="top"
                                    data-bs-title="Remove">
                                  <i class="fa-solid fa-xmark-circle fs-6"></i>
                                </button>
                        </div>
                    </div>
                </div>
            `;
                previewContainer.classList.remove('display-none');
                document.getElementById(hiddenFieldId).value = url;
                document.getElementById(placeholderTextId).textContent = '';

                // Rebind download button for existing documents
                const downloadBtn = document.getElementById(previewImageId.replace('PreviewImage', 'DwnldBtn'));
                if (downloadBtn) {
                    downloadBtn.addEventListener('click', function() {
                        const hiddenField = document.getElementById(hiddenFieldId);
                        const fileName = `${fileType}_document.jpg`;

                        if (!hiddenField?.value) {
                            alert('No file available to download.');
                            return;
                        }

                        if (hiddenField.value.startsWith('data:image')) {
                            const link = document.createElement('a');
                            link.href = hiddenField.value;
                            link.download = fileName;
                            document.body.appendChild(link);
                            link.click();
                            document.body.removeChild(link);
                        } else if (hiddenField.value.startsWith('http')) {
                            const link = document.createElement('a');
                            link.href = hiddenField.value;
                            link.download = fileName;
                            link.target = '_blank';
                            document.body.appendChild(link);
                            link.click();
                            document.body.removeChild(link);
                        } else {
                            alert('Invalid file data for download.');
                        }
                    });
                }

                // Rebind remove button event
                const removeBtn = document.getElementById(previewImageId.replace('PreviewImage', 'RemoveBtn'));
                if (removeBtn) {
                    removeBtn.addEventListener('click', function(e) {
                        e.stopPropagation();
                        resetImageUpload(previewImageId.replace('PreviewImage', ''), {
                            previewContainerId: previewContainerId,
                            previewImageId: previewImageId,
                            fileInfoId: fileInfoId,
                            hiddenFieldId: hiddenFieldId,
                            placeholderTextId: placeholderTextId,
                            errorId: previewImageId.replace('PreviewImage', 'FileInput_error'),
                            defaultPlaceholder: placeholderTextId.includes('Front') ? 'Your uploaded Front image goes here' : 'Your uploaded Back image goes here'
                        });
                    });
                }
            }
        }
    }
    function updateFieldsBasedOnDocType(selectedProof) {
        if (previousSelection && previousSelection !== selectedProof) {
            clearImageFields();
        }

        document.getElementById("uploadFrontContainer").style.display = "none";
        document.getElementById("uploadBackContainer").style.display = "none";
        document.getElementById("identityNumberContainer").style.display = "none";
        document.getElementById("expiryDateContainer").style.display = "none";
        document.getElementById("aadhaarGuidelinesWarning").style.display = "none";
        // document.getElementById("aadhaarBackWarning").style.display = "none";

        if (selectedProof && selectedProof !== "") {
            document.getElementById("uploadFrontContainer").style.display = "block";
            document.getElementById("uploadBackContainer").style.display = "block";

            switch(selectedProof) {
                case "passport":
                    document.getElementById("identityNumberContainer").style.display = "block";
                    document.getElementById("expiryDateContainer").style.display = "block";
                    break;
                case "nic_proof":
                    document.getElementById("identityNumberContainer").style.display = "block";
                    // document.getElementById("expiryDateContainer").style.display = "block";
                    break;
                case "voters":
                    document.getElementById("identityNumberContainer").style.display = "block";
                    break;
                case "aadhaar":
                    document.getElementById("aadhaarGuidelinesWarning").style.display = "block";
                    // document.getElementById("aadhaarBackWarning").style.display = "block";
                    break;
            }
        }

        previousSelection = selectedProof;
    }

    function clearImageFields() {
        // Front image
        document.getElementById("uploadFrontImgContainer").classList.add("display-none");
        document.getElementById("uploadFrontImgPreviewImage").src = "";
        document.getElementById("uploadFrontImgFileInfo").textContent = "";
        document.getElementById("uploadFrontImgFileSize").textContent = "";
        document.getElementById("uploadFrontImgText").textContent = "Your uploaded Front image goes here";
        document.getElementById("uploadFrontImgFile").value = "";
        document.getElementById("frontImage").value = "";

        // Back image
        document.getElementById("uploadBackImgPreviewContainer").classList.add("display-none");
        document.getElementById("uploadBackImgPreviewImage").src = "";
        document.getElementById("uploadBackImgFileInfo").textContent = "";
        document.getElementById("uploadBackImgFileSize").textContent = "";
        document.getElementById("uploadBackImgPlaceholderText").textContent = "Your uploaded Back image goes here";
        document.getElementById("hdnuploadBackImgFile").value = "";
        document.getElementById("backImage").value = "";

        // Clear errors
        document.getElementById("uploadFrontImgFileInput_error").textContent = "";
        document.getElementById("uploadFrontImgFileInput_error").classList.add("display-none");
        document.getElementById("uploadBackImgFileInput_error").textContent = "";
        document.getElementById("uploadBackImgFileInput_error").classList.add("display-none");
    }

    if (existingDocuments["DocumentType"] && existingDocuments["DocumentType"] !== "") {
        $("#proofOfAddress").val(existingDocuments["DocumentType"]);
        previousSelection = existingDocuments["DocumentType"];

        updateFieldsBasedOnDocType(existingDocuments["DocumentType"]);

        bindExistingDocument(
            "FrontImage",
            "uploadFrontImgPreviewImage",
            "uploadFrontImgFileInfo",
            "uploadFrontImgFileSize",
            "uploadFrontImgText",
            "uploadFrontImgContainer",
            "uploadFrontImgFile"
        );

        bindExistingDocument(
            "BackImage",
            "uploadBackImgPreviewImage",
            "uploadBackImgFileInfo",
            "uploadBackImgFileSize",
            "uploadBackImgPlaceholderText",
            "uploadBackImgPreviewContainer",
            "hdnuploadBackImgFile"
        );

        if (existingDocuments["IdentityNumber"] && existingDocuments["IdentityNumber"] !== "") {
            $("#identityNumber").val(existingDocuments["IdentityNumber"]);
        }

        if (existingDocuments["ExpiryDate"] && existingDocuments["ExpiryDate"] !== "") {
            $("#expiryDate").val(existingDocuments["ExpiryDate"]);
        }
    }

    $("#proofOfAddress").on("change", function() {
        const selectedValue = $(this).val();
        // This will clear images if the document type has changed
        updateFieldsBasedOnDocType(selectedValue);

        // Clear identity number and expiry date fields when document type changes
        if (previousSelection !== selectedValue) {
            $("#identityNumber").val("");
            $("#expiryDate").val("");
        }
    });
});

// Rest of the code (unchanged)
const proofOfAddressSelect = document.getElementById("proofOfAddress");
function resetFormElements() {
    document.getElementById("identityNumberContainer").style.display = "none";
    document.getElementById("expiryDateContainer").style.display = "none";
    document.getElementById("uploadFrontContainer").style.display = "none";
    document.getElementById("uploadBackContainer").style.display = "none";
    document.getElementById("aadhaarGuidelinesWarning").style.display = "none";
    // document.getElementById("aadhaarBackWarning").style.display = "none";
    document.getElementById("identityNumber").value = "";
    document.getElementById("expiryDate").value = "";

    resetFileUpload("frontImage", "uploadFrontImgText", "uploadFrontImgContainer", "uploadFrontImgPreviewImage", "uploadFrontImgFileInfo");
    resetFileUpload("backImage", "uploadBackImgPlaceholderText", "uploadBackImgPreviewContainer", "uploadBackImgPreviewImage", "uploadBackImgFileInfo");
}

function resetFileUpload(inputId, placeholderTextId, previewContainerId, previewImageId, fileInfoId) {
    const fileInput = document.getElementById(inputId);
    if (fileInput) fileInput.value = "";

    const container = document.getElementById(previewContainerId);
    if (container) container.classList.add("display-none");

    const img = document.getElementById(previewImageId);
    if (img) img.src = "";

    const info = document.getElementById(fileInfoId);
    if (info) info.textContent = "";

    const placeholder = document.getElementById(placeholderTextId);
    if (placeholder) {
        placeholder.textContent = inputId === "frontImage"
            ? "Your uploaded Front image goes here"
            : "Your uploaded Back image goes here";
    }
}

if (proofOfAddressSelect) {
    proofOfAddressSelect.addEventListener("change", function() {
        const selectedProof = this.value;
        resetFormElements();

        if (selectedProof && selectedProof !== "") {
            document.getElementById("uploadFrontContainer").style.display = "block";
            document.getElementById("uploadBackContainer").style.display = "block";

            switch(selectedProof) {
                case "id":
                    document.getElementById("identityNumberContainer").style.display = "block";
                    document.getElementById("expiryDateContainer").style.display = "block";
                    break;
                case "passport":
                    document.getElementById("identityNumberContainer").style.display = "block";
                    document.getElementById("expiryDateContainer").style.display = "block";
                    break;
                case "nic_proof":
                    document.getElementById("identityNumberContainer").style.display = "block";
                    // document.getElementById("expiryDateContainer").style.display = "block";
                    break;
                case "voters":
                    document.getElementById("identityNumberContainer").style.display = "block";
                    break;
                case "aadhaar":
                    document.getElementById("aadhaarGuidelinesWarning").style.display = "block";
                    // document.getElementById("aadhaarBackWarning").style.display = "block";
                    break;
            }
        }
    });
}

function validateFile(file) {
    const maxSize = 5 * 1024 * 1024;
    const allowedTypes = ['image/jpeg', 'image/png', 'image/jpg'];

    if (!allowedTypes.includes(file.type)) {
        return {
            isValid: false,
            message: "Please upload images in JPEG or PNG format only."
        };
    }

    if (file.size > maxSize) {
        return {
            isValid: false,
            message: "File size must be less than 5MB."
        };
    }

    return {
        isValid: true,
        message: "File is valid."
    };
}

resetFormElements();

$("#btnProcessProofOfAddrDetails").on("click", (e) => {
    if (validate_ProcessProofOfAddress()) {
        const docDetails = assign_ProcessProofDocumentUpload();
        process_ProcessProofDocumentUpload(docDetails);
    }
});

function validate_ProcessProofOfAddress() {
    const selectedProof = proofOfAddressSelect.value;

    if (!selectedProof || selectedProof === "") {
        showMsg($("#msgproofOfAddress"), $("#proofOfAddress"), "Please select Proof of Identity");
        return false;
    }

    // Validate identity number based on document type
    const identityNumberContainer = document.getElementById("identityNumberContainer");
    if (identityNumberContainer.style.display !== "none") {
        const identityNumber = $.trim(document.getElementById("identityNumber").value);
        if (!identityNumber) {
            showMsg($("#msgidentityNumberContainer"), $("#identityNumber"), "Please enter Identity Number");
            return false;
        }

        // Validate based on document type
        if (selectedProof === "nic_proof") {
            // NIC pattern: either 9 digits + 1 letter OR 12 digits
            const nicRegex = /^(?:\d{9}[A-Za-z]|\d{12})$/;
            if (!nicRegex.test(identityNumber)) {
                showMsg($("#msgidentityNumberContainer"), $("#identityNumber"), "NIC must be either 9 digits followed by a letter or 12 digits");
                return false;
            }
        } else if (selectedProof === "passport") {
            // Passport pattern: 6-9 alphanumeric characters
            const passportRegex = /^[A-Za-z0-9]{6,9}$/;
            if (!passportRegex.test(identityNumber)) {
                showMsg($("#msgidentityNumberContainer"), $("#identityNumber"), "Passport number must be 6-9 alphanumeric characters");
                return false;
            }
        }
    }

    // Validate expiry date
    const expiryDateContainer = document.getElementById("expiryDateContainer");
    if (expiryDateContainer.style.display !== "none") {
        const expiryDate = $.trim(document.getElementById("expiryDate").value);
        if (!expiryDate) {
            showMsg($("#msgexpiryDateContainer"), $("#expiryDate"), "Please enter Expiry Date");
            return false;
        }

        // Validate date format DD-MM-YYYY
        const dateRegex = /^(0[1-9]|[12][0-9]|3[01])-(0[1-9]|1[012])-(19[0-9]{2}|20[0-9]{2}|21[0-9]{2})$/;
        if (!dateRegex.test(expiryDate)) {
            showMsg($("#msgexpiryDateContainer"), $("#expiryDate"), "Expiry Date must be in DD-MM-YYYY format");
            return false;
        }

        // Check if expiry date is at least 30 days from today
        const dateParts = expiryDate.split('-');
        const expiryDateObj = new Date(dateParts[2], dateParts[1] - 1, dateParts[0]);
        const today = new Date();
        today.setHours(0, 0, 0, 0);

        // Calculate date 30 days from today
        const minExpiryDate = new Date(today);
        minExpiryDate.setDate(minExpiryDate.getDate() + 30);

        if (expiryDateObj < minExpiryDate) {
            showMsg($("#msgexpiryDateContainer"), $("#expiryDate"), "Expiry Date must be at least 30 days from today");
            return false;
        }
    }

    const existingFrontImageUrl = document.getElementById("uploadFrontImgFile").value;
    const existingBackImageUrl = document.getElementById("hdnuploadBackImgFile").value;

    const frontContainer = document.getElementById("uploadFrontContainer");
    if (frontContainer.style.display !== "none") {
        const frontImage = document.getElementById("frontImage").files[0];
        if (!frontImage && !existingFrontImageUrl) {
            showMsg($("#uploadFrontImgFileInput_error"), $("#uploadFrontImgUploadBox"), "Please upload the front image of your document.");
            return false;
        }
    }

    const backContainer = document.getElementById("uploadBackContainer");
    if (backContainer.style.display !== "none") {
        const backImage = document.getElementById("backImage").files[0];
        if (!backImage && !existingBackImageUrl) {
            showMsg($("#uploadBackImgFileInput_error"), $("#uploadBackImgUploadBox"), "Please upload the back image of your document.");
            return false;
        }
    }

    return true;
}

function assign_ProcessProofDocumentUpload() {
    let formData = new FormData();

    let documentType = document.getElementById("proofOfAddress").value;
    let identityNumber = document.getElementById("identityNumber").value.trim();
    let expiryDate = document.getElementById("expiryDate").value.trim();

    let frontImageInput = document.getElementById("frontImage");
    let backImageInput = document.getElementById("backImage");

    let frontImageUrl = document.getElementById("uploadFrontImgFile").value;
    let backImageUrl = document.getElementById("hdnuploadBackImgFile").value;

    let fileDetails = [];

    if (frontImageInput.files.length > 0) {
        formData.append("files", frontImageInput.files[0]);
        fileDetails.push(JSON.stringify({
            fileType: "FrontImage",
            fileURL: ""
        }));
    } else if (frontImageUrl) {
        fileDetails.push(JSON.stringify({
            fileType: "FrontImage",
            fileURL: frontImageUrl
        }));
    }

    if (backImageInput.files.length > 0) {
        formData.append("files", backImageInput.files[0]);
        fileDetails.push(JSON.stringify({
            fileType: "BackImage",
            fileURL: ""
        }));
    } else if (backImageUrl) {
        fileDetails.push(JSON.stringify({
            fileType: "BackImage",
            fileURL: backImageUrl
        }));
    }

    formData.append("documentType", documentType);
    formData.append("identityNumber", identityNumber);
    formData.append("expiryDate", expiryDate);

    for (let i = 0; i < fileDetails.length; i++) {
        formData.append("fileDetails", fileDetails[i]);
    }

    formData.append("txn", $('#txn').val());

    return formData;
}

function process_ProcessProofDocumentUpload(data) {
    var originalText = $("#btnProcessProofOfAddrDetails").html();
    $("#btnProcessProofOfAddrDetails").html($.loadSpinner());
    $.ajax({
        url: "web/uploadAuthSigDocs",
        type: "POST",
        data: data,
        cache: false,
        processData: false,
        contentType: false,
        enctype: "multipart/form-data",
        dataType: "json",
        headers: { "Authorization": $('#txn').val() },
        success: function (response) {
            $("#btnProcessProofOfAddrDetails").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                showMsg($("#common_error"), '', response.message);
            }
        },
        error: function (xhr, status, error) {
            $("#btnProcessProofOfAddrDetails").html(originalText);
            showMsg($("#common_error"), '', "");
        }
    });
}


function prePopulateKycData(response){
    const additionalDetails = response?.details?.additionalDetails;
    $("#appId_txt").text(additionalDetails?.applicationNo);
}