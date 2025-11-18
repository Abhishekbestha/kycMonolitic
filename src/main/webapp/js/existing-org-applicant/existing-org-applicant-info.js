// Removed unused regex patterns - validations are now in Validate_AppInfo() function

allowNumericInput('#txtSerialNumber_1');
allowNumericInput('#txtNationalID_1');
allowNumericInput('#txtDateOfBirth_1');

$(document).ready(function () {
    initProgressBar(5, 1);
    loadCountries();
    loadProvinces();

    $(document).on("click", ".fa-calendar", function () {
        $(this).siblings("input").focus().trigger("click");
    });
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
});

// Date of Birth Initialisation
$("#txtDateOfBirth_1").datepicker({
    dateFormat: "dd-mm-yy",
    changeMonth: true,
    changeYear: true,
    yearRange: "1900:" + new Date().getFullYear(),
    maxDate: 0, // Only allow dates up to today (no future dates)
    showAnim: "fadeIn",
});

$("#proceedInfo").off('click').on("click", function (e) {
    if (Validate_AppInfo()) {
        var appInfo = Assign_AppInfo();
        Process_AppInfo(appInfo, this);
    }
});

// Real-time validation for name field - only allow alphabets, apostrophe, period, and space
$('#txt_name').on('input', function () {
    let value = $(this).val();
    // Remove any characters that are not alphabets, apostrophe, period, or space
    value = value.replace(/[^a-zA-Z'. ]/g, '');
    $(this).val(value);
});

// Real-time validation for NIC field
$('#txt_nic').on('input', function () {
    let value = $(this).val().toUpperCase();
    // Remove any characters that are not alphanumeric
    value = value.replace(/[^0-9A-Z]/g, '');
    // Limit to 12 characters maximum
    if (value.length > 12) {
        value = value.slice(0, 12);
    }
    $(this).val(value);
});

$('#txtDateOfBirth_1').on('input', function () {
    let value = $(this).val();
    value = value.replace(/\D/g, '');

    if (value.length > 2 && value.length <= 4) {
        value = value.slice(0, 2) + '-' + value.slice(2);
    } else if (value.length > 4) {
        value = value.slice(0, 2) + '-' + value.slice(2, 4) + '-' + value.slice(4, 8);
    }

    if (value.length > 10) {
        value = value.slice(0, 10);
    }

    $(this).val(value);
});

function Validate_AppInfo() {
    // Name Validation
    var name = $.trim($('#txt_name').val());
    if (!name || name === '') {
        toastrmessg("error", "Name cannot be empty");
        return false;
    }
    if (name.length < 2) {
        toastrmessg("error", "Name must be at least 2 characters long");
        return false;
    }
    if (name.length > 80) {
        toastrmessg("error", "Name must not exceed 80 characters");
        return false;
    }
    // Updated regex: Only allow alphabets, apostrophe, and period
    var nameRegex = /^[a-zA-Z]+([a-zA-Z\s'.])*[a-zA-Z]+$/;
    if (!nameRegex.test(name)) {
        toastrmessg("error", "Name must contain only alphabets, spaces, apostrophes ('), and periods (.)");
        return false;
    }
    // Check for consecutive special characters
    if (/[\s'.]{2,}/.test(name)) {
        toastrmessg("error", "Name cannot contain consecutive special characters");
        return false;
    }

    // NIC Validation (if field is visible)
    var nicField = $('#txt_nic');
    if (nicField.length > 0 && !nicField.closest('div').hasClass('display-none')) {
        var nic = $.trim(nicField.val());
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
    }

    // Gender Validation
    var gender = $('input[name="gender"]:checked').val();
    if (!gender) {
        toastrmessg("error", "Please select a gender");
        return false;
    }

    // Date of Birth Validation
    var dateOfBirth = $.trim($('#txtDateOfBirth_1').val());
    if (!dateOfBirth || dateOfBirth === '') {
        toastrmessg("error", "Date of Birth cannot be empty");
        return false;
    }
    if (dateOfBirth.length !== 10) {
        toastrmessg("error", "Invalid date");
        return false;
    }
    var dobRegex = /^(0[1-9]|[12][0-9]|3[01])-(0[1-9]|1[012])-(19[0-9]{2}|20[0-9]{2})$/;
    if (!dobRegex.test(dateOfBirth)) {
        toastrmessg("error", "Invalid date");
        return false;
    }

    // Check if date is valid
    var dobParts = dateOfBirth.split('-');
    var day = parseInt(dobParts[0]);
    var month = parseInt(dobParts[1]) - 1;
    var year = parseInt(dobParts[2]);
    var dobDate = new Date(year, month, day);
    if (dobDate.getFullYear() !== year || dobDate.getMonth() !== month || dobDate.getDate() !== day) {
        toastrmessg("error", "Invalid date");
        return false;
    }

    // Check if date is not in the future
    var today = new Date();
    today.setHours(0, 0, 0, 0); // Set to start of day for accurate comparison

    if (dobDate > today) {
        toastrmessg("error", "Date of Birth cannot be a future date");
        return false;
    }

    // Check if applicant is at least 18 years old
    var age = today.getFullYear() - dobDate.getFullYear();
    var monthDiff = today.getMonth() - dobDate.getMonth();
    var dayDiff = today.getDate() - dobDate.getDate();

    // Adjust age if birthday hasn't occurred this year yet
    if (monthDiff < 0 || (monthDiff === 0 && dayDiff < 0)) {
        age--;
    }

    if (age < 18) {
        toastrmessg("error", "You must be at least 18 years old to proceed");
        return false;
    }

    // Address Line 1 Validation
    var addressLine1 = $.trim($('#txtAddressLine1_1').val());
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
    // Validate address format - alphanumeric with allowed special characters
    var addressRegex = /^[a-zA-Z0-9][a-zA-Z0-9\s,.'\-/#()]*[a-zA-Z0-9]$/;
    if (!addressRegex.test(addressLine1)) {
        toastrmessg("error", "Address Line 1 must contain only alphanumeric characters and allowed special characters");
        return false;
    }

    // Address Line 2 Validation (if not empty)
    var addressLine2 = $.trim($('#txtAddressLine2_1').val());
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

    appInfo.Name = $('#txt_name').val().trim();
    appInfo.DOB = formattedDOB;
    appInfo.Gender = $('input[name="gender"]:checked').val();
    appInfo.AddressLine1 = $('#txtAddressLine1_1').val().trim();
    appInfo.AddressLine2 = $('#txtAddressLine2_1').val().trim();
    appInfo.Country = $('#country_slt').val().trim();
    appInfo.Province = $('#state_slt').val().trim();
    appInfo.City = $('#city_txt').val().trim();
    appInfo.ZipCode = $('#pincode_slt').val().trim();
    appInfo.txn= $('#txn').val();
    return appInfo;
}

function Process_AppInfo(appInfo) {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    var originalText = $("#proceedInfo").html();
    $("#proceedInfo").html($.loadSpinner());
    $.ajax({
        url: 'web/existingApplicantInfoProceed',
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

function prePopulate(response) {
    try {
        // Extract the finalJson from the response
        const finalJson = response?.details?.additionalDetails?.finalJson;

        if (!finalJson) {
            console.warn("No finalJson found in response");
            return;
        }

        // Get IndividualApplicantDetails
        const organizationApplicantDetails = finalJson?.KycDetails?.OrganizationApplicantDetails;

        if (!organizationApplicantDetails) {
            console.warn("No IndividualApplicantDetails found in response");
            return;
        }

        // Pre-populate Name
        if (organizationApplicantDetails.Name) {
            $('#txt_name').val(organizationApplicantDetails.Name);
        }

        // Pre-populate Gender
        if (organizationApplicantDetails.Gender) {
            const genderValue = organizationApplicantDetails.Gender;
            $(`input[name="gender"][value="${genderValue}"]`).prop('checked', true);
            // Trigger the radio button UI update
            $(`input[name="gender"][value="${genderValue}"]`).trigger('change');
        }

        // Pre-populate Date of Birth
        if (organizationApplicantDetails.DateOfBirth) {
            // Convert from DDMMYYYY to DD-MM-YYYY format
            const dob = organizationApplicantDetails.DateOfBirth;
            if (dob.length === 8) {
                const formattedDOB = `${dob.substring(0, 2)}-${dob.substring(2, 4)}-${dob.substring(4, 8)}`;
                $('#txtDateOfBirth_1').val(formattedDOB);
            } else {
                $('#txtDateOfBirth_1').val(dob);
            }
        }

        // Pre-populate Address Line 1
        if (organizationApplicantDetails.AddressLine1) {
            $('#txtAddressLine1_1').val(organizationApplicantDetails.AddressLine1);
        }

        // Pre-populate Address Line 2
        if (organizationApplicantDetails.AddressLine2) {
            $('#txtAddressLine2_1').val(organizationApplicantDetails.AddressLine2);
        }

        // Pre-populate Country
        if (organizationApplicantDetails.Country) {
            // Wait for countries to load, then set the value by matching country name
            const checkCountryLoaded = setInterval(() => {
                const countryOptions = $('#country_slt option').length;
                if (countryOptions > 1) { // More than just the "Loading..." option
                    clearInterval(checkCountryLoaded);

                    // Find the option with matching country name
                    let countryFound = false;
                    $('#country_slt option').each(function() {
                        if ($(this).text().trim() === organizationApplicantDetails.Country) {
                            $('#country_slt').val($(this).val()).trigger('change');
                            countryFound = true;
                            return false; // break the loop
                        }
                    });

                    // If not found and we have CountryCode, try with that
                    if (!countryFound && organizationApplicantDetails.CountryCode) {
                        // Try to match by country code if name didn't work
                        $('#country_slt option').each(function() {
                            const optionText = $(this).text().trim();
                            // Check if option text contains the country code
                            if (optionText.includes(organizationApplicantDetails.CountryCode)) {
                                $('#country_slt').val($(this).val()).trigger('change');
                                return false;
                            }
                        });
                    }
                }
            }, 100);
        }

        // Pre-populate Province/State
        if (organizationApplicantDetails.Province) {
            // Wait for provinces to load, then set the value
            const checkProvinceLoaded = setInterval(() => {
                const provinceOptions = $('#state_slt option').length;
                if (provinceOptions > 1) { // More than just the "Select Province" option
                    clearInterval(checkProvinceLoaded);
                    $('#state_slt').val(organizationApplicantDetails.Province).trigger('change');

                    // After province is set, pre-populate Postal Code
                    if (organizationApplicantDetails.PostalCode) {
                        const checkPostalCodeLoaded = setInterval(() => {
                            const postalOptions = $('#pincode_slt option').length;
                            if (postalOptions > 1 && !$('#pincode_slt').is(':disabled')) {
                                clearInterval(checkPostalCodeLoaded);
                                $('#pincode_slt').val(organizationApplicantDetails.PostalCode).trigger('change');
                            }
                        }, 100);
                    }
                }
            }, 100);
        }

        // Pre-populate City
        if (organizationApplicantDetails.City) {
            // If city is auto-populated from postal code, wait for it, otherwise set directly
            setTimeout(() => {
                const currentCityValue = $('#city_txt').val();
                if (!currentCityValue || currentCityValue === '') {
                    $('#city_txt').val(organizationApplicantDetails.City);
                }
            }, 500);
        }

        console.log("Form pre-populated successfully");

    } catch (error) {
        console.error("Error pre-populating form:", error);
    }
}
