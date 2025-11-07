package com.kyc.service.sql;

import com.kyc.core.utils.CommonUtils;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class TransactionsSql {

    public static Map<String, Object> getTransactionNoWithTxnId(int txnId) {
        Map<String, Object> result = new HashMap<>();

        String query = """
                    SELECT * FROM transaction_details where id = ?;
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, txnId);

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

}
