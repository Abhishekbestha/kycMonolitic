package com.kyc.service.sql;

import com.kyc.core.config.AppProperties;
import com.kyc.core.utils.CommonUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class OtpServicesSql {

    /**
     * Unified block check
     */
    public static String isBlockedResendOtps(int txnId, String contactValue, String verificationType) {

        int MAX_RESEND = CommonUtils.safeParseInt(AppProperties.masProps().getMAX_OTP_RESEND());
        int BLOCK_WINDOW_MINUTES = CommonUtils.safeParseInt(AppProperties.masProps().getOTP_BLOCK_WINDOW_MINUTES());
        int resendCount = getResendCount(txnId, contactValue, verificationType);
        if (resendCount >= MAX_RESEND) {
            return "You have exceeded the maximum OTP resend attempts. Please try again after " + BLOCK_WINDOW_MINUTES + " minutes.";
        }
        return null;
    }

    public static String isBlockedFailedAttempts(int txnId, String contactValue, String verificationType) {

        int MAX_WRONG_ATTEMPTS = CommonUtils.safeParseInt(AppProperties.masProps().getMAX_OTP_WRONG_ATTEMPTS());
        int BLOCK_WINDOW_MINUTES = CommonUtils.safeParseInt(AppProperties.masProps().getOTP_BLOCK_WINDOW_MINUTES());
        int failedAttempts = getFailedAttempts(txnId, contactValue, verificationType);
        if (failedAttempts >= MAX_WRONG_ATTEMPTS) {
            return "Too many wrong OTP attempts. Please try again after " + BLOCK_WINDOW_MINUTES + " minutes.";
        }
        return null;
    }

    private static int getResendCount(int txnId, String contactValue, String verificationType) {
        int BLOCK_WINDOW_MINUTES = CommonUtils.safeParseInt(AppProperties.masProps().getOTP_BLOCK_WINDOW_MINUTES());
        String query = "SELECT COUNT(*) FROM otp_details " +
                "WHERE txn_id = ? AND contact_value = ? AND verification_type = ? " +
                "AND createddate >= NOW() - INTERVAL " + BLOCK_WINDOW_MINUTES + " MINUTE";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, txnId);
            ps.setString(2, contactValue);
            ps.setString(3, verificationType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return 0;
    }

    private static int getFailedAttempts(int txnId, String contactValue, String verificationType) {
        int BLOCK_WINDOW_MINUTES = CommonUtils.safeParseInt(AppProperties.masProps().getOTP_BLOCK_WINDOW_MINUTES());
        String query = "SELECT COUNT(*) FROM otp_attempts " +
                "WHERE txn_id = ? AND contact_value = ? AND verification_type = ? " +
                "AND success = 0 AND attempt_time >= NOW() - INTERVAL " + BLOCK_WINDOW_MINUTES + " MINUTE";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, txnId);
            ps.setString(2, contactValue);
            ps.setString(3, verificationType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return 0;
    }

    public static void insertOtpDetails(int txnId, String contactValue, String verificationType,
                                        String otpValue, int isUsed, String expiresAt,
                                        String ipAddress) {
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {

            // Invalidate all previous OTPs for this transaction and contact before inserting new OTP
            // This ensures only the latest OTP is valid when resend is used
            String invalidateQuery = "UPDATE otp_details SET is_used = 1 " +
                    "WHERE txn_id = ? AND contact_value = ? AND verification_type = ? AND is_used = 0";
            try (PreparedStatement invalidatePs = conn.prepareStatement(invalidateQuery)) {
                invalidatePs.setInt(1, txnId);
                invalidatePs.setString(2, contactValue);
                invalidatePs.setString(3, verificationType);
                invalidatePs.executeUpdate();
            }

            // Insert the new OTP
            String insertQuery = "INSERT INTO otp_details (txn_id, contact_value, verification_type, otp_value, " +
                    "is_used, expires_at, ip_address) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertPs = conn.prepareStatement(insertQuery)) {
                insertPs.setInt(1, txnId);
                insertPs.setString(2, contactValue);
                insertPs.setString(3, verificationType);
                insertPs.setString(4, otpValue);
                insertPs.setInt(5, isUsed);
                insertPs.setString(6, expiresAt);
                insertPs.setString(7, ipAddress);
                insertPs.executeUpdate();
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    public static Map<String, Object> fetchOtpDetails(int txnId, String verificationType, String otpValue) {
        String query = "SELECT * FROM otp_details WHERE txn_id = ? AND verification_type = ? AND otp_value = ? AND is_used = 0 AND STR_TO_DATE(expires_at, '%d-%b-%Y %h:%i:%s %p') > NOW()\n" +
                "ORDER BY createddate DESC\n" +
                "LIMIT 1;";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, txnId);
            ps.setString(2, verificationType);
            ps.setString(3, otpValue);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> otpDetails = new HashMap<>();
                    otpDetails.put("id", rs.getInt("id"));
                    otpDetails.put("txn_id", rs.getInt("txn_id"));
                    otpDetails.put("contact_value", rs.getString("contact_value"));
                    otpDetails.put("verification_type", rs.getString("verification_type"));
                    otpDetails.put("otp_value", rs.getString("otp_value"));
                    otpDetails.put("is_used", rs.getInt("is_used"));
                    otpDetails.put("expires_at", rs.getString("expires_at"));
                    otpDetails.put("ip_address", rs.getString("ip_address"));
                    otpDetails.put("createddate", rs.getTimestamp("createddate"));
                    return otpDetails;
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return null;
    }

    public static void updateOtpIsUsed(int txnId, String validatedtime, boolean isUsed) {
        String query = "UPDATE otp_details SET is_used = ?, validated_time = ? WHERE txn_id = ?";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, isUsed ? 1 : 0);
            ps.setString(2, validatedtime);
            ps.setInt(3, txnId);

            ps.executeUpdate();
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    public static void insertOtpAttempt(int txnId, String contactValue, String verificationType,
                                        String otpValue, int success, String ipAddress) {
        String query = "INSERT INTO otp_attempts (txn_id, contact_value, verification_type, otp_value, " +
                "success, ip_address, attempt_time) VALUES (?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, txnId);
            ps.setString(2, contactValue);
            ps.setString(3, verificationType);
            ps.setString(4, otpValue);
            ps.setInt(5, success);
            ps.setString(6, ipAddress);
            ps.executeUpdate();
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    // ==================== Transaction Number Based Methods (for API_AUTH) ====================

    /**
     * Check if blocked for OTP resend throttling using transaction number
     * Prevents users from continuously requesting OTP resends
     */
    public static String isBlockedResendOtpsByTxnNumber(String transactionNumber, String contactValue, String verificationType) {
        int MAX_RESEND = CommonUtils.safeParseInt(AppProperties.masProps().getMAX_OTP_RESEND());
        int BLOCK_WINDOW_MINUTES = CommonUtils.safeParseInt(AppProperties.masProps().getOTP_BLOCK_WINDOW_MINUTES());
        int resendCount = getResendCountByTxnNumber(transactionNumber, contactValue, verificationType);
        if (resendCount >= MAX_RESEND) {
            return "You have exceeded the maximum OTP resend attempts. Please try again after " + BLOCK_WINDOW_MINUTES + " minutes.";
        }
        return null;
    }

    /**
     * Check if OTP resend is allowed based on time throttling
     * Prevents rapid-fire OTP requests by enforcing a minimum wait time between resends
     * @param transactionNumber Transaction number
     * @param contactValue Contact (mobile/email)
     * @param verificationType Type of verification (API_AUTH, etc.)
     * @param minWaitSeconds Minimum seconds to wait between OTP resends (e.g., 60 seconds)
     * @return Error message if resend not allowed, null if allowed
     */
    public static String canResendOtpByTxnNumber(String transactionNumber, String contactValue, String verificationType, int minWaitSeconds) {
        String query = "SELECT TIMESTAMPDIFF(SECOND, createddate, NOW()) as seconds_elapsed " +
                "FROM api_otp_details " +
                "WHERE transaction_number = ? AND contact_value = ? AND verification_type = ? " +
                "ORDER BY createddate DESC LIMIT 1";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, transactionNumber);
            ps.setString(2, contactValue);
            ps.setString(3, verificationType);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int secondsElapsed = rs.getInt("seconds_elapsed");
                    if (secondsElapsed < minWaitSeconds) {
                        int remainingSeconds = minWaitSeconds - secondsElapsed;
                        return "Please wait " + remainingSeconds + " seconds before requesting another OTP.";
                    }
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return null; // Resend allowed
    }

    /**
     * Get resend count by transaction number
     */
    private static int getResendCountByTxnNumber(String transactionNumber, String contactValue, String verificationType) {
        int BLOCK_WINDOW_MINUTES = CommonUtils.safeParseInt(AppProperties.masProps().getOTP_BLOCK_WINDOW_MINUTES());
        String query = "SELECT COUNT(*) FROM api_otp_details " +
                "WHERE transaction_number = ? AND contact_value = ? AND verification_type = ? " +
                "AND createddate >= NOW() - INTERVAL " + BLOCK_WINDOW_MINUTES + " MINUTE";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, transactionNumber);
            ps.setString(2, contactValue);
            ps.setString(3, verificationType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return 0;
    }

    /**
     * Check if blocked for failed OTP attempts using transaction number
     */
    public static String isBlockedFailedAttemptsByTxnNumber(String transactionNumber, String contactValue, String verificationType) {
        int MAX_WRONG_ATTEMPTS = CommonUtils.safeParseInt(AppProperties.masProps().getMAX_OTP_WRONG_ATTEMPTS());
        int BLOCK_WINDOW_MINUTES = CommonUtils.safeParseInt(AppProperties.masProps().getOTP_BLOCK_WINDOW_MINUTES());
        int failedAttempts = getFailedAttemptsByTxnNumber(transactionNumber, contactValue, verificationType);
        if (failedAttempts >= MAX_WRONG_ATTEMPTS) {
            return "Too many wrong OTP attempts. Please try again after " + BLOCK_WINDOW_MINUTES + " minutes.";
        }
        return null;
    }

    /**
     * Get failed attempts count by transaction number
     */
    private static int getFailedAttemptsByTxnNumber(String transactionNumber, String contactValue, String verificationType) {
        int BLOCK_WINDOW_MINUTES = CommonUtils.safeParseInt(AppProperties.masProps().getOTP_BLOCK_WINDOW_MINUTES());
        String query = "SELECT COUNT(*) FROM api_otp_attempts " +
                "WHERE transaction_number = ? AND contact_value = ? AND verification_type = ? " +
                "AND success = 0 AND attempt_time >= NOW() - INTERVAL " + BLOCK_WINDOW_MINUTES + " MINUTE";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, transactionNumber);
            ps.setString(2, contactValue);
            ps.setString(3, verificationType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return 0;
    }

    /**
     * Insert OTP details using transaction number
     */
    public static void insertOtpDetailsByTxnNumber(String transactionNumber, String contactValue, String verificationType,
                                                    String otpValue, int isUsed, String expiresAt, String ipAddress) {
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {
            // Invalidate all previous OTPs for this transaction and contact
            String invalidateQuery = "UPDATE api_otp_details SET is_used = 1 " +
                    "WHERE transaction_number = ? AND contact_value = ? AND verification_type = ? AND is_used = 0";
            try (PreparedStatement invalidatePs = conn.prepareStatement(invalidateQuery)) {
                invalidatePs.setString(1, transactionNumber);
                invalidatePs.setString(2, contactValue);
                invalidatePs.setString(3, verificationType);
                invalidatePs.executeUpdate();
            }

            // Insert the new OTP
            String insertQuery = "INSERT INTO api_otp_details (transaction_number, contact_value, verification_type, otp_value, " +
                    "is_used, expires_at, ip_address) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertPs = conn.prepareStatement(insertQuery)) {
                insertPs.setString(1, transactionNumber);
                insertPs.setString(2, contactValue);
                insertPs.setString(3, verificationType);
                insertPs.setString(4, otpValue);
                insertPs.setInt(5, isUsed);
                insertPs.setString(6, expiresAt);
                insertPs.setString(7, ipAddress);
                insertPs.executeUpdate();
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    /**
     * Fetch OTP details using transaction number
     */
    public static Map<String, Object> fetchOtpDetailsByTxnNumber(String transactionNumber, String verificationType, String otpValue) {
        String query = "SELECT * FROM api_otp_details WHERE transaction_number = ? AND verification_type = ? AND otp_value = ? " +
                "AND is_used = 0 AND STR_TO_DATE(expires_at, '%d-%b-%Y %h:%i:%s %p') > NOW() " +
                "ORDER BY createddate DESC LIMIT 1";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, transactionNumber);
            ps.setString(2, verificationType);
            ps.setString(3, otpValue);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> otpDetails = new HashMap<>();
                    otpDetails.put("id", rs.getInt("id"));
                    otpDetails.put("transaction_number", rs.getString("transaction_number"));
                    otpDetails.put("contact_value", rs.getString("contact_value"));
                    otpDetails.put("verification_type", rs.getString("verification_type"));
                    otpDetails.put("otp_value", rs.getString("otp_value"));
                    otpDetails.put("is_used", rs.getInt("is_used"));
                    otpDetails.put("expires_at", rs.getString("expires_at"));
                    otpDetails.put("ip_address", rs.getString("ip_address"));
                    otpDetails.put("createddate", rs.getTimestamp("createddate"));
                    return otpDetails;
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return null;
    }

    /**
     * Update OTP as used using transaction number
     */
    public static void updateOtpIsUsedByTxnNumber(String transactionNumber, String validatedtime, boolean isUsed) {
        String query = "UPDATE api_otp_details SET is_used = ?, validated_time = ? WHERE transaction_number = ? AND is_used = 0";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, isUsed ? 1 : 0);
            ps.setString(2, validatedtime);
            ps.setString(3, transactionNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    /**
     * Insert OTP attempt using transaction number
     */
    public static void insertOtpAttemptByTxnNumber(String transactionNumber, String contactValue, String verificationType,
                                                    String otpValue, int success, String ipAddress) {
        String query = "INSERT INTO api_otp_attempts (transaction_number, contact_value, verification_type, otp_value, " +
                "success, ip_address, attempt_time) VALUES (?, ?, ?, ?, ?, ?, NOW())";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, transactionNumber);
            ps.setString(2, contactValue);
            ps.setString(3, verificationType);
            ps.setString(4, otpValue);
            ps.setInt(5, success);
            ps.setString(6, ipAddress);
            ps.executeUpdate();
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    /**
     * Clear/invalidate all OTP records for a transaction after successful validation
     * This resets the resend counter by marking all OTPs as used
     */
    public static void clearOtpRecordsAfterValidation(String transactionNumber, String contactValue, String verificationType) {
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {
            // Mark all OTPs as used for this transaction
            String updateQuery = "UPDATE api_otp_details SET is_used = 1 " +
                    "WHERE transaction_number = ? AND contact_value = ? AND verification_type = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateQuery)) {
                ps.setString(1, transactionNumber);
                ps.setString(2, contactValue);
                ps.setString(3, verificationType);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

}