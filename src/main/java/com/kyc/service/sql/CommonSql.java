package com.kyc.service.sql;

import com.kyc.model.telcomm.SmsDetailsResponse;
import com.kyc.core.utils.CommonUtils;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class CommonSql {

    public static String getKycJson(int kycID) {
        String query = """
                SELECT kyc_info FROM subscriber_kyc_details WHERE kyc_id = ?;
                """;
        try (Connection conn1 = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement pstmt = conn1.prepareStatement(query)) {
            pstmt.setInt(1, kycID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("kyc_info");
                }
            }
        } catch (SQLException e) {
            return null;
        }
        return null;
    }

    public static void setKycJson(int kycID, String kycJson) {
        String query = """
                UPDATE subscriber_kyc_details SET kyc_info = ? WHERE kyc_id = ?;
                """;
        try (Connection conn1 = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement pstmt = conn1.prepareStatement(query)) {
            pstmt.setString(1, kycJson);
            pstmt.setInt(2, kycID);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected == 0) {
                System.out.println("No rows updated. Check KYCID.");
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    public static Map<String, Object> fetchTxnConfig(Long transactionId) {
        Map<String, Object> response = new HashMap<>();
        String query = "SELECT * FROM transaction_config where txn_id = ?";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             CallableStatement cstmt = conn.prepareCall(query)) {
            cstmt.setLong(1, transactionId);
            try (ResultSet rs = cstmt.executeQuery()) {
                if (rs.next()) {
                    response.put("txn_id", rs.getInt("txn_id"));
                    response.put("workflow_id", rs.getInt("workflow_id"));
                    response.put("country_id", rs.getString("country_id"));
                    response.put("document", rs.getString("document"));
                    response.put("name", rs.getString("name"));
                    response.put("email_id", rs.getString("email_id"));
                    response.put("isd_number", rs.getString("isd_number"));
                    response.put("mobile_number", rs.getString("mobile_number"));
                    response.put("dob", rs.getString("dob"));
                    response.put("gender", rs.getString("gender"));
                    response.put("redirect_url", rs.getString("redirect_url"));
                    response.put("callback_url", rs.getString("callback_url"));
                    response.put("left_logo_template_id", rs.getString("left_logo_template_id"));
                    response.put("right_logo_template_id", rs.getString("right_logo_template_id"));
                    response.put("pan", rs.getString("pan"));
                    response.put("photo", rs.getString("photo"));
                    response.put("block_id", rs.getString("block_id"));
                    response.put("org_name", rs.getString("org_name"));
                    response.put("user_name", rs.getString("user_name"));
                    response.put("mobile_validation_required", rs.getBoolean("mobile_validation_required"));
                    response.put("email_validation_required", rs.getBoolean("email_validation_required"));
                    response.put("status", true);
                } else {
                    response.put("status", false);
                    response.put("Error", "No data found for the given transaction ID");
                }
            }
        } catch (SQLException e) {
            response.put("status", false);
            response.put("Error", "Database error: " + e.getMessage());
        }
        return response;
    }

    public static Map<String, Object> fetchWorkFlowConfigData(int workflowId) {
        Map<String, Object> response = new HashMap<>();
        String query = "SELECT * FROM workflow_config WHERE id = ?";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, workflowId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    response.put("approval_type", rs.getInt("approval_type"));
                    response.put("left_logo_default", rs.getString("left_logo_default"));
                    response.put("right_logo_default", rs.getString("right_logo_default"));
                    response.put("is_liveness", rs.getInt("is_liveness"));
                    response.put("consent_check_pdf", rs.getString("consent_check_pdf"));
                    response.put("status", true);
                } else {
                    response.put("status", false);
                    response.put("Error", "No data found for the given workflow ID");
                }
            }
        } catch (SQLException e) {
            response.put("status", false);
            response.put("Error", "Database error: " + e.getMessage());
        }
        return response;
    }

    public static Map<String, Object> getClientDetails(String clientCode) {
        Map<String, Object> result = new HashMap<>();
        String query = "SELECT * FROM client_details WHERE code = ?";
        try (
                Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
                CallableStatement stmt = conn.prepareCall(query)
        ) {
            stmt.setString(1, clientCode);
            boolean hasResult = stmt.execute();
            if (hasResult) {
                ResultSet rs = stmt.getResultSet();
                if (rs.next()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnLabel(i);
                        Object columnValue = rs.getObject(i);
                        result.put(columnName, columnValue);
                    }
                }
            }
        } catch (SQLException e) {
            result.put("error", "DB error: " + e.getMessage());
        }
        return result;
    }

    public static Map<String, Object> fetchSubscriber(String txnNumber) {
        Map<String, Object> result = new HashMap<>();
        Connection conn = null;
        CallableStatement stmt = null;
        ResultSet rs = null;
        String query = """
                SELECT
                        td.id AS txn_id,
                        sm.subscriber_id AS subscriber_id,
                        sk.kyc_id AS kyc_id,
                        sm.name AS name,
                        sm.email AS email,
                        sm.mobile AS mobile
                    FROM transaction_details td
                    LEFT JOIN subscriber_master sm ON td.id = sm.txn_id
                    LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                    WHERE td.transaction_number = ?
                    LIMIT 1;
                """;
        try {
            conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
            stmt = conn.prepareCall(query);
            stmt.setString(1, txnNumber);
            rs = stmt.executeQuery();
            if (rs.next()) {
                result.put("txnId", rs.getInt("txn_id"));
                result.put("subscriberId", rs.getObject("subscriber_id"));
                result.put("kycId", rs.getObject("kyc_id"));
                result.put("name", rs.getObject("name"));
                result.put("email", rs.getObject("email"));
                result.put("mobile", rs.getObject("mobile"));
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {

            }
        }
        return result;
    }

    public static String subscriberActivity(int txnId, String currentStep, String createdIp, String mode) {
        String result = null;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {
            switch (mode.toUpperCase()) {
                case "INSERT" -> {
                    String insertSql = """
                            INSERT INTO subscriber_activity (txn_id, current_step, last_login, created_date, created_ip, modified_date)
                            VALUES (?, ?, NOW(), NOW(), ?, NOW())
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                        ps.setInt(1, txnId);
                        ps.setString(2, currentStep);
                        ps.setString(3, createdIp);
                        ps.executeUpdate();
                    }
                    result = currentStep;
                }
                case "UPDATE" -> {
                    String updateSql = """
                            UPDATE subscriber_activity
                            SET current_step = ?, modified_date = NOW()
                            WHERE txn_id = ?
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                        ps.setString(1, currentStep);
                        ps.setInt(2, txnId);
                        ps.executeUpdate();
                    }
                    result = currentStep;
                }
                case "FETCH" -> {
                    String fetchSql = "SELECT current_step FROM subscriber_activity WHERE txn_id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(fetchSql)) {
                        ps.setInt(1, txnId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                result = rs.getString("current_step");
                            }
                        }
                    }
                }
                default -> throw new IllegalArgumentException("Unsupported mode: " + mode);
            }
        } catch (SQLException e) {

            return null;
        }
        return result;
    }

    public static void updateKycStatus(int kycId, int kycStatus, String createdIp) {
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Step 1: Insert into subscriber_kyc_status if status is 3 or 12
                if (kycStatus == 3 || kycStatus == 12 || kycStatus==7 ||kycStatus==15) {
                    //String remarks = (kycStatus == 3) ? "KYC Submitted" : "Auto approved";
                    String remarks = "";

                    if (kycStatus == 3) {
                        remarks = "KYC Submitted";
                    } else if (kycStatus == 7) {
                        remarks = "Pending For CA Approval";
                    } else if (kycStatus == 15) {
                        remarks = "Pending For Legal Approval";
                    } else {
                        remarks = "Auto approved";
                    }
                    String insertSql = """
                            INSERT INTO subscriber_kyc_status
                            (kyc_id, status, remarks, created_by, created_date, created_ip, type)
                            VALUES (?, ?, ?, ?, NOW(), ?, 'SU')
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                        ps.setInt(1, kycId);
                        ps.setInt(2, kycStatus);
                        ps.setString(3, remarks);
                        ps.setLong(4, kycId);
                        ps.setString(5, createdIp);
                        ps.executeUpdate();
                    }
                }
                // Step 2: Update subscriber_kyc table
                String updateSql = "UPDATE subscriber_kyc SET kyc_status = ? WHERE kyc_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, kycStatus);
                    ps.setInt(2, kycId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();  // FIXED: Added rollback on error
                throw e;  // Re-throw after rollback
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    public static String fetchKycStatus(int kycId) {
        String statusName = "";
        String query = """
                SELECT sk.kyc_id, mk.statusname 
                FROM subscriber_kyc sk
                LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.id
                WHERE sk.kyc_id = ?
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, kycId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    statusName = rs.getString("statusname");
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return statusName;
    }

    public static Integer fetchKycId(String txnId) throws SQLException {
        int kycId = 0;
        String sql = """
                    SELECT sk.kyc_id FROM subscriber_kyc sk
                	LEFT JOIN subscriber_master sm ON sm.subscriber_id = sk.subscriber_id
                	LEFT JOIN transaction_details td ON td.id = sm.txn_id
                	WHERE td.transaction_number = ?;
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setString(1, txnId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    kycId = rs.getInt("kyc_id");
                }
            }
        }
        return kycId;
    }

    public static Map<String, Object> getBaseData(String transactionNumber) {
        Map<String, Object> result = new HashMap<>();
        String query = """
                SELECT td.id AS txn_id,
                       sk.kyc_id AS kyc_id,
                       sm.subscriber_id  AS subscriber_id,
                       sm.username  AS username,
                       tc.workflow_id AS workflow_id,
                       sk.kyc_source AS block_id,
                       sm.application_no AS application_no,
                       td.transaction_number,
                       sm.org_id 
                FROM transaction_details td
                       LEFT JOIN subscriber_master sm ON td.id = sm.txn_id
                       LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                       LEFT JOIN transaction_config tc ON td.id = tc.txn_id
                WHERE td.transaction_number = ?;
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             CallableStatement stmt = conn.prepareCall(query)) {
            stmt.setString(1, transactionNumber);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int txnId = rs.getInt("txn_id");
                    int kycId = rs.getInt("kyc_id");
                    int workflowId = rs.getInt("workflow_id");
                    int blockId = rs.getInt("block_id");
                    int applicationNo = rs.getInt("application_no");
                    int subscriberId = rs.getInt("subscriber_id");
                    int orgId = rs.getInt("org_id");
                    String transactionNo = rs.getString("transaction_number");
                    String username = rs.getString("username");
                    result.put("status", 1);
                    result.put("txnId", txnId);
                    result.put("kycId", kycId);
                    result.put("workflowId", workflowId);
                    result.put("blockId", blockId);
                    result.put("ApplicationNo", applicationNo);
                    result.put("subscriberId", subscriberId);
                    result.put("transactionNo", transactionNo);
                    result.put("username", username);
                    result.put("orgId", orgId);
                }
            }
        } catch (SQLException e) {
            result.put("status", 0);

        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return result;
    }

    public static Integer getSubscriberIdByKycId(int kycId) {
        Integer subscriberId = null;
        String sql = "SELECT sm.subscriber_id " +
                "FROM subscriber_master sm " +
                "LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id " +
                "WHERE sk.kyc_id = ?";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, kycId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    subscriberId = rs.getInt("subscriber_id");
                }
            }

        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }

        return subscriberId;
    }

    public static Map<String, Object> fetchSubscriberDetails(int subscriberId) {
        String query = "SELECT * FROM subscriber_master WHERE subscriber_id = ?";
        Map<String, Object> subscriberMap = new HashMap<>();
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             CallableStatement stmt = conn.prepareCall(query)) {
            stmt.setInt(1, subscriberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    subscriberMap.put("applicationNo", rs.getString("application_no"));
                    subscriberMap.put("name", rs.getString("name"));
                    subscriberMap.put("email", rs.getString("email"));
                    subscriberMap.put("mobile", rs.getString("mobile"));
                    subscriberMap.put("tin", rs.getString("tin"));
                    subscriberMap.put("username", rs.getString("username"));
                    subscriberMap.put("createdDate", rs.getTimestamp("created_date"));
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return subscriberMap;
    }

    public static Map<String, Object> getWorkflowDetailsById(int workflowId) {
        Map<String, Object> resultList = new HashMap<>();
        String sql = "SELECT * FROM workflow_details WHERE workflow_id = ?";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, workflowId);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int columnCount = rsmd.getColumnCount();
                while (rs.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        resultList.put(rsmd.getColumnLabel(i), rs.getObject(i));
                    }
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return resultList;
    }

    public static SmsDetailsResponse fetchSMSDetails(int SmsId) {
        SmsDetailsResponse smsDetailsResponse = new SmsDetailsResponse();
        String query = "SELECT * FROM sms_content WHERE id = ?";
        try (Connection conn1 = MySqlAccess.dataSourcePoolForKyc.getConnection(); CallableStatement cstmt = conn1.prepareCall(query)) {
            cstmt.setInt(1, SmsId);
            boolean hasResults = cstmt.execute();
            if (hasResults) {
                try (ResultSet rs = cstmt.getResultSet()) {
                    if (rs.next()) {
                        smsDetailsResponse.setID(rs.getInt("id"));
                        smsDetailsResponse.setTemplateID(rs.getString("template_id"));
                        smsDetailsResponse.setSmsContent(rs.getString("sms_content"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return smsDetailsResponse;
    }

    public static boolean isUsernameAvailable(String username) {
        String sql = "SELECT COUNT(*) FROM subscriber_master WHERE username = ?";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count == 0;
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }

        return false;
    }

    public static boolean isUsernameAvailableExcludingSubscriber(String username, int subscriberId) {
        String sql = "SELECT COUNT(*) FROM subscriber_master WHERE username = ? AND subscriber_id != ?";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setInt(2, subscriberId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count == 0;
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }

        return false;
    }

    public static boolean validateApplicantIsAuthSig(String mobile, int orgId) throws SQLException {
        String sql = """
                    SELECT 1
                    FROM subscriber_master sm
                    LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                    WHERE sk.kyc_status IN (3, 8)
                      AND sk.is_active_status = 1
                      AND sm.user_type = 2
                      AND sm.role IN (1, 3)
                      AND sm.mobile = ?
                      AND sm.org_id = ?
                    LIMIT 1
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mobile);
            ps.setInt(2, orgId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();  // ✅ true if at least one record found
            }
        }
    }

    /**
     * Get KYC status name from kyc_id
     */
    public static String getKycStatus(int kycId) {
        try {
            String query = "SELECT mk.statusname FROM subscriber_kyc sk " +
                    "LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.ID " +
                    "WHERE sk.kyc_id = ?";
            Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, kycId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String status = rs.getString("statusname");
                rs.close();
                ps.close();
                conn.close();
                return status != null ? status : "";
            }
            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    /**
     * Get transaction_number from kyc_id
     */
    public static String getTransactionNumberByKycId(int kycId) {
        String transactionNumber = "";
        String query = """
                SELECT td.transaction_number
                FROM subscriber_kyc sk
                LEFT JOIN subscriber_master sm ON sk.subscriber_id = sm.subscriber_id
                LEFT JOIN transaction_details td ON sm.txn_id = td.id
                WHERE sk.kyc_id = ?
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, kycId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    transactionNumber = rs.getString("transaction_number");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return transactionNumber != null ? transactionNumber : "";
    }
}