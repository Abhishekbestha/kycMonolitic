package com.kyc.service.sql;

import com.kyc.core.config.AppProperties;
import com.kyc.core.config.PropertyInputs;
import com.kyc.core.utils.CodecUtils;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class TrackApplicationSql {

    public static Map<String, Object> getKycDetailsForTackApplication(String mobile, String orgName) throws SQLException {
        Map<String, Object> result = new HashMap<>();

        // Base query
        String baseQuery = "SELECT sk.kyc_id, sk.kyc_status, sm.created_date, sm.txn_id " +
                "FROM subscriber_master sm " +
                "LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id " +
                "LEFT JOIN mas_kyc_status mks ON sk.kyc_status = mks.ID ";

        // If org name provided, add join and condition
        String queryWithOrg = baseQuery +
                "LEFT JOIN organization_enrolment oe ON sm.org_id = oe.id " +
                "WHERE sm.mobile = ? AND oe.organization_name = ? " +
                "ORDER BY sm.created_date DESC LIMIT 1";

        // Default query (without org condition)
        String queryWithoutOrg = baseQuery +
                "WHERE sm.mobile = ? " +
                "ORDER BY sm.created_date DESC LIMIT 1";

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection()) {
            boolean hasOrgName = orgName != null && !orgName.trim().isEmpty();

            // First try with organization name (if provided)
            if (hasOrgName) {
                try (PreparedStatement ps = conn.prepareStatement(queryWithOrg)) {
                    ps.setString(1, mobile);
                    ps.setString(2, orgName);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            populateResultMap(result, rs);
                            return result; // found record, return early
                        }
                    }
                }
            }

            // Fallback to normal query if no org name or no match found
            try (PreparedStatement ps = conn.prepareStatement(queryWithoutOrg)) {
                ps.setString(1, mobile);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        populateResultMap(result, rs);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        }

        return result;
    }

    private static void populateResultMap(Map<String, Object> result, ResultSet rs) throws SQLException {
        result.put("kyc_id", rs.getString("kyc_id") != null ? rs.getString("kyc_id") : "");
        result.put("kyc_status", rs.getString("kyc_status") != null ? rs.getString("kyc_status") : "");
        result.put("txn_id", rs.getString("txn_id") != null ? rs.getString("txn_id") : "");

        Timestamp ts = rs.getTimestamp("created_date");
        String createdDate = (ts != null)
                ? new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(ts)
                : "";
        result.put("created_date", createdDate);
    }

    public static List<Map<String, String>> fetchKycActiveRecordsList(String mobile) throws SQLException {
        String sql = """
                    SELECT sm.application_no, sm.mobile, sm.name, sm.txn_id,
                          CASE WHEN sm.role = 0 THEN 'Applicant' ELSE mr.name END AS role,
                                sk.kyc_status, mk.statusname, oe.organization_name, sm.created_date,
                                sk.kyc_expiry_date, mu.name AS kyc_type, sk.kyc_id
                         FROM subscriber_master sm
                         LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                         LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.ID
                         LEFT JOIN organization_enrolment oe ON sm.org_id = oe.id
                         LEFT JOIN mas_user_type mu ON sm.user_type = mu.id
                         LEFT JOIN mas_user_role mr ON sm.role = mr.id
                         WHERE sm.mobile = ? AND sk.kyc_expiry_date IS NOT NULL AND sk.kyc_expiry_date >= NOW() 
                            ORDER BY sk.created_date DESC;
                """;

        List<Map<String, String>> results = new ArrayList<>();

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mobile);

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int columnCount = meta.getColumnCount();

                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String value = rs.getString(i);
                        row.put(meta.getColumnLabel(i), value != null ? value : "");
                    }
                    String statusname = row.get("statusname");
                    String statusClass = "";
                    if (statusname != null) {
                        if (statusname.toLowerCase().contains("approved")) {
                            statusClass = "completed";
                        } else if (statusname.toLowerCase().contains("pending")) {
                            statusClass = "pending";
                        } else if (statusname.toLowerCase().contains("rejected")) {
                            statusClass = "rejected";
                        } else if (statusname.toLowerCase().contains("cancelled")) {
                            statusClass = "cancelled";
                        }
                    }
                    row.put("statusClass", statusClass);
                    String kycId = row.get("kyc_id");
                    String txnId = row.get("txn_id");
                    row.put("encId", CodecUtils.AesEncrypt(kycId + "|" + mobile + "|" + txnId, AppProperties.masProps().getAES_KEY()));
                    row.remove("kyc_id");
                    results.add(row);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return results;
    }

    public static Map<String, String> fetchTrackKycRecord(String mobile, int kycId) throws SQLException {
        String sql = """
                    SELECT sm.application_no, sm.subscriber_id, sk.kyc_id, sm.mobile, sm.name, sm.email, sm.nic,
                           sk.kyc_status, mk.statusname, oe.organization_name, mot.name AS org_type,
                           sm.created_date, sk.kyc_expiry_date, mu.name AS kyc_type, sm.username,
                           CASE WHEN sm.role = 0 THEN 'Applicant' ELSE mr.name END AS role
                    FROM subscriber_master sm
                    LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                    LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.ID
                    LEFT JOIN organization_enrolment oe ON sm.org_id = oe.id
                    LEFT JOIN mas_user_type mu ON sm.user_type = mu.id
                    LEFT JOIN mas_user_role mr ON sm.role = mr.id
                    LEFT JOIN mas_org_types mot ON oe.organization_type = mot.id
                    WHERE sm.mobile = ? AND sk.kyc_id = ?
                """;

        Map<String, String> result = new HashMap<>();

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mobile);
            ps.setInt(2, kycId);

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int columnCount = meta.getColumnCount();

                if (rs.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        String value = rs.getString(i);
                        result.put(meta.getColumnLabel(i), value != null ? value : "");
                    }
                }
            }
        }
        return result;
    }

    public static List<Map<String, String>> getActivePlansList(String mobileNo) {
        List<Map<String, String>> resultList = new ArrayList<>();

        // Get KYC schema name from configuration
        PropertyInputs props = new PropertyInputs();
        String kycSchema = props.getMYSQL_DB_SCHEMA_KYC();

        // Query joins Digital schema tables (orders, mas_product_plans, mas_plan_type, payments)
        // with KYC schema tables (subscriber_master, subscriber_kyc, organization_enrolment, mas_user_type)
        String query = """
                    SELECT sm.application_no, o.order_id, mp.plan_description, mt.plan_type_name, 
                    mut.name AS kyc_type, oe.organization_name, p.payment_status, o.valid_from, o.valid_to
                    FROM orders o
                         LEFT JOIN mas_product_plans mp ON o.plan_id = mp.plan_id
                         LEFT JOIN mas_plan_type mt ON mp.plan_type_id = mt.plan_type_id
                         LEFT JOIN payments p ON p.order_id = o.order_id
                         LEFT JOIN users u ON u.user_id = o.user_id
                         LEFT JOIN %s.transaction_details td ON td.transaction_number = u.kyc_transaction_id
                         LEFT JOIN %s.subscriber_master sm ON sm.txn_id = td.id
                         LEFT JOIN %s.subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                         LEFT JOIN %s.organization_enrolment oe ON sm.org_id = oe.id
                         LEFT JOIN %s.mas_user_type mut ON sm.user_type = mut.id
                    WHERE u.mobile_number = ? AND o.valid_to IS NOT NULL AND o.valid_to >= NOW();;
                """.formatted(kycSchema, kycSchema, kycSchema, kycSchema, kycSchema);

        // Use Digital datasource as the primary connection (unqualified tables default to digital schema)
        // KYC tables are accessed with their fully qualified schema name
        try (Connection conn = MySqlAccess.dataSourcePoolForDigital.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, mobileNo);

            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, String> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnLabel(i);
                        String columnValue = rs.getString(i);
                        row.put(columnName, columnValue != null ? columnValue : "");
                    }
                    resultList.add(row);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return resultList;
    }

    public static List<Map<String, String>> getHistoricalPlansList(String mobileNo) {
        List<Map<String, String>> resultList = new ArrayList<>();

        // Get KYC schema name from configuration
        PropertyInputs props = new PropertyInputs();
        String kycSchema = props.getMYSQL_DB_SCHEMA_KYC();

        // Query joins Digital schema tables (orders, mas_product_plans, mas_plan_type, payments)
        // with KYC schema tables (subscriber_master, subscriber_kyc, organization_enrolment, mas_user_type)
        String query = """
                    SELECT sm.application_no, o.order_id, mp.plan_description, mt.plan_type_name, 
                    mut.name AS kyc_type, oe.organization_name, p.payment_status, o.valid_from, o.valid_to
                    FROM orders o
                         LEFT JOIN mas_product_plans mp ON o.plan_id = mp.plan_id
                         LEFT JOIN mas_plan_type mt ON mp.plan_type_id = mt.plan_type_id
                         LEFT JOIN payments p ON p.order_id = o.order_id
                         LEFT JOIN users u ON u.user_id = o.user_id
                         LEFT JOIN %s.transaction_details td ON td.transaction_number = u.kyc_transaction_id
                         LEFT JOIN %s.subscriber_master sm ON sm.txn_id = td.id
                         LEFT JOIN %s.subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                         LEFT JOIN %s.organization_enrolment oe ON sm.org_id = oe.id
                         LEFT JOIN %s.mas_user_type mut ON sm.user_type = mut.id
                    WHERE u.mobile_number = ? AND o.valid_to IS NOT NULL AND o.valid_to < NOW();;
                """.formatted(kycSchema, kycSchema, kycSchema, kycSchema, kycSchema);

        // Use Digital datasource as the primary connection (unqualified tables default to digital schema)
        // KYC tables are accessed with their fully qualified schema name
        try (Connection conn = MySqlAccess.dataSourcePoolForDigital.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, mobileNo);

            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                while (rs.next()) {
                    Map<String, String> row = new LinkedHashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnLabel(i);
                        String columnValue = rs.getString(i);
                        row.put(columnName, columnValue != null ? columnValue : "");
                    }
                    resultList.add(row);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return resultList;
    }

    public static List<Map<String, String>> fetchKycHistoricalRecordsList(String mobile) throws SQLException {
        String sql = """
                    SELECT sm.application_no, sm.mobile, sm.name, sm.txn_id,
                          CASE WHEN sm.role = 0 THEN 'Applicant' ELSE mr.name END AS role,
                                sk.kyc_status, mk.statusname, oe.organization_name, sm.created_date,
                                sk.kyc_expiry_date, mu.name AS kyc_type, sk.kyc_id
                         FROM subscriber_master sm
                         LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                         LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.ID
                         LEFT JOIN organization_enrolment oe ON sm.org_id = oe.id
                         LEFT JOIN mas_user_type mu ON sm.user_type = mu.id
                         LEFT JOIN mas_user_role mr ON sm.role = mr.id
                         WHERE sm.mobile = ? AND sk.kyc_expiry_date < NOW() 
                            ORDER BY sk.created_date DESC;
                """;

        List<Map<String, String>> results = new ArrayList<>();

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mobile);

            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int columnCount = meta.getColumnCount();

                while (rs.next()) {
                    Map<String, String> row = new HashMap<>();
                    for (int i = 1; i <= columnCount; i++) {
                        String value = rs.getString(i);
                        row.put(meta.getColumnLabel(i), value != null ? value : "");
                    }
                    String statusname = row.get("statusname");
                    String statusClass = "";
                    if (statusname != null) {
                        if (statusname.toLowerCase().contains("approved")) {
                            statusClass = "completed";
                        } else if (statusname.toLowerCase().contains("pending")) {
                            statusClass = "pending";
                        } else if (statusname.toLowerCase().contains("rejected")) {
                            statusClass = "rejected";
                        } else if (statusname.toLowerCase().contains("cancelled")) {
                            statusClass = "cancelled";
                        }
                    }
                    row.put("statusClass", statusClass);
                    String kycId = row.get("kyc_id");
                    String txnId = row.get("txn_id");
                    row.put("encId", CodecUtils.AesEncrypt(kycId + "|" + mobile + "|" + txnId, AppProperties.masProps().getAES_KEY()));
                    row.remove("kyc_id");
                    results.add(row);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return results;
    }

    public static int getActivePlansCountByMobile(String mobileNumber) throws SQLException {
        int count = 0;
        PropertyInputs props = new PropertyInputs();
        String kycSchema = props.getMYSQL_DB_SCHEMA_KYC();
        String digitalSchema = props.getMYSQL_DB_SCHEMA_DIGITAL();
        String query = String.format("""
                        SELECT COUNT(*)
                        FROM %s.orders o
                        LEFT JOIN %s.mas_product_plans mp ON o.plan_id = mp.plan_id
                        LEFT JOIN %s.mas_plan_type mt ON mp.plan_type_id = mt.plan_type_id
                        LEFT JOIN %s.payments p ON p.order_id = o.order_id
                        LEFT JOIN %s.users u ON u.user_id = o.user_id
                        LEFT JOIN %s.transaction_details td ON td.transaction_number = u.kyc_transaction_id
                        LEFT JOIN %s.subscriber_master sm ON sm.txn_id = td.id
                        LEFT JOIN %s.subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                        LEFT JOIN %s.organization_enrolment oe ON sm.org_id = oe.id
                        LEFT JOIN %s.mas_user_type mut ON sm.user_type = mut.id
                        WHERE u.mobile_number = ?
                            AND o.valid_to IS NOT NULL
                            AND o.valid_to >= NOW()
                        """,
                digitalSchema, digitalSchema, digitalSchema, digitalSchema, digitalSchema,
                kycSchema, kycSchema, kycSchema, kycSchema, kycSchema);

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, mobileNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        }

        return count;
    }

    public static int getHistoricalPlansCountByMobile(String mobileNumber) throws SQLException {
        int count = 0;
        PropertyInputs props = new PropertyInputs();
        String kycSchema = props.getMYSQL_DB_SCHEMA_KYC();
        String digitalSchema = props.getMYSQL_DB_SCHEMA_DIGITAL();
        String query = String.format("""
                        SELECT COUNT(*)
                        FROM %s.orders o
                        LEFT JOIN %s.mas_product_plans mp ON o.plan_id = mp.plan_id
                        LEFT JOIN %s.mas_plan_type mt ON mp.plan_type_id = mt.plan_type_id
                        LEFT JOIN %s.payments p ON p.order_id = o.order_id
                        LEFT JOIN %s.users u ON u.user_id = o.user_id
                        LEFT JOIN %s.transaction_details td ON td.transaction_number = u.kyc_transaction_id
                        LEFT JOIN %s.subscriber_master sm ON sm.txn_id = td.id
                        LEFT JOIN %s.subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                        LEFT JOIN %s.organization_enrolment oe ON sm.org_id = oe.id
                        LEFT JOIN %s.mas_user_type mut ON sm.user_type = mut.id
                        WHERE u.mobile_number = ?
                            AND o.valid_to IS NOT NULL
                            AND o.valid_to < NOW()
                        """,
                digitalSchema, digitalSchema, digitalSchema, digitalSchema, digitalSchema,
                kycSchema, kycSchema, kycSchema, kycSchema, kycSchema);

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, mobileNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        }

        return count;
    }

    public static int getActiveKycCountByMobile(String mobileNumber) throws SQLException {
        int count = 0;
        String query = """
                SELECT COUNT(*)
                FROM subscriber_master sm
                LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.ID
                LEFT JOIN organization_enrolment oe ON sm.org_id = oe.id
                LEFT JOIN mas_user_type mu ON sm.user_type = mu.id
                LEFT JOIN mas_user_role mr ON sm.role = mr.id
                WHERE sm.mobile = ?
                  AND sk.kyc_expiry_date >= NOW()
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, mobileNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        }

        return count;
    }

    public static int getHistoricalKycCountByMobile(String mobileNumber) throws SQLException {
        int count = 0;
        String query = """
                SELECT COUNT(*)
                FROM subscriber_master sm
                LEFT JOIN subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
                LEFT JOIN mas_kyc_status mk ON sk.kyc_status = mk.ID
                LEFT JOIN organization_enrolment oe ON sm.org_id = oe.id
                LEFT JOIN mas_user_type mu ON sm.user_type = mu.id
                LEFT JOIN mas_user_role mr ON sm.role = mr.id
                WHERE sm.mobile = ?
                  AND sk.kyc_expiry_date < NOW()
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, mobileNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        }

        return count;
    }

}