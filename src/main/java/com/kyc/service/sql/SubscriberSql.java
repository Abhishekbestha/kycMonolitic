package com.kyc.service.sql;

import com.kyc.core.utils.CommonUtils;

import java.sql.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubscriberSql {

    public static Map<String, Object> checkSubscriberEnrolmentState(String mobile, String orgId, String userType, String role) throws SQLException {
        Map<String, Object> result = new HashMap<>();

        String baseSelect = """
                    SELECT sm.subscriber_id, sm.txn_id, sm.application_no, sm.username, sk.kyc_id, sk.kyc_status, sk.kyc_expiry_date,
                        sk.is_active_status, m.statusname,td.transaction_number,
                        CASE
                            WHEN sm.subscriber_id IS NULL THEN 'New User - Can Enroll'
                            WHEN sk.kyc_id IS NULL THEN 'Existing User, No KYC - New Enroll'
                            WHEN sk.kyc_status IN (5,6,9,11,13,14) THEN 'Existing User, KYC Rejected/Cancelled - New Enroll'
                            WHEN sk.kyc_status IN (4,8,12) AND sk.kyc_expiry_date > NOW() THEN 'Existing User, KYC Approved and Valid - KYC Done'
                            WHEN sk.kyc_status IN (4,8,12) AND sk.kyc_expiry_date <= NOW() THEN 'Existing User, KYC Approved but Expired - Renewal Needed'
                            WHEN sk.kyc_status IN (3,7,10) THEN 'Existing User, KYC Pending Approval - KYC Done/In Progress'
                            WHEN sk.kyc_status = 2 THEN 'Existing User, KYC Initiated - Record Exists/In Progress'
                            ELSE 'Unknown Status - Review Manually'
                        END AS enrollment_state,
                        CASE
                            WHEN sm.subscriber_id IS NULL
                                 OR sk.kyc_id IS NULL
                                 OR sk.kyc_status IN (5,6,9,11,13,14)
                            THEN true
                            ELSE false
                        END AS continue_enrollment
                    FROM (
                """;

        String sql;
        if (role != null && !role.isBlank()) {
            sql = baseSelect + """
                        SELECT ? AS mobile, ? AS org_id, ? AS user_type, ? AS role
                    ) input
                    LEFT JOIN subscriber_master sm
                           ON sm.mobile = input.mobile
                          AND sm.org_id = input.org_id
                          AND sm.user_type = input.user_type
                          AND FIND_IN_SET(sm.role, input.role)
                    LEFT JOIN subscriber_kyc sk
                           ON sk.subscriber_id = sm.subscriber_id
                          AND sk.is_active_status = 1
                    LEFT JOIN mas_kyc_status m
                           ON m.id = sk.kyc_status
                    LEFT JOIN transaction_details td
                          ON td.id = sm.txn_id
                    ORDER BY sm.subscriber_id DESC
                    LIMIT 1
                    """;
        } else {
            sql = baseSelect + """
                        SELECT ? AS mobile, ? AS user_type
                    ) input
                    LEFT JOIN subscriber_master sm
                           ON sm.mobile = input.mobile
                          AND sm.user_type = input.user_type
                    LEFT JOIN subscriber_kyc sk
                           ON sk.subscriber_id = sm.subscriber_id
                          AND sk.is_active_status = 1
                    LEFT JOIN mas_kyc_status m
                           ON m.id = sk.kyc_status
                    LEFT JOIN transaction_details td
                          ON td.id = sm.txn_id
                    ORDER BY sm.subscriber_id DESC
                    LIMIT 1
                    """;
        }

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mobile);
            if (role != null && !role.isBlank()) {
                ps.setString(2, orgId);
                ps.setString(3, userType);
                ps.setString(4, role); // e.g. "1,3"
            } else {
                ps.setString(2, userType);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int colCount = rsmd.getColumnCount();
                if (rs.next()) {
                    for (int i = 1; i <= colCount; i++) {
                        Object value = rs.getObject(i);
                        String columnLabel = rsmd.getColumnLabel(i);
                        result.put(columnLabel, value != null ? value.toString() : "0");
                    }
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        return result;
    }

    public static Map<String, Object> getInactiveRenewalKyc(long subscriberId) throws SQLException {
        Map<String, Object> result = new HashMap<>();

        String sql = """
                SELECT sk.kyc_id, sk.kyc_status, sk.kyc_expiry_date, sk.is_active_status,
                       sm.txn_id, sm.subscriber_id, td.transaction_number, m.statusname
                FROM subscriber_kyc sk
                LEFT JOIN subscriber_master sm ON sk.subscriber_id = sm.subscriber_id
                LEFT JOIN transaction_details td ON sm.txn_id = td.id
                LEFT JOIN mas_kyc_status m ON sk.kyc_status = m.id
                WHERE sk.subscriber_id = ?
                  AND sk.kyc_status = 2
                  AND sk.is_active_status = 0
                ORDER BY sk.kyc_id DESC
                LIMIT 1
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, subscriberId);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int colCount = rsmd.getColumnCount();
                if (rs.next()) {
                    for (int i = 1; i <= colCount; i++) {
                        Object value = rs.getObject(i);
                        String columnLabel = rsmd.getColumnLabel(i);
                        result.put(columnLabel, value != null ? value.toString() : "0");
                    }
                }
            }
        } catch (SQLException e) {
            throw e;
        }
        return result;
    }

    public static long saveSubscriber(int txnId, int kycStatus, String kycInfo, String name, String email, String mobile, String isdCode, String tin, String nic, int userType, int role, int orgId) throws SQLException {
        long kycId = 0;
        String sql = "SELECT COALESCE(MAX(application_no), 999) + 1 AS next_app_no FROM subscriber_master";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Get application number
                long applicationNo = 0;
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        applicationNo = rs.getLong("next_app_no");
                    }
                }
                long subscriberId = insertSubscriberMaster(conn, txnId, applicationNo, name, email, mobile, isdCode, tin, nic, 0, userType, role, orgId);
                kycId = insertSubscriberKyc(subscriberId, kycStatus, 0);
                insertSubscriberKycDetails(conn, kycId, kycInfo);
                insertSubscriberKycStatus(conn, kycId, subscriberId, "Process Initiated");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return kycId;
    }

    public static long insertSubscriberMaster(Connection conn, long txnId, long applicationNo,
                                              String name, String email, String mobile, String isdCode,
                                              String tin, String nic, int createdBy, int userType, int role, int orgId) throws SQLException {
        String sql = """
                INSERT INTO subscriber_master (txn_id, application_no, name, email, mobile, isd_code, tin, nic, user_type, role, org_id, created_by, created_date)
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,NOW())
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, txnId);
            ps.setLong(2, applicationNo);
            ps.setString(3, name);
            ps.setString(4, email);
            ps.setString(5, mobile);
            ps.setString(6, isdCode);
            ps.setString(7, tin);
            ps.setString(8, tin);
            ps.setInt(9, userType);
            ps.setInt(10, role);
            ps.setInt(11, orgId);
            ps.setInt(12, createdBy);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to insert subscriber_master");
    }

    public static long insertSubscriberKyc(long subscriberId,
                                           int kycStatus, int createdBy) throws SQLException {
        return insertSubscriberKyc(subscriberId, kycStatus, createdBy, 1); // Default active status = 1
    }

    public static long insertSubscriberKyc(long subscriberId,
                                           int kycStatus, int createdBy, int isActiveStatus) throws SQLException {
        String sql = """
                INSERT INTO subscriber_kyc (subscriber_id, kyc_expiry_date, kyc_status, is_active_status, created_by, created_date)
                VALUES (?, NOW() + INTERVAL 30 DAY, ?, ?, ?, NOW())
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, subscriberId);
            ps.setInt(2, kycStatus);
            ps.setInt(3, isActiveStatus);
            ps.setInt(4, createdBy);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to insert subscriber_kyc");
    }

    public static void insertSubscriberKycDetails(Connection conn, long kycId, String kycInfo) throws SQLException {
        String sql = "INSERT INTO subscriber_kyc_details (kyc_id, kyc_info) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, kycId);
            ps.setString(2, kycInfo);
            ps.executeUpdate();
        }
    }

    public static void insertSubscriberKycStatus(Connection conn, long kycId, long subscriberId, String remarks) throws SQLException {
        String sql = """
                INSERT INTO subscriber_kyc_status (kyc_id, status, remarks, created_by, created_date, type)
                VALUES (?, 1, ?, ?, NOW(), 'SU')
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, kycId);
            ps.setString(2, remarks);
            ps.setLong(3, subscriberId);
            ps.executeUpdate();
        }
    }

    public static long renewSubscriberKyc(int txnId, long subscriberId, int kycStatus, String kycInfo) throws SQLException {
        long kycId = 0;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Create renewal KYC with is_active_status = 0 (inactive until L2 approval)
                kycId = insertSubscriberKyc(subscriberId, kycStatus, 0, 0);
                insertSubscriberKycDetails(conn, kycId, kycInfo);
                insertSubscriberKycStatus(conn, kycId, subscriberId, "KYC Renewal Initiated");
                // Update subscriber txn_id
                String updateSql = "UPDATE subscriber_master SET txn_id = ? WHERE subscriber_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setInt(1, txnId);
                    ps.setLong(2, subscriberId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
        return kycId;
    }

    /**
     * Activate renewal KYC and deactivate old KYC(s) atomically
     * This method is called when L2 approves the renewal (sets kyc_status to 8)
     * @param newKycId The new renewal KYC ID to activate
     * @param subscriberId The subscriber ID
     * @param conn Database connection (transaction managed by caller)
     * @throws SQLException if database error occurs
     */
    public static void activateRenewalKyc(long newKycId, long subscriberId, Connection conn) throws SQLException {
        // Deactivate all old KYCs for this subscriber
        String deactivateOld = """
                UPDATE subscriber_kyc
                SET is_active_status = 0
                WHERE subscriber_id = ?
                  AND kyc_id != ?
                  AND is_active_status = 1
                """;

        try (PreparedStatement ps = conn.prepareStatement(deactivateOld)) {
            ps.setLong(1, subscriberId);
            ps.setLong(2, newKycId);
            ps.executeUpdate();
        }

        // Activate new renewal KYC
        String activateNew = """
                UPDATE subscriber_kyc
                SET is_active_status = 1
                WHERE kyc_id = ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(activateNew)) {
            ps.setLong(1, newKycId);
            ps.executeUpdate();
        }
    }

    public static void updateSubscriberDetails(int subscriberId, String type, String... values) {
        String query;
        switch (type.toLowerCase()) {
            case "name" -> query = "UPDATE subscriber_master SET name = ? WHERE subscriber_id = ?";
            case "mobile" -> query = "UPDATE subscriber_master SET mobile = ? WHERE subscriber_id = ?";
            case "email" -> query = "UPDATE subscriber_master SET email = ? WHERE subscriber_id = ?";
            case "tin" -> query = "UPDATE subscriber_master SET tin = ? WHERE subscriber_id = ?";
            case "username" -> query = "UPDATE subscriber_master SET username = ? WHERE subscriber_id = ?";
            case "credentials" ->
                    query = "UPDATE subscriber_master SET username = ?, pin = ?, pin_created_date = now() WHERE subscriber_id = ?";
            case "role_org" -> query = "UPDATE subscriber_master SET role = ?, org_id = ? WHERE subscriber_id = ?";
            case "usertype" -> {
                if (values[0].equals("2") && values.length == 3) {
                    // user_type + role + org_id
                    query = "UPDATE subscriber_master SET user_type = ?, role = ?, org_id = ? WHERE subscriber_id = ?";
                } else {
                    // user_type only
                    query = "UPDATE subscriber_master SET user_type = ? WHERE subscriber_id = ?";
                }
            }
            default -> throw new IllegalArgumentException("Invalid type: " + type);
        }
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            if (type.equalsIgnoreCase("credentials")) {
                if (values.length < 2) {
                    throw new IllegalArgumentException("Credentials update requires username and pin");
                }
                stmt.setString(1, values[0]); // username
                stmt.setString(2, values[1]); // pin
                stmt.setInt(3, subscriberId);

            } else if (type.equalsIgnoreCase("usertype")) {
                if (values[0].equals("2") && values.length == 3) {
                    stmt.setInt(1, Integer.parseInt(values[0])); // user_type
                    stmt.setInt(2, Integer.parseInt(values[1])); // role
                    stmt.setInt(3, Integer.parseInt(values[2])); // org_id
                    stmt.setInt(4, subscriberId);
                } else {
                    stmt.setInt(1, Integer.parseInt(values[0])); // user_type
                    stmt.setInt(2, subscriberId);
                }

            } else if (type.equalsIgnoreCase("role_org")) {
                if (values.length < 2) {
                    throw new IllegalArgumentException("role_org update requires role and orgId");
                }
                stmt.setString(1, values[0]); // role
                stmt.setString(2, values[1]); // org_id
                stmt.setInt(3, subscriberId);

            } else {
                stmt.setString(1, values[0]);
                stmt.setInt(2, subscriberId);
            }
            stmt.executeUpdate();
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    public static Map<String, Object> getSubscriberWithKyc(int kycId) {
        Map<String, Object> result = new HashMap<>();

        String query = """
                SELECT * 
                FROM subscriber_master sm
                LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                WHERE sk.kyc_id = ?
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, kycId);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                int colCount = rsmd.getColumnCount();

                if (rs.next()) {
                    for (int i = 1; i <= colCount; i++) {
                        String columnLabel = rsmd.getColumnLabel(i);
                        Object value = rs.getObject(i);
                        result.put(columnLabel, value != null ? value.toString() : null);
                    }
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }

        return result;
    }

    public static boolean isValidMobileUsername(String mobile, String username) throws Exception {
        String sql = "SELECT COUNT(*) FROM subscriber_master WHERE mobile = ? AND username = ?";

        boolean isValid = false;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mobile);
            ps.setString(2, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    isValid = (count > 0);  // ✅ True if a matching record exists
                }
            }
        } catch (Exception e) {
            throw new Exception("Error validating mobile and username combination.", e);
        }

        return isValid;
    }

    public static Map<String, String> getUserKycDetailsForPinGen(String username) throws Exception {
        Map<String, String> result = new HashMap<>();

        String sql = "SELECT sm.mobile, td.transaction_number, sk.kyc_status, sk.kyc_id, " +
                "sm.subscriber_id, ms.statusname " +
                "FROM subscriber_master sm " +
                "LEFT JOIN transaction_details td ON sm.txn_id = td.id " +
                "LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id " +
                "LEFT JOIN mas_kyc_status ms ON sk.kyc_status = ms.ID " +
                "WHERE sm.username = ?";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String kycStatus = rs.getString("kyc_status");
                    String mobile = rs.getString("mobile");
                    String txn = rs.getString("transaction_number");
                    String kycId = rs.getString("kyc_id");
                    String subscriberId = rs.getString("subscriber_id");
                    String statusName = rs.getString("statusname");

                    // Check if KYC Approved status is in (4,8,12,16)
                    if (kycStatus != null && List.of("4", "8", "12", "16").contains(kycStatus)) {
                        result.put("status", "success");
                        result.put("mobile", mobile);
                        result.put("transactionNumber", txn);
                        result.put("kycStatus", kycStatus);
                        result.put("kycId", kycId);
                        result.put("subscriberId", subscriberId);
                        result.put("statusName", statusName);
                    } else {
                        result.put("status", "kycStatus");
                        result.put("kycStatus", kycStatus);
                        result.put("statusName", statusName);
                    }
                } else {
                    result.put("status", "error");
                    result.put("message", "Invalid combination of mobile number and username.");
                }
            }
        } catch (Exception e) {
            throw new Exception("Error fetching KYC details for username: " + username, e);
        }
        return result;
    }

    public static boolean updateUserPin(String username, String encryptedPin, int subscriberId) throws Exception {
        String sql = "UPDATE subscriber_master " +
                "SET pin = ?, pin_modified_date = NOW() " +
                "WHERE username = ? AND subscriber_id = ?";
        boolean isUpdated = false;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, encryptedPin);
            ps.setString(2, username);
            ps.setInt(3, subscriberId);
            int rowsAffected = ps.executeUpdate();
            isUpdated = (rowsAffected > 0);  // ✅ True if at least one row updated
        } catch (Exception e) {
            throw new Exception("Error updating PIN for username: " + username, e);
        }
        return isUpdated;
    }

}
