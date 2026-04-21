package com.topshop.configs;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class EnvironmentManager {

    public static final EnvironmentConfig envConf = new EnvironmentConfig();

    public static class EnvironmentConfig {

        private final Properties properties = new Properties();

        private EnvironmentConfig() {
            try (InputStream input = EnvironmentConfig.class.getClassLoader()
                    .getResourceAsStream("environment.properties")) {
                if (input != null) {
                    properties.load(input);
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to load environment.properties", e);
            }
        }

        public boolean enableLogging() {
            return Boolean.parseBoolean(properties.getProperty("enable_logs", "false"));
        }

        public long responseTimeout() {
            return Long.parseLong(properties.getProperty("response_timeout_ms", "30000"));
        }

        public String env() {
            return properties.getProperty("env", "stage");
        }

        public String getBrowser() {
            return properties.getProperty("browser", "chrome");
        }
    }
}
