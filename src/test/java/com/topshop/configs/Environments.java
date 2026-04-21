package com.topshop.configs;

import lombok.extern.slf4j.Slf4j;

import static com.topshop.configs.EnvironmentManager.envConf;

@Slf4j
public enum Environments {

    STAGE,
    PROD;

    public static final long responseTimeout = getResponseTimeout();
    public static final Environments env = current();
    public static final boolean enableApiLogs = getEnabledLogs();

    private static Environments current() {
        String currentEnv =
                System.getProperty("env") != null && !System.getProperty("env").isEmpty()
                        ? System.getProperty("env")
                        : envConf.env();
        log.info("Environment: {}", currentEnv);
        return Environments.valueOf(currentEnv.toUpperCase());
    }

    private static long getResponseTimeout() {
        long res =
                System.getProperty("timeout") != null && !System.getProperty("timeout").isEmpty()
                        ? Long.parseLong(System.getProperty("timeout"))
                        : envConf.responseTimeout();
        log.info("Expected API response timeout: {}", res);
        return res;
    }

    private static boolean getEnabledLogs() {
        boolean res =
                System.getProperty("logs") != null && !System.getProperty("logs").isEmpty()
                        ? Boolean.parseBoolean(System.getProperty("logs"))
                        : envConf.enableLogging();
        log.info("RestAssured logs enabled: {}", res);
        return res;
    }
}
