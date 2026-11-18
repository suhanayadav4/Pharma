package com.pharmaguard.system;

import com.pharmaguard.system.dto.HealthResponse;
import com.pharmaguard.system.dto.SystemStatusResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service to aggregate runtime health, JVM metrics, and database diagnostics.
 */
@Service
public class SystemStatusService {

    private final Environment environment;
    private final DataSource dataSource;

    @Value("${spring.application.name:pharmaguard-backend}")
    private String applicationName;

    public SystemStatusService(Environment environment, DataSource dataSource) {
        this.environment = environment;
        this.dataSource = dataSource;
    }

    public HealthResponse getQuickHealth() {
        String activeProfile = getActiveProfiles().isEmpty() ? "default" : String.join(", ", getActiveProfiles());
        return new HealthResponse("UP", applicationName, activeProfile);
    }

    public SystemStatusResponse getDetailedStatus() {
        SystemStatusResponse status = new SystemStatusResponse();
        status.setApplicationName(applicationName);
        status.setVersion("1.0.0");
        status.setJavaVersion(System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
        status.setActiveProfiles(getActiveProfiles());
        status.setUptimeSeconds(ManagementFactory.getRuntimeMXBean().getUptime() / 1000);

        // Memory Metrics
        Runtime runtime = Runtime.getRuntime();
        long totalMemoryMb = runtime.totalMemory() / (1024 * 1024);
        long freeMemoryMb = runtime.freeMemory() / (1024 * 1024);
        long usedMemoryMb = totalMemoryMb - freeMemoryMb;
        long maxMemoryMb = runtime.maxMemory() / (1024 * 1024);

        Map<String, Object> memoryMap = new HashMap<>();
        memoryMap.put("usedMb", usedMemoryMb);
        memoryMap.put("freeMb", freeMemoryMb);
        memoryMap.put("totalAllocatedMb", totalMemoryMb);
        memoryMap.put("maxAvailableMb", maxMemoryMb);
        status.setMemory(memoryMap);

        // Database Connectivity Check
        Map<String, Object> dbMap = new HashMap<>();
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            dbMap.put("status", "CONNECTED");
            dbMap.put("productName", metaData.getDatabaseProductName());
            dbMap.put("productVersion", metaData.getDatabaseProductVersion());
            dbMap.put("driverName", metaData.getDriverName());
        } catch (Exception e) {
            dbMap.put("status", "DISCONNECTED");
            dbMap.put("error", e.getMessage());
        }
        status.setDatabase(dbMap);

        return status;
    }

    private List<String> getActiveProfiles() {
        String[] profiles = environment.getActiveProfiles();
        return profiles.length == 0 ? Arrays.asList("default") : Arrays.asList(profiles);
    }
}
