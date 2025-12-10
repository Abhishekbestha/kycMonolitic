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

    public static boolean updateTxnStatus(int txnId, int status) {
        String query = """
                    UPDATE transaction_details SET txn_status = ? WHERE id = ?;
                """;

        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, status);
            ps.setInt(2, txnId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
            return false;
        }
    }

    public static Long getIdByTransactionNumber(String txnNumber) {
        String query = "SELECT id FROM transaction_details WHERE transaction_number = ?";
        try (Connection conn = MySqlAccess.dataSourcePoolForKyc.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, txnNumber);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getLong("id");
            }
        } catch (SQLException e) {
            CommonUtils.errorStackTrace("KYC", e);
        }
        return 0L;
    }

}
