// Validation regex patterns for text fields
var tinRegex = /^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]$/;
var vatRegex = /^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]$/;
var alphanumericRegex = /^[a-zA-Z0-9][a-zA-Z0-9\s\-/]*[a-zA-Z0-9]$/;

// File size limit in bytes (5MB)
const MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

$(document).ready(function () {
    initProgressBar(10, 3);
    getlogos();
    showUploadFields();
    $("#btn_proccess_org_docs").click(function () {
        submitDocs();
        // window.location.href = "org-mandate";
    });
});

function showUploadFields() {
    const urlParams = new URLSearchParams(window.location.search);
    const orgType = urlParams.get("orgType");

    const uploadContainer = document.getElementById("uploadFields");
    const textContainer = document.getElementById("textFields");

    uploadContainer.innerHTML = "";
    textContainer.innerHTML = "";

    $.ajax({
        url: "web/loadOrgDocTypes",
        type: "POST",
        dataType: "json",
        headers: {"Authorization": $('#txn').val()},
        success: function (response) {
            if (!response || !response.status) {
                uploadContainer.innerHTML = "<p class='text-danger'>Failed to load fields.</p>";
                return;
            }

            const details = response.details?.additionalDetails || {};
            const textFields = details.textFields || [];
            const uploadFields = details.uploadsFields || [];

            if (uploadFields.length === 0) {
                // Mark that org-docs was skipped
                sessionStorage.setItem('orgDocsSkipped', 'true');
                const nextPage = response.details?.redirectionDetails?.nextPage;
                if (nextPage) window.location.href = nextPage;
                return;
            }

            // Mark that org-docs was visited (not skipped)
            sessionStorage.setItem('orgDocsSkipped', 'false');

            textFields.forEach(f => {
                const div = document.createElement("div");
                div.className = "col-12 col-md-6 px-6px mb-12px";

                // Determine maxlength based on field name
                let maxLength = 100; // default
                const lowerName = f.name.toLowerCase().trim();
                if (lowerName === 'tin' || lowerName === 'vat') {
                    maxLength = 20;
                }

                // ✅ Safe mandatory flag (default false)
                const isMandatory = f.isMandatory === true || f.isMandatory === 'true';

                div.innerHTML = `
        <label for="${f.name}" class="elp-form-label">
            ${f.label}
            ${isMandatory ? '<span class="text-danger">*</span>' : ''}
        </label>
        <input type="text"
               id="${f.name}"
               name="${f.name}"
               class="form-control elp-form-input"
               placeholder="Enter ${f.label}"
               maxlength="${maxLength}"
               data-mandatory="${isMandatory}"
               ${isMandatory ? 'required' : ''} />
                `;

                textContainer.appendChild(div);

                // ✅ Restrict special characters except hyphen (-) and underscore (_)
                const input = div.querySelector('input');

                input.addEventListener('keydown', function (e) {
                    const allowedKeys = ['Backspace', 'Tab', 'ArrowLeft', 'ArrowRight', 'Delete'];
                    const regex = /^[a-zA-Z0-9\-_]$/; // only allow letters, digits, -, and _

                    if (!allowedKeys.includes(e.key) && !regex.test(e.key)) {
                        console.log(`❌ Blocked character: "${e.key}"`);
                        e.preventDefault();
                    } else {
                        console.log(`✅ Allowed character: "${e.key}"`);
                    }
                });

                // Also sanitize pasted input
                input.addEventListener('input', function () {
                    const cleaned = this.value.replace(/[^a-zA-Z0-9\-_]/g, '');
                    if (this.value !== cleaned) {
                        console.log(`🧹 Removed invalid chars from paste: "${this.value}" → "${cleaned}"`);
                        this.value = cleaned;
                    }
                });
            });

            uploadFields.forEach(f => {
                const div = document.createElement("div");
                div.className = "col-12 col-md-6 px-6px upload-field mb-12px";

                // Check if field is mandatory
                const isMandatory = f.mandatory === "true" || f.mandatory === true;
                const asterisk = isMandatory ? '<span class="text-danger">*</span>' : '';

                div.innerHTML = `
                    <label for="${f.name}" class="elp-form-label">
                        ${f.label}
                        ${asterisk}
                    </label>
                    <div class="upload-box">
                        <div onclick="this.querySelector('input').click()"
                             class="elp-box-shadow elp-border-dashed border-dark-subtle bg-light-subtle px-3 py-5 cursor-pointer elp-rounded-base display-flex flex-column justify-content-center align-items-center">
                            <img src="images/icons/upload-documents-grey.svg" width="40">
                            <span>Click to upload file</span>
                            <input type="file" accept=".pdf"
                                   name="${f.name}"
                                   id="${f.name}"
                                   data-upload="true"
                                   data-mandatory="${isMandatory}"
                                   class="display-none"
                                   onchange="handleFileUpload(this)" />
                        </div>
                        <span class="fs-8 text-secondary">
                            <i class="fa-solid fa-info-circle"></i>
                            Upload file in PDF format with less than 5 Mb.
                        </span>
                    </div>
                    <div class="file-list"></div>
                `;
                uploadContainer.appendChild(div);
            });
        },
        error: function (xhr, status, error) {
            console.error("Error fetching fields:", error);
            uploadContainer.innerHTML = "<p class='text-danger'>Failed to load upload fields.</p>";
        }
    });
}

function prePopulate(response) {
    try {
        const finalJson = response?.details?.additionalDetails?.finalJson;

        if (!finalJson) {
            console.warn("No finalJson found in response");
            return;
        }

        // Wait for dynamic fields to be rendered before pre-populating
        const checkFieldsRendered = setInterval(() => {
            // Check if at least one text field or upload field exists
            const hasTextFields = document.querySelectorAll('#textFields input').length > 0;
            const hasUploadFields = document.querySelectorAll('#uploadFields input[type="file"]').length > 0;

            if (hasTextFields || hasUploadFields) {
                clearInterval(checkFieldsRendered);

                // Pre-populate text fields from OrganizationDetails
                const orgDetails = finalJson?.KycDetails?.OrganizationDetails;
                if (orgDetails) {
                    // Pre-populate TIN if available
                    if (orgDetails.TIN && orgDetails.TIN.trim() !== '') {
                        const tinField = document.querySelector('input[name="tin"], input[id="tin"], input[name="id_number"], input[id="id_number"]');
                        if (tinField) {
                            tinField.value = orgDetails.TIN;
                            console.log("TIN pre-populated:", orgDetails.TIN);
                        }
                    }

                    // Pre-populate VAT if available
                    if (orgDetails.VAT && orgDetails.VAT.trim() !== '') {
                        const vatField = document.querySelector('input[name="vat"], input[id="vat"]');
                        if (vatField) {
                            vatField.value = orgDetails.VAT;
                            console.log("VAT pre-populated:", orgDetails.VAT);
                        }
                    }

                    // Pre-populate other text fields from AdditionalDetails
                    if (orgDetails.AdditionalDetails && Array.isArray(orgDetails.AdditionalDetails)) {
                        orgDetails.AdditionalDetails.forEach(detailsObj => {
                            Object.keys(detailsObj).forEach(fieldName => {
                                const fieldValue = detailsObj[fieldName];
                                if (fieldValue && fieldValue.trim() !== '') {
                                    const inputField = document.querySelector(`input[name="${fieldName}"], input[id="${fieldName}"]`);
                                    if (inputField) {
                                        inputField.value = fieldValue;
                                        console.log(`Field ${fieldName} pre-populated:`, fieldValue);
                                    }
                                }
                            });
                        });
                    }
                }

                // Pre-populate file uploads (moved inside the interval callback)
                prePopulateFileUploads(finalJson);
            }
        }, 100);

        // Clear interval after 5 seconds to prevent infinite polling
        setTimeout(() => clearInterval(checkFieldsRendered), 5000);

    } catch (error) {
        console.error("Error pre-populating org docs:", error);
    }
}

function prePopulateFileUploads(finalJson) {
    try {
        // Pre-populate file uploads from FileDetails
        const fileDetails = finalJson?.FileDetails;
        if (fileDetails && Array.isArray(fileDetails)) {
            fileDetails.forEach(fileDoc => {
                // Skip inactive or non-organization documents
                if (fileDoc.IsActiveStatus !== "1" || !fileDoc.Identifier) {
                    return;
                }

                const fieldName = fileDoc.Identifier;
                const fileId = fileDoc.Value;

                // Find the corresponding upload field
                const uploadField = document.querySelector(`.upload-field input[name="${fieldName}"], .upload-field input[id="${fieldName}"]`);
                if (!uploadField || !fileId) {
                    return;
                }

                // Fetch and display the file
                getDoc(fileId, null)
                    .done(function(blob) {
                        // Ensure filename has .pdf extension
                        let fileName = fileDoc.DisplayName || fieldName;
                        if (!fileName.toLowerCase().endsWith('.pdf')) {
                            fileName = fileName + '.pdf';
                        }
                        const file = new File([blob], fileName, { type: 'application/pdf' });

                        // Create a FileList-like object
                        const dataTransfer = new DataTransfer();
                        dataTransfer.items.add(file);
                        uploadField.files = dataTransfer.files;

                        // Display the file using existing handleFileUpload logic
                        const field = uploadField.closest(".upload-field");
                        const uploadBox = field.querySelector(".upload-box");
                        const list = field.querySelector(".file-list");
                        list.innerHTML = "";

                        const sizeKB = (file.size / 1024).toFixed(1);
                        const card = document.createElement("div");
                        card.className = "file-card elp-filePreviewBox elp-border elp-rounded-base mt-2 position-relative elp-box-shadow";

                        card.innerHTML = `
                            <div class="d-flex justify-content-between p-12px">
                                <div class="d-flex align-items-center gap-2">
                                    <div class="elp-uploaded-image elp-border border-light-subtle rounded d-flex flex-column justify-content-center align-items-center">
                                        <img src="images/pdf-icon.svg" width="36" class="object-fit-contain" alt="Uploaded File Type">
                                    </div>
                                    <div class="file-info d-flex flex-column">
                                        <span class="mb-0 me-3 d-inline-block text-break fs-8">${file.name}</span>
                                        <span class="mb-0 fs-8 text-secondary fs-9">${sizeKB} KB</span>
                                    </div>
                                </div>
                                <div class="d-flex align-items-center justify-content-between gap-2">
                                    <div class="d-flex align-items-center">
                                        <button
                                            type="button"
                                            class="view-btn btn btn-outline-tertiary elp-border border-end-0 rounded-3 rounded-end-0 px-10px py-2"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="View file">
                                            <i class="fa-solid fa-eye fs-7"></i>
                                        </button>
                                        <button
                                            type="button"
                                            class="remove-btn btn btn-outline-tertiary elp-border rounded-3 rounded-start-0 px-10px py-2"
                                            data-bs-toggle="tooltip"
                                            data-bs-placement="top"
                                            data-bs-title="Remove file">
                                            <i class="fa-solid fa-xmark-circle fs-7"></i>
                                        </button>
                                    </div>
                                </div>
                            </div>
                        `;

                        uploadBox.classList.add("d-none");

                        // Attach event handlers
                        card.querySelector(".view-btn").onclick = () => {
                            const fileURL = URL.createObjectURL(file);
                            window.open(fileURL, "_blank");
                        };

                        card.querySelector(".remove-btn").onclick = () => {
                            uploadField.value = "";
                            list.innerHTML = "";
                            uploadBox.classList.remove("d-none");
                        };

                        list.appendChild(card);
                        console.log(`File ${fieldName} pre-populated successfully`);
                    })
                    .fail(function(xhr) {
                        console.error(`Failed to load file for ${fieldName}:`, xhr.responseText);
                    });
            });
        }

        console.log("File uploads pre-population completed");

    } catch (error) {
        console.error("Error pre-populating file uploads:", error);
    }
}

function handleFileUpload(input) {
    const field = input.closest(".upload-field");
    const uploadBox = field.querySelector(".upload-box");
    const list = field.querySelector(".file-list");
    list.innerHTML = ""; // allow only one file per field (optional)

    if (input.files.length > 0) {
        const file = input.files[0];

        // Validate file type
        if (file.type !== 'application/pdf') {
            toastrmessg("error", "Only PDF files are allowed");
            input.value = "";
            return;
        }

        // Validate file size (5MB limit)
        if (file.size > MAX_FILE_SIZE) {
            toastrmessg("error", "File size must not exceed 5 MB");
            input.value = "";
            return;
        }

        // Validate minimum file size (10KB to ensure it's not empty/corrupt)
        if (file.size < 10240) {
            toastrmessg("error", "File size is too small. Please upload a valid document");
            input.value = "";
            return;
        }

        const sizeKB = (file.size / 1024).toFixed(1);

        const card = document.createElement("div");
        card.className = "file-card elp-filePreviewBox elp-border elp-rounded-base mt-2 position-relative elp-box-shadow";

        card.innerHTML = `
            <div class="d-flex justify-content-between p-12px">
                <div class="d-flex align-items-center gap-2">
                    <div class="elp-uploaded-image elp-border border-light-subtle rounded d-flex flex-column justify-content-center align-items-center">
                        <img src="images/pdf-icon.svg" width="36" class="object-fit-contain" alt="Uploaded File Type">
                    </div>
                    <div class="file-info d-flex flex-column">
                        <span class="mb-0 me-3 d-inline-block text-break fs-8">${file.name}</span>
                        <span class="mb-0 fs-8 text-secondary fs-9">${sizeKB} KB</span>
                    </div>
                </div>
                <div class="d-flex align-items-center justify-content-between gap-2">
                    <div class="d-flex align-items-center">
                        <button
                                type="button"
                                class="view-btn btn btn-outline-tertiary elp-border border-end-0 rounded-3 rounded-end-0 px-10px py-2"
                                data-bs-toggle="tooltip"
                                data-bs-placement="top"
                                data-bs-title="View file">
                            <i class="fa-solid fa-eye fs-7"></i>
                        </button>
                        <button
                                type="button"
                                class="remove-btn btn btn-outline-tertiary elp-border rounded-3 rounded-start-0 px-10px py-2"
                                id="uploadFrontImgRemoveBtn"
                                data-bs-toggle="tooltip"
                                data-bs-placement="top"
                                data-bs-title="Remove file">
                            <i class="fa-solid fa-xmark-circle fs-7"></i>
                        </button>
                    </div>
                </div>
            </div>
        </div>`;

        uploadBox.classList.add("d-none");

        // attach events
        card.querySelector(".view-btn").onclick = () => {
            const fileURL = URL.createObjectURL(file);
            window.open(fileURL, "_blank");
        };

        card.querySelector(".remove-btn").onclick = () => {
            input.value = "";
            list.innerHTML = "";
            uploadBox.classList.remove("d-none");
        };

        list.appendChild(card);
    }
}

function shortenFileName(name, maxLength = 25) {
    if (name.length <= maxLength) return name;

    const dotIndex = name.lastIndexOf(".");
    const ext = dotIndex !== -1 ? name.substring(dotIndex) : "";
    const base = dotIndex !== -1 ? name.substring(0, dotIndex) : name;

    const available = maxLength - ext.length - 3; // 3 for "..."
    if (available <= 0) {
        return name.substring(0, maxLength - 3) + "...";
    }

    const front = Math.ceil(available / 2);
    const back = Math.floor(available / 2);

    return base.substring(0, front) + "..." + base.substring(base.length - back) + ext;
}

function validateTextField(name, value) {
    // Trim the value
    value = value.trim();

    // Check if empty
    if (value === '') {
        return {valid: false, message: `${name} cannot be empty`};
    }

    // Validate based on field name
    if (name.toLowerCase() === 'tin') {
        if (value.length < 8) {
            return {valid: false, message: 'TIN must be at least 8 characters long'};
        }
        if (value.length > 20) {
            return {valid: false, message: 'TIN must not exceed 20 characters'};
        }
        if (!tinRegex.test(value)) {
            return {valid: false, message: 'TIN must contain only alphanumeric characters and hyphens'};
        }
    } else if (name.toLowerCase() === 'vat') {
        if (value.length < 8) {
            return {valid: false, message: 'VAT must be at least 8 characters long'};
        }
        if (value.length > 20) {
            return {valid: false, message: 'VAT must not exceed 20 characters'};
        }
        if (!vatRegex.test(value)) {
            return {valid: false, message: 'VAT must contain only alphanumeric characters and hyphens'};
        }
    } else {
        // General alphanumeric validation for other fields
        if (value.length < 3) {
            return {valid: false, message: `${name} must be at least 3 characters long`};
        }
        if (value.length > 100) {
            return {valid: false, message: `${name} must not exceed 100 characters`};
        }
        if (!alphanumericRegex.test(value)) {
            return {
                valid: false,
                message: `${name} must contain only alphanumeric characters and allowed special characters`
            };
        }
    }

    return {valid: true, message: 'Valid'};
}

function submitDocs() {
    const url = "web/uploadOrgDocs";
    const formData = new FormData();

    // Get all text fields
    const textInputs = document.querySelectorAll("#textFields input[type='text']");
    const uploadInputs = document.querySelectorAll("input[data-upload='true']");

    // Validate all text fields - show only first error
    for (let i = 0; i < textInputs.length; i++) {
        const input = textInputs[i];
        const value = input.value.trim();
        const fieldName = input.name || input.id;
        const label = input.closest('.col-12, .col-md-6')?.querySelector('label')?.textContent.replace('*', '').trim() || fieldName;
        const isMandatory = input.getAttribute('data-mandatory') === 'true';

        // Check if field is empty
        if (value === '') {
            if (isMandatory) {
                toastrmessg("error", `${label} is required`);
                return;
            }
            // Skip optional empty fields
            continue;
        }

        // Validate the field value (even for optional fields if they have a value)
        const validation = validateTextField(fieldName, value);
        if (!validation.valid) {
            toastrmessg("error", validation.message);
            return;
        }

        formData.append(input.name, value);
    }

    // Validate all upload fields - show only first error
    let uploadedFilesCount = 0;

    for (let i = 0; i < uploadInputs.length; i++) {
        const input = uploadInputs[i];
        const fieldName = input.name || input.id;
        const label = input.closest('.upload-field')?.querySelector('label')?.textContent.replace('*', '').trim() || fieldName;
        const isMandatory = input.getAttribute('data-mandatory') === 'true';

        // Check if file is uploaded
        if (input.files.length === 0) {
            if (isMandatory) {
                toastrmessg("error", `${label} is required. Please upload the document`);
                return;
            }
            // Skip optional empty fields
            continue;
        }

        const file = input.files[0];

        // Validate file type (even for optional fields if they have a file)
        if (file.type !== 'application/pdf') {
            toastrmessg("error", `${label} must be a PDF file`);
            return;
        }

        // Validate file size
        if (file.size > MAX_FILE_SIZE) {
            toastrmessg("error", `${label} file size must not exceed 5 MB`);
            return;
        }

        if (file.size < 10240) {
            toastrmessg("error", `${label} file size is too small. Please upload a valid document`);
            return;
        }

        formData.append(input.name, file);
        uploadedFilesCount++;
    }

    // Check if at least one mandatory field or file is provided
    // Also check for pre-filled files (files that exist in the preview containers but not in formData)
    const hasPrefilledFiles = document.querySelectorAll('#uploadFields .elp-filePreviewBox:not(.display-none)').length > 0;
    if ([...formData.entries()].length === 0 && !hasPrefilledFiles) {
        toastrmessg("error", "Please fill in at least one required field or upload a required document");
        return;
    }

var originalText = $("#btn_proccess_org_docs").html();
    $("#btn_proccess_org_docs").html($.loadSpinner());
    $.ajax({
        url: url,
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        data: formData,
        processData: false,
        contentType: false,
        success: function (response) {
$("#btn_proccess_org_docs").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (xhr, status, error) {
$("#btn_proccess_org_docs").html(originalText);
            console.error("Upload error:", error);
            alert("An error occurred while uploading documents.");
        }
    });
}


