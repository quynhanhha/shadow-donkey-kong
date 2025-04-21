package main.java.game.core;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Central configuration manager for the game.
 * Handles loading and accessing properties from configuration files.
 */
public final class Config {
    private static final Logger LOGGER = Logger.getLogger(Config.class.getName());
    
    // File paths
    private static final String APP_PROPERTIES_PATH = "res/app.properties";
    private static final String MESSAGE_PROPERTIES_PATH = "res/message_en.properties";
    
    // Default values
    private static final int DEFAULT_INT_VALUE = 0;
    private static final String DEFAULT_STRING_VALUE = "";
    
    // Properties objects to hold application and message configurations
    private static final Properties appProps = new Properties();
    private static final Properties msgProps = new Properties();
    
    // Prevent instantiation
    private Config() {}

    static {
        loadProperties();
    }

    /**
     * Loads properties from configuration files.
     * Logs errors if files cannot be loaded.
     */
    private static void loadProperties() {
        try (FileInputStream appIn = new FileInputStream(APP_PROPERTIES_PATH);
             FileInputStream msgIn = new FileInputStream(MESSAGE_PROPERTIES_PATH)) {
            
            appProps.load(appIn);
            msgProps.load(msgIn);
            
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load properties files", e);
            throw new RuntimeException("Failed to initialize configuration", e);
        }
    }

    /**
     * Retrieves a string property value from app.properties.
     *
     * @param key The property key
     * @return The property value, or empty string if not found
     */
    public static String getApp(String key) {
        String value = appProps.getProperty(key);
        if (value == null) {
            LOGGER.warning(() -> String.format("Missing key in app.properties: %s", key));
            return DEFAULT_STRING_VALUE;
        }
        return value;
    }

    /**
     * Retrieves an integer property value from app.properties.
     *
     * @param key The property key
     * @return The property value as integer, or 0 if not found or invalid
     */
    public static int getAppInt(String key) {
        try {
            return Integer.parseInt(getApp(key));
        } catch (NumberFormatException e) {
            LOGGER.warning(() -> String.format("Value for '%s' is not a valid integer", key));
            return DEFAULT_INT_VALUE;
        }
    }

    /**
     * Retrieves a double property value from app.properties.
     *
     * @param key The property key
     * @return The property value as double, or 0.0 if not found or invalid
     */
    public static double getAppDouble(String key) {
        try {
            return Double.parseDouble(getApp(key));
        } catch (NumberFormatException e) {
            LOGGER.warning(() -> String.format("Value for '%s' is not a valid double", key));
            return 0.0;
        }
    }

    /**
     * Retrieves a boolean property value from app.properties.
     * Accepts "true", "false", "1", "0" (case insensitive)
     *
     * @param key The property key
     * @return The property value as boolean, or false if not found or invalid
     */
    public static boolean getAppBoolean(String key) {
        String value = getApp(key).toLowerCase();
        return value.equals("true") || value.equals("1");
    }

    /**
     * Retrieves a message from message_en.properties.
     *
     * @param key The message key
     * @return The message value, or empty string if not found
     */
    public static String getMsg(String key) {
        String value = msgProps.getProperty(key);
        if (value == null) {
            LOGGER.warning(() -> String.format("Missing key in message_en.properties: %s", key));
            return DEFAULT_STRING_VALUE;
        }
        return value;
    }

    /**
     * Reloads all properties from files.
     * Useful for development when properties are changed without restarting.
     */
    public static void reload() {
        loadProperties();
    }
}
