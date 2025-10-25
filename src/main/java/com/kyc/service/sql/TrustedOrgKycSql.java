package com.kyc.service.sql;

import com.kyc.model.api.TrustedOrgKycEnrollReq;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class TrustedOrgKycSql {

    public static Map<String, Object> transactionRecordEntry(String transactionNumber, String clientCode, String createdIp) {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int vCount = 0;
                int vClientCount = 0;
                int vClientId = 0;
                int vTransactionId = 0;

                // Step 1: Check duplicate transaction
                String checkTxnSql = "SELECT COUNT(*) FROM transaction_details WHERE transaction_number = ?";
                try (PreparedStatement ps = conn.prepareStatement(checkTxnSql)) {
                    ps.setString(1, transactionNumber);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            vCount = rs.getInt(1);
                        }
                    }
                }
                if (vCount > 0) {
                    conn.rollback();
                    response.put("status", false);
                    response.put("message", "Duplicate transaction");
                    return response;
                }

                // Step 2: Verify client
                String checkClientSql = "SELECT id FROM client_details WHERE code = ?";
                try (PreparedStatement ps = conn.prepareStatement(checkClientSql)) {
                    ps.setString(1, clientCode);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            vClientCount = 1;
                            vClientId = rs.getInt("id");
                        }
                    }
                }
                if (vClientCount == 0) {
                    conn.rollback();
                    response.put("status", false);
                    response.put("message", "Invalid client");
                    return response;
                }

                // Step 3: Insert transaction
                String insertSql = """
                        INSERT INTO transaction_details (client_id, transaction_number, txn_status, created_date, created_ip)
                        VALUES (?, ?, 2, NOW(), ?)
                        """;
                try (PreparedStatement ps = conn.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, vClientId);
                    ps.setString(2, transactionNumber);
                    ps.setString(3, createdIp);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            vTransactionId = rs.getInt(1);
                        }
                    }
                }
                conn.commit();
                response.put("status", true);
                response.put("txnId", vTransactionId);
            } catch (SQLException e) {
                conn.rollback();
                response.put("status", false);
                response.put("message", e.getLocalizedMessage());
            }
        } catch (SQLException e) {
            response.put("status", false);
            response.put("message", "Connection error: " + e.getLocalizedMessage());
        }
        return response;
    }

    public static void insertTxnConfig(TrustedOrgKycEnrollReq trustedOrgKycEnrollReq, int txnId, String ip) throws SQLException {
        int configId = -1;
        String query = """
                INSERT INTO transaction_config (
                txn_id, workflow_id, name, email_id, 
                isd_number, mobile_number, dob, gender, redirect_url, callback_url, 
                left_logo_template_id, right_logo_template_id, created_ip, pan, photo, org_name, user_name,
                created_date, modified_date
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, txnId);
            stmt.setInt(2, 0);
            stmt.setString(3, "");
            stmt.setString(4, trustedOrgKycEnrollReq.getKycInfo().getEmail());
            stmt.setString(5, "+94");
            stmt.setString(6, trustedOrgKycEnrollReq.getKycInfo().getMobile());
            stmt.setString(7, "");
            stmt.setString(8, "");
            stmt.setString(9, "");
            stmt.setString(10, "");
            stmt.setString(11, "");
            stmt.setString(12, "");
            stmt.setString(13, ip);
            stmt.setString(14, "");
            stmt.setString(15,"");
            stmt.setString(16, trustedOrgKycEnrollReq.getKycInfo().getName());
            stmt.setString(17, trustedOrgKycEnrollReq.getKycInfo().getUsername());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    configId = rs.getInt(1);
                }
            }
        }
    }

    public static String getCertPathByOrgId(int orgId) {
        String certPath = null;
        String sql = "SELECT cert_path FROM trusted_org_details WHERE org_id = ?";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orgId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    certPath = rs.getString("cert_path");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return certPath;
    }

    public static int usernameCountByMobile(String mobile) throws SQLException {
        String sql = "SELECT COUNT(*) AS cnt FROM subscriber_master WHERE mobile = ?";
        int count = 0;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mobile);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt("cnt");
                }
            }
        } catch (SQLException e) {
            throw e; // you can log or rethrow
        }

        return count;
    }


}
