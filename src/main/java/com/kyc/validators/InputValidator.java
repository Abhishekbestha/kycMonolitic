package com.kyc.validators;

import com.kyc.model.api.TrustedOrgKycEnrollReq;
import com.kyc.core.config.ApiErrorProperties;

import java.util.regex.Pattern;

/**
 * Input validation utility class for validating user inputs
 * Provides comprehensive validation for mobile numbers, email addresses, and OTPs
 */
public class InputValidator {

    // Regex patterns
    private static final String MOBILE_NUMBER_REGEX = "^[6-9][0-9]{9}$";
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(?:\\.[a-zA-Z]{2,})*$";
    private static final String OTP_REGEX = "^[0-9]{6}$";
    private static final String NUMERIC_REGEX = "^[0-9]+$";

    private static final int MOBILE_NUMBER_LENGTH = 10;
    private static final int EMAIL_MAX_LENGTH = 100;
    private static final int EMAIL_LOCAL_PART_MAX_LENGTH = 64;
    private static final int OTP_LENGTH = 6;

    /**
     * Validates mobile number format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be exactly 10 digits after removing spaces
     * - Must contain only numeric characters
     * - Must start with digits 6-9 (Indian mobile number format)
     * </p>
     *
     * @param mobileNumber The mobile number to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateMobileNumber(String mobileNumber) {
        // Check for null or empty
        if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
            return new ValidationResult(false, "Mobile number cannot be empty");
        }

        // Remove all whitespace for validation
        String cleanedMobileNumber = mobileNumber.replaceAll("\\s+", "");

        // Check if contains only digits
        if (!cleanedMobileNumber.matches(NUMERIC_REGEX)) {
            return new ValidationResult(false, "Mobile number must contain only digits");
        }

        // Check length
        if (cleanedMobileNumber.length() != MOBILE_NUMBER_LENGTH) {
            return new ValidationResult(false, "Mobile number must be exactly " + MOBILE_NUMBER_LENGTH + " digits");
        }

        // Validate mobile number format (must start with 6-9)
        if (!Pattern.matches(MOBILE_NUMBER_REGEX, cleanedMobileNumber)) {
            return new ValidationResult(false, "Mobile number must start with digits 6-9");
        }

        return new ValidationResult(true, "Valid mobile number");
    }

    /**
     * Validates email address format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must not exceed 100 characters
     * - Must not contain spaces
     * - Must contain exactly one '@' symbol
     * - Local part (before @) must not exceed 64 characters
     * - Must follow standard email format with allowed special characters
     * - Domain must end with .com, .in, or .co.in
     * - Allowed characters before @: alphanumeric, dot, underscore, percent, plus, hyphen
     * </p>
     *
     * @param email The email address to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateEmail(String email) {
        // Check for null or empty
        if (email == null || email.trim().isEmpty()) {
            return new ValidationResult(false, "Email ID cannot be empty");
        }

        String trimmedEmail = email.trim();

        // Check length
        if (trimmedEmail.length() > EMAIL_MAX_LENGTH) {
            return new ValidationResult(false, "Email ID must not exceed " + EMAIL_MAX_LENGTH + " characters");
        }

        // Check for spaces
        if (trimmedEmail.contains(" ")) {
            return new ValidationResult(false, "Email ID should not contain spaces");
        }

        // Check for exactly one '@' symbol
        long atCount = trimmedEmail.chars().filter(ch -> ch == '@').count();
        if (atCount == 0) {
            return new ValidationResult(false, "Email ID must contain '@' symbol");
        }
        if (atCount != 1) {
            return new ValidationResult(false, "Email ID must contain exactly one '@'");
        }

        // Split email to validate local part and domain separately
        String[] parts = trimmedEmail.split("@");
        if (parts.length != 2) {
            return new ValidationResult(false, "Invalid Email ID format");
        }

        String localPart = parts[0];
        String domainPart = parts[1];

        // Validate local part length
        if (localPart.isEmpty()) {
            return new ValidationResult(false, "Email ID local part cannot be empty");
        }
        if (localPart.length() > EMAIL_LOCAL_PART_MAX_LENGTH) {
            return new ValidationResult(false, "Email ID local part must not exceed " + EMAIL_LOCAL_PART_MAX_LENGTH + " characters");
        }

        // Validate domain part
        if (domainPart.isEmpty()) {
            return new ValidationResult(false, "Email ID domain cannot be empty");
        }

        // Validate complete email format with regex
        if (!Pattern.matches(EMAIL_REGEX, trimmedEmail)) {
            return new ValidationResult(false, "Invalid Email ID format");
        }

        return new ValidationResult(true, "Valid email address");
    }

    /**
     * Validates OTP format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be exactly 6 digits
     * - Must contain only numeric characters
     * </p>
     *
     * @param otp The OTP to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateOTP(String otp) {
        // Check for null or empty
        if (otp == null || otp.trim().isEmpty()) {
            return new ValidationResult(false, "OTP cannot be empty");
        }

        String trimmedOtp = otp.trim();

        // Check if contains only digits
        if (!trimmedOtp.matches(NUMERIC_REGEX)) {
            return new ValidationResult(false, "Invalid OTP format");
        }

        // Check length
        if (trimmedOtp.length() != OTP_LENGTH) {
            return new ValidationResult(false, "OTP must be exactly " + OTP_LENGTH + " digits");
        }

        // Final pattern validation
        if (!Pattern.matches(OTP_REGEX, trimmedOtp)) {
            return new ValidationResult(false, "Invalid OTP format");
        }

        return new ValidationResult(true, "Valid OTP");
    }

    /**
     * Sanitizes mobile number by removing all whitespace
     *
     * @param mobileNumber The mobile number to sanitize
     * @return Sanitized mobile number with no spaces
     */
    public static String sanitizeMobileNumber(String mobileNumber) {
        if (mobileNumber == null) {
            return "";
        }
        return mobileNumber.replaceAll("\\s+", "");
    }

    /**
     * Sanitizes email address by trimming and removing spaces
     *
     * @param email The email address to sanitize
     * @return Sanitized email address
     */
    public static String sanitizeEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().replaceAll("\\s+", "");
    }

    /**
     * Sanitizes OTP by trimming
     *
     * @param otp The OTP to sanitize
     * @return Sanitized OTP
     */
    public static String sanitizeOTP(String otp) {
        if (otp == null) {
            return "";
        }
        return otp.trim();
    }

    /**
     * Validates name format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 2 and 80 characters
     * - Must contain only alphabets, spaces, hyphens, apostrophes, and periods
     * - Must not start or end with special characters
     * - Must not contain consecutive special characters
     * </p>
     *
     * @param name The name to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateName(String name) {
        // Check for null or empty
        if (name == null || name.trim().isEmpty()) {
            return new ValidationResult(false, "Name cannot be empty");
        }

        String trimmedName = name.trim();

        // Check length
        if (trimmedName.length() < 2) {
            return new ValidationResult(false, "Name must be at least 2 characters long");
        }
        if (trimmedName.length() > 80) {
            return new ValidationResult(false, "Name must not exceed 80 characters");
        }

        // Validate name format - alphabets, spaces, hyphens, apostrophes, periods
        // Allows: a-z, A-Z, space, hyphen, apostrophe, period
        String nameRegex = "^[a-zA-Z]+([a-zA-Z\\s'-.])*[a-zA-Z]+$";
        if (!Pattern.matches(nameRegex, trimmedName)) {
            return new ValidationResult(false, "Name must contain only alphabets and allowed special characters (space, hyphen, apostrophe, period)");
        }

        // Check for consecutive special characters
        if (trimmedName.matches(".*[\\s'.-]{2,}.*")) {
            return new ValidationResult(false, "Name cannot contain consecutive special characters");
        }

        return new ValidationResult(true, "Valid name");
    }

    /**
     * Validates address format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 3 and 500 characters
     * - Must contain only alphanumeric characters and allowed special characters
     * - Allowed special characters: space, comma, period, hyphen, apostrophe, forward slash, hash
     * </p>
     *
     * @param address The address to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateAddress(String address) {
        // Check for null or empty
        if (address == null || address.trim().isEmpty()) {
            return new ValidationResult(false, "Address cannot be empty");
        }

        String trimmedAddress = address.trim();

        // Check length
        if (trimmedAddress.length() < 3) {
            return new ValidationResult(false, "Address must be at least 3 characters long");
        }
        if (trimmedAddress.length() > 500) {
            return new ValidationResult(false, "Address must not exceed 500 characters");
        }

        // Validate address format - alphanumeric with allowed special characters
        // Allows: a-z, A-Z, 0-9, space, comma, period, hyphen, apostrophe, forward slash, hash, parentheses
        String addressRegex = "^[a-zA-Z0-9][a-zA-Z0-9\\s,.'-/#()]*[a-zA-Z0-9]$";
        if (!Pattern.matches(addressRegex, trimmedAddress)) {
            return new ValidationResult(false, "Address must contain only alphanumeric characters and allowed special characters");
        }

        return new ValidationResult(true, "Valid address");
    }

    /**
     * Validates city name format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 2 and 100 characters
     * - Must contain only alphabets, spaces, hyphens, and apostrophes
     * - Must not start or end with special characters
     * </p>
     *
     * @param city The city name to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateCity(String city) {
        // Check for null or empty
        if (city == null || city.trim().isEmpty()) {
            return new ValidationResult(false, "City cannot be empty");
        }

        String trimmedCity = city.trim();

        // Check length
        if (trimmedCity.length() < 2) {
            return new ValidationResult(false, "City must be at least 2 characters long");
        }
        if (trimmedCity.length() > 100) {
            return new ValidationResult(false, "City must not exceed 100 characters");
        }

        // Validate city format - alphabets, spaces, hyphens, apostrophes
        String cityRegex = "^[a-zA-Z][a-zA-Z()/'\\s-]*[a-zA-Z)]$";
        if (!Pattern.matches(cityRegex, trimmedCity)) {
            return new ValidationResult(false, "City must contain only alphabets and allowed special characters (space, hyphen, apostrophe)");
        }

        // Check for consecutive special characters
        if (trimmedCity.matches(".*[\\s'-]{2,}.*")) {
            return new ValidationResult(false, "City cannot contain consecutive special characters");
        }

        return new ValidationResult(true, "Valid city");
    }

    /**
     * Validates date of birth format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be in DD-MM-YYYY format
     * - Must be a valid date
     * - Day must be between 01-31
     * - Month must be between 01-12
     * - Year must be between 1900 and current year
     * - Cannot be a future date
     * </p>
     *
     * @param dateOfBirth The date of birth to validate (DD-MM-YYYY)
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateDateOfBirth(String dateOfBirth) {
        // Check for null or empty
        if (dateOfBirth == null || dateOfBirth.trim().isEmpty()) {
            return new ValidationResult(false, "Date of Birth cannot be empty");
        }

        String trimmedDOB = dateOfBirth.trim();

        // Check format DD-MM-YYYY (updated to current year)
        String dobRegex = "^(0[1-9]|[12][0-9]|3[01])-(0[1-9]|1[012])-(19[0-9]{2}|20[0-9]{2})$";
        if (!Pattern.matches(dobRegex, trimmedDOB)) {
            return new ValidationResult(false, "Date of Birth must be in DD-MM-YYYY format");
        }

        // Additional validation for valid date
        String[] parts = trimmedDOB.split("-");
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);

        // Check for valid day range based on month
        int[] daysInMonth = {31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        if (day > daysInMonth[month - 1]) {
            return new ValidationResult(false, "Invalid day for the given month");
        }

        // Check for leap year if February
        if (month == 2 && day == 29) {
            boolean isLeapYear = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
            if (!isLeapYear) {
                return new ValidationResult(false, "Invalid date: not a leap year");
            }
        }

        // Check if date is not in the future
        java.time.LocalDate dob = java.time.LocalDate.of(year, month, day);
        java.time.LocalDate today = java.time.LocalDate.now();

        if (dob.isAfter(today)) {
            return new ValidationResult(false, "Date of Birth cannot be a future date");
        }

        return new ValidationResult(true, "Valid date of birth");
    }

    /**
     * Validates date of birth and ensures person is at least 18 years old
     * <p>
     * Validation Rules:
     * - Must be a valid date
     * - Must not be in the future
     * - Person must be at least 18 years old
     * </p>
     *
     * @param dateOfBirth The date of birth to validate (DD-MM-YYYY)
     * @param minimumAge  The minimum age requirement (typically 18)
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateDateOfBirthWithAge(String dateOfBirth, int minimumAge) {
        // First validate basic date format
        ValidationResult basicValidation = validateDateOfBirth(dateOfBirth);
        if (!basicValidation.isValid()) {
            return basicValidation;
        }

        // Parse the date
        String[] parts = dateOfBirth.trim().split("-");
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);

        java.time.LocalDate dob = java.time.LocalDate.of(year, month, day);
        java.time.LocalDate today = java.time.LocalDate.now();

        // Calculate age
        int age = java.time.Period.between(dob, today).getYears();

        if (age < minimumAge) {
            return new ValidationResult(false, "You must be at least " + minimumAge + " years old to proceed");
        }

        return new ValidationResult(true, "Valid date of birth with age requirement met");
    }

    /**
     * Validates Sri Lankan NIC (National Identity Card) format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be either:
     *   1. Old format: 9 digits followed by 1 letter (V or X)
     *   2. New format: 12 digits
     * </p>
     *
     * @param nic The NIC to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateNIC(String nic) {
        // Check for null or empty
        if (nic == null || nic.trim().isEmpty()) {
            return new ValidationResult(false, "NIC cannot be empty");
        }

        String trimmedNIC = nic.trim().toUpperCase();

        // NIC pattern: either 9 digits + 1 letter OR 12 digits
        String nicRegex = "^(?:\\d{9}[A-Z]|\\d{12})$";
        if (!Pattern.matches(nicRegex, trimmedNIC)) {
            return new ValidationResult(false, "NIC must be either 9 digits followed by a letter or 12 digits");
        }

        return new ValidationResult(true, "Valid NIC");
    }

    /**
     * Validates passport number format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be 6-9 alphanumeric characters
     * - Can contain letters and numbers only
     * </p>
     *
     * @param passport The passport number to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validatePassport(String passport) {
        // Check for null or empty
        if (passport == null || passport.trim().isEmpty()) {
            return new ValidationResult(false, "Passport number cannot be empty");
        }

        String trimmedPassport = passport.trim().toUpperCase();

        // Check length
        if (trimmedPassport.length() < 6 || trimmedPassport.length() > 9) {
            return new ValidationResult(false, "Passport number must be 6-9 characters long");
        }

        // Passport pattern: 6-9 alphanumeric characters
        String passportRegex = "^[A-Z0-9]{6,9}$";
        if (!Pattern.matches(passportRegex, trimmedPassport)) {
            return new ValidationResult(false, "Passport number must contain only letters and numbers");
        }

        return new ValidationResult(true, "Valid passport number");
    }

    /**
     * Validates expiry date format and ensures it's at least a certain number of days in the future
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be in DD-MM-YYYY format
     * - Must be a valid date
     * - Must be at least the specified number of days in the future
     * </p>
     *
     * @param expiryDate          The expiry date to validate (DD-MM-YYYY)
     * @param minimumDaysFromToday Minimum days from today (e.g., 30)
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateExpiryDate(String expiryDate, int minimumDaysFromToday) {
        // Check for null or empty
        if (expiryDate == null || expiryDate.trim().isEmpty()) {
            return new ValidationResult(false, "Expiry Date cannot be empty");
        }

        String trimmedExpiry = expiryDate.trim();

        // Check format DD-MM-YYYY
        String expiryRegex = "^(0[1-9]|[12][0-9]|3[01])-(0[1-9]|1[012])-(19[0-9]{2}|20[0-9]{2}|21[0-9]{2})$";
        if (!Pattern.matches(expiryRegex, trimmedExpiry)) {
            return new ValidationResult(false, "Expiry Date must be in DD-MM-YYYY format");
        }

        // Parse the date
        String[] parts = trimmedExpiry.split("-");
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);

        // Check for valid day range based on month
        int[] daysInMonth = {31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        if (day > daysInMonth[month - 1]) {
            return new ValidationResult(false, "Invalid day for the given month");
        }

        // Check for leap year if February
        if (month == 2 && day == 29) {
            boolean isLeapYear = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
            if (!isLeapYear) {
                return new ValidationResult(false, "Invalid date: not a leap year");
            }
        }

        // Parse expiry date
        java.time.LocalDate expiry = java.time.LocalDate.of(year, month, day);
        java.time.LocalDate today = java.time.LocalDate.now();

        // Calculate minimum expiry date (today + minimumDaysFromToday)
        java.time.LocalDate minExpiryDate = today.plusDays(minimumDaysFromToday);

        if (expiry.isBefore(minExpiryDate)) {
            return new ValidationResult(false, "Expiry Date must be at least " + minimumDaysFromToday + " days from today");
        }

        return new ValidationResult(true, "Valid expiry date");
    }

    /**
     * Validates gender value
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be one of: Male, Female, Others
     * </p>
     *
     * @param gender The gender value to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateGender(String gender) {
        // Check for null or empty
        if (gender == null || gender.trim().isEmpty()) {
            return new ValidationResult(false, "Gender cannot be empty");
        }

        String trimmedGender = gender.trim();

        // Check if gender is one of the allowed values
        if (!trimmedGender.equals("Male") && !trimmedGender.equals("Female") && !trimmedGender.equals("Others")) {
            return new ValidationResult(false, "Gender must be Male, Female, or Others");
        }

        return new ValidationResult(true, "Valid gender");
    }

    /**
     * Sanitizes name by trimming and removing extra spaces
     *
     * @param name The name to sanitize
     * @return Sanitized name
     */
    public static String sanitizeName(String name) {
        if (name == null) {
            return "";
        }
        // Trim and replace multiple spaces with single space
        return name.trim().replaceAll("\\s+", " ");
    }

    /**
     * Sanitizes address by trimming and removing extra spaces
     *
     * @param address The address to sanitize
     * @return Sanitized address
     */
    public static String sanitizeAddress(String address) {
        if (address == null) {
            return "";
        }
        // Trim and replace multiple spaces with single space
        return address.trim().replaceAll("\\s+", " ");
    }

    /**
     * Sanitizes city name by trimming and removing extra spaces
     *
     * @param city The city to sanitize
     * @return Sanitized city
     */
    public static String sanitizeCity(String city) {
        if (city == null) {
            return "";
        }
        // Trim and replace multiple spaces with single space
        return city.trim().replaceAll("\\s+", " ");
    }

    /**
     * Validates video data (base64 encoded)
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be valid base64 format
     * - Must have data URI prefix for video (data:video/)
     * - Size must be within acceptable limits (max 50MB encoded)
     * </p>
     *
     * @param videoData The base64 encoded video data with data URI prefix
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateVideoData(String videoData) {
        // Check for null or empty
        if (videoData == null || videoData.trim().isEmpty()) {
            return new ValidationResult(false, "Video data cannot be empty");
        }

        String trimmedVideoData = videoData.trim();

        // Check if it has data URI prefix
        if (!trimmedVideoData.startsWith("data:video/")) {
            return new ValidationResult(false, "Invalid video data format");
        }

        // Check for base64 marker
        if (!trimmedVideoData.contains(";base64,")) {
            return new ValidationResult(false, "Video data must be base64 encoded");
        }

        // Extract base64 content
        String[] parts = trimmedVideoData.split(",", 2);
        if (parts.length != 2) {
            return new ValidationResult(false, "Invalid video data structure");
        }

        String base64Content = parts[1];

        // Validate base64 format - should contain only valid base64 characters
        String base64Regex = "^[A-Za-z0-9+/]*={0,2}$";
        if (!Pattern.matches(base64Regex, base64Content.replace("\n", "").replace("\r", ""))) {
            return new ValidationResult(false, "Invalid base64 encoding");
        }

        // Check size (base64 encoded, ~50MB limit = ~66.7MB base64)
        // Base64 increases size by ~33%, so 50MB video = ~66MB base64
        int maxSizeInBytes = 70 * 1024 * 1024; // 70MB to be safe
        if (trimmedVideoData.length() > maxSizeInBytes) {
            return new ValidationResult(false, "Video data exceeds maximum size limit");
        }

        // Minimum size check (should be at least 10KB for a valid video)
        int minSizeInBytes = 10 * 1024; // 10KB
        if (base64Content.length() < minSizeInBytes) {
            return new ValidationResult(false, "Video data is too small to be valid");
        }

        return new ValidationResult(true, "Valid video data");
    }

    /**
     * Validates video OTP code
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be in format: digit-digit-digit (e.g., 1-2-3)
     * - Each digit must be between 0-9
     * </p>
     *
     * @param videoOtp The video OTP code to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateVideoOtp(String videoOtp) {
        // Check for null or empty
        if (videoOtp == null || videoOtp.trim().isEmpty()) {
            return new ValidationResult(false, "Video OTP cannot be empty");
        }

        String trimmedOtp = videoOtp.trim();

        // Validate format: digit-digit-digit
        String videoOtpRegex = "^[0-9]-[0-9]-[0-9]$";
        if (!Pattern.matches(videoOtpRegex, trimmedOtp)) {
            return new ValidationResult(false, "Video OTP must be in format: digit-digit-digit (e.g., 1-2-3)");
        }

        return new ValidationResult(true, "Valid video OTP");
    }

    /**
     * Validates encrypted video code
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be alphanumeric string
     * - Must be reasonable length (16-256 characters)
     * </p>
     *
     * @param encVideoCode The encrypted video code to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateEncryptedVideoCode(String encVideoCode) {
        // Check for null or empty
        if (encVideoCode == null || encVideoCode.trim().isEmpty()) {
            return new ValidationResult(false, "Encrypted video code cannot be empty");
        }

        String trimmedCode = encVideoCode.trim();

        // Check length
        if (trimmedCode.length() < 16) {
            return new ValidationResult(false, "Encrypted video code is too short");
        }
        if (trimmedCode.length() > 512) {
            return new ValidationResult(false, "Encrypted video code is too long");
        }

        // Validate format - should be alphanumeric with possible special characters from encryption
        // Allow base64 characters and some special chars that might come from encryption
        String encCodeRegex = "^[A-Za-z0-9+/=_-]+$";
        if (!Pattern.matches(encCodeRegex, trimmedCode)) {
            return new ValidationResult(false, "Invalid encrypted video code format");
        }

        return new ValidationResult(true, "Valid encrypted video code");
    }

    /**
     * Validates video recording duration (in seconds)
     * <p>
     * Validation Rules:
     * - Must be a positive number
     * - Must be at least 3 seconds
     * - Must not exceed 10 seconds (based on the 5 second countdown in the code)
     * </p>
     *
     * @param durationInSeconds The video duration in seconds
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateVideoDuration(int durationInSeconds) {
        // Check minimum duration
        if (durationInSeconds < 3) {
            return new ValidationResult(false, "Video must be at least 3 seconds long");
        }

        // Check maximum duration (based on 5 second recording time)
        if (durationInSeconds > 10) {
            return new ValidationResult(false, "Video exceeds maximum duration of 10 seconds");
        }

        return new ValidationResult(true, "Valid video duration");
    }

    /**
     * Validates username format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 4 and 30 characters
     * - Must start with a letter
     * - Can contain only letters, numbers, underscores, and hyphens
     * - Cannot end with underscore or hyphen
     * - Cannot contain consecutive special characters
     * </p>
     *
     * @param username The username to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateUsername(String username) {
        // Check for null or empty
        if (username == null || username.trim().isEmpty()) {
            return new ValidationResult(false, "Username cannot be empty");
        }

        String trimmedUsername = username.trim();

        // Check length
        if (trimmedUsername.length() < 4) {
            return new ValidationResult(false, "Username must be at least 4 characters long");
        }
        if (trimmedUsername.length() > 30) {
            return new ValidationResult(false, "Username must not exceed 30 characters");
        }

//        // Check if starts with a letter
//        if (!Character.isLetter(trimmedUsername.charAt(0))) {
//            return new ValidationResult(false, "Username must start with a letter");
//        }

        // Validate format - letters, numbers, underscores, hyphens only
        // Must not end with special characters
        String usernameRegex = "^[a-zA-Z0-9][a-zA-Z0-9_-]*[a-zA-Z0-9]$";
        if (!Pattern.matches(usernameRegex, trimmedUsername)) {
            return new ValidationResult(false,
                    "Username can only contain letters, numbers, underscores, and hyphens, and cannot start or end with symbols");
        }

        // Check for consecutive special characters
        if (trimmedUsername.matches(".*[_-]{2,}.*")) {
            return new ValidationResult(false, "Username cannot contain consecutive special characters");
        }

        return new ValidationResult(true, "Valid username");
    }

    /**
     * Validates PIN format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be exactly 6 digits
     * - Must contain only numeric characters
     * - Cannot be all same digits (e.g., 111111, 000000)
     * - Cannot be sequential (e.g., 123456, 654321)
     * </p>
     *
     * @param pin The PIN to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validatePIN(String pin) {
        // Check for null or empty
        if (pin == null || pin.trim().isEmpty()) {
            return new ValidationResult(false, "PIN cannot be empty");
        }

        String trimmedPin = pin.trim();

        // Check if contains only digits
        if (!trimmedPin.matches("^[0-9]+$")) {
            return new ValidationResult(false, "PIN must contain only digits");
        }

        // Check length - must be exactly 6 digits
        if (trimmedPin.length() != 6) {
            return new ValidationResult(false, "PIN must be exactly 6 digits");
        }

        // Check for all same digits
        if (trimmedPin.matches("(.)\\1{5}")) {
            return new ValidationResult(false, "PIN cannot have all same digits");
        }

        // Check for sequential digits (ascending or descending)
        boolean isSequential = true;
        for (int i = 0; i < trimmedPin.length() - 1; i++) {
            if (Character.getNumericValue(trimmedPin.charAt(i + 1)) !=
                    Character.getNumericValue(trimmedPin.charAt(i)) + 1) {
                isSequential = false;
                break;
            }
        }
        if (isSequential) {
            return new ValidationResult(false, "PIN cannot be sequential");
        }

        // Check for reverse sequential digits
        isSequential = true;
        for (int i = 0; i < trimmedPin.length() - 1; i++) {
            if (Character.getNumericValue(trimmedPin.charAt(i + 1)) !=
                    Character.getNumericValue(trimmedPin.charAt(i)) - 1) {
                isSequential = false;
                break;
            }
        }
        if (isSequential) {
            return new ValidationResult(false, "PIN cannot be sequential");
        }

        return new ValidationResult(true, "Valid PIN");
    }

    /**
     * Validates that two PINs match
     * <p>
     * Validation Rules:
     * - Both PINs must not be null or empty
     * - Both PINs must match exactly
     * </p>
     *
     * @param pin        The original PIN
     * @param confirmPin The confirmation PIN
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validatePINMatch(String pin, String confirmPin) {
        // Check if both are provided
        if (pin == null || pin.trim().isEmpty()) {
            return new ValidationResult(false, "PIN cannot be empty");
        }
        if (confirmPin == null || confirmPin.trim().isEmpty()) {
            return new ValidationResult(false, "Confirm PIN cannot be empty");
        }

        // Check if they match
        if (!pin.equals(confirmPin)) {
            return new ValidationResult(false, "PINs do not match");
        }

        return new ValidationResult(true, "PINs match");
    }

    /**
     * Sanitizes username by trimming
     *
     * @param username The username to sanitize
     * @return Sanitized username
     */
    public static String sanitizeUsername(String username) {
        if (username == null) {
            return "";
        }
        return username.trim();
    }

    /**
     * Validates organization name format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 2 and 200 characters
     * - Must contain only alphanumeric characters and allowed special characters
     * - Allowed special characters: space, hyphen, apostrophe, period, comma, ampersand, parentheses
     * - Must not start or end with special characters
     * </p>
     *
     * @param orgName The organization name to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateOrganizationName(String orgName) {
        // Check for null or empty
        if (orgName == null || orgName.trim().isEmpty()) {
            return new ValidationResult(false, "Organization Name cannot be empty");
        }

        String trimmedOrgName = orgName.trim();

        // Check length
        if (trimmedOrgName.length() < 2) {
            return new ValidationResult(false, "Organization Name must be at least 2 characters long");
        }
        if (trimmedOrgName.length() > 200) {
            return new ValidationResult(false, "Organization Name must not exceed 200 characters");
        }

        // Validate organization name format - alphanumeric with allowed special characters
        // Allows: a-z, A-Z, 0-9, space, hyphen, apostrophe, period, comma, ampersand, parentheses
        String orgNameRegex = "^[a-zA-Z0-9]+([a-zA-Z0-9\\s'.,&()-])*[a-zA-Z0-9]+$";
        if (!Pattern.matches(orgNameRegex, trimmedOrgName)) {
            return new ValidationResult(false, "Organization Name must contain only alphanumeric characters and allowed special characters");
        }

        return new ValidationResult(true, "Valid organization name");
    }

    /**
     * Validates organization registration number format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 5 and 50 characters
     * - Must contain only alphanumeric characters and allowed special characters
     * - Allowed special characters: hyphen, forward slash, underscore
     * </p>
     *
     * @param regNo The organization registration number to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateOrganizationRegNo(String regNo) {
        // Check for null or empty
        if (regNo == null || regNo.trim().isEmpty()) {
            return new ValidationResult(false, "Organization Registration No cannot be empty");
        }

        String trimmedRegNo = regNo.trim();

        // Check length
        if (trimmedRegNo.length() < 5) {
            return new ValidationResult(false, "Organization Registration No must be at least 5 characters long");
        }
        if (trimmedRegNo.length() > 50) {
            return new ValidationResult(false, "Organization Registration No must not exceed 50 characters");
        }

        // Validate registration number format - alphanumeric with hyphens, slashes, underscores
        String regNoRegex = "^[a-zA-Z0-9][a-zA-Z0-9\\-/_]*[a-zA-Z0-9]$";
        if (!Pattern.matches(regNoRegex, trimmedRegNo)) {
            return new ValidationResult(false, "Organization Registration No must contain only alphanumeric characters, hyphens, slashes, and underscores");
        }

        return new ValidationResult(true, "Valid organization registration number");
    }

    /**
     * Validates Tax Identification Number (TIN) format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 8 and 20 characters
     * - Must contain only alphanumeric characters and hyphens
     * </p>
     *
     * @param tin The TIN to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateTIN(String tin) {
        // Check for null or empty
        if (tin == null || tin.trim().isEmpty()) {
            return new ValidationResult(false, "TIN cannot be empty");
        }

        String trimmedTin = tin.trim();

        // Check length
        if (trimmedTin.length() < 8) {
            return new ValidationResult(false, "TIN must be at least 8 characters long");
        }
        if (trimmedTin.length() > 20) {
            return new ValidationResult(false, "TIN must not exceed 20 characters");
        }

        // Validate TIN format - alphanumeric with hyphens
        String tinRegex = "^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]$";
        if (!Pattern.matches(tinRegex, trimmedTin)) {
            return new ValidationResult(false, "TIN must contain only alphanumeric characters and hyphens");
        }

        return new ValidationResult(true, "Valid TIN");
    }

    /**
     * Validates VAT number format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 8 and 20 characters
     * - Must contain only alphanumeric characters and hyphens
     * </p>
     *
     * @param vat The VAT number to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateVAT(String vat) {
        // Check for null or empty
        if (vat == null || vat.trim().isEmpty()) {
            return new ValidationResult(false, "VAT cannot be empty");
        }

        String trimmedVat = vat.trim();

        // Check length
        if (trimmedVat.length() < 8) {
            return new ValidationResult(false, "VAT must be at least 8 characters long");
        }
        if (trimmedVat.length() > 20) {
            return new ValidationResult(false, "VAT must not exceed 20 characters");
        }

        // Validate VAT format - alphanumeric with hyphens
        String vatRegex = "^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]$";
        if (!Pattern.matches(vatRegex, trimmedVat)) {
            return new ValidationResult(false, "VAT must contain only alphanumeric characters and hyphens");
        }

        return new ValidationResult(true, "Valid VAT");
    }

    /**
     * Validates BR (Business Registration) number format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 5 and 30 characters
     * - Must contain only alphanumeric characters and allowed special characters
     * - Allowed special characters: hyphen, forward slash
     * </p>
     *
     * @param brNumber The BR number to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateBRNumber(String brNumber) {
        // Check for null or empty
        if (brNumber == null || brNumber.trim().isEmpty()) {
            return new ValidationResult(false, "BR Number cannot be empty");
        }

        String trimmedBrNumber = brNumber.trim();

        // Check length
        if (trimmedBrNumber.length() < 5) {
            return new ValidationResult(false, "BR Number must be at least 5 characters long");
        }
        if (trimmedBrNumber.length() > 30) {
            return new ValidationResult(false, "BR Number must not exceed 30 characters");
        }

        // Validate BR number format - alphanumeric with hyphens and slashes
        String brNumberRegex = "^[a-zA-Z0-9][a-zA-Z0-9\\-/]*[a-zA-Z0-9]$";
        if (!Pattern.matches(brNumberRegex, trimmedBrNumber)) {
            return new ValidationResult(false, "BR Number must contain only alphanumeric characters, hyphens, and slashes");
        }

        return new ValidationResult(true, "Valid BR Number");
    }

    /**
     * Validates zip code/postal code format
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be between 4 and 10 characters
     * - Must contain only alphanumeric characters and hyphens
     * </p>
     *
     * @param zipCode The zip code to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateZipCode(String zipCode) {
        // Check for null or empty
        if (zipCode == null || zipCode.trim().isEmpty()) {
            return new ValidationResult(false, "Zip Code cannot be empty");
        }

        String trimmedZipCode = zipCode.trim();

        // Check length
        if (trimmedZipCode.length() < 4) {
            return new ValidationResult(false, "Zip Code must be at least 4 characters long");
        }
        if (trimmedZipCode.length() > 10) {
            return new ValidationResult(false, "Zip Code must not exceed 10 characters");
        }

        // Validate zip code format - alphanumeric with hyphens
        String zipCodeRegex = "^[a-zA-Z0-9][a-zA-Z0-9-]*[a-zA-Z0-9]$";
        if (!Pattern.matches(zipCodeRegex, trimmedZipCode)) {
            return new ValidationResult(false, "Zip Code must contain only alphanumeric characters and hyphens");
        }

        return new ValidationResult(true, "Valid Zip Code");
    }

    /**
     * Validates state/province selection
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must not be the default placeholder value
     * </p>
     *
     * @param state The state value to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateState(String state) {
        // Check for null or empty
        if (state == null || state.trim().isEmpty()) {
            return new ValidationResult(false, "Please select a State");
        }

        String trimmedState = state.trim();

        // Check if it's the default placeholder
        if (trimmedState.equals("") || trimmedState.equals("Select State")) {
            return new ValidationResult(false, "Please select a State");
        }

        return new ValidationResult(true, "Valid state");
    }

    /**
     * Sanitizes organization name by trimming and removing extra spaces
     *
     * @param orgName The organization name to sanitize
     * @return Sanitized organization name
     */
    public static String sanitizeOrganizationName(String orgName) {
        if (orgName == null) {
            return "";
        }
        return orgName.trim().replaceAll("\\s+", " ");
    }

    /**
     * Sanitizes alphanumeric input by trimming
     *
     * @param input The input to sanitize
     * @return Sanitized input
     */
    public static String sanitizeAlphanumeric(String input) {
        if (input == null) {
            return "";
        }
        return input.trim();
    }

    public static void validateBankKYCRequest(TrustedOrgKycEnrollReq requestData) throws ApiErrorProperties {
        if (requestData.getKycInfo().getAccountNumber() == null || requestData.getKycInfo().getAccountNumber().isBlank()) {
            throw new ApiErrorProperties("API-028");
        }

        if (requestData.getKycInfo().getBankCode() == null || requestData.getKycInfo().getBankCode().isBlank()) {
            throw new ApiErrorProperties("API-029");
        }

        if (requestData.getKycInfo().getOrgName() == null || requestData.getKycInfo().getOrgName().isBlank()) {
            throw new ApiErrorProperties("API-030");
        }

        TrustedOrgKycEnrollReq.KYCInfo kycInfo = requestData.getKycInfo();
        if (kycInfo == null) {
            throw new ApiErrorProperties("API-031");
        }

        if (kycInfo.getNic() == null || kycInfo.getNic().isBlank()) {
            throw new ApiErrorProperties("API-032");
        }

        if (kycInfo.getEmail() == null || kycInfo.getEmail().isBlank()) {
            throw new ApiErrorProperties("API-010");
        }

        if (kycInfo.getMobile() == null || kycInfo.getMobile().isBlank()) {
            throw new ApiErrorProperties("API-011");
        }

        if (kycInfo.getName() == null || kycInfo.getName().isBlank()) {
            throw new ApiErrorProperties("API-012");
        }

        if (kycInfo.getAddress() == null || kycInfo.getAddress().isBlank()) {
            throw new ApiErrorProperties("API-013");
        }

        if (kycInfo.getCountry() == null || kycInfo.getCountry().isBlank()) {
            throw new ApiErrorProperties("API-014");
        }

        if (kycInfo.getDateOfBirth() == null || kycInfo.getDateOfBirth().isBlank()) {
            throw new ApiErrorProperties("API-015");
        }

        if (kycInfo.getPostalCode() == null || kycInfo.getPostalCode().isBlank()) {
            throw new ApiErrorProperties("API-016");
        }

        if (kycInfo.getProvince() == null || kycInfo.getProvince().isBlank()) {
            throw new ApiErrorProperties("API-017");
        }

    }

    /**
     * Validates networth value
     * <p>
     * Validation Rules:
     * - Must not be null or empty
     * - Must be a valid numeric value
     * - Must be a positive number
     * - Must not exceed maximum allowed value (999,999,999,999.99)
     * </p>
     *
     * @param networth The networth value to validate
     * @return ValidationResult containing validation status and error message if invalid
     */
    public static ValidationResult validateNetworth(String networth) {
        // Check for null or empty
        if (networth == null || networth.trim().isEmpty()) {
            return new ValidationResult(false, "Networth value cannot be empty");
        }

        String cleanedNetworth = networth.trim();

        // Check if it's a valid number
        try {
            double value = Double.parseDouble(cleanedNetworth);

            // Check if negative
            if (value < 0) {
                return new ValidationResult(false, "Networth value must be a positive number");
            }

            // Check maximum allowed value (999,999,999,999.99)
            if (value > 999999999999.99) {
                return new ValidationResult(false, "Networth value exceeds maximum allowed limit");
            }

            // Check for excessive decimal places (max 2 decimal places)
            String valueStr = String.valueOf(value);
            if (valueStr.contains(".")) {
                String decimalPart = valueStr.substring(valueStr.indexOf('.') + 1);
                if (decimalPart.length() > 2) {
                    return new ValidationResult(false, "Networth value cannot have more than 2 decimal places");
                }
            }

            return new ValidationResult(true, "Valid networth");

        } catch (NumberFormatException e) {
            return new ValidationResult(false, "Networth value must be a valid number");
        }
    }
}
