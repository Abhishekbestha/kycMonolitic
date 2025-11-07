package com.kyc.service.sql;

import com.kyc.core.utils.CommonUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DocsSql {

    public static boolean checkDocIdentifier(String docIdentifier) {
        String sql = "SELECT count(*) FROM mas_docs_identifiers WHERE is_active = 1 AND name = ?";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, docIdentifier);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return false;
    }

}