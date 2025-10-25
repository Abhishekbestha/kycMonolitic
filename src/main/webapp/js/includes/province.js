// Cascading dropdown functions for make-payment page

function loadProvinces() {
    $.ajax({
        url: 'web/getProvinces',
        type: 'GET',
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        dataType: "json",
        success: function(provinces) {
            $('#state_slt').empty().append('<option value="">Select Province</option>');
            provinces.forEach(function(province) {
                $('#state_slt').append('<option value="' + province + '">' + province + '</option>');
            });
        },
        error: function(xhr, status, error) {
            console.error("Error loading provinces:", error);
            toastrmessg("error", "Failed to load provinces");
        }
    });
}

function loadPostCodes(province) {
    // Reset dependent dropdowns
    resetPostCodeDropdown();
    resetDistrictField();

    $.ajax({
        url: 'web/getPostCodes',
        type: 'GET',
        data: { province: province },
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        dataType: "json",
        success: function(postCodes) {
            $('#pincode_slt').empty().append('<option value="">Select Postal Code</option>');
            postCodes.forEach(function(postCode) {
                $('#pincode_slt').append('<option value="' + postCode + '">' + postCode + '</option>');
            });
            $('#pincode_slt').prop('disabled', false);
        },
        error: function(xhr, status, error) {
            console.error("Error loading post codes:", error);
            toastrmessg("error", "Failed to load postal codes");
        }
    });
}

function loadPostOffice(postCode) {
    // Reset city field
    resetDistrictField();

    $.ajax({
        url: 'web/getPostOffices',
        type: 'GET',
        data: { postCode: postCode },
        headers: {"Authorization": $('#txn').val()},
        contentType: "application/json",
        dataType: "json",
        success: function(postOffices) {
            if (postOffices && postOffices.length > 0) {
                // Auto-populate city with first post office
                $('#city_txt').val(postOffices[0]);
            }
        },
        error: function(xhr, status, error) {
            console.error("Error loading post office:", error);
            toastrmessg("error", "Failed to load city information");
        }
    });
}

function resetPostCodeDropdown() {
    $('#pincode_slt').empty().append('<option value="">Select Postal Code</option>').prop('disabled', true);
}

function resetDistrictField() {
    $('#city_txt').val('');
}
