$(document).ready(function () {
    getlogos();
    loadProvinces();
    // Cascading dropdown event handlers
    $('#state_slt').on('change', function() {
        const province = $(this).val();
        if (province) {
            loadPostCodes(province);
        } else {
            resetPostCodeDropdown();
            resetDistrictField();
        }
    });

    $('#pincode_slt').on('change', function() {
        const postCode = $(this).val();
        if (postCode) {
            loadPostOffice(postCode);
        } else {
            resetDistrictField();
        }
    });
    $("#btn_proceed_org_auth_enroll").click(function () {
        if(Validate_AppInfo()){
            submitAuthInfo(Assign_AppInfo());
        }
    });

    // Real-time validation for full name - only allow alphabets, apostrophe, period, and space
    $('#fullname').on('input', function () {
        let value = $(this).val();
        value = value.replace(/[^a-zA-Z'. ]/g, '');
        $(this).val(value);
    });

    // Real-time validation for NIC field
    $('#nic_number').on('input', function () {
        let value = $(this).val().toUpperCase();
        value = value.replace(/[^0-9A-Z]/g, '');
        if (value.length > 12) {
            value = value.slice(0, 12);
        }
        $(this).val(value);
    });
});


function Validate_AppInfo() {
    // Full Name Validation
    var fullName = $.trim($('#fullname').val());
    if (!fullName || fullName === '') {
        toastrmessg("error", "Full Name cannot be empty");
        return false;
    }
    if (fullName.length < 2) {
        toastrmessg("error", "Full Name must be at least 2 characters long");
        return false;
    }
    if (fullName.length > 80) {
        toastrmessg("error", "Full Name must not exceed 80 characters");
        return false;
    }
    // Only allow alphabets, apostrophe, and period
    var nameRegex = /^[a-zA-Z]+([a-zA-Z\s'.])*[a-zA-Z]+$/;
    if (!nameRegex.test(fullName)) {
        toastrmessg("error", "Full Name must contain only alphabets, spaces, apostrophes ('), and periods (.)");
        return false;
    }
    // Check for consecutive special characters
    if (/[\s'.]{2,}/.test(fullName)) {
        toastrmessg("error", "Full Name cannot contain consecutive special characters");
        return false;
    }

    // NIC Validation
    var nic = $.trim($('#nic_number').val());
    if (!nic || nic === '') {
        toastrmessg("error", "NIC cannot be empty");
        return false;
    }
    // NIC pattern: either 9 digits + 1 letter OR 12 digits
    var nicRegex = /^(?:\d{9}[A-Za-z]|\d{12})$/;
    if (!nicRegex.test(nic)) {
        toastrmessg("error", "NIC must be either 9 digits followed by a letter or 12 digits");
        return false;
    }

    // Employee ID Validation
    var empId = $.trim($('#emp_id').val());
    if (!empId || empId === '') {
        toastrmessg("error", "Employee ID cannot be empty");
        return false;
    }
    if (empId.length < 2) {
        toastrmessg("error", "Employee ID must be at least 2 characters long");
        return false;
    }
    if (empId.length > 50) {
        toastrmessg("error", "Employee ID must not exceed 50 characters");
        return false;
    }

    // Employee Designation Validation
    var empDesignation = $.trim($('#emp_designation').val());
    if (!empDesignation || empDesignation === '') {
        toastrmessg("error", "Employee Designation cannot be empty");
        return false;
    }
    if (empDesignation.length < 2) {
        toastrmessg("error", "Employee Designation must be at least 2 characters long");
        return false;
    }
    if (empDesignation.length > 100) {
        toastrmessg("error", "Employee Designation must not exceed 100 characters");
        return false;
    }

    // Address Line 1 Validation
    var addressLine1 = $.trim($('#addressline1').val());
    if (!addressLine1 || addressLine1 === '') {
        toastrmessg("error", "Address Line 1 cannot be empty");
        return false;
    }
    if (addressLine1.length < 3) {
        toastrmessg("error", "Address Line 1 must be at least 3 characters long");
        return false;
    }
    if (addressLine1.length > 500) {
        toastrmessg("error", "Address Line 1 must not exceed 500 characters");
        return false;
    }

    // Address Line 2 Validation
    var addressLine2 = $.trim($('#addressline2').val());
    if (addressLine2 !== '') {
        if (addressLine2.length < 3) {
            toastrmessg("error", "Address Line 2 must be at least 3 characters long");
            return false;
        }
        if (addressLine2.length > 500) {
            toastrmessg("error", "Address Line 2 must not exceed 500 characters");
            return false;
        }
        if (!addressRegex.test(addressLine2)) {
            toastrmessg("error", "Address Line 2 must contain only alphanumeric characters and allowed special characters");
            return false;
        }
    }

    // City Validation
    var city = $.trim($('#city_txt').val());
    if (!city || city === '') {
        toastrmessg("error", "City cannot be empty");
        return false;
    }
    if (city.length < 2) {
        toastrmessg("error", "City must be at least 2 characters long");
        return false;
    }
    if (city.length > 100) {
        toastrmessg("error", "City must not exceed 100 characters");
        return false;
    }
    // Validate city format - alphabets, spaces, hyphens, apostrophes
    var cityRegex = /^[a-zA-Z][a-zA-Z()\/'\s-]*[a-zA-Z)]$/i;
    if (!cityRegex.test(city)) {
        toastrmessg("error", "City must contain only alphabets and allowed special characters (space, hyphen, apostrophe)");
        return false;
    }
    // Check for consecutive special characters
    if (/[\s'-]{2,}/.test(city)) {
        toastrmessg("error", "City cannot contain consecutive special characters");
        return false;
    }

    return true;
}

function Assign_AppInfo() {
    var appInfo = {};

    let dateOfBirth = $.trim($('#txtDateOfBirth_1').val());
    let formattedDOB = dateOfBirth.replace(/-/g, '');

    appInfo.name = $('#fullname').val().trim();
    appInfo.nic = $('#nic_number').val().trim();
    appInfo.emp = $('#emp_id').val().trim();
    appInfo.empDesignation = $('#emp_designation').val().trim();
    appInfo.dob = formattedDOB;
    appInfo.gender = $('input[name="gender"]:checked').val();
    appInfo.addressLine1 = $('#addressline1').val().trim();
    appInfo.addressLine2 = $('#addressline2').val().trim();
    appInfo.Country = $('#country_slt').val().trim();
    appInfo.Province = $('#state_slt').val().trim();
    appInfo.City = $('#city_txt').val().trim();
    appInfo.ZipCode = $('#pincode_slt').val().trim();
    appInfo.txn= $('#txn').val();
    return appInfo;
}

function submitAuthInfo(appInfo) {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#proceedInfo").html();
    $("#proceedInfo").html($.loadSpinner());
    $.ajax({
        url: 'web/existingProceedAuthSigInfo',
        type: "POST",
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        data: JSON.stringify(appInfo),
        dataType: "json",
        success: function (response) {
            $("#proceedInfo").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (error) {
            $("#proceedInfo").html(originalText);
            toastrmessg("error", error.message);
        },
        complete() {
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });
}