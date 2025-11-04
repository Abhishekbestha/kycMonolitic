$(document).ready(function () {
    initProgressBar(10, 2);
    getlogos();
    $("#btn_procced_org_selection").click(function () {
        // const orgType = getSelectedOrgType();
        // if (orgType) {
        //     window.location.href = "org-docs?orgType=" + encodeURIComponent(orgType);
        // }
        var appInfo = Assign_Info();
        Process_AppInfo(appInfo, this);
    });
});

function Assign_Info() {
    var appInfo = {};
    appInfo.orgType = $("input[name='createKycOptions']:checked").val();
    appInfo.txn= $('#txn').val();
    return appInfo;
}

function Process_AppInfo(appInfo) {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#btn_procced_org_selection").html();
    $("#btn_procced_org_selection").html($.loadSpinner());
    $.ajax({
        url: 'web/saveOrgType',
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        data: JSON.stringify(appInfo),
        dataType: "json",
        success: function (response) {
            $("#btn_procced_org_selection").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (error) {
            $("#btn_procced_org_selection").html(originalText);
            toastrmessg("error", error.message);
        },
        complete() {
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });
}

function getSelectedOrgType() {
    const selected = document.querySelector('input[name="createKycOptions"]:checked');
    if (selected) {
        console.log("Selected Value:", selected.value);
        console.log("Selected Id:", selected.id);
        return selected.value;
    } else {
        console.log("No option selected");
        return null;
    }
}

$(document).ready(function () {
    $.ajax({
        url: "web/loadOrgTypes",
        type: "POST",
        dataType: "json",
        headers: { "Authorization": $('#txn').val() },
        success: function (data) {
            if (!data.status) {
                alert(data.message || "Failed to load organization types");
                return;
            }
            const orgTypes = data.details.additionalDetails.orgTypes;
            const $container = $("#orgTypesContainer");
            $container.empty();

            let i = 0;
            $.each(orgTypes, function (id, name) {
                i++;
                const inputId = "orgType_" + i;

                let iconClass = "fa-solid fa-landmark";
                if (name.toLowerCase().includes("partnership")) iconClass = "fa-solid fa-handshake";
                else if (name.toLowerCase().includes("sole")) iconClass = "fa-solid fa-user-tie";
                else if (name.toLowerCase().includes("government")) iconClass = "fa-solid fa-people-group";

                const optionHtml = `
                    <div class="form-check mb-12px elp-newKycOption-wrap ps-0 elp-border elp-rounded-base position-relative">
                        <input class="form-check-input elp-newKycOption-input d-none"
                               type="radio"
                               name="createKycOptions"
                               id="${inputId}"
                               value="${id}">
                        <label class="form-check-label cursor-pointer d-block p-12px" for="${inputId}">
                            ${name}
                        </label>
                        <i class="${iconClass} elp-newKycOption-img" aria-hidden="true"></i>
                    </div>
                `;
                $container.append(optionHtml);
            });
        },
        error: function (xhr, status, error) {
            console.error("Error loading orgTypes:", error);
            alert("Something went wrong. Please try again.");
        }
    });
});