package com.kyc.service.sql;

import com.kyc.core.config.PropertyInputs;
import com.kyc.core.utils.CodecUtils;
import com.kyc.core.utils.CommonUtils;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Objects;

@Component
@DependsOn({"propertyInputs", "loggerFactory"})
@Order(3)  // Third: Initialize MySQL DataSource (needs PropertyInputs for DB config)
public class MySqlAccess {

    public static String currentClassName = "MySqlAccess";
    public static DataSource dataSourcePoolForKyc;
    public static DataSource dataSourcePoolForDigital;
    private static PropertyInputs propertyInputs;

    @Autowired
    public MySqlAccess(PropertyInputs propertyInputs) {
        MySqlAccess.propertyInputs = propertyInputs;
    }

    private static DataSource createDataSourceForKyc() {
        try {
            String host = propertyInputs.getMYSQL_DB_HOST();
            String port = propertyInputs.getMYSQL_DB_PORT();
            String schema = propertyInputs.getMYSQL_DB_SCHEMA_KYC();
            String idleTime = propertyInputs.getMYSQL_DB_IDLE_TIME();
            String poolSize = propertyInputs.getMYSQL_DB_MAX_POOL_SIZE();
            String user = Objects.requireNonNull(CodecUtils.emDecrypt(propertyInputs.getMYSQL_DB_USERNAME())).trim();
            String password = Objects.requireNonNull(CodecUtils.emDecrypt(propertyInputs.getMYSQL_DB_PASSWORD())).trim();

            String url = "jdbc:mysql://" + host + ":" + port + "/" + schema
                    + "?tcpKeepAlive=true"
                    + "&autoReconnect=true"
                    + "&useSSL=false"
                    + "&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=UTC"
                    + "&connectionAttributes=program_name:lankapay";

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

            return new HikariDataSource(config);
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(currentClassName, ex);
            return null;
        }
    }

    private static DataSource createDataSourceForDigital() {
        try {
            String host = propertyInputs.getMYSQL_DB_HOST();
            String port = propertyInputs.getMYSQL_DB_PORT();
            String schema = propertyInputs.getMYSQL_DB_SCHEMA_DIGITAL();
            String idleTime = propertyInputs.getMYSQL_DB_IDLE_TIME();
            String poolSize = propertyInputs.getMYSQL_DB_MAX_POOL_SIZE();
            String user = Objects.requireNonNull(CodecUtils.emDecrypt(propertyInputs.getMYSQL_DB_USERNAME())).trim();
            String password = Objects.requireNonNull(CodecUtils.emDecrypt(propertyInputs.getMYSQL_DB_PASSWORD())).trim();

//            String url = "jdbc:mysql://" + host + ":" + port + "/" + schema + "?tcpKeepAlive=true&autoReconnect=true&useSSL=false&connectionAttributes=program_name:digitalsystem";

            String url = "jdbc:mysql://" + host + ":" + port + "/" + schema
                    + "?tcpKeepAlive=true"
                    + "&autoReconnect=true"
                    + "&useSSL=false"
                    + "&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=UTC"
                    + "&connectionAttributes=program_name:lankapay";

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

            return new HikariDataSource(config);
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(currentClassName, ex);
            return null;
        }
    }

    @PostConstruct
    public void initializeDataSources() {
        dataSourcePoolForKyc = createDataSourceForKyc();
        dataSourcePoolForDigital = createDataSourceForDigital();
    }

    @PreDestroy
    public void closeConnectionPools() {
        try {
            if (dataSourcePoolForKyc instanceof HikariDataSource hikariDS) {
                if (!hikariDS.isClosed()) {
                    try {
                        var poolMXBean = hikariDS.getHikariPoolMXBean();
                    } catch (Exception logEx) {
                        logEx.printStackTrace();
                    }
                    hikariDS.close();
                }
                dataSourcePoolForKyc = null;
            }

            // Close Digital connection pool
            if (dataSourcePoolForDigital instanceof HikariDataSource hikariDS) {
                if (!hikariDS.isClosed()) {
                    try {
                        var poolMXBean = hikariDS.getHikariPoolMXBean();
                    } catch (Exception logEx) {
                        logEx.printStackTrace();
                    }
                    hikariDS.close();
                }
                dataSourcePoolForDigital = null;
            }
        } catch (Exception ex) {
            CommonUtils.errorStackTrace(currentClassName, ex);
        }
    }

}