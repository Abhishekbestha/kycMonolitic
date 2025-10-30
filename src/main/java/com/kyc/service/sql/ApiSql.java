package com.kyc.service.sql;

import com.kyc.model.api.InitiateTxnReq;
import com.kyc.utils.CommonUtils;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class ApiSql {

    public static Map<String, Object> transactionRecordEntry(InitiateTxnReq initTxnRequest, String createdIp) {
        Map<String, Object> response = new HashMap<>();
        String clientCode = initTxnRequest.getRequest().getAuthentication().getClientCode();
        String transactionNumber = initTxnRequest.getMeta().getTxn();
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
                    conn.rollback();  // FIXED: Rollback before early return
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
                    conn.rollback();  // FIXED: Rollback before early return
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
                conn.rollback();  // FIXED: Proper rollback in catch
                response.put("status", false);
                response.put("message", e.getLocalizedMessage());
            }
        } catch (SQLException e) {
            response.put("status", false);
            response.put("message", "Connection error: " + e.getLocalizedMessage());
        }
        return response;
    }

    public static int insertTxnConfig(InitiateTxnReq initTxnRequest, int txnId, int workFlowId, String ip) throws SQLException {
        int configId = -1;
        String query = """
                INSERT INTO transaction_config (
                txn_id, workflow_id, name, email_id, 
                isd_number, mobile_number, dob, gender, redirect_url, callback_url, 
                left_logo_template_id, right_logo_template_id, created_ip, pan, photo, org_name, user_name, 
                mobile_validation_required, email_validation_required,
                created_date, modified_date
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, txnId);
            stmt.setInt(2, workFlowId);
            stmt.setString(3, "");
            stmt.setString(4, initTxnRequest.getRequest().getPersonalDetails().getEmailID().getValue());
            stmt.setString(5, initTxnRequest.getRequest().getPersonalDetails().getMobileNumber().getIsdCode());
            stmt.setString(6, initTxnRequest.getRequest().getPersonalDetails().getMobileNumber().getValue());
            stmt.setString(7, "");
            stmt.setString(8, "");
            stmt.setString(9, initTxnRequest.getRequest().getUrls().getRedirectionURL());
            stmt.setString(10, initTxnRequest.getRequest().getUrls().getCallBackURL());
            stmt.setString(11, initTxnRequest.getRequest().getBrandingDetails().getLeftLogoTemplateID());
            stmt.setString(12, initTxnRequest.getRequest().getBrandingDetails().getRightLogoTemplateID());
            stmt.setString(13, ip);
            stmt.setString(14, "");
            stmt.setString(15,"");
            stmt.setString(16, initTxnRequest.getRequest().getPersonalDetails().getOrgDetails().getName());
            stmt.setString(17, initTxnRequest.getRequest().getPersonalDetails().getUsername().getValue());
            stmt.setBoolean(18, initTxnRequest.getRequest().getPersonalDetails().getMobileNumber().isVerificationRequired());
            stmt.setBoolean(19, initTxnRequest.getRequest().getPersonalDetails().getEmailID().isVerificationRequired());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    configId = rs.getInt(1);
                }
            }
        }
        return configId;
    }

    public static Integer fetchWorkflowID(String code) throws Exception {
        int workflowId = 0;
        String query = "SELECT workflow_id FROM workflow_details WHERE code = ? GROUP BY  workflow_id;";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             CallableStatement stmt = conn.prepareCall(query)) {
            stmt.setString(1, code);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    workflowId = rs.getInt("workflow_id");
                }
            }
        } catch (SQLException e) {
            throw new Exception(e);
        }
        return workflowId;
    }

    public static boolean validateTxn(String txnNumber) {
        String sql = """
                SELECT COUNT(*) 
                FROM transaction_details 
                WHERE transaction_number = ? AND txn_status = 2
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txnNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count > 0;
                }
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }

    public static Map<String, Object> validateUsernameAndPin(String username, String pin) {
        Map<String, Object> result = new HashMap<>();
        result.put("status", false);

        String checkUserSql = "SELECT subscriber_id, pin FROM subscriber_master WHERE username = ? ";
        String fetchKycSql = """
            SELECT sm.name, sm.mobile, sm.email, sm.application_no,
                   sk.kyc_id, sk.kyc_status, mk.statusname,
                   sm.user_type, mt.name AS kyc_type, sm.org_id,
                   sm.role, mr.name AS kyc_role, oe.organization_name, mot.name AS org_type
            FROM subscriber_master sm
            LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
            LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.ID
            LEFT JOIN mas_user_type mt ON sm.user_type = mt.id
            LEFT JOIN mas_user_role mr ON sm.role = mr.id
            LEFT JOIN organization_enrolment oe ON sm.org_id = oe.ID
            LEFT JOIN mas_org_types mot ON oe.organization_type = mot.id
            WHERE sm.subscriber_id = ?;
            """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {

            // Step 1: Verify username exists
            int subscriberId = -1;
            String dbPin = null;

            try (PreparedStatement ps1 = conn.prepareStatement(checkUserSql)) {
                ps1.setString(1, username);
                try (ResultSet rs1 = ps1.executeQuery()) {
                    if (!rs1.next()) {
                        result.put("errMsg", "Invalid username");
                        return result;
                    }
                    subscriberId = rs1.getInt("subscriber_id");
                    dbPin = rs1.getString("pin");
                }
            }

            // Step 2: Check PIN
            if (!dbPin.equals(pin)) {
                result.put("errMsg", "Invalid PIN");
                return result;
            }

            // Step 3: Fetch KYC + role/type details
            try (PreparedStatement ps2 = conn.prepareStatement(fetchKycSql)) {
                ps2.setInt(1, subscriberId);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next()) {
                        int kycStatus = rs2.getInt("kyc_status");
                        String statusName = rs2.getString("statusname");

                        if (kycStatus == 8 || kycStatus == 12) {
                            result.put("status", true);
                            result.put("name", CommonUtils.safeString(rs2.getString("name")));
                            result.put("mobile", CommonUtils.safeString(rs2.getString("mobile")));
                            result.put("email", CommonUtils.safeString(rs2.getString("email")));
                            result.put("application_no", CommonUtils.safeString(rs2.getString("application_no")));
                            result.put("kyc_id", rs2.getInt("kyc_id"));
                            result.put("kyc_status", kycStatus);
                            result.put("statusname", statusName);
                            result.put("user_type", rs2.getInt("user_type"));
                            result.put("kyc_type", CommonUtils.safeString(rs2.getString("kyc_type")));
                            result.put("role", rs2.getInt("role"));
                            result.put("kyc_role", CommonUtils.safeString(rs2.getString("kyc_role")));
                            result.put("organization_name", CommonUtils.safeString(rs2.getString("organization_name")));
                            result.put("org_type", CommonUtils.safeString(rs2.getString("org_type")));
                            result.put("org_id", rs2.getInt("org_id"));
                        } else {
                            result.put("errMsg", statusName != null ? statusName : "KYC not approved");
                        }
                    } else {
                        result.put("errMsg", "No KYC record found");
                    }
                }
            }

        } catch (SQLException e) {
            result.put("errMsg", "Database error: " + e.getMessage());
        }
        return result;
    }

    public static Map<String, Object> validateUsername(String username) {
        Map<String, Object> result = new HashMap<>();
        result.put("status", false);

        String checkUserSql = "SELECT subscriber_id FROM subscriber_master WHERE username = ? AND role IN (0,2)";
        String fetchKycSql = """
            SELECT sm.name, sm.mobile, sm.email, sm.application_no,
                   sk.kyc_id, sk.kyc_status, mk.statusname,
                   sm.user_type, mt.name AS kyc_type,
                   sm.role, mr.name AS kyc_role, oe.organization_name, mot.name AS org_type
            FROM subscriber_master sm
            LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
            LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.ID
            LEFT JOIN mas_user_type mt ON sm.user_type = mt.id
            LEFT JOIN mas_user_role mr ON sm.role = mr.id
            LEFT JOIN organization_enrolment oe ON sm.org_id = oe.ID
            LEFT JOIN mas_org_types mot ON oe.organization_type = mot.id
            WHERE sm.subscriber_id = ?;
            """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {

            // Step 1: Verify username exists
            int subscriberId = -1;

            try (PreparedStatement ps1 = conn.prepareStatement(checkUserSql)) {
                ps1.setString(1, username);
                try (ResultSet rs1 = ps1.executeQuery()) {
                    if (!rs1.next()) {
                        result.put("errMsg", "Invalid username");
                        return result;
                    }
                    subscriberId = rs1.getInt("subscriber_id");
                }
            }

            // Step 2: Fetch KYC + role/type details
            try (PreparedStatement ps2 = conn.prepareStatement(fetchKycSql)) {
                ps2.setInt(1, subscriberId);
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next()) {
                        int kycStatus = rs2.getInt("kyc_status");
                        String statusName = rs2.getString("statusname");

                        if (kycStatus == 8 || kycStatus == 12) {
                            result.put("status", true);
                            result.put("name", rs2.getString("name"));
                            result.put("mobile", rs2.getString("mobile"));
                            result.put("email", rs2.getString("email"));
                            result.put("application_no", rs2.getString("application_no"));
                            result.put("kyc_id", rs2.getInt("kyc_id"));
                            result.put("kyc_status", kycStatus);
                            result.put("statusname", statusName);
                            result.put("user_type", rs2.getInt("user_type"));
                            result.put("kyc_type", rs2.getString("kyc_type"));
                            result.put("role", rs2.getInt("role"));
                            result.put("kyc_role", rs2.getString("kyc_role"));
                            result.put("organization_name", rs2.getString("organization_name"));
                            result.put("org_type", rs2.getString("org_type"));
                        } else {
                            result.put("errMsg", statusName != null ? statusName : "KYC not approved");
                        }
                    } else {
                        result.put("errMsg", "No KYC record found");
                    }
                }
            }

        } catch (SQLException e) {
            result.put("errMsg", "Database error: " + e.getMessage());
        }
        return result;
    }

    public static Map<String, Object> checkStockAvailability(int kycId) throws Exception {
        Map<String, Object> map = new HashMap<>();
        String query = "SELECT total_allocated_qty, utilized_qty FROM esign_quantity_details WHERE kyc_id = ?";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, kycId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int totalAllocated = rs.getInt("total_allocated_qty");
                    int utilized = rs.getInt("utilized_qty");
                    int balance = totalAllocated - utilized;

                    if (balance <= 0) {
                        map.put("status", false);
                        map.put("msg", "No plans available.");
                    } else {
                        map.put("status", true);
                        map.put("msg", "Stocks available: " + balance);
                    }
                } else {
                    map.put("status", false);
                    map.put("msg", "No plans available for user.");
                }
            }
        } catch (SQLException e) {
            throw new Exception("Error checking stock availability", e);
        }

        return map;
    }

    public static void updateStockUtilizedQty(int kycId, int usedQty, String modifiedBy) {
        String checkSql = "SELECT COUNT(*) FROM esign_quantity_details WHERE kyc_id = ?";
        String updateSql = "UPDATE esign_quantity_details " +
                "SET utilized_qty = utilized_qty + ?, modified_date = ?, modified_by = ? " +
                "WHERE kyc_id = ?";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, kycId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setInt(1, usedQty);
                        updateStmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
                        updateStmt.setString(3, modifiedBy);
                        updateStmt.setInt(4, kycId);
                        int rows = updateStmt.executeUpdate();
                    }
                }
            }

        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    public static boolean hasSubscriptionActivePlan(String mobileNumber) throws SQLException {
        String query = "SELECT 1 " +
                "FROM lankapay_digital_dev.orders o " +
                "INNER JOIN lankapay_digital_dev.mas_product_plans mp ON o.plan_id = mp.plan_id " +
                "INNER JOIN lankapay_digital_dev.mas_plan_type mpt ON mp.plan_type_id = mpt.plan_type_id " +
                "INNER JOIN lankapay_digital_dev.users u ON o.user_id = u.user_id " +
                "INNER JOIN lankapay_digital_dev.payments py ON py.order_id = o.order_id " +
                "WHERE u.mobile_number = ? " +
                "AND py.payment_status = 'SUCCESS' " +
                "AND o.valid_to > NOW() " +
                "LIMIT 1";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, mobileNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static boolean isOrganizationOfflineActive(int orgId) throws SQLException {
        String query = "SELECT 1 FROM offline_organizations WHERE org_id = ? AND is_active = 1 LIMIT 1";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, orgId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static boolean insertWebhookTxnRecord(String txnNumber, int kycId) {
        String query = "INSERT INTO lankapay_kyc_qa.webhook_txn_records (txn_number, kyc_id, created_date) " +
                "VALUES (?, ?, NOW())";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, txnNumber);
            ps.setInt(2, kycId);

            int rowsInserted = ps.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}