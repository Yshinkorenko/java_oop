package factory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {
    private final Properties p = new Properties();

    public Config() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("factory.properties")) {
            if (in == null) {
                throw new IllegalStateException("factory.properties not found");
            }
            p.load(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public int getInt(String key, int def) {
        return Integer.parseInt(p.getProperty(key, Integer.toString(def)));
    }

    public boolean getBool(String key, boolean def) {
        return Boolean.parseBoolean(p.getProperty(key, Boolean.toString(def)));
    }

    public double getDouble(String key, double def) {
        return Double.parseDouble(p.getProperty(key, Double.toString(def)));
    }

    public String get(String key, String def) {
        return p.getProperty(key, def);
    }
}
