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
    // Removed dropdown reset to allow pre-population to work correctly
});

$(document).ready(function () {
    initProgressBar(5, 2);
    getlogos();
    // Removed dropdown reset to allow pre-population to work correctly
    // Real-time validation for identity number based on document type
    $('#identityNumber').on('input', function () {
        let value = $(this).val().toUpperCase();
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
                <div class="d-flex justify-content-between p-12px">
                    <div class="elp-filePreview d-flex align-items-center gap-2" data-image-src="${url}">
                        <img id="${previewImageId}" src="${url}" 
                             class="elp-uploaded-image object-fit-contain elp-border rounded-3 image-thumb" 
                             alt="Existing File Preview">
                        <div>
                            <span class="mb-0 me-2" id="${fileInfoId}">Existing File</span>
                            <span class="mb-0 fs-8 text-secondary" id="${fileSizeId}"></span>
                        </div>
                    </div>
                    <div class="d-flex align-items-center justify-content-between gap-2">
                        <div class="d-flex align-items-center">
                            <button type="button" class="btn btn-outline-tertiary elp-border border-end-0 elp-rounded-base rounded-start rounded-end-0 px-10px py-2" id="${previewImageId.replace('PreviewImage', 'DwnldBtn')}" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Download file">
                                <i class="fa-solid fa-download fs-7"></i>
                            </button>
                            <button
                                type="button"
                                class="btn btn-outline-tertiary elp-border border-end-0 rounded-0 px-10px py-2"
                                id="${previewImageId.replace('PreviewImage', 'EditBtn')}"
                                data-bs-toggle="tooltip"
                                data-bs-placement="top"
                                data-bs-title="Edit file">
                              <i class="fa-solid fa-pen-to-square fs-7"></i>
                            </button>
                            <button
                                type="button"
                                class="btn btn-outline-tertiary elp-border elp-rounded-base rounded-start-0 px-10px py-2"
                                id="${previewImageId.replace('PreviewImage', 'RemoveBtn')}"
                                data-bs-toggle="tooltip"
                                data-bs-placement="top"
                                data-bs-title="Remove file">
                              <i class="fa-solid fa-xmark-circle fs-7"></i>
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

        $("#uploadFrontContainer").hide();
        $("#uploadBackContainer").hide();
        $("#identityNumberContainer").hide();
        $("#expiryDateContainer").hide();
        $("#aadhaarGuidelinesWarning").hide();
        //$("#aadhaarBackWarning").hide();

        if (selectedProof && selectedProof !== "") {
            $("#uploadFrontContainer").show();
            $("#uploadBackContainer").show();

            switch(selectedProof) {
                case "passport":
                    $("#identityNumberContainer").show();
                    $("#expiryDateContainer").show();
                    break;
                case "nic_proof":
                    $("#identityNumberContainer").show();
                    $("#expiryDateContainer").hide();
                    break;
                case "voters":
                    $("#identityNumberContainer").show();
                    break;
                case "aadhaar":
                    $("#aadhaarGuidelinesWarning").show();
                    //$("#aadhaarBackWarning").show();
                    break;
            }
        }

        previousSelection = selectedProof;
    }

    function clearImageFields() {
        // Front image
        $("#uploadFrontImgContainer").hide().addClass('display-none');
        document.getElementById("uploadFrontImgFile").value = "";
        document.getElementById("frontImage").value = "";
        // Show upload box again
        $("#uploadFrontImgUploadBox").show().removeClass('display-none');

        // Back image
        $("#uploadBackImgPreviewContainer").hide().addClass('display-none');
        //document.getElementById("uploadBackImgPreviewImage").src = "";
        //document.getElementById("uploadBackImgFileInfo").textContent = "";
        //document.getElementById("uploadBackImgFileSize").textContent = "";
        document.getElementById("hdnuploadBackImgFile").value = "";
        document.getElementById("backImage").value = "";
        // Show upload box again
        $("#uploadBackImgUploadBox").show().removeClass('display-none');

        // Clear errors
        document.getElementById("uploadFrontImgFileInput_error").textContent = "";
        $("#uploadFrontImgFileInput_error").hide();
        document.getElementById("uploadBackImgFileInput_error").textContent = "";
        $("#uploadBackImgFileInput_error").hide();
    }

    if (existingDocuments["DocumentType"] && existingDocuments["DocumentType"] !== "") {
        $("#proofOfAddress").val(existingDocuments["DocumentType"]);
        previousSelection = existingDocuments["DocumentType"];

        updateFieldsBasedOnDocType(existingDocuments["DocumentType"]);

        bindExistingDocument(
            "FrontImage",
            "uploadFrontImgContainer",
            "uploadFrontImgFile"
        );

        bindExistingDocument(
            "BackImage",
            "uploadBackImgPreviewImage",
            "uploadBackImgFileInfo",
            "uploadBackImgFileSize",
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
    $("#identityNumberContainer").hide();
    $("#expiryDateContainer").hide();
    $("#uploadFrontContainer").hide();
    $("#uploadBackContainer").hide();
    $("#aadhaarGuidelinesWarning").hide();
    //$("#aadhaarBackWarning").hide();
    document.getElementById("identityNumber").value = "";
    document.getElementById("expiryDate").value = "";

    resetFileUpload("frontImage", "uploadFrontImgContainer");
    resetFileUpload("backImage", "uploadBackImgPreviewContainer", "uploadBackImgPreviewImage", "uploadBackImgFileInfo");
}

function resetFileUpload(inputId, placeholderTextId, previewContainerId, previewImageId, fileInfoId) {
    const fileInput = document.getElementById(inputId);
    if (fileInput) fileInput.value = "";

    const container = document.getElementById(previewContainerId);
    if (container) container.classList.add("d-none");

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
            $("#uploadFrontContainer").show();
            $("#uploadBackContainer").show();

            switch(selectedProof) {
                case "passport":
                    $("#identityNumberContainer").show();
                    $("#expiryDateContainer").show();
                    break;
                case "NIC_number":
                    $("#identityNumberContainer").show();
                    $("#expiryDateContainer").show();
                    break;
                case "voters":
                    $("#identityNumberContainer").show();
                    break;
                case "aadhaar":
                    $("#aadhaarGuidelinesWarning").show();
                    $("#aadhaarBackWarning").show();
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
        url: "web/existingSubmitAuthSigProofs",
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

function prePopulate(response) {
    try {
        // Extract the finalJson from the response
        const finalJson = response?.details?.additionalDetails?.finalJson;

        if (!finalJson) {
            console.warn("No finalJson found in response");
            return;
        }

        // Get FileDetails array
        const fileDetails = finalJson?.FileDetails;

        if (!fileDetails || !Array.isArray(fileDetails) || fileDetails.length === 0) {
            console.warn("No FileDetails found in response");
            return;
        }

        // Find active document that matches one of our proof types
        const activeDocument = fileDetails.find(doc =>
            doc.IsActiveStatus === "1" &&
            doc.Identifier &&
            (doc.Identifier === "nic_proof" ||
             doc.Identifier === "passport" ||
             doc.Identifier === "voters" ||
             doc.Identifier === "aadhaar")
        );

        if (!activeDocument) {
            console.log("No active document found in FileDetails");
            return;
        }

        console.log("Found active document:", activeDocument);

        // Set the document type dropdown
        if (activeDocument.Identifier) {
            $('#proofOfAddress').val(activeDocument.Identifier).trigger('change');
        }

        // Populate identity number from IdentifierData (passport number, NIC number, etc.)
        if (activeDocument.IdentifierData) {
            $('#identityNumber').val(activeDocument.IdentifierData);
        }

        // Populate expiry date from IdentifierExpDate
        if (activeDocument.IdentifierExpDate) {
            $('#expiryDate').val(activeDocument.IdentifierExpDate);
        }

        // Fetch and populate front image from database
        if (activeDocument.FrontID) {
            getDoc(activeDocument.FrontID, null)
                .done(function(blob) {
                    const reader = new FileReader();
                    reader.onload = function(e) {
                        const base64Data = e.target.result;

                        // Set the hidden field value
                        $('#uploadFrontImgFile').val(activeDocument.FrontID);

                        // Create filename
                        const fileName = activeDocument.DisplayName ?
                            activeDocument.DisplayName.replace(/\s+/g, '_') + '_front.jpg' :
                            'Front_Image.jpg';

                        // Inject HTML structure directly into preview container using innerHTML
                        const previewContainer = document.getElementById('uploadFrontImgContainer');
                        if (previewContainer) {
                            previewContainer.innerHTML = `
                                <div class="d-flex justify-content-between p-12px">
                                    <div class="elp-filePreview d-flex align-items-center gap-2" data-image-src="${base64Data}">
                                        <img id="uploadFrontImgPreviewImage" src="${base64Data}"
                                             class="elp-uploaded-image mw-100 h-auto rounded object-fit-contain image-thumb border border-light-subtle"
                                             alt="Uploaded File Preview">
                                        <div>
                                            <span class="mb-0 me-2" id="uploadFrontImgFileInfo">${fileName}</span>
                                            <span class="mb-0 fs-8 text-secondary" id="uploadFrontImgFileSize">${formatFileSize(blob.size)}</span>
                                        </div>
                                    </div>
                                    <div class="d-flex align-items-center justify-content-between gap-2">
                                        <div class="d-flex align-items-center">
                                            <button type="button" class="btn btn-outline-tertiary elp-border border-end-0 elp-rounded-base rounded-start rounded-end-0 px-10px py-2" id="uploadFrontImgDwnldBtn" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Download file">
                                                <i class="fa-solid fa-download fs-7"></i>
                                            </button>
                                            <button type="button" class="btn btn-outline-tertiary border rounded-0 px-10px py-2" id="uploadFrontImgEditBtn" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Edit">
                                                <i class="fa-solid fa-pen-to-square fs-7"></i>
                                            </button>
                                            <button type="button" class="btn btn-outline-tertiary border rounded rounded-start-0 px-10px py-2" id="uploadFrontImgRemoveBtn" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Remove">
                                                <i class="fa-solid fa-xmark-circle fs-7"></i>
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            `;

                            // Show preview container and hide upload box
                            previewContainer.classList.remove('display-none');
                            previewContainer.style.display = 'block';
                        }

                        // Hide upload box
                        const uploadBox = document.getElementById('uploadFrontImgUploadBox');
                        if (uploadBox) {
                            uploadBox.classList.add('display-none');
                            uploadBox.style.display = 'none';
                        }

                        // Setup download button handler
                        $('#uploadFrontImgDwnldBtn').off('click').on('click', function() {
                            const link = document.createElement('a');
                            link.href = base64Data;
                            link.download = fileName;
                            document.body.appendChild(link);
                            link.click();
                            document.body.removeChild(link);
                        });

                        // Setup remove button handler
                        $('#uploadFrontImgRemoveBtn').off('click').on('click', function() {
                            // Clear the front image
                            $('#uploadFrontImgContainer').hide().addClass('display-none');
                            $('#uploadFrontImgFile').val('');
                            $('#frontImage').val('');

                            // Show the upload box again
                            $('#uploadFrontImgUploadBox').show().removeClass('display-none');
                        });

                        // Setup edit button handler (opens the cropper modal)
                        $('#uploadFrontImgEditBtn').off('click').on('click', function() {
                            $('#frontImage').click();
                        });
                    };
                    reader.readAsDataURL(blob);
                })
                .fail(function(xhr) {
                    console.error('Failed to load front image');
                    console.error('Error details:', xhr.responseText);
                });
        }

        // Fetch and populate back image from database
        if (activeDocument.BackID) {
            getDoc(activeDocument.BackID, null)
                .done(function(blob) {
                    const reader = new FileReader();
                    reader.onload = function(e) {
                        const base64Data = e.target.result;

                        // Set the hidden field value
                        $('#hdnuploadBackImgFile').val(activeDocument.BackID);

                        // Create filename
                        const fileName = activeDocument.DisplayName ?
                            activeDocument.DisplayName.replace(/\s+/g, '_') + '_back.jpg' :
                            'Back_Image.jpg';

                        // Inject HTML structure directly into preview container using innerHTML
                        const previewContainer = document.getElementById('uploadBackImgPreviewContainer');
                        if (previewContainer) {
                            previewContainer.innerHTML = `
                                <div class="d-flex justify-content-between p-12px">
                                    <div class="elp-filePreview d-flex align-items-center gap-2" data-image-src="${base64Data}">
                                        <img id="uploadBackImgPreviewImage" src="${base64Data}"
                                             class="elp-uploaded-image object-fit-contain elp-border rounded-3 image-thumb"
                                             alt="Uploaded File Preview">
                                        <div>
                                            <span class="mb-0 me-2" id="uploadBackImgFileInfo">${fileName}</span>
                                            <span class="mb-0 fs-8 text-secondary" id="uploadBackImgFileSize">${formatFileSize(blob.size)}</span>
                                        </div>
                                    </div>
                                    <div class="d-flex align-items-center justify-content-between gap-2">
                                        <div class="d-flex align-items-center">
                                            <button type="button" class="btn btn-outline-tertiary elp-border border-end-0 elp-rounded-base rounded-start rounded-end-0 px-10px py-2" id="uploadBackImgDwnldBtn" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Download file">
                                                <i class="fa-solid fa-download fs-7"></i>
                                            </button>
                                            <button type="button" class="btn btn-outline-tertiary border rounded-0 px-3 px-10px py-2" id="uploadBackImgEditBtn" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Edit">
                                                <i class="fa-solid fa-pen-to-square fs-7"></i>
                                            </button>
                                            <button type="button" class="btn btn-outline-tertiary border rounded rounded-start-0 px-3 px-10px py-2" id="uploadBackImgRemoveBtn" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Remove">
                                                <i class="fa-solid fa-xmark-circle fs-7"></i>
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            `;

                            // Show preview container and hide upload box
                            previewContainer.classList.remove('display-none');
                            previewContainer.style.display = 'block';
                        }

                        // Hide upload box
                        const uploadBox = document.getElementById('uploadBackImgUploadBox');
                        if (uploadBox) {
                            uploadBox.classList.add('display-none');
                            uploadBox.style.display = 'none';
                        }

                        // Setup download button handler
                        $('#uploadBackImgDwnldBtn').off('click').on('click', function() {
                            const link = document.createElement('a');
                            link.href = base64Data;
                            link.download = fileName;
                            document.body.appendChild(link);
                            link.click();
                            document.body.removeChild(link);
                        });

                        // Setup remove button handler
                        $('#uploadBackImgRemoveBtn').off('click').on('click', function() {
                            // Clear the back image
                            $('#uploadBackImgPreviewContainer').hide().addClass('display-none');
                            $('#hdnuploadBackImgFile').val('');
                            $('#backImage').val('');

                            // Show the upload box again
                            $('#uploadBackImgUploadBox').show().removeClass('display-none');
                        });

                        // Setup edit button handler (opens the cropper modal)
                        $('#uploadBackImgEditBtn').off('click').on('click', function() {
                            $('#backImage').click();
                        });
                    };
                    reader.readAsDataURL(blob);
                })
                .fail(function(xhr) {
                    console.error('Failed to load back image');
                    console.error('Error details:', xhr.responseText);
                });
        }

        console.log("Document fields pre-populated successfully");

    } catch (error) {
        console.error("Error pre-populating document fields:", error);
    }
}

function formatFileSize(bytes) {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
}
