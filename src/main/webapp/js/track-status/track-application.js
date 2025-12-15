// Global variable to store KYC accounts data
let kycAccountsData = [];
const kycAccountsPerPage = 10;

// Load application counts on page load
function loadApplicationCounts() {
    const details = {};
    details.txn = '';

    $.ajax({
        url: 'web/getApplicationCounts',
        type: 'POST',
        dataType: 'json',
        headers: {"Authorization": $('#txn').val()},
        data: JSON.stringify(details),
        contentType: 'application/json',
        success: function (response) {
            if (response.status) {
                const counts = response?.details?.additionalDetails;

                // Update Active Applications counts
                $('#activeKycCount').text(counts.activeKycCount || 0);
                $('#activePlansCount').text(counts.activePlansCount || 0);

                // Update Historical Applications counts
                $('#historicalKycCount').text(counts.historicalKycCount || 0);
                $('#historicalPlansCount').text(counts.historicalPlansCount || 0);
            }
        },
        error: function () {
            console.error("Failed to load application counts.");
            // Keep default 0 values on error
        }
    });
}

function loadKycAccountsList() {
    const details = {};
    details.txn = '';
    $.ajax({
        url: 'web/loadTrackApplicationList',
        type: 'POST',
        dataType: 'json',
        headers: {"Authorization": $('#txn').val()},
        data: details,
        contentType: 'application/json',
        success: function (data) {
            if (data.status && Array.isArray(data?.details?.additionalDetails?.infoList)) {
                // $('#applicant-info-div').hide();
                // $('#applicant-list-div').show();

                // Store data globally
                kycAccountsData = data.details.additionalDetails.infoList;

                // Initialize pagination
                initKycAccountsPagination();
            } else {
                toastrmessg("error", data.message || "No data found.");
            }
        },
        error: function () {
            toastrmessg("error", "Failed to load applicant information.");
        }
    });
}

function initKycAccountsPagination() {
    const totalPages = Math.ceil(kycAccountsData.length / kycAccountsPerPage);

    if (totalPages <= 1) {
        // No pagination needed
        renderKycAccountsPage(1);
        $('#kycAccountsPagination').hide();
        return;
    }

    $('#kycAccountsPagination').show();
    $('#kycAccountsPagination').pagination({
        items: kycAccountsData.length,
        itemsOnPage: kycAccountsPerPage,
        cssStyle: 'light-theme',
        displayedPages: 3,
        edges: 1,
        prevText: '&laquo;',
        nextText: '&raquo;',
        ellipsePageSet: true,
        onPageClick: function (pageNumber) {
            renderKycAccountsPage(pageNumber);
        }
    });

    // Render first page
    renderKycAccountsPage(1);
}

function renderKycAccountsPage(pageNumber) {
    const tbody = $('#applicationTableBody');
    tbody.empty();

    const startIndex = (pageNumber - 1) * kycAccountsPerPage;
    const endIndex = Math.min(startIndex + kycAccountsPerPage, kycAccountsData.length);

    for (let i = startIndex; i < endIndex; i++) {
        const item = kycAccountsData[i];
        const row = `
            <tr>
                <td>${item.application_no || '-'}</td>
                <td>${item.kyc_type || '-'}</td>
                <td>${item.role || '-'}</td>
                <td>${item.organization_name || '-'}</td>
                <td><span class="badge ${getColorClass(item.statusClass)} py-6px px-12px rounded-3 fs-9 font-semibold elp-box-shadow test2">${item.statusname || '-'}</span></td>
                <td>${item.created_date || '-'}</td>
                <td>${item.kyc_expiry_date || '-'}</td>
                <td>
                    <a href="#" class="border-0 bg-transparent font-medium elp-text-primary" data-encid="${item.encId}" onclick="viewApplicationDetails('${item.encId}')">
                    View Details </a>
                    
                </td>
            </tr>
        `;
        tbody.append(row);
    }
}

function getColorClass(statusClass) {
    const status = statusClass.toLowerCase();

    if (status.toLowerCase().includes("approved")) {
        return 'bg-success border border-success border-opacity-25 fs-9 font-semibold py-6px px-12px';
    }
    if (status.toLowerCase().includes("completed")) {
        return 'bg-success border border-success border-opacity-25 fs-9 font-semibold py-6px px-12px';
    }
    if (status.toLowerCase().includes("pending")) {
        return 'bg-warning text-dark border border-warning border-opacity-25 fs-9 font-semibold py-6px px-12px';
    }
    if (status.toLowerCase().includes("rejected")) {
        return 'bg-danger border border-danger border-opacity-25 fs-9 font-semibold py-6px px-12px';
    }
    if (status.toLowerCase().includes("discrepancy")) {
        return 'bg-warning text-dark border border-warning border-opacity-25 fs-9 font-semibold py-6px px-12px';
    }
    if (status.toLowerCase().includes("cancelled")) {
        return 'bg-danger border border-secondary border-opacity-25 fs-9 font-semibold py-6px px-12px';
    }
    if (status.toLowerCase().includes("expired")) {
        return 'bg-danger border border-danger border-opacity-25 fs-9 font-semibold py-6px px-12px';
    }

    return 'bg-secondary border border-secondary border-opacity-25 fs-9 font-semibold py-6px px-12px';
}

// Global variables
let currentApplicationData = null;
let recordedVideoBlob = null;

function viewApplicationDetails(encId) {
    // Store encId in hidden input for reupload functionality
    $('#currentEncId').val(encId);

    const details = {};
    details.txn = '';
    details.encId = encId;
    $.ajax({
        url: 'web/getTrackApplicantInfo',
        type: 'POST',
        dataType: 'json',
        headers: {"Authorization": $('#txn').val()},
        data: JSON.stringify(details),
        contentType: 'application/json',
        success: function (response) {
            // $('#applicant-list-div').hide();
            // $('#applicant-info-div').show();

            if (response.status === false) {
                toastrmessg("error", response.message || "No data found.");
                return;
            }

            const data = response?.details?.additionalDetails;
            // $('#currentEncId').val(data.encId);
            // Store application data globally for modal access
            currentApplicationData = data;

            $('#current .badge')
                .removeClass('bg-warning bg-success bg-danger bg-secondary text-dark')
                .addClass(getColorClass(data.overallStatus))
                .text(data.overallStatus);

            // Calculate progress based on completed verification items from timeline
            let completedCount = 0;
            let totalCount = data.timeline.length;

            data.timeline.forEach(function (item) {
                if (item.status && item.status.toLowerCase() === 'completed') {
                    completedCount++;
                }
            });

            // Calculate percentage
            const progressPercentage = totalCount > 0 ? Math.round((completedCount / totalCount) * 100) : 0;

            console.log('Progress Calculation:', {
                completedCount: completedCount,
                totalCount: totalCount,
                progressPercentage: progressPercentage
            });

            // Update progress bar with important flag to override inline styles
            // const progressBar = $('#current .progress-bar');
            // progressBar.css('width', progressPercentage + '%');
            // progressBar.attr('aria-valuenow', progressPercentage);
            // progressBar.width(progressPercentage + '%'); // Alternative method
            //
            // // Update percentage overlay text
            // $('#progress-percentage-overlay').text(progressPercentage + '%');
            //
            // // Change progress bar color based on completion
            // progressBar.removeClass('bg-warning bg-success bg-danger bg-primary bg-secondary');
            // if (progressPercentage === 100) {
            //     progressBar.addClass('bg-success');
            // } else if (progressPercentage >= 75) {
            //     progressBar.addClass('bg-primary');
            // } else if (progressPercentage >= 50) {
            //     progressBar.addClass('bg-primary');
            // } else if (progressPercentage > 0) {
            //     progressBar.addClass('bg-warning');
            // } else {
            //     progressBar.addClass('bg-secondary');
            // }
            updateProgressBar(progressPercentage);

            // Applicant Info
            $('#applicantNo').text(getValueOrDash(data.applicant.applicationNo));
            $('#applicantName').text(getValueOrDash(data.applicant.name));
            $('#applicantEmailID').text(getValueOrDash(data.applicant.email));
            $('#applicantNumber').text(getValueOrDash(data.applicant.mobile));
            $('#applicantKycType').text(getValueOrDash(data.applicant.kycType));
            $('#applicantUserRole').text(getValueOrDash(data.applicant.userRole));
            $('#applicantPan').text(getValueOrDash(data.applicant.nic));
            $('#username').text(getValueOrDash(data.applicant.username));

            // Org Details
            if (data.applicant.orgName) {
                $('#orgDetailsDiv').show();
                $('#applicantOrgName').text(getValueOrDash(data.applicant.orgName));
                $('#applicantOrgType').text(getValueOrDash(data.applicant.orgType));
            } else {
                $('#orgDetailsDiv, #orgTypeDiv').hide();
            }

            if (data.overallStatus === "Kyc Initiated") {
                $('#continueKYCDiv').show();
            } else {
                $('#continueKYCDiv').hide();
            }

            const $badge = $('#statusBadge');
            if (data.overallStatus === "Approved By CA") {
                $badge
                    .removeClass('bg-warning text-dark')
                    .addClass('bg-success text-white')
                    .text('Success');
            } else {
                $badge
                    .removeClass('bg-success text-white')
                    .addClass('bg-warning text-dark')
                    .text('Pending');
            }

            // Timeline
            let timelineHtml = '';
            data.timeline.forEach(function (item, idx) {
                let actionButtons = '';

                // Show reupload button for Document and Video with Marked as discrepancy status
                if (item.status === 'marked discrepancy' && (item.title.includes('Document') || item.title.includes('Video'))) {
                    const reuploadType = item.title.includes('Document') ? 'document' : 'video';
                    const buttonLabel = reuploadType === 'video' ? 'Redo Video' : 'Reupload';
                    actionButtons += `
            <button class="border-0 bg-transparent font-medium elp-text-primary ps-2 border-start border-secondary" 
                    onclick="showReuploadModal('${reuploadType}', currentApplicationData)">
                <i class="fa-solid fa-upload me-1"></i>${buttonLabel}
            </button>`;
                }

                // Determine base color classes from status
                let colorClass = "";
                switch (item.status.toLowerCase()) {
                    case "completed":
                        colorClass = "bg-success text-white";
                        break;
                    case "pending":
                        colorClass = "bg-warning text-dark";
                        break;
                    case "rejected":
                        colorClass = "bg-danger text-white";
                        break;
                    case "marked discrepancy":
                        colorClass = "bg-danger text-white";
                        break;
                    default:
                        colorClass = "bg-secondary text-white";
                }

                // Build modern timeline card (same as approval section)
                timelineHtml += `
        <div class="timeline-item mb-3 position-relative">
            <div class="timeline-number ${colorClass} rounded-circle d-flex align-items-center justify-content-center fw-semibold position-absolute" >
                ${idx + 1}
            </div>
            
            <div class="timeline-card ms-4 border rounded px-3 py-2 shadow-sm bg-white d-flex justify-content-between align-items-center flex-wrap">
                <div class="">
                    <h6 class="mb-1">${item.title}</h6>
                    <small class="text-muted">${item?.details ? item.details : ""}</small>
                </div>
                <div class="timeline-status">
                    <span class="badge ${getColorClass(item.status)} py-1 px-2 rounded-3 me-1">
                        ${item.status}
                    </span>
                    ${actionButtons}
                </div>
            </div>
        </div>
    `;
            });


            $('#actionGridSpan.timeline').html(timelineHtml);

            // Approval Timeline
            let approvalHtml = '';
            data.approvalTimeline.forEach(function (item, idx) {
                // Pick color classes dynamically based on status
                let colorClass = "";
                switch (item.status.toLowerCase()) {
                    case "completed":
                        colorClass = "bg-success text-white";
                        break;
                    case "pending":
                        colorClass = "bg-warning text-dark";
                        break;
                    case "rejected":
                        colorClass = "bg-danger text-white";
                        break;
                    default:
                        colorClass = "bg-secondary text-white";
                }

                approvalHtml += `
        <div class="timeline-item mb-3 position-relative">
            <div class="timeline-number ${colorClass} rounded-circle d-flex align-items-center justify-content-center fw-semibold position-absolute" 
                >
                ${idx + 1}
            </div>
            
            <div class="timeline-card ms-4 border rounded px-3 py-2 shadow-sm bg-white d-flex justify-content-between align-items-center flex-wrap">
                <div class="">
                    <h6 class="mb-1">${item.title}</h6>
                    <small class="text-muted">${item?.details ? item.details : ""}</small>
                </div>
                <div class="timeline-status">
                    <span class="badge ${getColorClass(item.status)} py-1 px-2 rounded-3">
                        ${item.status}
                    </span>
                </div>
            </div>
        </div>
    `;
            });

            $('#approvalHtmlContent.timeline').html(approvalHtml);

            // Automatically switch to Current Application tab
            const currentTab = new bootstrap.Tab(document.getElementById('current-tab'));
            currentTab.show();
        },
        error: function () {
            alert('Failed to load application details.');
        }
    });
}

function updateProgressBar(progressPercentage) {
    const progressBar = $('#current-tab .progress-bar');
    const overlay = $('#progress-percentage-overlay');

    // Clamp the percentage (avoid going beyond 0–100)
    progressPercentage = Math.min(Math.max(progressPercentage, 0), 100);

    // Update bar width and accessibility attributes
    progressBar.css('width', progressPercentage + '%')
        .attr('aria-valuenow', progressPercentage);

    // Update text overlay
    overlay.text(progressPercentage + '%');

    // Reset colors
    progressBar.removeClass('bg-danger bg-warning bg-info bg-primary bg-success bg-secondary');

    // Assign color based on progress range
    if (progressPercentage === 100) {
        progressBar.addClass('bg-success');         // ✅ Green
    } else if (progressPercentage >= 75) {
        progressBar.addClass('bg-primary');         // ✅ Blue
    } else if (progressPercentage >= 50) {
        progressBar.addClass('bg-info');            // ✅ Light blue
    } else if (progressPercentage >= 25) {
        progressBar.addClass('bg-warning');         // ✅ Yellow
    } else if (progressPercentage > 0) {
        progressBar.addClass('bg-danger');          // ✅ Red
    } else {
        progressBar.addClass('bg-secondary');       // ✅ Gray (empty)
    }
}

$(document).ready(function () {
    // Load logos for track application page
    if (typeof getlogos === 'function' && $('#txn').length && $('#txn').val()) {
        getlogos();
    }

    // Load application counts on page load
    loadApplicationCounts();

    viewApplicationDetails();
    // Tooltip for Reject Application Info
    const resetInfoBtn = new bootstrap.Tooltip(document.getElementById('btnRecheck'), {
        title: function () {
            return `
                <div class="p-2 text-start">
                    <p class="pb-2 mb-2 border-bottom font-semibold fs-7">Note</p>
                    <p class="mb-0 fs-8">In the event of rejection, your payment for this application will be refunded.</p>
                </div>
            `;
        },
        html: true,
        placement: 'top',
        customClass: 'custom-tooltip'
    });

    // Load plans list when "Active Applications" tab is clicked
    $('#active-tab').off('click').on('click', function () {
        loadKycAccountsList();
        loadPlansList();
    });

    // Load historical data when "Historical Applications" tab is clicked
    $('#historical-tab').off('click').on('click', function () {
        loadHistoricalKycAccountsList();
        loadHistoricalPlansList();
    });
});

$("#listInfoback").off('click').on("click", function (e) {
    loadKycAccountsList();
});

function showReuploadModal(type, applicationData) {
    $('#reuploadType').val(type);

    if (type === 'document') {
        $('#reuploadModalLabel').text('Reupload Documents');
        buildDocumentReuploadForm(applicationData);
    } else if (type === 'video') {
        $('#reuploadModalLabel').text('Reupload Video');
        buildVideoReuploadForm(applicationData);
    } else {
        $('#reuploadModalLabel').text(`Reupload ${type.charAt(0).toUpperCase() + type.slice(1)}`);
        buildSingleFileReuploadForm();
    }

    $('#reuploadModal').modal('show');
}

function buildDocumentReuploadForm(applicationData) {
    // Get eligible documents for reupload (IsActiveStatus = 2 and identifier != video_recording)
    const eligibleDocs = applicationData.fileDetails ? applicationData.fileDetails.filter(file =>
        file.IsActiveStatus === '2' && file.Identifier !== 'video_recording'
    ) : [];

    let formHtml = '';

    if (eligibleDocs.length === 0) {
        formHtml = '<div class="alert alert-info">No documents are eligible for reupload at this time.</div>';
    } else {
        eligibleDocs.forEach((doc, index) => {
            formHtml += `
                <div class="border p-12px mb-3 elp-box-shadow elp-rounded-base">
                    <div class="row">
                        <div class="col-md-6">
                            <h6 class="fs-6 font-medium elp-text-primary mb-0">${doc.DisplayName || doc.Identifier}</h6>
                            <small class="text-muted mb-3">Document ID: ${doc.Identifier}</small>
                            <div class="alert alert-warning p-2 mt-2 mb-0">
                                <span class="d-block font-medium">Discrepancy:</span>
                                <small>${doc.DiscrepancyReason || 'No reason provided'}</small>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <div class="upload-box elp-box-shadow elp-border-dashed border-dark-subtle bg-light-subtle p-3 cursor-pointer elp-rounded-base display-flex flex-column justify-content-center align-items-center">
                                <img src="images/icons/upload-documents-grey.svg" width="32">
                                    <span class="fs-8">Click to upload file</span>
                                    <input
                                        type="file" class="form-control document-file-input fs-7 d-none"
                                        id="docFile_${index}"
                                        data-doc-id="${doc.Identifier}"
                                        accept=".pdf,.jpg,.jpeg,.png"
                                        required>
                            </div>
                            <div class="form-check mt-1">
                                <input class="form-check-input elp-form-check-input-sm" type="checkbox" id="docSelect_${index}" data-doc-id="${doc.Identifier}">
                                <label class="form-check-label" for="docSelect_${index}">
                                    Upload this file
                                </label>
                            </div>
                        </div>
                    </div>
                </div>
            `;
        });
    }

    $('#reuploadFormContent').html(formHtml);

    // Make upload box clickable to trigger file input
    $(document).off("click", ".upload-box").on("click", ".upload-box", function () {
        const fileInput = $(this).find(".document-file-input").get(0);
        if (fileInput) {
            fileInput.click();
        }
    });

    // Handle file selection
    $(document).off("change", ".document-file-input").on("change", ".document-file-input", function (e) {
        const input = e.target;
        const file = input.files[0];
        const parentDiv = $(input).closest(".col-md-6");

        if (file) {
            // Hide upload box
            $(input).closest(".upload-box").hide();

            // Create filename + remove button UI
            const fileInfoDiv = $(`
                <div class="uploaded-file-info d-flex justify-content-between align-items-center p-2 elp-box-shadow elp-rounded-base bg-white border">
                    <span class="file-name text-truncate">${file.name}</span>
                    <button type="button" class="remove-file-btn border-0 bg-transparent text-danger">
                        <i class="fa-solid fa-circle-xmark"></i>
                    </button>
                </div>
            `);

            // Append after upload box
            parentDiv.append(fileInfoDiv);
        }
    });

    // Handle remove button click
    $(document).off("click", ".remove-file-btn").on("click", ".remove-file-btn", function () {
        const fileInfoDiv = $(this).closest(".uploaded-file-info");
        const parentDiv = fileInfoDiv.closest(".col-md-6");

        // Show back upload box
        parentDiv.find(".upload-box").show();

        // Reset file input
        parentDiv.find(".document-file-input").val("");

        // Remove filename div
        fileInfoDiv.remove();
    });
}

function buildVideoReuploadForm(applicationData) {
    // Get video discrepancy details (IsActiveStatus = 2 and identifier = video_recording)
    const videoFile = applicationData.fileDetails ? applicationData.fileDetails.find(file =>
        file.IsActiveStatus === '2' && file.Identifier === 'video_recording'
    ) : null;

    let formHtml = '';

    if (videoFile) {
        // Load video OTP data
        loadVideoOtpData();

        formHtml = `
            <div class="video-reupload-item border rounded p-12px mb-12px">
                <div class="row">
                    <div class="col-md-6">
                        <h6 class="fs-6 font-medium elp-text-primary mb-0">${videoFile.DisplayName || 'Video Recording'}</h6>
                        <small class="text-muted">File Type: ${videoFile.Identifier}</small>
                    </div>
                    <div class="col-md-6">
                        <div class="alert alert-warning p-2 mt-2 mb-0">
                            <span class="d-block font-medium">Discrepancy:</span>
                            <small>${videoFile.DiscrepancyReason || 'No reason provided'}</small>
                        </div>
                    </div>
                </div>
            </div>
            <div class="video-recording-container">
                <div class="mb-3">
                    <label class="elp-form-label">Record New Video</label>
                    <div class="bg-dark text-white elp-rounded-base elp-videoBlock position-relative">
                        <div id="CaptureVideo_Track" class="media-wrapper">
                            <video id="videoCapture_Track" autoplay class="w-100 elp-videoBlock display-none" playsinline></video>
                        </div>
                        <div id="RecordedVideo_Track" class="RecordedVideo media-wrapper overflow-hidden display-none">
                            <video id="recordedVideo_Track" class="w-100 rounded elp-videoBlock" playsinline></video>
                        </div>
<!--                        <div id="videoPlaceholder_Track" class="elp-video-placeholder text-center py-5">-->
<!--                            <i class="fa-solid fa-video text-white mb-2 fs-1"></i>-->
<!--                            <p class="text-white mb-0">Click on Start Recording to begin</p>-->
<!--                        </div>-->
                        <div class="d-flex justify-content-center">
                            <div class="glass-card display-none position-absolute top-5 p-2" id="elp-videoPlayCard_Track">
                                <p class="text-center fs-8 font-medium mb-0">Playing your recorded video</p>
                            </div>
                        </div>
                        <div class="position-absolute top-50 translate-middle-y w-100" id="elp-videoInstructionCard_Track">
                            <div class="d-flex justify-content-center">
                                <div class="glass-card">
                                    <div class="d-flex flex-row-reverse align-items-center gap-1">
                                        <div class="d-flex justify-content-end">
                                            <div class="elp-videoTimer display-none" id="ei-timerBlock_Track">
                                                <span id="timerBox_Track" class="timerBox display-none">
                                                    <span class="glass-button d-block mb-2 w-auto p-2 fs-8 rounded-3 text-nowrap">
                                                        <i class="fa-solid fa-circle text-danger"></i>
                                                        <span id="timer_Track"></span>
                                                    </span>
                                                </span>
                                            </div>
                                        </div>
                                        <div class="d-flex flex-column text-white">
                                            <h3 class="card-title my-2 font-medium" id="elp-videoInstructionHeading_Track">
                                                Show your Id &amp; Read Aloud
                                            </h3>
                                            <p class="card-text mb-0 fs-8" id="elp-videoInstructionTagline_Track">
                                                I <strong id="track_applicant_name"></strong>, am applying for eSign with LankaPay.
                                                <br>
                                                <strong id="track_video_otp"></strong> is the code for this video.
                                            </p>
                                        </div>
                                    </div>
                                    <div class="d-flex gap-2 align-items-center">
                                        <button type="button" id="startButton_Track" class="glass-button mt-3 text-nowrap">
                                            <i class="fa-solid fa-video-camera"></i>
                                            Start Recording
                                        </button>
                                        <button id="playButton_Track" type="button" class="glass-button display-none mt-3 text-nowrap">
                                            <i class="fa-solid fa-play"></i>
                                            Play
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
<!--                        <button type="button" id="recordAgainBtn_Track" class="btn btn-outline-tertiary border-white bg-white text-muted text-nowrap display-none position-absolute bottom-0 start-0 m-3">-->
<!--                            <i class="fa-solid fa-video-camera"></i>-->
<!--                            Record Again-->
<!--                        </button>-->
<!--                        <button type="button" id="stopButton_Track" class="btn btn-orange display-none position-absolute bottom-0 end-0 m-3" disabled="disabled">-->
<!--                            <i class="fa-solid fa-stop"></i>-->
<!--                        </button>-->
                    </div>
                </div>
            </div>

            <!-- Video Guidelines Accordion -->
            <div class="accordion mt-3" id="videoGuidelinesAccordion">
                <div class="accordion-item border elp-rounded-base">
                    <h2 class="accordion-header" id="headingGuidelines">
                        <button class="accordion-button collapsed fs-7" type="button" data-bs-toggle="collapse" data-bs-target="#collapseGuidelines" aria-expanded="false" aria-controls="collapseGuidelines">
                            <i class="fa-solid fa-info-circle me-2"></i>
                            Read Video Guidelines
                        </button>
                    </h2>
                    <div id="collapseGuidelines" class="accordion-collapse collapse" aria-labelledby="headingGuidelines" data-bs-parent="#videoGuidelinesAccordion">
                        <div class="accordion-body">
                            <!-- Recording message -->
                            <p class="text-danger font-medium bg-danger bg-opacity-10 p-12px elp-rounded-base lh-sm fs-8 mb-3">
                                When your video recording has started, please follow the instructions below.
                            </p>

                            <!-- Instruction to read -->
                            <div class="mb-3 fs-8 d-flex align-items-center gap-2">
                                <button type="button" class="btn btn-light btn-sm py-1 fs-8 rounded-3">
                                    Read
                                </button>
                                <p class="mb-0">
                                    <strong class="text-dark" id="track_guideline_name"></strong>, applied for
                                    <strong class="text-dark">eSign</strong> with LankaPay.
                                    <span class="d-block">
                                        <span class="font-bold elp-text-primary" id="track_guideline_code"></span>
                                        is the Code for this Video.
                                    </span>
                                </p>
                            </div>

                            <!-- Instruction to show -->
                            <div class="mb-3 fs-8 d-flex align-items-center gap-2">
                                <button type="button" class="btn btn-light btn-sm py-1 fs-8 rounded-3">
                                    Show
                                </button>
                                <p class="mb-0">
                                    <strong>Identical Proof</strong>
                                </p>
                            </div>

                            <!-- Guidelines list -->
                            <ul class="instructions-list fs-8 ps-3 mb-0">
                                <li class="mb-2">Use a device with a good-quality camera. If you don't have a working camera in your Desktop/Laptop, please connect an external camera and allow this application to access your webcam.</li>
                                <li class="mb-2">Some laptops have a physical shutter that you can toggle back and forth across the lens. Before capturing a video, check the camera lens and make sure the shutter is open.</li>
                                <li class="mb-2">Ensure proper lighting to illuminate your face clearly and do not sit in a position where the bright light is shining at you.</li>
                                <li class="mb-2">Position the camera at eye level for a natural and clear view of your face and ensure your face is well-centered and takes up a significant portion of the frame.</li>
                                <li class="mb-2">Make sure there are no objects, such as hands or other items, obstructing your face during the recording.</li>
                                <li class="mb-2">Keep the recording device stable to avoid shaky footage. Minimize movement during the recording to ensure a clear and steady video.</li>
                                <li class="mb-0">Preview the video before submission to ensure clarity and check for any issues like poor lighting, unclear visuals, or background distractions.</li>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>

            <div class="alert alert-warning fs-8 mt-3 mb-0">
                <strong>Note:</strong>
                Recording a new video will replace the previously uploaded video and reset the verification status to upload completed.
            </div>
        `;
    } else {
        formHtml = `
            <div class="alert alert-warning">
                No video discrepancy record found for reupload.
            </div>
        `;
    }

    $('#reuploadFormContent').html(formHtml);

    // Initialize video recording after content is loaded
    if (videoFile) {
        setTimeout(() => {
            initializeVideoRecording();
        }, 100);
    }
}

function buildSingleFileReuploadForm() {
    const formHtml = `
        <div class="mb-3">
            <label for="reuploadFile" class="form-label">Select File</label>
            <input type="file" class="form-control" id="reuploadFile" accept=".mp4,.avi,.mov" required>
            <div class="form-text">
                Accepted formats: MP4, AVI, MOV (for videos)
            </div>
        </div>
        <div class="alert alert-info">
            <strong>Note:</strong> Uploading a new file will replace the previously uploaded file and reset the verification status to pending.
        </div>
    `;

    $('#reuploadFormContent').html(formHtml);
}

function handleReupload() {
    const type = $('#reuploadType').val();

    if (type === 'document') {
        handleMultipleDocumentReupload();
    } else if (type === 'video') {
        handleVideoReupload();
    } else {
        handleSingleFileReupload();
    }
}

function handleMultipleDocumentReupload() {
    // Get all selected documents for upload
    const selectedDocs = [];
    $('.form-check-input:checked').each(function () {
        const docId = $(this).data('doc-id');
        const fileInput = $(`input[data-doc-id="${docId}"]`)[0];

        if (fileInput && fileInput.files.length > 0) {
            selectedDocs.push({
                docId: docId,
                file: fileInput.files[0]
            });
        }
    });

    if (selectedDocs.length === 0) {
        toastrmessg("error", "Please select at least one document to upload.");
        return;
    }

    // Create FormData for multiple file upload
    const formData = new FormData();

    // Add encId from hidden input
    const currentEncId = $('#currentEncId').val();
    if (currentEncId) {
        formData.append('encId', currentEncId);
    } else {
        toastrmessg("error", "Unable to identify application record.");
        return;
    }

    // Add each selected file with unique key and collect docIds
    selectedDocs.forEach((doc, index) => {
        formData.append(`file_${index}`, doc.file);
    });

    // Add all docIds as separate parameters to create array
    selectedDocs.forEach((doc) => {
        formData.append('docIds', doc.docId);
    });

    // Debug logging
    console.log('Selected docs count:', selectedDocs.length);
    console.log('EncId:', currentEncId);
    for (let pair of formData.entries()) {
        console.log(pair[0], pair[1]);
    }

    // Upload files to backend
    $.ajax({
        url: 'web/reUploadMultipleDocuments',
        type: 'POST',
        data: formData,
        processData: false,
        contentType: false,
        headers: {"Authorization": $('#txn').val()},
        beforeSend: function () {
            // Show loading state
            $('#reuploadModalSubmitBtn').prop('disabled', true).text('Uploading...');
        },
        success: function (response) {
            $('#reuploadModalSubmitBtn').prop('disabled', false).text('Submit');
            $('#reuploadModal').modal('hide');

            if (response.status) {
                toastrmessg("success", `${selectedDocs.length} document(s) uploaded successfully. Refreshing...`);
                setTimeout(() => {
                    location.reload();
                }, 2000);
            } else {
                toastrmessg("error", response.message || "Upload failed.");
            }
        },
        error: function () {
            $('#reuploadModalSubmitBtn').prop('disabled', false).text('Submit');
            $('#reuploadModal').modal('hide');
            toastrmessg("error", "Failed to upload documents.");
        }
    });
}

function handleSingleFileReupload() {
    const fileInput = $('#reuploadFile')[0];

    if (!fileInput.files.length) {
        toastrmessg("error", "Please select a file to upload.");
        return;
    }

    const formData = new FormData();
    formData.append('txn', $('#txn').val());
    formData.append('type', 'video');
    formData.append('file', fileInput.files[0]);

    $.ajax({
        url: 'web/reUploadDocument',
        type: 'POST',
        data: formData,
        processData: false,
        contentType: false,
        headers: {"Authorization": $('#txn').val()},
        success: function (response) {
            $('#reuploadModal').modal('hide');
            if (response.status) {
                toastrmessg("success", "Video uploaded successfully. Please refresh to see updates.");
                setTimeout(() => {
                    location.reload();
                }, 2000);
            } else {
                toastrmessg("error", response.message || "Upload failed.");
            }
        },
        error: function () {
            $('#reuploadModal').modal('hide');
            toastrmessg("error", "Failed to upload video.");
        }
    });
}

function handleVideoReupload() {
    // Validate video recording
    if (!videoRecording_Validate_Track()) {
        return;
    }

    // Check if video was recorded
    if (!recordedVideoBlob) {
        toastrmessg("error", "Please record a video before uploading.");
        return;
    }

    // Create FormData for multipart upload
    const formData = new FormData();
    formData.append("file", recordedVideoBlob, "video.mp4"); // file param expected by controller
    formData.append("encId", $('#currentEncId').val()); // other field required

    $.ajax({
        url: 'web/reuploadVideoRecording',
        type: 'POST',
        data: formData,
        processData: false, // prevent jQuery from converting the data
        contentType: false, // let browser set Content-Type to multipart/form-data
        headers: {"Authorization": $('#txn').val()},
        beforeSend: function () {
            $('#reuploadModalSubmitBtn').prop('disabled', true).text('Uploading...');
        },
        success: function (response) {
            $('#reuploadModalSubmitBtn').prop('disabled', false).text('Submit');
            $('#reuploadModal').modal('hide');

            if (response.status) {
                toastrmessg("success", "Video recording uploaded successfully. Refreshing...");
                setTimeout(() => {
                    location.reload();
                }, 2000);
            } else {
                toastrmessg("error", response.message || "Upload failed.");
            }
        },
        error: function () {
            $('#reuploadModalSubmitBtn').prop('disabled', false).text('Submit');
            $('#reuploadModal').modal('hide');
            toastrmessg("error", "Failed to upload video recording.");
        }
    });
}

function getValueOrDash(value) {
    return value && value.trim() !== '' ? value : '-';
}

// Video recording functionality - variables
let track_mediaRecorder = null;
let track_recordedChunks = [];
let track_countdownTime = 5;
let track_videoblob = null;
let track_base64data = "";
let track_encVideoCode = "";
let track_videoOtp = "";
let track_videoData = "";

function initializeVideoRecording() {
    const video = document.getElementById('videoCapture_Track');
    const recordedVideo = document.getElementById('recordedVideo_Track');
    const startRecordingButton = document.getElementById('startButton_Track');
    const stopRecordingButton = document.getElementById('stopButton_Track');
    const playButton = document.getElementById('playButton_Track');
    const recordAgainButton = document.getElementById('recordAgainBtn_Track');
    const timermainBoxElement = document.getElementById('ei-timerBlock_Track');
    const timerBoxElement = document.getElementById('timerBox_Track');
    const timerElement = document.getElementById('timer_Track');

    if (startRecordingButton) {
        startRecordingButton.addEventListener('click', () => {
            $("#CaptureVideo_Track").show();
            $("#RecordedVideo_Track").hide();
            startVideoRecording_Track();
            $("#elp-videoInstructionHeading_Track, #startButton_Track, #playButton_Track").slideUp();
            $("#elp-videoInstructionTagline_Track").addClass("text-white fs-8");
            $("#elp-videoInstructionCard_Track").removeClass("translate-middle-y").addClass("top-5");
            $("#videoCapture_Track").removeClass("display-none");
        });
    }

    if (stopRecordingButton) {
        stopRecordingButton.addEventListener('click', () => {
            stopVideoRecording_Track();
            startRecordingButton.disabled = false;
            stopRecordingButton.disabled = true;
        });
    }

    if (playButton) {
        playButton.addEventListener('click', () => {
            $("#startButton_Track").hide();
            $("#elp-videoPlayCard_Track").slideDown();
            $("#elp-videoInstructionCard_Track").slideUp();
            recordedVideo.play();
        });
    }

    if (recordAgainButton) {
        recordAgainButton.addEventListener('click', () => {
            retakeVideo_Track();
        });
    }

    if (recordedVideo) {
        recordedVideo.addEventListener('ended', () => {
            if (recordedVideo.paused == true) {
                $("#elp-videoPlayCard_Track").hide();
                $("#elp-videoInstructionHeading_Track, #elp-videoInstructionCard_Track, #startButton_Track").slideDown();
                $("#elp-videoInstructionCard_Track").removeClass("top-5").addClass("translate-middle-y top-50");
            }
        });
    }
}

async function startVideoRecording_Track() {
    const video = document.getElementById('videoCapture_Track');
    const timermainBoxElement = document.getElementById('ei-timerBlock_Track');
    const timerBoxElement = document.getElementById('timerBox_Track');
    const timerElement = document.getElementById('timer_Track');

    timermainBoxElement.style.display = 'block';
    timerBoxElement.style.display = 'block';
    $("#playButton_Track, #startButton_Track").hide();

    try {
        const stream = await navigator.mediaDevices.getUserMedia({video: {facingMode: 'user'}, audio: true});
        video.srcObject = stream;
        track_mediaRecorder = new MediaRecorder(stream);
        track_recordedChunks = [];

        track_mediaRecorder.ondataavailable = (event) => {
            if (event.data.size > 0) {
                track_recordedChunks.push(event.data);
            }
        };

        track_mediaRecorder.onstop = () => {
            const blob = new Blob(track_recordedChunks, {type: 'video/mp4'});
            track_videoblob = blob;
            recordedVideoBlob = blob; // Also store in global variable for upload

            var reader = new FileReader();
            reader.readAsDataURL(track_videoblob);
            reader.onloadend = function () {
                track_videoData = reader.result;
                track_base64data = track_videoData.split(',');
            };

            const recordedVideo = document.getElementById('recordedVideo_Track');
            const url = URL.createObjectURL(blob);
            recordedVideo.src = url;
            track_recordedChunks = [];

            $("#playButton_Track, #startButton_Track").show();
            // Change button text to "Record Again"
            $("#startButton_Track").html('<i class="fa-solid fa-video-camera"></i> Record Again');
            $("#elp-videoInstructionHeading_Track, #elp-videoInstructionCard_Track").slideDown();
            $("#elp-videoInstructionCard_Track").removeClass("top-5").addClass("translate-middle-y top-50");
            $("#CaptureVideo_Track").hide();
            $("#RecordedVideo_Track").show();
            $("#recordAgainBtn_Track").removeClass("display-none");
        };

        track_mediaRecorder.start();
        updateTimer_Track(track_countdownTime, timerElement);
    } catch (error) {
        console.error('Error accessing camera:', error);
        toastrmessg("error", "Unable to access camera. Please check permissions.");
    }
}

function stopVideoRecording_Track() {
    if (track_mediaRecorder && track_mediaRecorder.state !== 'inactive') {
        track_mediaRecorder.stop();
    }
}

function retakeVideo_Track() {
    const video = document.getElementById('videoCapture_Track');
    const recordedVideo = document.getElementById('recordedVideo_Track');

    $("#CaptureVideo_Track").show();
    $("#RecordedVideo_Track").hide();
    $("#videoCapture_Track").addClass("display-none");
    $("#startButton_Track").show();
    // Reset button text to "Start Recording"
    $("#startButton_Track").html('<i class="fa-solid fa-video-camera"></i> Start Recording');
    $("#playButton_Track").hide();
    $("#elp-videoInstructionHeading_Track").show();
    $("#elp-videoInstructionCard_Track").removeClass("top-5").addClass("translate-middle-y top-50");
    $("#recordAgainBtn_Track").addClass("display-none");

    // Clear recorded data
    recordedVideoBlob = null;
    track_videoblob = null;
    track_recordedChunks = [];
    track_videoData = "";
    track_base64data = "";
}

function updateTimer_Track(countdown, timerElement) {
    timerElement.textContent = "00:0" + countdown;
    const timerInterval = setInterval(() => {
        countdown--;
        if (countdown <= 0) {
            clearInterval(timerInterval);
            document.getElementById('timerBox_Track').style.display = 'none';
            document.getElementById('ei-timerBlock_Track').style.display = 'none';
            stopVideoRecording_Track();

            // Stop the camera stream
            if (track_mediaRecorder && track_mediaRecorder.stream) {
                const tracks = track_mediaRecorder.stream.getTracks();
                tracks.forEach(track => track.stop());
            }
        }
        timerElement.textContent = "00:0" + countdown;
    }, 1000);
}

function loadVideoOtpData() {
    $.ajax({
        url: "web/loadUserDataRedoVideo",
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        data: JSON.stringify({"encId": $('#currentEncId').val()}),
        dataType: "json",
        success: function (response) {
            if (response.status) {
                // Update instruction card
                $("#track_applicant_name").text(getValueOrDash(response?.details?.additionalDetails?.applicantName));
                $("#track_video_otp").text(getValueOrDash(response?.details?.additionalDetails?.videoOtp));
                $("#track_name_applicant").text(getValueOrDash(response?.details?.additionalDetails?.applicantName));
                $("#track_video_code").text(getValueOrDash(response?.details?.additionalDetails?.videoOtp));

                // Update guideline accordion
                $("#track_guideline_name").text(getValueOrDash(response?.details?.additionalDetails?.applicantName));
                $("#track_guideline_code").text(getValueOrDash(response?.details?.additionalDetails?.videoOtp));

                track_encVideoCode = response?.details?.additionalDetails?.encVideoCode || '';
                track_videoOtp = response?.details?.additionalDetails?.videoOtp;
            } else {
                console.error("Failed to load video OTP data:", response.message);
            }
        },
        error: function (xhr, status, error) {
            console.error("Error loading video OTP:", error);
        }
    });
}

function videoRecording_Validate_Track() {
    // Check if video data exists
    if (track_base64data == "" || !track_videoData) {
        toastrmessg("error", "Please record a video before proceeding");
        return false;
    }

    // Validate video data format
    if (!track_videoData.startsWith("data:video/")) {
        toastrmessg("error", "Invalid video format");
        return false;
    }

    // Check if base64 marker exists
    if (!track_videoData.includes(";base64,")) {
        toastrmessg("error", "Video data must be properly encoded");
        return false;
    }

    // Validate video data size (max ~70MB for base64)
    var maxSizeInBytes = 70 * 1024 * 1024; // 70MB
    if (track_videoData.length > maxSizeInBytes) {
        toastrmessg("error", "Video size exceeds maximum limit");
        return false;
    }

    // Validate minimum size (at least 10KB)
    var minSizeInBytes = 10 * 1024; // 10KB
    var base64Content = track_videoData.split(',')[1];
    if (!base64Content || base64Content.length < minSizeInBytes) {
        toastrmessg("error", "Video is too small to be valid");
        return false;
    }

    // Validate video OTP
    if (!track_videoOtp || track_videoOtp.trim() === '') {
        toastrmessg("error", "Video OTP is missing");
        return false;
    }

    // Validate encrypted video code
    if (!track_encVideoCode || track_encVideoCode.trim() === '') {
        toastrmessg("error", "Video code is missing");
        return false;
    }

    return true;
}

$("#continueKYCBtn").off('click').on("click", function (e) {
    continueKYC();
});

function continueKYC() {
    const details = {};
    details.txn = '';
    details.encId = $('#currentEncId').val();
    $.ajax({
        url: 'web/continueKyc',
        type: 'POST',
        dataType: 'json',
        headers: {"Authorization": $('#txn').val()},
        data: JSON.stringify(details),
        contentType: 'application/json',
        success: function (response) {
            if (response.status) {
                // Show modal
                $('#continueKycModal').modal('show');

                // Bind Proceed button
                $('#continueKycProceedBtn').off('click').on('click', function () {
                    const txnData = {
                        txn: response?.details?.additionalDetails?.txn,
                    };
                    window.name = JSON.stringify(txnData);
                    // postForm(response?.details?.redirectionDetails?.nextPage, txnData);
                    const form = document.createElement("form");
                    form.method = "POST";
                    form.action = response?.details?.redirectionDetails?.nextPage;

                    const nameInput = document.createElement("input");
                    nameInput.type = "hidden";
                    nameInput.name = "txn";
                    nameInput.value = txnData;

                    form.appendChild(nameInput);
                    document.body.appendChild(form);
                    form.submit();
                });

            } else {
                toastrmessg("error", response.message || "Upload failed.");
            }
        },
        error: function () {
            $('.modal-footer .btn-primary').prop('disabled', false).text('Upload');
            $('#reuploadModal').modal('hide');
            toastrmessg("error", "Failed to upload video recording.");
        }
    });
}

$("#logout").off('click').on("click", function (e) {
    logout();
});

function logout() {
    const details = {};
    details.txn = '';
    details.encId = $('#currentEncId').val();
    $.ajax({
        url: 'web/logout',
        type: 'POST',
        dataType: 'json',
        headers: {"Authorization": $('#txn').val()},
        data: JSON.stringify(details),
        contentType: 'application/json',
        success: function (response) {
            if (response.status) {
                // Show modal
                $('#logoutModal').modal('show');

                // Bind Proceed button
                $('#logoutModalProceedBtn').off('click').on('click', function () {
                    window.location.href = response?.details?.redirectionDetails?.nextPage;
                });

            } else {
                toastrmessg("error", response.message || "Upload failed.");
            }
        },
        error: function () {
            $('.modal-footer .btn-primary').prop('disabled', false).text('Upload');
            $('#reuploadModal').modal('hide');
            toastrmessg("error", "Failed to upload video recording.");
        }
    });
}

let activePlansData = [];
const activePlansPerPage = 10;

function loadPlansList() {
    const details = {};
    details.txn = '';

    $.ajax({
        url: 'web/loadPlansList',
        type: 'POST',
        dataType: 'json',
        headers: {"Authorization": $('#txn').val()},
        data: JSON.stringify(details),
        contentType: 'application/json',
        success: function (response) {
            if (response.status && Array.isArray(response?.details?.additionalDetails?.plansList) && response.details.additionalDetails.plansList.length > 0) {
                // Data exists - show table and hide "No plans" message
                $('#noActivePlans').hide();
                $('#activePlans').removeClass('display-none').show();

                // Store data globally
                activePlansData = response.details.additionalDetails.plansList;

                // Initialize pagination
                initActivePlansPagination();
            } else {
                // No data - keep showing "No plans" message and hide table
                $('#activePlans').addClass('display-none').hide();
                $('#activePlansPagination').hide();
                $('#noActivePlans').show();
            }
        },
        error: function () {
            toastrmessg("error", "Failed to load plans list.");
            // On error, keep showing "No plans" message
            $('#activePlans').addClass('display-none').hide();
            $('#activePlansPagination').hide();
            $('#noActivePlans').show();
        }
    });
}

function initActivePlansPagination() {
    const totalPages = Math.ceil(activePlansData.length / activePlansPerPage);

    if (totalPages <= 1) {
        // No pagination needed
        renderActivePlansPage(1);
        $('#activePlansPagination').hide();
        return;
    }

    $('#activePlansPagination').show();
    $('#activePlansPagination').pagination({
        items: activePlansData.length,
        itemsOnPage: activePlansPerPage,
        cssStyle: 'light-theme',
        displayedPages: 3,
        edges: 1,
        prevText: '&laquo;',
        nextText: '&raquo;',
        ellipsePageSet: true,
        onPageClick: function (pageNumber) {
            renderActivePlansPage(pageNumber);
        }
    });

    // Render first page
    renderActivePlansPage(1);
}

function renderActivePlansPage(pageNumber) {
    const tbody = $('#activePlans tbody');
    tbody.empty();

    const startIndex = (pageNumber - 1) * activePlansPerPage;
    const endIndex = Math.min(startIndex + activePlansPerPage, activePlansData.length);

    for (let i = startIndex; i < endIndex; i++) {
        const plan = activePlansData[i];
        const row = `
            <tr>
                <td>${plan.application_no || '-'}</td>
                <td>${plan.plan_description || '-'}</td>
<!--                <td>${plan.plan_type_name || '-'}</td>-->
                <td>${plan.kyc_type || '-'}</td>
                <td>${plan.organization_name || '-'}</td>
                <td>
                    <span class="badge ${getPaymentStatusClass(plan.payment_status)}">
                        ${plan.payment_status || 'Unknown'}
                    </span>
                </td>
                <td>${plan.valid_from || '-'}</td>
                <td>${plan.valid_to || '-'}</td>
            </tr>
        `;
        tbody.append(row);
    }
}

function getPaymentStatusClass(status) {
    if (!status) return 'bg-secondary';

    const statusLower = status.toLowerCase();

    if (statusLower.includes('completed') || statusLower.includes('success') || statusLower.includes('paid')) {
        return 'bg-success';
    }
    if (statusLower.includes('pending') || statusLower.includes('processing')) {
        return 'bg-warning';
    }
    if (statusLower.includes('failed') || statusLower.includes('rejected') || statusLower.includes('cancelled')) {
        return 'bg-danger';
    }

    return 'bg-secondary';
}

// Historical Plans functionality
let historicalPlansData = [];
const historicalPlansPerPage = 10;

function loadHistoricalPlansList() {
    const details = {};
    details.txn = '';

    $.ajax({
        url: 'web/loadHistoricalPlansList',
        type: 'POST',
        dataType: 'json',
        headers: {"Authorization": $('#txn').val()},
        data: JSON.stringify(details),
        contentType: 'application/json',
        success: function (response) {
            if (response.status && Array.isArray(response?.details?.additionalDetails?.historicalPlansList) && response.details.additionalDetails.historicalPlansList.length > 0) {
                // Data exists - show table and hide "No plans" message
                $('#noHistoricalPlan').hide();
                $('#historicalPlan').removeClass('display-none').show();

                // Store data globally
                historicalPlansData = response.details.additionalDetails.historicalPlansList;

                // Initialize pagination
                initHistoricalPlansPagination();
            } else {
                // No data - keep showing "No plans" message and hide table
                $('#historicalPlan').addClass('display-none').hide();
                $('#historicalPlansPagination').hide();
                $('#noHistoricalPlan').show();
            }
        },
        error: function () {
            toastrmessg("error", "Failed to load historical plans list.");
            // On error, keep showing "No plans" message
            $('#historicalPlan').addClass('display-none').hide();
            $('#historicalPlansPagination').hide();
            $('#noHistoricalPlan').show();
        }
    });
}

function initHistoricalPlansPagination() {
    const totalPages = Math.ceil(historicalPlansData.length / historicalPlansPerPage);

    if (totalPages <= 1) {
        // No pagination needed
        renderHistoricalPlansPage(1);
        $('#historicalPlansPagination').hide();
        return;
    }

    $('#historicalPlansPagination').show();
    $('#historicalPlansPagination').pagination({
        items: historicalPlansData.length,
        itemsOnPage: historicalPlansPerPage,
        cssStyle: 'light-theme',
        displayedPages: 3,
        edges: 1,
        prevText: '&laquo;',
        nextText: '&raquo;',
        ellipsePageSet: true,
        onPageClick: function (pageNumber) {
            renderHistoricalPlansPage(pageNumber);
        }
    });

    // Render first page
    renderHistoricalPlansPage(1);
}

function renderHistoricalPlansPage(pageNumber) {
    const tbody = $('#historicalPlansTableBody');
    tbody.empty();

    const startIndex = (pageNumber - 1) * historicalPlansPerPage;
    const endIndex = Math.min(startIndex + historicalPlansPerPage, historicalPlansData.length);

    for (let i = startIndex; i < endIndex; i++) {
        const plan = historicalPlansData[i];
        const row = `
            <tr>
                <td>${plan.application_no || '-'}</td>
                <td>${plan.plan_description || '-'}</td>
                <td>${plan.kyc_type || '-'}</td>
                <td>${plan.organization_name || '-'}</td>
                <td>
                    <span class="badge ${getPaymentStatusClass(plan.payment_status)}">
                        ${plan.payment_status || 'Unknown'}
                    </span>
                </td>
                <td>${plan.valid_from || '-'}</td>
                <td>${plan.valid_to || '-'}</td>
            </tr>
        `;
        tbody.append(row);
    }
}

// Historical KYC Accounts functionality
let historicalKycAccountsData = [];
const historicalKycAccountsPerPage = 10;

function loadHistoricalKycAccountsList() {
    const details = {};
    details.txn = '';

    $.ajax({
        url: 'web/loadHistoricalKycAccountsList',
        type: 'POST',
        dataType: 'json',
        headers: {"Authorization": $('#txn').val()},
        data: JSON.stringify(details),
        contentType: 'application/json',
        success: function (response) {
            if (response.status && Array.isArray(response?.details?.additionalDetails?.infoList) && response.details.additionalDetails.infoList.length > 0) {
                // Data exists - show table and hide "No accounts" message
                $('#noHistoricalAccounts').hide();
                $('#historicalAccountsTable').removeClass('display-none').show();

                // Store data globally
                historicalKycAccountsData = response.details.additionalDetails.infoList;

                // Initialize pagination
                initHistoricalKycAccountsPagination();
            } else {
                // No data - keep showing "No accounts" message and hide table
                $('#historicalAccountsTable').addClass('display-none').hide();
                $('#historicalAccountsPagination').hide();
                $('#noHistoricalAccounts').show();
            }
        },
        error: function () {
            toastrmessg("error", "Failed to load historical KYC accounts.");
            // On error, keep showing "No accounts" message
            $('#historicalAccountsTable').addClass('display-none').hide();
            $('#historicalAccountsPagination').hide();
            $('#noHistoricalAccounts').show();
        }
    });
}

function initHistoricalKycAccountsPagination() {
    const totalPages = Math.ceil(historicalKycAccountsData.length / historicalKycAccountsPerPage);

    if (totalPages <= 1) {
        // No pagination needed
        renderHistoricalKycAccountsPage(1);
        $('#historicalAccountsPagination').hide();
        return;
    }

    $('#historicalAccountsPagination').show();
    $('#historicalAccountsPagination').pagination({
        items: historicalKycAccountsData.length,
        itemsOnPage: historicalKycAccountsPerPage,
        cssStyle: 'light-theme',
        displayedPages: 3,
        edges: 1,
        prevText: '&laquo;',
        nextText: '&raquo;',
        ellipsePageSet: true,
        onPageClick: function (pageNumber) {
            renderHistoricalKycAccountsPage(pageNumber);
        }
    });

    // Render first page
    renderHistoricalKycAccountsPage(1);
}

function renderHistoricalKycAccountsPage(pageNumber) {
    const tbody = $('#historicalAccountsTableBody');
    tbody.empty();

    const startIndex = (pageNumber - 1) * historicalKycAccountsPerPage;
    const endIndex = Math.min(startIndex + historicalKycAccountsPerPage, historicalKycAccountsData.length);

    for (let i = startIndex; i < endIndex; i++) {
        const item = historicalKycAccountsData[i];
        const row = `
            <tr>
                <td>${item.application_no || '-'}</td>
                <td>${item.kyc_type || '-'}</td>
                <td>${item.role || '-'}</td>
                <td>${item.organization_name || '-'}</td>
                <td><span class="badge ${getColorClass(item.statusname)} py-6px px-12px rounded-3 fs-9 font-semibold elp-box-shadow test2">${item.statusname || '-'}</span></td>
                <td>${item.created_date || '-'}</td>
                <td>${item.kyc_expiry_date || '-'}</td>
                <td>
                    <a href="#" class="border-0 bg-transparent font-medium elp-text-primary" data-encid="${item.encId}" onclick="viewApplicationDetails('${item.encId}')">
                    View Details </a>
                </td>
            </tr>
        `;
        tbody.append(row);
    }
}
