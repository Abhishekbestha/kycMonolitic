package com.kyc.service.sql;

import com.kyc.utils.CodecUtils;
import com.kyc.utils.CommonUtils;
import com.kyc.utils.config.PropertyInputs;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Objects;
import java.util.Properties;

@Component
public class MySqlAccess {

    public static Properties property = null;
    public static DataSource dataSourcePoolForKyc = getDataSourceForKyc();
    public static DataSource dataSourcePoolForDigital = getDataSourceForDigital();
    public static String currentClassName = "MySqlAccess";
    private static Boolean initialized = false;
    static MassProperties properties = null;

    static {
        try {
            initialize();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public MySqlAccess() throws Exception {
        if (!initialized) {
            initialize();
        }
    }

    public MySqlAccess(Boolean forceUpdate) throws Exception {
        if (forceUpdate) {
            initialize();
        }
    }

    private static void initialize() {
        try {
            properties = MassProperties.getConfigurations();
            initialized = true;
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(currentClassName, ex);
        }

    }

    public static DataSource getDataSourceForKyc() {
        try {
            PropertyInputs props = new PropertyInputs();
            String user = Objects.requireNonNull(CodecUtils.emDecrypt(props.getMYSQL_DB_USERNAME())).trim();
            String password = Objects.requireNonNull(CodecUtils.emDecrypt(props.getMYSQL_DB_PASSWORD())).trim();
            String host = props.getMYSQL_DB_HOST();
            String port = props.getMYSQL_DB_PORT();
            String schema = props.getMYSQL_DB_SCHEMA_KYC();
            String idleTime = props.getMYSQL_DB_IDLE_TIME();
            String poolSize = props.getMYSQL_DB_MAX_POOL_SIZE();
            String url = "jdbc:mysql://" + host + ":" + port + "/" + schema + "?tcpKeepAlive=true&autoReconnect=true&useSSL=false&connectionAttributes=program_name:kycsystem";

            if (dataSourcePoolForKyc == null) {
                HikariConfig config = new HikariConfig();
                config.setDriverClassName("com.mysql.cj.jdbc.Driver");
                config.setJdbcUrl(url);
                config.setUsername(user);
                config.setPassword(password);

                // Connection pool sizing
                config.setMinimumIdle(CommonUtils.safeParseInt(idleTime));
                config.setMaximumPoolSize(CommonUtils.safeParseInt(poolSize));

                // Connection timeout settings (CRITICAL FOR PREVENTING CONNECTION LEAKS)
                config.setConnectionTimeout(30000);          // 30 seconds - wait time for getting connection from pool
                config.setIdleTimeout(600000);               // 10 minutes - idle connection timeout
                config.setMaxLifetime(1800000);              // 30 minutes - maximum connection lifetime
                config.setLeakDetectionThreshold(60000);     // 60 seconds - connection leak detection

                // Connection validation (PREVENTS BROKEN CONNECTIONS)
                config.setConnectionTestQuery("SELECT 1");   // Validate connections before use
                config.setAutoCommit(true);                  // Auto-commit by default

                // Performance optimization
                config.addDataSourceProperty("cachePrepStmts", "true");
                config.addDataSourceProperty("prepStmtCacheSize", "250");
                config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
                config.addDataSourceProperty("useServerPrepStmts", "true");

                // Pool naming for monitoring
                config.setPoolName("KYC-MySQL-Pool");

                dataSourcePoolForKyc = new HikariDataSource(config);

//                CommonUtils.log(currentClassName, "HikariCP Connection Pool initialized successfully");
//                CommonUtils.log(currentClassName, "Pool Config - Min Idle: " + config.getMinimumIdle() +
//                               ", Max Pool Size: " + config.getMaximumPoolSize() +
//                               ", Connection Timeout: " + config.getConnectionTimeout() + "ms" +
//                               ", Idle Timeout: " + config.getIdleTimeout() + "ms" +
//                               ", Max Lifetime: " + config.getMaxLifetime() + "ms");
            }
            return dataSourcePoolForKyc;
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(currentClassName, ex);
            return null;
        }
    }

    public static DataSource getDataSourceForDigital() {
        try {
            PropertyInputs props = new PropertyInputs();
            String user = Objects.requireNonNull(CodecUtils.emDecrypt(props.getMYSQL_DB_USERNAME())).trim();
            String password = Objects.requireNonNull(CodecUtils.emDecrypt(props.getMYSQL_DB_PASSWORD())).trim();
            String host = props.getMYSQL_DB_HOST();
            String port = props.getMYSQL_DB_PORT();
            String schema = props.getMYSQL_DB_SCHEMA_DIGITAL();
            String idleTime = props.getMYSQL_DB_IDLE_TIME();
            String poolSize = props.getMYSQL_DB_MAX_POOL_SIZE();
            String url = "jdbc:mysql://" + host + ":" + port + "/" + schema + "?tcpKeepAlive=true&autoReconnect=true&useSSL=false&connectionAttributes=program_name:digitalsystem";

            if (dataSourcePoolForDigital == null) {
                HikariConfig config = new HikariConfig();
                config.setDriverClassName("com.mysql.cj.jdbc.Driver");
                config.setJdbcUrl(url);
                config.setUsername(user);
                config.setPassword(password);

                // Connection pool sizing
                config.setMinimumIdle(CommonUtils.safeParseInt(idleTime));
                config.setMaximumPoolSize(CommonUtils.safeParseInt(poolSize));

                // Connection timeout settings (CRITICAL FOR PREVENTING CONNECTION LEAKS)
                config.setConnectionTimeout(30000);          // 30 seconds - wait time for getting connection from pool
                config.setIdleTimeout(600000);               // 10 minutes - idle connection timeout
                config.setMaxLifetime(1800000);              // 30 minutes - maximum connection lifetime
                config.setLeakDetectionThreshold(60000);     // 60 seconds - connection leak detection

                // Connection validation (PREVENTS BROKEN CONNECTIONS)
                config.setConnectionTestQuery("SELECT 1");   // Validate connections before use
                config.setAutoCommit(true);                  // Auto-commit by default

                // Performance optimization
                config.addDataSourceProperty("cachePrepStmts", "true");
                config.addDataSourceProperty("prepStmtCacheSize", "250");
                config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
                config.addDataSourceProperty("useServerPrepStmts", "true");

                // Pool naming for monitoring
                config.setPoolName("Digital-MySQL-Pool");

                dataSourcePoolForDigital = new HikariDataSource(config);

//                CommonUtils.log(currentClassName, "HikariCP Connection Pool initialized successfully");
//                CommonUtils.log(currentClassName, "Pool Config - Min Idle: " + config.getMinimumIdle() +
//                               ", Max Pool Size: " + config.getMaximumPoolSize() +
//                               ", Connection Timeout: " + config.getConnectionTimeout() + "ms" +
//                               ", Idle Timeout: " + config.getIdleTimeout() + "ms" +
//                               ", Max Lifetime: " + config.getMaxLifetime() + "ms");
            }
            return dataSourcePoolForDigital;
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(currentClassName, ex);
            return null;
        }
    }

    @PreDestroy
    public void closeConnectionPools() {
        try {
//            CommonUtils.log(currentClassName, "Application shutdown initiated - closing HikariCP connection pools...");

            // Close KYC connection pool
            if (dataSourcePoolForKyc instanceof HikariDataSource hikariDS) {
                if (!hikariDS.isClosed()) {
                    // Log pool statistics before closing
                    try {
                        var poolMXBean = hikariDS.getHikariPoolMXBean();
//                        CommonUtils.log(currentClassName, "KYC Pool Statistics before shutdown:");
//                        CommonUtils.log(currentClassName, "  - Active Connections: " + poolMXBean.getActiveConnections());
//                        CommonUtils.log(currentClassName, "  - Idle Connections: " + poolMXBean.getIdleConnections());
//                        CommonUtils.log(currentClassName, "  - Total Connections: " + poolMXBean.getTotalConnections());
//                        CommonUtils.log(currentClassName, "  - Threads Awaiting Connection: " + poolMXBean.getThreadsAwaitingConnection());
                    } catch (Exception logEx) {
                        // Ignore logging errors
                    }

                    hikariDS.close();
//                    CommonUtils.log(currentClassName, "KYC HikariCP connection pool closed successfully");
                }
                dataSourcePoolForKyc = null;
            }

            // Close Digital connection pool
            if (dataSourcePoolForDigital instanceof HikariDataSource hikariDS) {
                if (!hikariDS.isClosed()) {
                    // Log pool statistics before closing
                    try {
                        var poolMXBean = hikariDS.getHikariPoolMXBean();
//                        CommonUtils.log(currentClassName, "Digital Pool Statistics before shutdown:");
//                        CommonUtils.log(currentClassName, "  - Active Connections: " + poolMXBean.getActiveConnections());
//                        CommonUtils.log(currentClassName, "  - Idle Connections: " + poolMXBean.getIdleConnections());
//                        CommonUtils.log(currentClassName, "  - Total Connections: " + poolMXBean.getTotalConnections());
//                        CommonUtils.log(currentClassName, "  - Threads Awaiting Connection: " + poolMXBean.getThreadsAwaitingConnection());
                    } catch (Exception logEx) {
                        // Ignore logging errors
                    }

                    hikariDS.close();
//                    CommonUtils.log(currentClassName, "Digital HikariCP connection pool closed successfully");
                }
                dataSourcePoolForDigital = null;
            }
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(currentClassName, ex);
//            CommonUtils.log(currentClassName, "ERROR: Failed to close connection pools: " + ex.getMessage());
        }
    }

}