// ========== START OF IMAGE EDITOR INTEGRATION ==========
let cropper;
let croppedCanvas;
let scaleX = 1, scaleY = 1;
let currentUploadContext = null;

// Modal elements
const cropImage = document.getElementById('cropImage');
const cropperSection = document.getElementById('cropperSection');
const previewSection = document.getElementById('previewSection');
const previewContainer = document.getElementById('preview-container');
const saveBtn = document.getElementById('saveBtn');
const modalElement = document.getElementById('cropperModal');
const modal = new bootstrap.Modal(modalElement);

function initImageEditor() {
    const frontImageConfig = {
        uploadBoxId: 'uploadFrontImgUploadBox',
        previewImageId: 'uploadFrontImgPreviewImage',
        previewContainerId: 'uploadFrontImgContainer',
        fileInfoId: 'uploadFrontImgFileInfo',
        removeBtnId: 'uploadFrontImgRemoveBtn',
        editBtnId: 'uploadFrontImgEditBtn',
        downloadBtnId: 'uploadFrontImgDwnldBtn',
        hiddenFieldId: 'uploadFrontImgFile',
        errorId: 'uploadFrontImgFileInput_error',
        inputId: 'frontImage', // CHANGE 1: Added inputId to config
    };

    const backImageConfig = {
        uploadBoxId: 'uploadBackImgUploadBox',
        previewImageId: 'uploadBackImgPreviewImage',
        previewContainerId: 'uploadBackImgPreviewContainer',
        fileInfoId: 'uploadBackImgFileInfo',
        removeBtnId: 'uploadBackImgRemoveBtn',
        editBtnId: 'uploadBackImgEditBtn',
        downloadBtnId: 'uploadBackImgDwnldBtn',
        hiddenFieldId: 'hdnuploadBackImgFile',
        errorId: 'uploadBackImgFileInput_error',
        inputId: 'backImage', // CHANGE 1: Added inputId to config
    };

    // Set up event listeners for both front and back image uploads
    setupImageUpload('frontImage', frontImageConfig);
    setupImageUpload('backImage', backImageConfig);
    setupDownloadButton(frontImageConfig);
    setupDownloadButton(backImageConfig);
    // Modal shown event - initialize cropper
    modalElement.addEventListener('shown.bs.modal', function () {
        if (!currentUploadContext) return;

        if (cropper) cropper.destroy();

        cropper = new Cropper(cropImage, {
            viewMode: 2,
            dragMode: 'move',
            autoCropArea: 1,
            responsive: true,
            background: false,
        });

        scaleX = 1;
        scaleY = 1;
    });


    // Modal hidden event - cleanup
    modalElement.addEventListener('hidden.bs.modal', function () {
        if (cropper) {
            cropper.destroy();
            cropper = null;
        }
        currentUploadContext = null;
        cropImage.src = '';
    });

    // Save button handler
    saveBtn.addEventListener('click', saveCroppedImage);

    // Edit button click handler
    document.body.addEventListener('click', function (e) {
        const editBtn = e.target.closest('[id$="ImgEditBtn"]');
        if (!editBtn) return;

        const previewContainer = editBtn.closest('.elp-filePreviewBox').querySelector('.elp-filePreview');
        if (!previewContainer) return;

        const imageSrc = previewContainer.getAttribute('data-image-src');
        if (!imageSrc) return;

        const config = editBtn.id === 'uploadFrontImgEditBtn' ? frontImageConfig : backImageConfig;
        const fileInfo = document.getElementById(config.fileInfoId)?.textContent || 'document';
        const fileName = fileInfo !== 'Existing File' ? fileInfo : `${config.inputId}_document.jpg`;

        currentUploadContext = {
            inputId: config.inputId,
            config: config,
            isExisting: true,
            originalFile: {name: fileName} // Store file name for use in saveCroppedImage
        };

        cropImage.src = imageSrc;
        modal.show();
    });
}

function setupDownloadButton(config) {
    const downloadBtn = document.getElementById(config.downloadBtnId);
    if (!downloadBtn) return;

    downloadBtn.addEventListener('click', function () {
        const hiddenField = document.getElementById(config.hiddenFieldId);
        const fileInfo = document.getElementById(config.fileInfoId)?.textContent || 'document';
        const fileName = fileInfo !== 'Existing File' ? fileInfo : `${config.inputId}_document.jpg`;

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

function setupImageUpload(inputId, config) {
    const fileInput = document.getElementById(inputId);
    const uploadBox = document.getElementById(config.uploadBoxId);
    const removeBtn = document.getElementById(config.removeBtnId);

    if (!fileInput || !uploadBox) return;

    // Handle click on upload box
    uploadBox.addEventListener('click', function () {
        fileInput.click();
    });

    // Handle file selection and render preview
    fileInput.addEventListener('change', function (e) {
        const file = e.target.files[0];
        if (!file) return;

        const validation = validateFile(file);
        if (!validation.isValid) {
            document.getElementById(config.errorId).textContent = validation.message;
            document.getElementById(config.errorId).classList.remove('display-none');
            return;
        }
        document.getElementById(config.errorId).classList.add('display-none');

        const reader = new FileReader();
        reader.onload = function (e) {
            const previewContainer = document.getElementById(config.previewContainerId);
            if (previewContainer) {
                previewContainer.innerHTML = `
                    <div class="d-flex justify-content-between p-12px">
                        <div class="elp-filePreview d-flex align-items-center gap-2" data-image-src="${e.target.result}">
                            <img id="${config.previewImageId}" src="${e.target.result}" 
                                 class="elp-uploaded-image object-fit-contain elp-border rounded-3 image-thumb" 
                                 alt="Uploaded File Preview">
                            <div>
                                <span class="mb-0 fs-8 lh-sm d-block mb-1" id="${config.fileInfoId}">${file.name}</span>
                                <span class="mb-0 fs-9 text-secondary d-block" id="${config.previewImageId.replace('PreviewImage', 'FileSize')}">${(file.size / 1024).toFixed(2)}kb</span>
                            </div>
                        </div>
                        <div class="d-flex align-items-center justify-content-between gap-2">
                            
                            <div class="d-flex align-items-center">
                                <button type="button" class="btn btn-outline-tertiary elp-border border-end-0 rounded-3 rounded-end-0 px-10px py-2" id="${config.downloadBtnId}" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Download file">
                                    <i class="fa-solid fa-download fs-7"></i>
                                </button>
                                <button
                                    type="button"
                                    class="btn btn-outline-tertiary elp-border border-end-0 rounded-0 px-10px py-2"
                                    id="${config.editBtnId}"
                                    data-bs-toggle="tooltip"
                                    data-bs-placement="top"
                                    data-bs-title="Edit file">
                                  <i class="fa-solid fa-pen-to-square fs-7"></i>
                                </button>
                                <button
                                    type="button"
                                    class="btn btn-outline-tertiary elp-border rounded-3 rounded-start-0 px-10px py-2"
                                    id="${config.removeBtnId}"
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
                $("#" + config.uploadBoxId).slideUp();
                $("#" + config.previewContainerId).slideDown();
                document.getElementById(config.hiddenFieldId).value = e.target.result;

                // Rebind remove button event
                const newRemoveBtn = document.getElementById(config.removeBtnId);
                if (newRemoveBtn) {
                    newRemoveBtn.addEventListener('click', function (e) {
                        e.stopPropagation();
                        resetImageUpload(config.inputId, config);
                    });
                }

                // Rebind download button event
                const newDownloadBtn = document.getElementById(config.downloadBtnId);
                if (newDownloadBtn) {
                    newDownloadBtn.addEventListener('click', function () {
                        const hiddenField = document.getElementById(config.hiddenFieldId);
                        const fileInfo = document.getElementById(config.fileInfoId)?.textContent || 'document';
                        const fileName = fileInfo !== 'Existing File' ? fileInfo : `${config.inputId}_document.jpg`;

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
            }
        };
        reader.readAsDataURL(file);
    });

    // Handle initial remove button (if present in JSP)
    if (removeBtn) {
        removeBtn.addEventListener('click', function (e) {
            e.stopPropagation();
            resetImageUpload(config.inputId, config);
        });
    }
}

function saveCroppedImage() {
    if (!currentUploadContext || !cropper) return;

    croppedCanvas = cropper.getCroppedCanvas();
    if (!croppedCanvas) return;

    const imageDataUrl = croppedCanvas.toDataURL('image/jpeg', 0.9);
    const config = currentUploadContext.config;

    // Determine file name
    const fileInfo = document.getElementById(config.fileInfoId)?.textContent || 'document';
    const fileName = fileInfo !== 'Existing File' && fileInfo ? fileInfo : (currentUploadContext.originalFile?.name || `${config.inputId}_document.jpg`);

    const previewContainer = document.getElementById(config.previewContainerId);
    if (previewContainer) {
        previewContainer.innerHTML = `
            <div class="d-flex justify-content-between p-12px">
                <div class="elp-filePreview d-flex align-items-center gap-2" data-image-src="${imageDataUrl}">
                    <img id="${config.previewImageId}" src="${imageDataUrl}" 
                         class="elp-uploaded-image object-fit-contain elp-border rounded-3 image-thumb" 
                         alt="Uploaded File Preview">
                </div>
                <div class="d-flex align-items-center justify-content-between gap-2">
                    <div>
                        <span class="mb-0 fs-8 lh-sm d-block mb-1" id="${config.fileInfoId}">${fileName}</span>
                        <span class="mb-0 fs-9 text-secondary d-block" id="${config.previewImageId.replace('PreviewImage', 'FileSize')}">${
            currentUploadContext.originalFile ? (currentUploadContext.originalFile.size / 1024).toFixed(2) + 'kb' : ''
        }</span>
                    </div>
                    <div class="d-flex align-items-center">
                        <button type="button" class="btn btn-outline-tertiary border border-end-0 rounded rounded-start rounded-end-0 px-3" id="${config.downloadBtnId}" data-bs-toggle="tooltip" data-bs-placement="top" data-bs-title="Download">
                            <i class="fa-solid fa-download fs-7"></i>
                        </button>
                        <button
                            type="button"
                            class="btn btn-outline-tertiary border border-end-0 rounded-0 px-3"
                            id="${config.editBtnId}"
                            data-bs-toggle="tooltip"
                            data-bs-placement="top"
                            data-bs-title="Edit">
                          <i class="fa-solid fa-pen-to-square fs-7"></i>
                        </button>
                        <button
                            type="button"
                            class="btn btn-outline-tertiary border rounded rounded-start-0 px-3"
                            id="${config.removeBtnId}"
                            data-bs-toggle="tooltip"
                            data-bs-placement="top"
                            data-bs-title="Remove">
                          <i class="fa-solid fa-xmark-circle fs-7"></i>
                        </button>
                    </div>
                </div>
            </div>
        `;
        previewContainer.classList.remove('display-none');
    }

    document.getElementById(config.hiddenFieldId).value = imageDataUrl;

    // Rebind download button event
    const newDownloadBtn = document.getElementById(config.downloadBtnId);
    if (newDownloadBtn) {
        newDownloadBtn.addEventListener('click', function () {
            const hiddenField = document.getElementById(config.hiddenFieldId);
            const fileInfo = document.getElementById(config.fileInfoId)?.textContent || 'document';
            const downloadFileName = fileInfo !== 'Existing File' && fileInfo ? fileInfo : `${config.inputId}_document.jpg`;

            if (!hiddenField?.value) {
                alert('No file available to download.');
                return;
            }

            if (hiddenField.value.startsWith('data:image')) {
                const link = document.createElement('a');
                link.href = hiddenField.value;
                link.download = downloadFileName;
                document.body.appendChild(link);
                link.click();
                document.body.removeChild(link);
            } else if (hiddenField.value.startsWith('http')) {
                const link = document.createElement('a');
                link.href = hiddenField.value;
                link.download = downloadFileName;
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
    const newRemoveBtn = document.getElementById(config.removeBtnId);
    if (newRemoveBtn) {
        newRemoveBtn.addEventListener('click', function (e) {
            e.stopPropagation();
            resetImageUpload(config.inputId, config);
        });
    }

    modal.hide();
}

function resetImageUpload(inputId, config) {
    // CHANGE 5: Added null check for inputId
    const fileInput = inputId ? document.getElementById(inputId) : null;
    if (fileInput) {
        fileInput.value = '';
    }
    $("#" + config.uploadBoxId).slideDown();
    $("#" + config.previewContainerId).slideUp();
    document.getElementById(config.previewImageId).src = '';
    document.getElementById(config.fileInfoId).textContent = '';
    document.getElementById(config.hiddenFieldId).value = '';
    document.getElementById(config.errorId).textContent = '';
    document.getElementById(config.errorId).classList.add('display-none');
}

function bindExistingDocument(fileType, previewImageId, fileInfoId, fileSizeId, previewContainerId, hiddenFieldId) {
    const url = existingDocuments[fileType];
    if (url && url !== "") {
        const previewContainer = document.getElementById(previewContainerId);
        if (previewContainer) {
            previewContainer.innerHTML = `
                <div class="d-flex flex-column justify-content-between h-100 p-12px">
                    <div class="elp-filePreview text-center" data-image-src="${url}">
                        <img id="${previewImageId}" src="${url}" 
                             class="elp-uploaded-image mw-100 h-auto rounded object-fit-contain p-1 image-thumb" 
                             alt="Existing File Preview">
                    </div>
                    <div class="d-flex align-items-center justify-content-between gap-2">
                        <div>
                            <span class="mb-0 fs-8 lh-sm d-block mb-1" id="${fileInfoId}">Existing File</span>
                            <span class="mb-0 fs-9 text-secondary d-block" id="${fileSizeId}"></span>
                        </div>
                        <div class="d-flex align-items-center">
                            <button type="button" class="btn btn-outline-tertiary px-12px fs-9 me-2" id="${previewImageId.replace('PreviewImage', 'EditBtn')}">
                                <i class="fa-solid fa-pen-to-square"></i> Edit
                            </button>
                            <a class="cursor-pointer" id="${previewImageId.replace('PreviewImage', 'RemoveBtn')}">
                                <i class="fa-solid fa-xmark-circle fs-7 ei-text-primary"></i>
                            </a>
                        </div>
                    </div>
                </div>
            `;
            previewContainer.classList.remove('display-none');
            document.getElementById(hiddenFieldId).value = url;

            // CHANGE 6: Fixed remove button event for existing documents
            const removeBtn = document.getElementById(previewImageId.replace('PreviewImage', 'RemoveBtn'));
            if (removeBtn) {
                removeBtn.addEventListener('click', function (e) {
                    e.stopPropagation();
                    resetImageUpload(previewImageId.replace('PreviewImage', ''), {
                        previewContainerId: previewContainerId,
                        previewImageId: previewImageId,
                        fileInfoId: fileInfoId,
                        hiddenFieldId: hiddenFieldId,
                        errorId: previewImageId.replace('PreviewImage', 'FileInput_error'),
                        inputId: previewImageId.replace('PreviewImage', '') // Added inputId
                    });
                });
            }
        }
    }
}

// Cropper control functions (unchanged)
function zoom(value) {
    if (cropper) cropper.zoom(value);
}

function pan(x, y) {
    if (cropper) cropper.move(x, y);
}

function rotate(deg) {
    if (cropper) cropper.rotate(deg);
}

function flipX() {
    if (cropper) {
        scaleX = scaleX * -1;
        cropper.scaleX(scaleX);
    }
}

function flipY() {
    if (cropper) {
        scaleY = scaleY * -1;
        cropper.scaleY(scaleY);
    }
}

function previewImage() {
    if (!cropper) return;
    croppedCanvas = cropper.getCroppedCanvas();
    if (croppedCanvas) {
        previewContainer.innerHTML = '';
        previewContainer.appendChild(croppedCanvas);
        cropperSection.style.display = 'none';
        previewSection.style.display = 'block';
    }
}

document.getElementById('resetChanges').addEventListener('click', () => {
    if (cropper) {
        cropper.reset();
        previewSection.style.display = 'none';
        cropperSection.style.display = 'block';
    }
});
// ========== END OF IMAGE EDITOR INTEGRATION ==========
