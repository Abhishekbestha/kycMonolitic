package com.kyc.controller.internal;

import com.kyc.service.sql.MySqlAccess;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Internal endpoint for monitoring database connection pool health
 * Use this to troubleshoot connection pool issues in QA/Production
 */
@RestController
@RequestMapping("/internal")
public class ConnectionPoolHealthController {

    @GetMapping(value = "/pool-health", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPoolHealth() {
        Map<String, Object> response = new HashMap<>();

        try {
            if (MySqlAccess.dataSourcePoolForKyc == null) {
                response.put("status", "ERROR");
                response.put("message", "DataSource pool is not initialized");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            if (!(MySqlAccess.dataSourcePoolForKyc instanceof HikariDataSource hikariDS)) {
                response.put("status", "ERROR");
                response.put("message", "DataSource is not a HikariDataSource");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            HikariPoolMXBean poolMXBean = hikariDS.getHikariPoolMXBean();

            // Connection pool metrics
            Map<String, Object> poolMetrics = new HashMap<>();
            poolMetrics.put("activeConnections", poolMXBean.getActiveConnections());
            poolMetrics.put("idleConnections", poolMXBean.getIdleConnections());
            poolMetrics.put("totalConnections", poolMXBean.getTotalConnections());
            poolMetrics.put("threadsAwaitingConnection", poolMXBean.getThreadsAwaitingConnection());

            // Pool configuration
            Map<String, Object> poolConfig = new HashMap<>();
            poolConfig.put("minimumIdle", hikariDS.getMinimumIdle());
            poolConfig.put("maximumPoolSize", hikariDS.getMaximumPoolSize());
            poolConfig.put("connectionTimeout", hikariDS.getConnectionTimeout());
            poolConfig.put("idleTimeout", hikariDS.getIdleTimeout());
            poolConfig.put("maxLifetime", hikariDS.getMaxLifetime());
            poolConfig.put("leakDetectionThreshold", hikariDS.getLeakDetectionThreshold());
            poolConfig.put("poolName", hikariDS.getPoolName());
            poolConfig.put("jdbcUrl", hikariDS.getJdbcUrl());
            poolConfig.put("username", hikariDS.getUsername());

            // Health status determination
            int activeConnections = poolMXBean.getActiveConnections();
            int totalConnections = poolMXBean.getTotalConnections();
            int maxPoolSize = hikariDS.getMaximumPoolSize();
            int threadsWaiting = poolMXBean.getThreadsAwaitingConnection();

            String healthStatus;
            String healthMessage;

            if (threadsWaiting > 0) {
                healthStatus = "CRITICAL";
                healthMessage = "Threads are waiting for connections! Pool may be exhausted.";
            } else if (totalConnections >= maxPoolSize * 0.9) {
                healthStatus = "WARNING";
                healthMessage = "Connection pool is near capacity (>90% utilized).";
            } else if (activeConnections > totalConnections * 0.8) {
                healthStatus = "WARNING";
                healthMessage = "High active connection ratio (>80%).";
            } else {
                healthStatus = "HEALTHY";
                healthMessage = "Connection pool is operating normally.";
            }

            // Build response
            response.put("status", healthStatus);
            response.put("message", healthMessage);
            response.put("timestamp", System.currentTimeMillis());
            response.put("metrics", poolMetrics);
            response.put("configuration", poolConfig);

            // Calculate utilization percentage
            double utilizationPercent = (totalConnections * 100.0) / maxPoolSize;
            response.put("poolUtilization", String.format("%.2f%%", utilizationPercent));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Error retrieving pool health: " + e.getMessage());
            response.put("error", e.getClass().getName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Soft evict idle connections (useful for testing)
     */
    @GetMapping(value = "/pool-evict-idle", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> evictIdleConnections() {
        Map<String, Object> response = new HashMap<>();

        try {
            if (MySqlAccess.dataSourcePoolForKyc instanceof HikariDataSource hikariDS) {
                HikariPoolMXBean poolMXBean = hikariDS.getHikariPoolMXBean();

                int idleBeforeEvict = poolMXBean.getIdleConnections();
                poolMXBean.softEvictConnections();

                // Wait a moment for eviction to complete
                Thread.sleep(500);

                int idleAfterEvict = poolMXBean.getIdleConnections();

                response.put("status", "SUCCESS");
                response.put("message", "Idle connections evicted");
                response.put("idleConnectionsBefore", idleBeforeEvict);
                response.put("idleConnectionsAfter", idleAfterEvict);
                response.put("connectionsEvicted", idleBeforeEvict - idleAfterEvict);

                return ResponseEntity.ok(response);
            } else {
                response.put("status", "ERROR");
                response.put("message", "DataSource is not a HikariDataSource");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", "Error evicting idle connections: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
