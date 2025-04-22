package game;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Utility class for file I/O operations.
 */
public class IOUtils {
    private IOUtils() {} // Prevent instantiation

    /**
     * Reads a properties file and returns its contents as a Properties object.
     *
     * @param filePath Path to the properties file
     * @return Properties object containing the file contents
     */
    public static Properties readPropertiesFile(String filePath) {
        Properties props = new Properties();
        try {
            FileInputStream in = new FileInputStream(filePath);
            props.load(in);
            in.close();
        } catch (IOException e) {
            System.err.println("Error reading properties file: " + filePath);
            e.printStackTrace();
        }
        return props;
    }
} 