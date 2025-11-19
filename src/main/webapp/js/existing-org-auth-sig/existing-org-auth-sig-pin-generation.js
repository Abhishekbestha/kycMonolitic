$(document).ready(function () {
   initProgressBar(5, 4);
   getlogos();
   prePopulateData();
   setupPasswordToggle('pin', 'toggleSetupPin');
   setupPasswordToggle('confirm_pin', 'toggleSetupConfirmPin');
   editEmail();
});

$("#pin_submit_btn").click(function () {
   if (validatePinGeneration()) {
      proceedPinGen();
   }
});

document.querySelectorAll("#pin, #confirm_pin").forEach(input => {
   input.addEventListener("input", function () {
      this.value = this.value.replace(/[^0-9]/g, "");
   });

   // Prevent copy, paste, and cut operations
   input.addEventListener("copy", function (e) {
      e.preventDefault();
      return false;
   });

   input.addEventListener("paste", function (e) {
      e.preventDefault();
      return false;
   });

   input.addEventListener("cut", function (e) {
      e.preventDefault();
      return false;
   });

   // Prevent drag and drop operations
   input.addEventListener("dragstart", function (e) {
      e.preventDefault();
      return false;
   });

   input.addEventListener("drop", function (e) {
      e.preventDefault();
      return false;
   });

   input.addEventListener("dragover", function (e) {
      e.preventDefault();
      return false;
   });
});

function prePopulateData(){
   const txnref = getQueryParam('txnref');
   $.ajax({
      url: "web/loadUserData",
      type: "POST",
      headers: { "Authorization": $('#txn').val() },
      contentType: "application/json",
      data: JSON.stringify({ "txnref": txnref }),
      dataType: "json",
      success: function (response) {
         if (response.status) {
            $("#applicant_name").text(getValueOrDash(response?.details?.additionalDetails?.applicantName));
            $("#applicant_mobile").text(getValueOrDash(response?.details?.additionalDetails?.applicantMobile));
            $("#applicant_email")
                .text(getValueOrDash(response?.details?.additionalDetails?.applicantEmail))
                .attr("title", getValueOrDash(response?.details?.additionalDetails?.applicantEmail));
            $("#applicant_nic").text(getValueOrDash(response?.details?.additionalDetails?.applicantNIC));
            $("#applicant_dob").text(getValueOrDash(response?.details?.additionalDetails?.applicantDob));
            preCheckEmailVerify(txnref);
         } else {
            showMsg($("#msgSubmit"), $("#errCommonMsg"), response.message);
         }
      },
      error: function (xhr, status, error) {
         console.error("Error:", error);
         showMsg($("#msgSubmit"), $("#errCommonMsg"), "Failed to verify.");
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

      // Get AdditionalData
      const additionalData = finalJson?.AdditionalData;

      if (!additionalData) {
         console.warn("No AdditionalData found in response");
         return;
      }

      // Pre-populate Username
      if (additionalData.Username && additionalData.Username.trim() !== '') {
         $('#username').val(additionalData.Username);
         console.log("Username pre-populated successfully:", additionalData.Username);
      }

   } catch (error) {
      console.error("Error pre-populating username:", error);
   }
}

function validatePinGeneration() {
   // Username Validation
   const username = $.trim($('#username').val());

   if (!username || username === '') {
      toastrmessg('error', "Username cannot be empty");
      return false;
   }

   if (username.length < 4) {
      toastrmessg('error', "Username must be at least 4 characters long");
      return false;
   }

   if (username.length > 30) {
      toastrmessg('error', "Username must not exceed 30 characters");
      return false;
   }

   // Check if starts with a letter
   if (!/^[a-zA-Z]/.test(username)) {
      toastrmessg('error', "Username must start with a letter");
      return false;
   }

   // Validate format - letters, numbers, underscores, hyphens only
   var usernameRegex = /^[a-zA-Z][a-zA-Z0-9_-]*[a-zA-Z0-9]$/;
   if (!usernameRegex.test(username)) {
      toastrmessg('error', "Username can only contain letters, numbers, underscores, and hyphens");
      return false;
   }

   // Check for consecutive special characters
   if (/[_-]{2,}/.test(username)) {
      toastrmessg('error', "Username cannot contain consecutive special characters");
      return false;
   }

   // PIN Validation
   const pin = $.trim($('#pin').val());

   if (!pin || pin === '') {
      toastrmessg('error', "PIN cannot be empty");
      return false;
   }

   // Check if contains only digits
   if (!/^[0-9]+$/.test(pin)) {
      toastrmessg('error', "PIN must contain only digits");
      return false;
   }

   // Check length - must be exactly 6 digits
   if (pin.length !== 6) {
      toastrmessg('error', "PIN must be exactly 6 digits");
      return false;
   }

   // Check for all same digits (e.g., 111111, 000000)
   if (/^(\d)\1{5}$/.test(pin)) {
      toastrmessg('error', "PIN cannot have all same digits");
      return false;
   }

   // Check for sequential ascending digits (e.g., 123456)
   var isSequential = true;
   for (var i = 0; i < pin.length - 1; i++) {
      if (parseInt(pin[i + 1]) !== parseInt(pin[i]) + 1) {
         isSequential = false;
         break;
      }
   }
   if (isSequential) {
      toastrmessg('error', "PIN cannot be sequential");
      return false;
   }

   // Check for sequential descending digits (e.g., 654321)
   isSequential = true;
   for (var i = 0; i < pin.length - 1; i++) {
      if (parseInt(pin[i + 1]) !== parseInt(pin[i]) - 1) {
         isSequential = false;
         break;
      }
   }
   if (isSequential) {
      toastrmessg('error', "PIN cannot be sequential");
      return false;
   }

   // Confirm PIN Validation
   const confirmPin = $.trim($('#confirm_pin').val());

   if (!confirmPin || confirmPin === '') {
      toastrmessg('error', "Confirm PIN cannot be empty");
      return false;
   }

   // Check if PINs match
   if (pin !== confirmPin) {
      toastrmessg('error', "PINs do not match");
      return false;
   }

   return true;
}

function validatePin() {
   const pin = document.getElementById("pin").value;
   const confirmPin = document.getElementById("confirm_pin").value;

   if (confirmPin.length > 0) {
      if (pin !== confirmPin) {
         toastrmessg('error', "PINs do not match");
      }
   }
}

document.getElementById("confirm_pin").addEventListener("input", function () {
   if (this.value.length === 6 && document.getElementById("pin").value.length === 6) {
      validatePin();
   }
});

function proceedPinGen(){
   var originalText = $("#pin_submit_btn").html();
   $("#pin_submit_btn").html($.loadSpinner());
   $.ajax({
      url: "web/generatePinForAdditionalAuthSig",
      type: "POST",
      headers: { "Authorization": $('#txn').val() },
      contentType: "application/json",
      data: JSON.stringify({ "username": $('#username').val(), pin: $('#pin').val(), emailId: $('#applicant_email').text() }),
      dataType: "json",
      success: function (response) {
         $("#pin_submit_btn").html(originalText);
         if (response.status) {
            window.location.href = response?.details?.redirectionDetails?.nextPage;
         } else {
            // showMsg($("#msgSubmit"), $("#errCommonMsg"), response.message);
            toastrmessg("error", response.message);
         }
      },
      error: function (xhr, status, error) {
         $("#pin_submit_btn").html(originalText);
         console.error("Error:", error);
         // showMsg($("#msgSubmit"), $("#errCommonMsg"), "Failed to verify.");
         toastrmessg("error", "Failed to verify.");
      }
   });
}
