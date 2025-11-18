// Organization-specific validation regex patterns
var orgNameRegex = /^[a-zA-Z0-9]+([a-zA-Z0-9\s'.,&()-])*[a-zA-Z0-9]+$/;
var orgRegNoRegex = /^[a-zA-Z0-9][a-zA-Z0-9\-/_]*[a-zA-Z0-9]$/;
var tinRegex = /^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]$/;
var vatRegex = /^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]$/;
var brNumberRegex = /^[a-zA-Z0-9][a-zA-Z0-9\-/]*[a-zA-Z0-9]$/;
var addressRegex = /^[a-zA-Z0-9][a-zA-Z0-9\s,.'-/#()]*[a-zA-Z0-9]$/;
var cityRegex = /^[a-zA-Z][a-zA-Z()\/'\s-]*[a-zA-Z)]$/i;
var zipCodeRegex = /^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]$/;

allowNumericInput('#txtSerialNumber_1');
allowNumericInput('#txtNationalID_1');
allowNumericInput('#txtDateOfBirth_1');

$(document).ready(function () {
    initProgressBar(10, 1);
    getlogos();
    prePopulateData();
    loadCountries();
    loadProvinces();

    $('#org_regno').on('input', function () {
        let value = $(this).val().toUpperCase();
        // ✅ Allow only A–Z, 0–9, -, _, /
        value = value.replace(/[^A-Z0-9\-_\/]/g, '');
        $(this).val(value);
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

$("#btn_proceed_org_enroll").off('click').on("click", function (e) {
    if (Validate_AppInfo()) {
        var appInfo = Assign_AppInfo();
        Process_AppInfo(appInfo, this);
    }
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
    var orgName = $.trim($('#org_name').val());
    var orgRegNo = $.trim($('#org_regno').val());
    var orgTin = $.trim($('#org_tin').val());
    var orgVat = $.trim($('#org_vat').val());
    var orgBrNumber = $.trim($('#org_br_number').val());
    var orgAddress = $.trim($('#org_address').val());
    var orgState = $.trim($('#state_slt').val());
    var orgCity = $.trim($('#city_txt').val());
    var orgPinCode = $.trim($('#pincode_slt').val());

    // Validate Organization Name (mandatory)
    if (orgName === '') {
        toastrmessg("error", "Organization Name cannot be empty");
        return false;
    }
    if (orgName.length < 2) {
        toastrmessg("error", "Organization Name must be at least 2 characters long");
        return false;
    }
    if (orgName.length > 200) {
        toastrmessg("error", "Organization Name must not exceed 200 characters");
        return false;
    }
    if (!orgNameRegex.test(orgName)) {
        toastrmessg("error", "Organization Name must contain only alphanumeric characters and allowed special characters");
        return false;
    }

    // Validate Organization Registration No (mandatory)
    if (orgRegNo === '') {
        toastrmessg("error", "Organization Registration No cannot be empty");
        return false;
    }
    if (orgRegNo.length < 5) {
        toastrmessg("error", "Organization Registration No must be at least 5 characters long");
        return false;
    }
    if (orgRegNo.length > 50) {
        toastrmessg("error", "Organization Registration No must not exceed 50 characters");
        return false;
    }
    if (!orgRegNoRegex.test(orgRegNo)) {
        toastrmessg("error", "Organization Registration No must contain only alphanumeric characters, hyphens, slashes, and underscores");
        return false;
    }

    // Validate TIN (if visible and has value)
    if ($('#org_tin').is(':visible') && orgTin !== '') {
        if (orgTin.length < 8) {
            toastrmessg("error", "TIN must be at least 8 characters long");
            return false;
        }
        if (orgTin.length > 20) {
            toastrmessg("error", "TIN must not exceed 20 characters");
            return false;
        }
        if (!tinRegex.test(orgTin)) {
            toastrmessg("error", "TIN must contain only alphanumeric characters and hyphens");
            return false;
        }
    }

    // Validate VAT (if visible and has value)
    if ($('#org_vat').is(':visible') && orgVat !== '') {
        if (orgVat.length < 8) {
            toastrmessg("error", "VAT must be at least 8 characters long");
            return false;
        }
        if (orgVat.length > 20) {
            toastrmessg("error", "VAT must not exceed 20 characters");
            return false;
        }
        if (!vatRegex.test(orgVat)) {
            toastrmessg("error", "VAT must contain only alphanumeric characters and hyphens");
            return false;
        }
    }

    // Validate BR Number (if visible and has value)
    if ($('#org_br_number').is(':visible') && orgBrNumber !== '') {
        if (orgBrNumber.length < 5) {
            toastrmessg("error", "BR Number must be at least 5 characters long");
            return false;
        }
        if (orgBrNumber.length > 30) {
            toastrmessg("error", "BR Number must not exceed 30 characters");
            return false;
        }
        if (!brNumberRegex.test(orgBrNumber)) {
            toastrmessg("error", "BR Number must contain only alphanumeric characters, hyphens, and slashes");
            return false;
        }
    }

    // Validate Address (mandatory)
    if (orgAddress === '') {
        toastrmessg("error", "Address Line cannot be empty");
        return false;
    }
    if (orgAddress.length < 3) {
        toastrmessg("error", "Address must be at least 3 characters long");
        return false;
    }
    if (orgAddress.length > 500) {
        toastrmessg("error", "Address must not exceed 500 characters");
        return false;
    }
    if (!addressRegex.test(orgAddress)) {
        toastrmessg("error", "Address must contain only alphanumeric characters and allowed special characters");
        return false;
    }

    // Validate City (mandatory)
    if (orgCity === '') {
        toastrmessg("error", "City cannot be empty");
        return false;
    }
    if (orgCity.length < 2) {
        toastrmessg("error", "City must be at least 2 characters long");
        return false;
    }
    if (orgCity.length > 100) {
        toastrmessg("error", "City must not exceed 100 characters");
        return false;
    }
    if (!cityRegex.test(orgCity)) {
        toastrmessg("error", "City must contain only alphabets and allowed special characters");
        return false;
    }
    // Check for consecutive special characters in city
    if (/[\s'-]{2,}/.test(orgCity)) {
        toastrmessg("error", "City cannot contain consecutive special characters");
        return false;
    }

    // Validate Zip Code (mandatory)
    if (orgPinCode === '') {
        toastrmessg("error", "Zip Code cannot be empty");
        return false;
    }
    if (orgPinCode.length < 4) {
        toastrmessg("error", "Zip Code must be at least 4 characters long");
        return false;
    }
    if (orgPinCode.length > 10) {
        toastrmessg("error", "Zip Code must not exceed 10 characters");
        return false;
    }
    if (!zipCodeRegex.test(orgPinCode)) {
        toastrmessg("error", "Zip Code must contain only alphanumeric characters and hyphens");
        return false;
    }

    return true;
}

function Assign_AppInfo() {
    const appInfo = {};
    appInfo.orgName = $('#org_name').val().trim();
    appInfo.orgRegno = $('#org_regno').val().trim();
    appInfo.orgTin = $('#org_tin').val().trim();
    appInfo.orgVat = $('#org_vat').val().trim();
    appInfo.orgBrNumber = $('#org_br_number').val().trim();
    appInfo.orgAddress = $('#org_address').val().trim();
    appInfo.orgAddress2 = $('#txtAddressLine2_1').val().trim();
    appInfo.Country = $('#country_slt').val().trim();
    appInfo.Province = $('#state_slt').val().trim();
    appInfo.City = $('#city_txt').val().trim();
    appInfo.ZipCode = $('#pincode_slt').val().trim();
    return appInfo;
}

function Process_AppInfo(appInfo) {
    $(".action-back").addClass("disabled-link").css("pointer-events", "none");
    const originalText = $("#btn_proceed_org_enroll").html();
    $("#btn_proceed_org_enroll").html($.loadSpinner());
    $.ajax({
        url: 'web/proceedOrgEnroll',
        type: "Post",
        crossDomain: true,
        cache: false,
        async: true,
        contentType: 'application/json',
        dataType: "json",
        data: JSON.stringify(appInfo),
        headers: {"Authorization": $('#txn').val()},
        success: function (response) {
            $("#btn_proceed_org_enroll").html(originalText);
            if (response.status) {
                window.location.href = response?.details?.redirectionDetails?.nextPage;
            } else {
                toastrmessg("error", response.message);
                // showMsg($("#common_error"), '', response.message);
            }
        },
        error: function (error) {
            $("#btn_proceed_org_enroll").html(originalText);
            toastrmessg("error", error.message);
        },
        complete(jqXHR, textStatus) {
            $(".action-back").removeClass("disabled-link").css("pointer-events", "");
        }
    });
}

function prePopulateData() {
    $.ajax({
        url: 'web/loadOrgEnroll',
        type: "Post",
        crossDomain: true,
        cache: false,
        async: true,
        contentType: 'application/json',
        dataType: "json",
        headers: {"Authorization": $('#txn').val()},
        success: function (response) {
            if (response.status) {
                if (response?.details?.additionalDetails?.orgName) {
                    $('#org_name').val(response?.details?.additionalDetails?.orgName).prop('disabled', true);
                }
            } else {
                toastrmessg("error", response.message);
            }
        },
        error: function (error) {
            toastrmessg("error", error.message);
        },
        complete() {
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

        // Get OrganizationDetails from KycDetails
        const orgDetails = finalJson?.KycDetails?.OrganizationDetails;

        if (!orgDetails) {
            console.warn("No OrganizationDetails found in response");
            return;
        }

        console.log("Found OrganizationDetails:", orgDetails);

        // Pre-populate Organization Registration Number
        if (orgDetails.OrgRegNo && orgDetails.OrgRegNo.trim() !== '') {
            $('#org_regno').val(orgDetails.OrgRegNo);
            console.log("Organization Registration No pre-populated:", orgDetails.OrgRegNo);
        }

        // Pre-populate TIN (Tax Identification Number)
        if (orgDetails.TIN && orgDetails.TIN.trim() !== '') {
            $('#org_tin').val(orgDetails.TIN);
            console.log("TIN pre-populated:", orgDetails.TIN);
        }

        // Pre-populate VAT
        if (orgDetails.VAT && orgDetails.VAT.trim() !== '') {
            $('#org_vat').val(orgDetails.VAT);
            console.log("VAT pre-populated:", orgDetails.VAT);
        }

        // Pre-populate Address Line 1
        if (orgDetails.AddressLine1 && orgDetails.AddressLine1.trim() !== '') {
            $('#org_address').val(orgDetails.AddressLine1);
            console.log("Address Line 1 pre-populated");
        }

        // Pre-populate Address Line 2
        if (orgDetails.AddressLine2 && orgDetails.AddressLine2.trim() !== '') {
            $('#txtAddressLine2_1').val(orgDetails.AddressLine2);
            console.log("Address Line 2 pre-populated");
        }

        // Pre-populate Country (with polling for async dropdown loading)
        if (orgDetails.Country && orgDetails.Country.trim() !== '') {
            const countryValue = orgDetails.Country;
            const countryInterval = setInterval(() => {
                const optionCount = $('#country_slt option').length;
                if (optionCount > 1) {
                    // Try to match by country name
                    let countryFound = false;
                    $('#country_slt option').each(function() {
                        if ($(this).text().trim() === countryValue) {
                            $('#country_slt').val($(this).val()).trigger('change');
                            countryFound = true;
                            console.log("Country pre-populated:", countryValue);
                            clearInterval(countryInterval);
                            return false; // break the loop
                        }
                    });

                    // If not found by name and we have CountryCode, try with that
                    if (!countryFound && orgDetails.CountryCode && orgDetails.CountryCode.trim() !== '') {
                        $('#country_slt option').each(function() {
                            const optionText = $(this).text().trim();
                            if (optionText.includes(orgDetails.CountryCode)) {
                                $('#country_slt').val($(this).val()).trigger('change');
                                console.log("Country pre-populated by code:", orgDetails.CountryCode);
                                clearInterval(countryInterval);
                                return false;
                            }
                        });
                    }
                }
            }, 100);

            // Clear interval after 5 seconds to prevent infinite polling
            setTimeout(() => clearInterval(countryInterval), 5000);
        }

        // Pre-populate Province (with polling for async dropdown loading)
        if (orgDetails.Province && orgDetails.Province.trim() !== '') {
            const provinceValue = orgDetails.Province;
            const provinceInterval = setInterval(() => {
                const optionCount = $('#state_slt option').length;
                if (optionCount > 1) {
                    $('#state_slt').val(provinceValue).trigger('change');
                    console.log("Province pre-populated:", provinceValue);
                    clearInterval(provinceInterval);

                    // After province is set, pre-populate Postal Code
                    if (orgDetails.PostalCode && orgDetails.PostalCode.trim() !== '') {
                        const postalCodeValue = orgDetails.PostalCode;
                        const postalCodeInterval = setInterval(() => {
                            const postalOptions = $('#pincode_slt option').length;
                            if (postalOptions > 1 && !$('#pincode_slt').is(':disabled')) {
                                $('#pincode_slt').val(postalCodeValue).trigger('change');
                                console.log("Postal Code pre-populated:", postalCodeValue);
                                clearInterval(postalCodeInterval);
                            }
                        }, 100);

                        // Clear interval after 5 seconds
                        setTimeout(() => clearInterval(postalCodeInterval), 5000);
                    }
                }
            }, 100);

            // Clear interval after 5 seconds
            setTimeout(() => clearInterval(provinceInterval), 5000);
        }

        // Pre-populate City
        if (orgDetails.City && orgDetails.City.trim() !== '') {
            // Wait a bit to allow city to be auto-populated from postal code
            setTimeout(() => {
                const currentCityValue = $('#city_txt').val();
                if (!currentCityValue || currentCityValue === '') {
                    $('#city_txt').val(orgDetails.City);
                    console.log("City pre-populated:", orgDetails.City);
                }
            }, 500);
        }

        console.log("Organization data pre-populated successfully");

    } catch (error) {
        console.error("Error pre-populating organization data:", error);
    }
}