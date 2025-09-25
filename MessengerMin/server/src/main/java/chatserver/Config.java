package chatserver;

import java.io.FileInputStream;

import java.io.IOException;

import java.io.InputStream;

import java.util.Properties;

public class Config {

    public int port;

    public boolean logging;

    public int historyLimit;

    public long sessionTimeoutMillis;

    public Config(String path) throws IOException {

        Properties p = new Properties();

        try (FileInputStream fis = new FileInputStream(path)) {
            p.load(fis);

        }

    initFromProps(p);

}

public Config(InputStream is) throws IOException {

    Properties p = new Properties();

    p.load(is);

    initFromProps(p);

}

private void initFromProps(Properties p) {

    port = Integer.parseInt(p.getProperty("server.port", "5050"));

    logging = Boolean.parseBoolean(p.getProperty("logging.enabled", "true"));

    historyLimit = Integer.parseInt(p.getProperty("history.limit", "50"));

    sessionTimeoutMillis = Long.parseLong(p.getProperty("session.timeout.millis", "120000"));

}

}


