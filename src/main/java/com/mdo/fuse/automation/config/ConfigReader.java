package com.mdo.fuse.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton configuration reader that loads properties from config.properties.
 * All credentials, URLs, and test data are centralized here.
 */
public class ConfigReader {

    private static ConfigReader instance;
    private final Properties properties;

    private ConfigReader() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("config.properties not found in classpath");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    /**
     * Get the singleton instance of ConfigReader.
     */
    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    /**
     * Get a property value by key.
     *
     * @param key the property key
     * @return the property value, or null if not found
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Get a property value with a default fallback.
     *
     * @param key          the property key
     * @param defaultValue fallback value if key is not found
     * @return the property value or defaultValue
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    // ---- Convenience accessors ----

    public String getAppUrl() {
        return getProperty("app.url");
    }

    public String getOrgId() {
        return getProperty("org.id");
    }

    public String getTenantName() {
        return getProperty("tenant.name");
    }

    public String getInitiatorUsername() {
        return getProperty("initiator.username");
    }

    public String getInitiatorPassword() {
        return getProperty("initiator.password");
    }

    public String getReviewerUsername() {
        return getProperty("reviewer.username");
    }

    public String getReviewerPassword() {
        return getProperty("reviewer.password");
    }

    public String getFlowName() {
        return getProperty("flow.name");
    }

    public String getPlantCode() {
        return getProperty("plant.code");
    }

    public String getPlantLabel() {
        return getProperty("plant.label");
    }

    public String getMaterialTypeSearch() {
        return getProperty("material.type.search");
    }

    public String getLotSizeValue() {
        return getProperty("lot.size.value");
    }

    public boolean isBrowserHeadless() {
        return Boolean.parseBoolean(getProperty("browser.headless", "false"));
    }

    public double getBrowserSlowMo() {
        return Double.parseDouble(getProperty("browser.slow.mo", "0"));
    }

    public double getBrowserTimeout() {
        return Double.parseDouble(getProperty("browser.timeout", "60000"));
    }
}
