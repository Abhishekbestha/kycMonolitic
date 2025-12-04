package com.kyc.service.sql;

import com.kyc.core.utils.CommonUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class ApiAuthSessionSql {

    /**
     * Create a new authentication session
     */
    public static void createAuthSession(String transactionNumber, int kycId, String username,
                                        String mobileNumber, String email, String applicationNo,
                                        int userType, int userRole, int orgId, String ipAddress) {
        String query = """
                INSERT INTO api_auth_sessions
                (transaction_number, kyc_id, username, mobile_number, email, application_no,
                 user_type, user_role, org_id, session_status, ip_address, expires_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'OTP_PENDING', ?, ?)
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            // Calculate expiry time (10 minutes from now)
            Timestamp expiresAt = Timestamp.valueOf(LocalDateTime.now().plusMinutes(10));

            ps.setString(1, transactionNumber);
            ps.setInt(2, kycId);
            ps.setString(3, username);
            ps.setString(4, mobileNumber);
            ps.setString(5, email);
            ps.setString(6, applicationNo);
            ps.setInt(7, userType);
            ps.setInt(8, userRole);
            ps.setInt(9, orgId);
            ps.setString(10, ipAddress);
            ps.setTimestamp(11, expiresAt);

            ps.executeUpdate();
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    /**
     * Get authentication session by transaction number
     */
    public static Map<String, Object> getAuthSessionByTxnNumber(String transactionNumber) {
        String query = """
                SELECT id, transaction_number, kyc_id, username, mobile_number, email,
                       application_no, user_type, user_role, org_id, session_status, ip_address,
                       created_at, expires_at, validated_at
                FROM api_auth_sessions
                WHERE transaction_number = ?
                ORDER BY created_at DESC
                LIMIT 1
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, transactionNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> session = new HashMap<>();
                    session.put("id", rs.getInt("id"));
                    session.put("transaction_number", rs.getString("transaction_number"));
                    session.put("kyc_id", rs.getInt("kyc_id"));
                    session.put("username", rs.getString("username"));
                    session.put("mobile_number", rs.getString("mobile_number"));
                    session.put("email", rs.getString("email"));
                    session.put("application_no", rs.getString("application_no"));
                    session.put("user_type", rs.getInt("user_type"));
                    session.put("user_role", rs.getInt("user_role"));
                    session.put("org_id", rs.getInt("org_id"));
                    session.put("session_status", rs.getString("session_status"));
                    session.put("ip_address", rs.getString("ip_address"));
                    session.put("created_at", rs.getTimestamp("created_at"));
                    session.put("expires_at", rs.getTimestamp("expires_at"));
                    session.put("validated_at", rs.getTimestamp("validated_at"));
                    return session;
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return null;
    }

    /**
     * Check if session has expired
     */
    public static boolean isSessionExpired(String transactionNumber) {
        String query = """
                SELECT CASE
                    WHEN expires_at > NOW() THEN 0
                    ELSE 1
                END AS is_expired
                FROM api_auth_sessions
                WHERE transaction_number = ?
                ORDER BY created_at DESC
                LIMIT 1
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, transactionNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("is_expired") == 1;
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        // If session not found, consider it expired
        return true;
    }

    /**
     * Mark session as validated after successful OTP verification
     */
    public static void markSessionValidated(String transactionNumber) {
        String query = """
                UPDATE api_auth_sessions
                SET session_status = 'OTP_VALIDATED', validated_at = NOW()
                WHERE transaction_number = ?
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, transactionNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    /**
     * Check if transaction number has been utilized (OTP validated) for a specific username
     * @param transactionNumber Transaction number to check
     * @param username Username to check
     * @return true if transaction has been validated for this username, false otherwise
     */
    public static boolean isTransactionUtilized(String transactionNumber, String username) {
        String query = """
                SELECT COUNT(*) as count
                FROM api_auth_sessions
                WHERE transaction_number = ? AND username = ? AND session_status = 'OTP_VALIDATED'
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, transactionNumber);
            ps.setString(2, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return false;
    }

    /**
     * Get transaction ID from transaction number
     */
    public static int getTransactionIdFromTxnNumber(String transactionNumber) {
        String query = " SELECT id FROM transaction_details WHERE transaction_number = ? ";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, transactionNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return -1;
    }
}
