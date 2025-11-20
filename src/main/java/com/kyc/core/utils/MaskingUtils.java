package com.kyc.core.utils;

/**
 * Utility class for masking sensitive data like PAN and NIC numbers
 * to prevent exposure in logs, API responses, and UI displays.
 */
public class MaskingUtils {

    private MaskingUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Mask PAN (Permanent Account Number) - Shows first 6 and last 4 characters
     * Example: ABCDE1234F -> ABCDE****4F
     *
     * @param pan The PAN number to mask
     * @return Masked PAN string
     */
    public static String maskPAN(String pan) {
        if (pan == null || pan.trim().isEmpty()) {
            return pan;
        }

        pan = pan.trim();
        int length = pan.length();

        // If PAN is too short to mask meaningfully, mask middle portion
        if (length < 10) {
            if (length <= 4) {
                return "****";
            }
            int visibleChars = length / 3;
            return pan.substring(0, visibleChars) + "****" + pan.substring(length - visibleChars);
        }

        // Standard PAN masking: Show first 6 and last 4 characters
        return pan.substring(0, 6) + "****" + pan.substring(length - 4);
    }

    /**
     * Mask NIC (National Identity Card) number - Shows first 4 and last 2 characters
     * Example: 199012345678 -> 1990****78
     * Example: 199012345678V -> 1990****8V
     *
     * @param nic The NIC number to mask
     * @return Masked NIC string
     */
    public static String maskNIC(String nic) {
        if (nic == null || nic.trim().isEmpty()) {
            return nic;
        }

        nic = nic.trim();
        int length = nic.length();

        // If NIC is too short to mask meaningfully
        if (length < 6) {
            return "****";
        }

        // Standard NIC masking: Show first 4 and last 2 characters
        return nic.substring(0, 4) + "****" + nic.substring(length - 2);
    }

    /**
     * Mask email address - Shows first 3 characters and domain
     * Example: johndoe@example.com -> joh*****@example.com
     *
     * @param email The email address to mask
     * @return Masked email string
     */
    public static String maskEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return email;
        }

        email = email.trim();
        int atIndex = email.indexOf('@');

        if (atIndex <= 0) {
            return "****";
        }

        String localPart = email.substring(0, atIndex);
        String domain = email.substring(atIndex);

        if (localPart.length() <= 3) {
            return localPart.charAt(0) + "****" + domain;
        }

        return localPart.substring(0, 3) + "*****" + domain;
    }

    /**
     * Mask mobile number - Shows first 3 and last 2 digits
     * Example: +94771234567 -> +947*****67
     * Example: 0771234567 -> 077*****67
     *
     * @param mobile The mobile number to mask
     * @return Masked mobile string
     */
    public static String maskMobile(String mobile) {
        if (mobile == null || mobile.trim().isEmpty()) {
            return mobile;
        }

        mobile = mobile.trim();
        int length = mobile.length();

        if (length < 6) {
            return "****";
        }

        // Preserve country code prefix if present
        int prefixEnd = mobile.startsWith("+") ? 4 : 3;

        if (length <= prefixEnd + 2) {
            return mobile.substring(0, prefixEnd) + "****";
        }

        return mobile.substring(0, prefixEnd) + "*****" + mobile.substring(length - 2);
    }

    /**
     * Mask passport number - Shows first 2 and last 2 characters
     * Example: N1234567 -> N1****67
     *
     * @param passport The passport number to mask
     * @return Masked passport string
     */
    public static String maskPassport(String passport) {
        if (passport == null || passport.trim().isEmpty()) {
            return passport;
        }

        passport = passport.trim();
        int length = passport.length();

        if (length < 4) {
            return "****";
        }

        return passport.substring(0, 2) + "****" + passport.substring(length - 2);
    }

    /**
     * Mask credit/debit card number - Shows first 4 and last 4 digits
     * Example: 1234567890123456 -> 1234 **** **** 3456
     *
     * @param cardNumber The card number to mask
     * @return Masked card number string
     */
    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.trim().isEmpty()) {
            return cardNumber;
        }

        // Remove spaces and dashes
        cardNumber = cardNumber.replaceAll("[\\s-]", "");
        int length = cardNumber.length();

        if (length < 8) {
            return "****";
        }

        String first4 = cardNumber.substring(0, 4);
        String last4 = cardNumber.substring(length - 4);

        return first4 + " **** **** " + last4;
    }

    /**
     * Generic masking method - Shows first n and last m characters
     *
     * @param data The data to mask
     * @param showFirst Number of characters to show at the start
     * @param showLast Number of characters to show at the end
     * @return Masked string
     */
    public static String mask(String data, int showFirst, int showLast) {
        if (data == null || data.trim().isEmpty()) {
            return data;
        }

        data = data.trim();
        int length = data.length();

        if (length < (showFirst + showLast)) {
            return "****";
        }

        return data.substring(0, showFirst) + "****" + data.substring(length - showLast);
    }
}
