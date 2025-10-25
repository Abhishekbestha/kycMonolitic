# Field Validation Implementation Summary

## Overview
This document provides a comprehensive summary of all field validations implemented across the LankaPay KYC application. The validations follow a **dual-layer architecture** with frontend (JavaScript) and backend (Java) validation to ensure data integrity and security.

---

## Validation Architecture

### Dual-Layer Validation
1. **Frontend (JavaScript)**: Provides immediate user feedback and prevents invalid input
2. **Backend (Java)**: Ensures security and data integrity regardless of client-side manipulation

### Key Technical Patterns
- **Real-time Input Filtering**: Uses regex `replace()` to prevent invalid character entry
- **Consistent Regex Patterns**: Identical validation rules in JavaScript and Java
- **Centralized Validation**: `InputValidator.java` utility class with reusable methods
- **Input Sanitization**: `sanitizeName()`, `sanitizeAddress()` methods to clean input
- **Validation Response Pattern**: `ValidationResult` class with `isValid()` and `getMessage()`

---

## Common Validation Rules

### Name Fields
- **Pattern**: Alphabets, apostrophe ('), period (.), and spaces only
- **Regex**: `/^[a-zA-Z]+([a-zA-Z\s'.])*[a-zA-Z]+$/`
- **Length**: 2-80 characters
- **Real-time Filtering**: `value.replace(/[^a-zA-Z'. ]/g, '')`
- **No Consecutive Special Characters**: Cannot have multiple special chars in a row

### NIC (National Identity Card)
- **Pattern**: Either 9 digits + 1 letter OR 12 digits
- **Regex**: `/^(?:\d{9}[A-Za-z]|\d{12})$/`
- **Real-time Filtering**: `value.replace(/[^0-9A-Z]/g, '')` with uppercase conversion
- **Max Length**: 12 characters

### Passport
- **Pattern**: 6-9 alphanumeric characters
- **Regex**: `/^[A-Za-z0-9]{6,9}$/`
- **Real-time Filtering**: Uppercase conversion, alphanumeric only

### Date of Birth
- **Format**: DD-MM-YYYY
- **Age Requirement**: Must be 18+ years old
- **Validation**: Considers month and day for accurate age calculation
- **No Future Dates**: Must be today or earlier

### Expiry Date
- **Format**: DD-MM-YYYY
- **Minimum Validity**: Must be at least 30 days from today
- **No Past Dates**: Cannot be earlier than minimum required date

### Address Fields
- **Pattern**: Alphanumeric with allowed special characters (space, comma, apostrophe, period, hyphen, slash, hash, parentheses)
- **Regex**: `/^[a-zA-Z0-9][a-zA-Z0-9\s,.'\\-/#()]*[a-zA-Z0-9]$/`
- **Length**: 3-500 characters

### Employee ID
- **Length**: 2-50 characters
- **Validation**: Non-empty, trimmed

### Employee Designation
- **Length**: 2-100 characters
- **Validation**: Non-empty, trimmed

### Username
- **Pattern**: Alphanumeric characters only
- **Length**: 4-30 characters (updated from previous 20)
- **Case**: Case-sensitive

### PIN
- **Pattern**: Exactly 6 digits
- **Regex**: `/^\d{6}$/`

---

## Workflow 1: Individual KYC

### Files Modified

#### 1. ind-applicant-information.js
**Location**: `src/main/webapp/js/individual/`

**Validations Added**:
- Full Name: Alphabets, apostrophe, period (2-80 chars)
- NIC: 9 digits + letter OR 12 digits
- Date of Birth: 18+ years old, DD-MM-YYYY format
- Gender: Required selection
- Address Line 1: 3-500 chars, alphanumeric + special chars
- Address Line 2: 3-500 chars (optional but validated if provided)
- City: 2-100 chars, alphabets + space/hyphen/apostrophe

**Real-time Filters**:
```javascript
$('#txt_name').on('input', function () {
    let value = $(this).val();
    value = value.replace(/[^a-zA-Z'. ]/g, '');
    $(this).val(value);
});

$('#txt_nic').on('input', function () {
    let value = $(this).val().toUpperCase();
    value = value.replace(/[^0-9A-Z]/g, '');
    if (value.length > 12) value = value.slice(0, 12);
    $(this).val(value);
});
```

#### 2. ind-applicant-docs.js
**Location**: `src/main/webapp/js/individual/`

**Validations Added**:
- Document Type: Only NIC or Passport allowed
- Identity Number: Pattern based on document type
  - NIC: 9 digits + letter OR 12 digits
  - Passport: 6-9 alphanumeric characters
- Expiry Date: Must be at least 30 days from today

**Real-time Filters**:
```javascript
$('#identityNumber').on('input', function () {
    let value = $(this).val().toUpperCase();
    const selectedProof = $('#proofOfAddress').val();

    if (selectedProof === "nic_proof") {
        value = value.replace(/[^0-9A-Z]/g, '');
        if (value.length > 12) value = value.slice(0, 12);
    } else if (selectedProof === "passport") {
        value = value.replace(/[^A-Z0-9]/g, '');
        if (value.length > 9) value = value.slice(0, 9);
    }
    $(this).val(value);
});
```

#### 3. ind-pin-generation.jsp
**Location**: `src/main/webapp/views/individual/`

**Changes**:
- Updated username tooltip: Changed max length from 20 to 30 characters

#### 4. ind-consent-check.js
**Location**: `src/main/webapp/js/individual/`

**Validations Added**:
- Consent checkbox: Must be checked with error message
```javascript
function Validate_AppInfo() {
    const consent = document.getElementById("consentCheck");
    if (!consent.checked) {
        toastrmessg("error", "Please agree to the consent before proceeding");
        return false;
    }
    return true;
}
```

#### 5. IndividualImpl.java (Backend)
**Location**: `src/main/java/com/kyc/service/impl/`

**Validations Added**:
- Name validation using `InputValidator.validateName()`
- DOB validation with 18+ age check using `InputValidator.validateDateOfBirthWithAge(formattedDOB, 18)`
- Address validation using `InputValidator.validateAddress()`
- Input sanitization using `sanitizeName()` and `sanitizeAddress()`

#### 6. ProofOfDocsImpl.java (Backend)
**Location**: `src/main/java/com/kyc/service/impl/`

**Validations Added**:
- NIC validation using `InputValidator.validateNIC()`
- Passport validation using `InputValidator.validatePassport()`
- Expiry date validation using `InputValidator.validateExpiryDate(expiryDate, 30)`

---

## Workflow 2: Organization KYC

### Files Modified

#### 1. org-auth-signatory-enroll.js
**Location**: `src/main/webapp/js/organization/`

**Validations Added**:
- Full Name: Alphabets, apostrophe, period (2-80 chars)
- NIC: 9 digits + letter OR 12 digits
- Employee ID: 2-50 characters
- Employee Designation: 2-100 characters
- Address Line 1: 3-500 chars
- Address Line 2: 3-500 chars

**Real-time Filters**:
```javascript
$('#fullname').on('input', function () {
    let value = $(this).val();
    value = value.replace(/[^a-zA-Z'. ]/g, '');
    $(this).val(value);
});

$('#nic_number').on('input', function () {
    let value = $(this).val().toUpperCase();
    value = value.replace(/[^0-9A-Z]/g, '');
    if (value.length > 12) value = value.slice(0, 12);
    $(this).val(value);
});
```

**Validation Function**: Complete rewrite of `Validate_AppInfo()` with comprehensive checks

#### 2. org-auth-signatory-docs.js
**Location**: `src/main/webapp/js/organization/`

**Validations Added**:
- Document Type: NIC or Passport
- Identity Number: Pattern validation based on document type
- Expiry Date: 30+ days from today

**Real-time Filters**: Same as individual workflow

#### 3. org-consent-check.js
**Location**: `src/main/webapp/js/organization/`

**Validations Added**:
- Enhanced consent validation with error message

#### 4. OrgEnrollImpl.java (Backend)
**Location**: `src/main/java/com/kyc/service/impl/`

**Method**: `proceedAuthSigInfo()` (Lines 856-913)

**Validations Added**:
```java
// Name validation
ValidationResult nameValidation = InputValidator.validateName(applicantName);
if (!nameValidation.isValid()) {
    response.setStatus(false);
    response.setMessage(nameValidation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
applicantName = InputValidator.sanitizeName(applicantName);

// NIC validation
ValidationResult nicValidation = InputValidator.validateNIC(applicantNIC);
// ... similar pattern for all fields ...

// Employee ID validation
if (applicantEmployeeId == null || applicantEmployeeId.trim().isEmpty()) {
    response.setStatus(false);
    response.setMessage("Employee ID cannot be empty");
    // ... return error response ...
}

// Employee Designation validation
// ... similar pattern ...

// Address validations
ValidationResult addressLine1Validation = InputValidator.validateAddress(applicantAddressLine1);
ValidationResult addressLine2Validation = InputValidator.validateAddress(applicantAddressLine2);
```

---

## Workflow 3: Existing Organization Applicant KYC

### Files Modified

#### 1. existing-org-applicant-info.js
**Location**: `src/main/webapp/js/existing-org-applicant/`

**Validations Added**:
- Name: Alphabets, apostrophe, period (2-80 chars)
- NIC: 9 digits + letter OR 12 digits
- Date of Birth: 18+ years old
- Gender: Required
- Address Line 1: 3-500 chars
- Address Line 2: 3-500 chars
- City: 2-100 chars

**Real-time Filters**: Same patterns as individual workflow

**Key Code**:
```javascript
// Age validation (18+)
var age = today.getFullYear() - dobDate.getFullYear();
var monthDiff = today.getMonth() - dobDate.getMonth();
var dayDiff = today.getDate() - dobDate.getDate();
if (monthDiff < 0 || (monthDiff === 0 && dayDiff < 0)) {
    age--;
}
if (age < 18) {
    toastrmessg("error", "You must be at least 18 years old to proceed");
    return false;
}
```

#### 2. existing-org-applicant-docs.js
**Location**: `src/main/webapp/js/existing-org-applicant/`

**Validations Added**:
- Document validation with NIC/Passport patterns
- 30-day expiry date requirement

**Real-time Filters**: Document type-specific filtering

#### 3. existing-org-applicant-consent-check.js
**Location**: `src/main/webapp/js/existing-org-applicant/`

**Validations Added**:
- Consent checkbox with error message

#### 4. ExistingOrgApplicantImpl.java (Backend)
**Location**: `src/main/java/com/kyc/service/impl/`

**Method**: `existingApplicantInfoProceed()` (Lines 61-120)

**Validations Added**:
```java
// Name validation
ValidationResult nameValidation = InputValidator.validateName(applicantName);
if (!nameValidation.isValid()) {
    response.setStatus(false);
    response.setMessage(nameValidation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
applicantName = InputValidator.sanitizeName(applicantName);

// DOB with age validation
String formattedDOB = "";
if (applicantDOB != null && applicantDOB.length() == 8) {
    formattedDOB = applicantDOB.substring(0, 2) + "-" +
                   applicantDOB.substring(2, 4) + "-" +
                   applicantDOB.substring(4, 8);
} else {
    formattedDOB = applicantDOB;
}
ValidationResult dobValidation = InputValidator.validateDateOfBirthWithAge(formattedDOB, 18);
if (!dobValidation.isValid()) {
    response.setStatus(false);
    response.setMessage(dobValidation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}

// Address validations
ValidationResult addressLine1Validation = InputValidator.validateAddress(applicantAddressLine1);
ValidationResult addressLine2Validation = InputValidator.validateAddress(applicantAddressLine2);
// ... with sanitization ...
```

---

## Workflow 4: Existing Organization Authorized Signatory KYC

### Files Modified

#### 1. existing-org-auth-signatory-enroll.js
**Location**: `src/main/webapp/js/existing-org-auth-sig/`

**Validations Added**:
- Full Name: Alphabets, apostrophe, period (2-80 chars)
- NIC: 9 digits + letter OR 12 digits
- Employee ID: 2-50 characters
- Employee Designation: 2-100 characters
- Address Line 1: 3-500 chars
- Address Line 2: 3-500 chars

**Real-time Filters**:
```javascript
$('#fullname').on('input', function () {
    let value = $(this).val();
    value = value.replace(/[^a-zA-Z'. ]/g, '');
    $(this).val(value);
});

$('#nic_number').on('input', function () {
    let value = $(this).val().toUpperCase();
    value = value.replace(/[^0-9A-Z]/g, '');
    if (value.length > 12) value = value.slice(0, 12);
    $(this).val(value);
});
```

**Enabled Validation**: Changed line 24 to enable validation call

#### 2. existing-org-auth-sig-proof-docs.js
**Location**: `src/main/webapp/js/existing-org-auth-sig/`

**Validations Added**:
- Document Type: NIC or Passport validation
- Identity Number: Pattern based on document type
- Expiry Date: 30+ days validation

**Real-time Filters**:
```javascript
$('#identityNumber').on('input', function () {
    let value = $(this).val().toUpperCase();
    const selectedProof = $('#proofOfAddress').val();

    if (selectedProof === "nic_proof") {
        value = value.replace(/[^0-9A-Z]/g, '');
        if (value.length > 12) value = value.slice(0, 12);
    } else if (selectedProof === "passport") {
        value = value.replace(/[^A-Z0-9]/g, '');
        if (value.length > 9) value = value.slice(0, 9);
    }
    $(this).val(value);
});
```

**Key Validation Code**:
```javascript
// NIC validation
if (selectedProof === "nic_proof") {
    const nicRegex = /^(?:\d{9}[A-Za-z]|\d{12})$/;
    if (!nicRegex.test(identityNumber)) {
        showMsg($("#msgidentityNumberContainer"), $("#identityNumber"),
                "NIC must be either 9 digits followed by a letter or 12 digits");
        return false;
    }
}

// Passport validation
else if (selectedProof === "passport") {
    const passportRegex = /^[A-Za-z0-9]{6,9}$/;
    if (!passportRegex.test(identityNumber)) {
        showMsg($("#msgidentityNumberContainer"), $("#identityNumber"),
                "Passport number must be 6-9 alphanumeric characters");
        return false;
    }
}

// 30-day expiry validation
const minExpiryDate = new Date(today);
minExpiryDate.setDate(minExpiryDate.getDate() + 30);
if (expiryDateObj < minExpiryDate) {
    showMsg($("#msgexpiryDateContainer"), $("#expiryDate"),
            "Expiry Date must be at least 30 days from today");
    return false;
}
```

#### 3. existing-org-auth-consent-check.js
**Location**: `src/main/webapp/js/existing-org-auth-sig/`

**Validations Added**:
```javascript
function Validate_AppInfo() {
    const consent = document.getElementById("consentCheck");
    if (!consent.checked) {
        toastrmessg("error", "Please agree to the consent before proceeding");
        return false;
    }
    return true;
}
```

#### 4. ExistingOrgAuthImpl.java (Backend)
**Location**: `src/main/java/com/kyc/service/impl/`

**Method**: `existingProceedAuthSigInfo()` (Lines 32-158)

**Validations Added**:
```java
// Validate Name
ValidationResult nameValidation = InputValidator.validateName(applicantName);
if (!nameValidation.isValid()) {
    response.setStatus(false);
    response.setMessage(nameValidation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
applicantName = InputValidator.sanitizeName(applicantName);

// Validate NIC
ValidationResult nicValidation = InputValidator.validateNIC(applicantNIC);
if (!nicValidation.isValid()) {
    response.setStatus(false);
    response.setMessage(nicValidation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}

// Validate Employee ID
if (applicantEmployeeId == null || applicantEmployeeId.trim().isEmpty()) {
    response.setStatus(false);
    response.setMessage("Employee ID cannot be empty");
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
if (applicantEmployeeId.trim().length() < 2 || applicantEmployeeId.trim().length() > 50) {
    response.setStatus(false);
    response.setMessage("Employee ID must be between 2 and 50 characters");
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
applicantEmployeeId = applicantEmployeeId.trim();

// Validate Employee Designation
if (applicantEmployeeDesignation == null || applicantEmployeeDesignation.trim().isEmpty()) {
    response.setStatus(false);
    response.setMessage("Employee Designation cannot be empty");
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
if (applicantEmployeeDesignation.trim().length() < 2 || applicantEmployeeDesignation.trim().length() > 100) {
    response.setStatus(false);
    response.setMessage("Employee Designation must be between 2 and 100 characters");
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
applicantEmployeeDesignation = applicantEmployeeDesignation.trim();

// Validate Address Line 1
ValidationResult addressLine1Validation = InputValidator.validateAddress(applicantAddressLine1);
if (!addressLine1Validation.isValid()) {
    response.setStatus(false);
    response.setMessage(addressLine1Validation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
applicantAddressLine1 = InputValidator.sanitizeAddress(applicantAddressLine1);

// Validate Address Line 2
ValidationResult addressLine2Validation = InputValidator.validateAddress(applicantAddressLine2);
if (!addressLine2Validation.isValid()) {
    response.setStatus(false);
    response.setMessage(addressLine2Validation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
applicantAddressLine2 = InputValidator.sanitizeAddress(applicantAddressLine2);
```

---

## Workflow 5: User Credentials (PIN Reset)

### Files Modified

#### 1. reset-pin.js
**Location**: `src/main/webapp/js/user-credentials/`

**Validations Added**:
- Username: Alphanumeric + underscores + hyphens (4-30 chars)
- PIN: Exactly 6 digits
- Confirm PIN: Must match PIN
- Additional PIN Security: No sequential digits, no all-same digits

**Real-time Filters**:
```javascript
// Username real-time filtering
$('#txt_name').on('input', function () {
    let value = $(this).val();
    // Allow only alphanumeric characters, underscores, and hyphens
    value = value.replace(/[^a-zA-Z0-9_-]/g, '');
    // Limit to 30 characters
    if (value.length > 30) {
        value = value.slice(0, 30);
    }
    $(this).val(value);
});

// PIN real-time filtering (already implemented)
document.querySelectorAll("#txt_nic, #txtAddressLine1_1").forEach(input => {
    input.addEventListener("input", function () {
        this.value = this.value.replace(/[^0-9]/g, "");
    });
});
```

**Validation Function**:
The `validatePinGeneration()` function includes comprehensive checks:

```javascript
function validatePinGeneration() {
    // Username Validation
    const username = $.trim($('#txt_name').val());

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
    const pin = $.trim($('#txt_nic').val());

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
    const confirmPin = $.trim($('#txtAddressLine1_1').val());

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
```

**Real-time PIN Match Validation**:
```javascript
document.getElementById("txtAddressLine1_1").addEventListener("input", function () {
    if (this.value.length === 6 && document.getElementById("txt_nic").value.length === 6) {
        const pin = document.getElementById("txt_nic").value;
        const confirmPin = this.value;
        if (pin !== confirmPin) {
            toastrmessg('error', "PINs do not match");
        }
    }
});
```

#### 2. UserCredentialsImpl.java (Backend)
**Location**: `src/main/java/com/kyc/service/impl/`

**Method**: `updateUserPin()` (Lines 65-113)

**Validations Added**:
```java
// Parse the JSON request to extract username and pin
Map<String, Object> requestData = gson.fromJson(jsonRequest, Map.class);
String requestUsername = (String) requestData.get("username");
String pin = (String) requestData.get("pin");

// Validate Username
ValidationResult usernameValidation = InputValidator.validateUsername(requestUsername);
if (!usernameValidation.isValid()) {
    response.setStatus(false);
    response.setMessage(usernameValidation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}
requestUsername = InputValidator.sanitizeUsername(requestUsername);

// Validate PIN
ValidationResult pinValidation = InputValidator.validatePIN(pin);
if (!pinValidation.isValid()) {
    response.setStatus(false);
    response.setMessage(pinValidation.getMessage());
    return ResponseEntity.status(HttpStatus.OK)
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(gson.toJson(response));
}

// Continue with PIN encryption and database update...
```

**Key Features**:
- Username validation using `InputValidator.validateUsername()`
- Username sanitization using `InputValidator.sanitizeUsername()`
- PIN validation using `InputValidator.validatePIN()`
- PIN encryption using SHA-256 before database storage
- Dual-layer security: Frontend + Backend validation

#### 3. pin-reset-success.jsp
**Location**: `src/main/webapp/views/user-credentials/`

**Purpose**: Success page after PIN reset (no validation needed)

---

## Backend Validation Utility

### InputValidator.java
**Location**: `src/main/java/com/kyc/validators/`

**New Methods Added**:

#### 1. validateDateOfBirthWithAge()
```java
public static ValidationResult validateDateOfBirthWithAge(String dateOfBirth, int minimumAge) {
    ValidationResult basicValidation = validateDateOfBirth(dateOfBirth);
    if (!basicValidation.isValid()) return basicValidation;

    String[] parts = dateOfBirth.trim().split("-");
    java.time.LocalDate dob = java.time.LocalDate.of(
        Integer.parseInt(parts[2]),
        Integer.parseInt(parts[1]),
        Integer.parseInt(parts[0])
    );
    java.time.LocalDate today = java.time.LocalDate.now();
    int age = java.time.Period.between(dob, today).getYears();

    if (age < minimumAge) {
        return new ValidationResult(false,
            "You must be at least " + minimumAge + " years old to proceed");
    }
    return new ValidationResult(true, "Valid date of birth with age requirement met");
}
```

#### 2. validateNIC()
```java
public static ValidationResult validateNIC(String nic) {
    if (nic == null || nic.trim().isEmpty()) {
        return new ValidationResult(false, "NIC cannot be empty");
    }
    String trimmedNIC = nic.trim().toUpperCase();
    String nicRegex = "^(?:\\d{9}[A-Z]|\\d{12})$";
    if (!Pattern.matches(nicRegex, trimmedNIC)) {
        return new ValidationResult(false,
            "NIC must be either 9 digits followed by a letter or 12 digits");
    }
    return new ValidationResult(true, "Valid NIC");
}
```

#### 3. validatePassport()
```java
public static ValidationResult validatePassport(String passport) {
    if (passport == null || passport.trim().isEmpty()) {
        return new ValidationResult(false, "Passport number cannot be empty");
    }
    String trimmedPassport = passport.trim().toUpperCase();
    if (trimmedPassport.length() < 6 || trimmedPassport.length() > 9) {
        return new ValidationResult(false,
            "Passport number must be 6-9 characters long");
    }
    String passportRegex = "^[A-Z0-9]{6,9}$";
    if (!Pattern.matches(passportRegex, trimmedPassport)) {
        return new ValidationResult(false,
            "Passport number must contain only letters and numbers");
    }
    return new ValidationResult(true, "Valid passport number");
}
```

#### 4. validateExpiryDate()
```java
public static ValidationResult validateExpiryDate(String expiryDate, int minimumDaysFromToday) {
    // Basic format validation
    ValidationResult formatValidation = validateDateFormat(expiryDate);
    if (!formatValidation.isValid()) return formatValidation;

    // Parse date
    String[] parts = expiryDate.trim().split("-");
    int day = Integer.parseInt(parts[0]);
    int month = Integer.parseInt(parts[1]);
    int year = Integer.parseInt(parts[2]);

    java.time.LocalDate expiry = java.time.LocalDate.of(year, month, day);
    java.time.LocalDate today = java.time.LocalDate.now();
    java.time.LocalDate minExpiryDate = today.plusDays(minimumDaysFromToday);

    if (expiry.isBefore(minExpiryDate)) {
        return new ValidationResult(false,
            "Expiry Date must be at least " + minimumDaysFromToday + " days from today");
    }
    return new ValidationResult(true, "Valid expiry date");
}
```

---

## Files Summary

### Frontend Files Modified (14 files)
1. `src/main/webapp/js/individual/ind-applicant-information.js`
2. `src/main/webapp/js/individual/ind-applicant-docs.js`
3. `src/main/webapp/js/individual/ind-consent-check.js`
4. `src/main/webapp/views/individual/ind-pin-generation.jsp`
5. `src/main/webapp/js/organization/org-auth-signatory-enroll.js`
6. `src/main/webapp/js/organization/org-auth-signatory-docs.js`
7. `src/main/webapp/js/organization/org-consent-check.js`
8. `src/main/webapp/js/existing-org-applicant/existing-org-applicant-info.js`
9. `src/main/webapp/js/existing-org-applicant/existing-org-applicant-docs.js`
10. `src/main/webapp/js/existing-org-applicant/existing-org-applicant-consent-check.js`
11. `src/main/webapp/js/existing-org-auth-sig/existing-org-auth-signatory-enroll.js`
12. `src/main/webapp/js/existing-org-auth-sig/existing-org-auth-sig-proof-docs.js`
13. `src/main/webapp/js/existing-org-auth-sig/existing-org-auth-consent-check.js`
14. `src/main/webapp/js/user-credentials/reset-pin.js`

### Backend Files Modified (6 files)
1. `src/main/java/com/kyc/validators/InputValidator.java` (4 new methods)
2. `src/main/java/com/kyc/service/impl/IndividualImpl.java`
3. `src/main/java/com/kyc/service/impl/ProofOfDocsImpl.java`
4. `src/main/java/com/kyc/service/impl/OrgEnrollImpl.java`
5. `src/main/java/com/kyc/service/impl/ExistingOrgApplicantImpl.java`
6. `src/main/java/com/kyc/service/impl/ExistingOrgAuthImpl.java`
7. `src/main/java/com/kyc/service/impl/UserCredentialsImpl.java`

**Total Files Modified**: 20 files

---

## Testing Checklist

### Individual Workflow
- [ ] Name field: Test alphabets, apostrophe, period validation
- [ ] Name field: Test real-time filtering of invalid characters
- [ ] NIC field: Test 9 digits + letter format
- [ ] NIC field: Test 12 digits format
- [ ] NIC field: Test real-time uppercase conversion
- [ ] DOB field: Test 18+ age requirement
- [ ] DOB field: Test future date rejection
- [ ] Address fields: Test length requirements
- [ ] Document upload: Test NIC vs Passport validation
- [ ] Expiry date: Test 30-day minimum requirement
- [ ] Username: Test 4-30 character length
- [ ] PIN: Test 6-digit requirement
- [ ] Consent: Test checkbox validation with error message

### Organization Workflow
- [ ] Full Name: Test validation and real-time filtering
- [ ] NIC: Test pattern validation
- [ ] Employee ID: Test 2-50 character range
- [ ] Employee Designation: Test 2-100 character range
- [ ] Address Lines: Test validation
- [ ] Document proofs: Test NIC/Passport patterns
- [ ] Expiry date: Test 30-day requirement
- [ ] Consent: Test error message display

### Existing Org Applicant Workflow
- [ ] All validations from individual workflow
- [ ] Backend validation in ExistingOrgApplicantImpl
- [ ] Age calculation accuracy

### Existing Org Auth Signatory Workflow
- [ ] All validations from organization workflow
- [ ] Backend validation in ExistingOrgAuthImpl
- [ ] Real-time input filtering
- [ ] Consent validation with error message

### User Credentials (PIN Reset) Workflow
- [ ] Username: Test 4-30 character length
- [ ] Username: Test alphanumeric + underscore + hyphen only
- [ ] Username: Test must start with letter
- [ ] Username: Test no consecutive special characters
- [ ] Username: Test real-time filtering
- [ ] PIN: Test exactly 6 digits
- [ ] PIN: Test no all-same digits (e.g., 111111)
- [ ] PIN: Test no sequential ascending (e.g., 123456)
- [ ] PIN: Test no sequential descending (e.g., 654321)
- [ ] PIN: Test real-time numeric filtering
- [ ] Confirm PIN: Test must match PIN
- [ ] Confirm PIN: Test real-time match validation
- [ ] Backend validation in UserCredentialsImpl
- [ ] PIN encryption with SHA-256

---

## Error Messages Reference

### Name Validation
- "Name cannot be empty"
- "Name must be at least 2 characters long"
- "Name must not exceed 80 characters"
- "Name must contain only alphabets, spaces, apostrophes ('), and periods (.)"
- "Name cannot contain consecutive special characters"

### NIC Validation
- "NIC cannot be empty"
- "NIC must be either 9 digits followed by a letter or 12 digits"

### Passport Validation
- "Passport number cannot be empty"
- "Passport number must be 6-9 characters long"
- "Passport number must contain only letters and numbers"

### Date of Birth Validation
- "Date of Birth cannot be empty"
- "Date of Birth must be in DD-MM-YYYY format"
- "Date of Birth cannot be a future date"
- "You must be at least 18 years old to proceed"

### Expiry Date Validation
- "Expiry Date cannot be empty"
- "Expiry Date must be in DD-MM-YYYY format"
- "Expiry Date must be at least 30 days from today"

### Address Validation
- "Address Line 1 cannot be empty"
- "Address Line 1 must be at least 3 characters long"
- "Address Line 1 must not exceed 500 characters"
- "Address Line 1 must contain only alphanumeric characters and allowed special characters"

### Employee Fields
- "Employee ID cannot be empty"
- "Employee ID must be between 2 and 50 characters"
- "Employee Designation cannot be empty"
- "Employee Designation must be between 2 and 100 characters"

### Consent Validation
- "Please agree to the consent before proceeding"

### PIN Validation (User Credentials)
- "PIN cannot be empty"
- "PIN must contain only digits"
- "PIN must be exactly 6 digits"
- "PIN cannot have all same digits"
- "PIN cannot be sequential"
- "Confirm PIN cannot be empty"
- "PINs do not match"

### Username Validation (User Credentials)
- "Username cannot be empty"
- "Username must be at least 4 characters long"
- "Username must not exceed 30 characters"
- "Username must start with a letter"
- "Username can only contain letters, numbers, underscores, and hyphens"
- "Username cannot contain consecutive special characters"

---

## Implementation Date
November 2024 - January 2025

## Consistency Notes
All five workflows now have **identical validation rules** for equivalent fields, ensuring:
- Consistent user experience across all KYC processes
- Uniform data quality standards
- Reduced maintenance overhead
- Single source of truth (InputValidator.java)

---

## Future Enhancements
1. **Internationalization**: Add multi-language error messages
2. **Custom Validation Rules**: Allow configuration of validation rules via database
3. **Real-time Backend Validation**: AJAX validation as user types
4. **Field-level Error Display**: Show errors directly under input fields
5. **Accessibility**: Add ARIA labels for screen readers
6. **Analytics**: Track validation failure rates to improve UX

---

**Document Version**: 1.0
**Last Updated**: January 2025
**Author**: Claude AI Assistant
**Status**: Complete
