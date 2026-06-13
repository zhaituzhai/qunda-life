package com.rubber.factory.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import javax.sql.DataSource;
import jakarta.annotation.PostConstruct;
import java.sql.Connection;
import java.sql.SQLException;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SqliteInitializer {

    private final DataSource dataSource;

    @PostConstruct
    public void init() {
        try (Connection conn = dataSource.getConnection()) {
            String url = conn.getMetaData().getURL();
            log.info("SQLite database URL: {}", url);

            if (isDatabaseEmpty(conn)) {
                log.info("Database is empty, executing init script...");
                ClassPathResource resource = new ClassPathResource("db/schema.sql");
                ScriptUtils.executeSqlScript(conn, resource);
                log.info("Database init completed.");
            } else {
                log.info("Database already initialized, skipping.");
            }
        } catch (SQLException e) {
            log.error("Failed to initialize SQLite database", e);
        }
    }

    private boolean isDatabaseEmpty(Connection conn) throws SQLException {
        try (var stmt = conn.createStatement();
             var rs = stmt.executeQuery(
                 "SELECT count(*) FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'")) {
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
            return true;
        }
    }
}
