package com.kyc.service.sql;

import com.kyc.utils.CodecUtils;
import com.kyc.utils.config.PropertyInputs;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TrackApplicationSql {

    public static List<Map<String, String>> fetchTrackKycRecordsList(String mobile) throws SQLException {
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
                         WHERE sm.mobile = ? ORDER BY sk.created_date DESC;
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
                    row.put("encId", CodecUtils.AESencrypt(kycId + "|" + mobile + "|" + txnId, MassProperties.getConfigurations().getAES_KEY()));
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

    public static List<Map<String, String>> getPlansList(String mobileNo) {
        List<Map<String, String>> resultList = new ArrayList<>();

        // Get KYC schema name from configuration
        PropertyInputs props = new PropertyInputs();
        String kycSchema = props.getMYSQL_DB_SCHEMA_KYC();

        // Query joins Digital schema tables (orders, mas_product_plans, mas_plan_type, payments)
        // with KYC schema tables (subscriber_master, subscriber_kyc, organization_enrolment, mas_user_type)
        String query = """
            SELECT sm.application_no, mp.plan_description, mt.plan_type_name, mut.name AS kyc_type,
                   oe.organization_name, p.payment_status, o.valid_from, o.valid_to
            FROM orders o
            LEFT JOIN mas_product_plans mp ON o.plan_id = mp.plan_id
            LEFT JOIN mas_plan_type mt ON mp.plan_type_id = mp.plan_type_id
            LEFT JOIN payments p ON p.order_id = o.order_id
            LEFT JOIN %s.subscriber_master sm ON p.mobile_no = sm.mobile
            LEFT JOIN %s.subscriber_kyc sk ON sm.subscriber_id = sk.subscriber_id
            LEFT JOIN %s.organization_enrolment oe ON sm.org_id = oe.id
            LEFT JOIN %s.mas_user_type mut ON sm.user_type = mut.id
            WHERE sm.mobile = ?
        """.formatted(kycSchema, kycSchema, kycSchema, kycSchema);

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
}