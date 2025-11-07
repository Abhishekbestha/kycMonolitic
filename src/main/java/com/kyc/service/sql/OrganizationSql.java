package com.kyc.service.sql;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kyc.core.utils.CommonUtils;

import java.sql.*;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrganizationSql {

    public static Map<String, Object> saveOrganization(Map<String, Object> input) {
        Map<String, Object> result = new HashMap<>();
        String sql = """
                INSERT INTO organization_enrolment
                (organization_name, address, city, state, country, postal_code,
                 tin, br_number, incorporation_date, is_active, status,
                 created_date, created_by, created_ip, valid_from, valid_till)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?, ?, CURRENT_TIMESTAMP, (NOW() + INTERVAL 2 YEAR))
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, (String) input.get("organization_name"));
            ps.setString(2, (String) input.get("address"));
            ps.setString(3, (String) input.get("city"));
            ps.setString(4, (String) input.get("state"));
            ps.setString(5, (String) input.get("country"));
            ps.setString(6, (String) input.get("postal_code"));
            ps.setString(7, (String) input.get("tin"));
            ps.setString(8, (String) input.get("br_number"));

            Object incDate = input.get("incorporation_date");
            if (incDate instanceof LocalDate) {
                ps.setDate(9, Date.valueOf((LocalDate) incDate));
            } else {
                ps.setNull(9, Types.DATE);
            }
            ps.setBoolean(10, input.get("is_active") != null && (boolean) input.get("is_active"));
            ps.setInt(11, input.get("status") != null ? (int) input.get("status") : 1);
            ps.setInt(12, input.get("created_by") != null ? (int) input.get("created_by") : 0);
            ps.setString(13, (String) input.get("created_ip"));
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int orgId = rs.getInt(1);
                        result.put("orgId", orgId);
                    }
                }
                result.put("status", 1);
                result.put("message", "Organization enrolled successfully.");
            } else {
                result.put("status", 0);
                result.put("message", "Insert failed, no rows affected.");
            }
        } catch (SQLException e) {
            result.put("status", 0);
            result.put("message", e.getMessage());
        }
        return result;
    }

    public static Map<String, Object> fetchOrgDetailsWithId(int orgId) throws SQLException {
        Map<String, Object> map = new HashMap<>();
        String sql = """
                SELECT * FROM organization_enrolment where id = ? AND is_active = 1;
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             CallableStatement stmt = conn.prepareCall(sql)) {
            stmt.setInt(1, orgId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    map.put("orgId", rs.getInt("id"));
                    map.put("organizationAddress", rs.getString("address"));
                    map.put("organizationCity", rs.getString("city"));
                    map.put("organizationState", rs.getString("state"));
                    map.put("organizationPostalCode", rs.getString("postal_code"));
                    map.put("organizationTin", rs.getString("tin"));
                    map.put("organizationBrNumber", rs.getString("br_number"));
                    map.put("organizationActive", rs.getInt("is_active"));
                    map.put("organizationType", rs.getInt("organization_type"));
                }
            }
        }
        return map;
    }

    public static Map<String, Object> fetchOrgDetailsWithName(String organization_name) throws SQLException {
        Map<String, Object> map = new HashMap<>();
        String sql = """
            SELECT * FROM organization_enrolment oe
            LEFT JOIN mas_org_status ms ON oe.status = ms.id
            WHERE organization_name = ? AND is_active = 1;
            """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, organization_name);

            try (ResultSet rs = stmt.executeQuery()) {
                int orgStatus = 0; // default → no record
                if (rs.next()) {
                    orgStatus = rs.getInt("status");

                    map.put("orgId", rs.getInt("id"));
                    map.put("organizationAddress", rs.getString("address"));
                    map.put("organizationCity", rs.getString("city"));
                    map.put("organizationState", rs.getString("state"));
                    map.put("organizationPostalCode", rs.getString("postal_code"));
                    map.put("organizationTin", rs.getString("tin"));
                    map.put("organizationBrNumber", rs.getString("br_number"));
                    map.put("organizationActive", rs.getInt("is_active"));
                    map.put("organizationType", rs.getInt("organization_type"));
                    map.put("organizationStatus", orgStatus);
                } else {
                    map.put("organizationStatus", orgStatus);
                }

                String orgStatusMsg = (orgStatus == 0) ? "No Organization available."
                        : (orgStatus == 1) ? "Organization pending for approval."
                        : (orgStatus == 2) ? "Organization exists and approved."
                        : (orgStatus == 3) ? "Organization rejected."
                        : "Unknown organization status.";
                map.put("orgStatusMsg", orgStatusMsg);
            }
        }
        return map;
    }

    public static void updateOrganizationType(int orgId, int organizationType) {
        String sql = """
                UPDATE organization_enrolment SET organization_type = ? WHERE id = ?
                """;
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, organizationType);
            ps.setInt(2, orgId);
            ps.executeUpdate();
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
    }

    public static Map<Integer, String> getOrgTypes() {
        Map<Integer, String> orgTypes = new HashMap<>();
        String sql = "SELECT id, name FROM mas_org_types where is_active = 1";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orgTypes.put(rs.getInt("id"), rs.getString("name"));
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return orgTypes;
    }

    public static boolean checkOrgTypeAvailability(int orgTypeId) {
        String sql = "SELECT count(*) AS available FROM mas_org_types WHERE is_active = 1 AND id = ?;";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orgTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return false;
    }

    public static Map<Integer, Map<String, List<Map<String, String>>>> getOrgDocsList(int organizationTypeId) {
        Map<Integer, Map<String, List<Map<String, String>>>> docListMap = new HashMap<>();
        String sql = "SELECT custom_fields FROM mas_org_types WHERE id = ? AND is_active = 1";
        ObjectMapper mapper = new ObjectMapper();

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, organizationTypeId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String docsJson = rs.getString("custom_fields");

                    if (docsJson != null && !docsJson.trim().isEmpty()) {
                        // Parse JSON into a map of "textFields" and "uploadsFields"
                        Map<String, List<Map<String, String>>> fields = mapper.readValue(
                                docsJson, new TypeReference<>() {
                                }
                        );

                        docListMap.put(organizationTypeId, fields);
                    } else {
                        docListMap.put(organizationTypeId, Collections.emptyMap());
                    }
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return docListMap;
    }

    public static Map<String, String> getMandateDocsTemplates(int id) {
        String sql = "SELECT board_resolution_doc, terms_conditions_doc " +
                "FROM mas_org_types WHERE id = ?";

        Map<String, String> resultMap = new HashMap<>();
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    resultMap.put("board_resolution_doc", rs.getString("board_resolution_doc"));
                    resultMap.put("terms_conditions_doc", rs.getString("terms_conditions_doc"));
                }
            }
        } catch (Exception e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return resultMap;
    }

    public static String getOrgTypeNameById(int id) {
        String sql = "SELECT name FROM mas_org_types WHERE id = ?";
        String orgTypeName = null;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    orgTypeName = rs.getString("name");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orgTypeName;
    }

}