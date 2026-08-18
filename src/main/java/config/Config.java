package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    public String getKey() throws IOException {
        try (InputStream resourceAsStream = Config.class.getResourceAsStream("/Config.properties")) {
            if (resourceAsStream == null) {
                throw new IOException("config.Config file not found");
            }
            Properties prop = new Properties();
            prop.load(resourceAsStream);
            String apiKey = prop.getProperty("apiKey");
            if (apiKey == null || apiKey.isBlank()) {
                throw new IOException("API key is missing in config.Properties");
            }
            return apiKey;
        }
    }
}
