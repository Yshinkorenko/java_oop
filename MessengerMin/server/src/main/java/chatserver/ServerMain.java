package chatserver;

import java.io.InputStream;
import java.io.FileInputStream;

public class ServerMain {

    public static void main(String[] args) throws Exception {

        Config cfg;

        if (args.length > 0) {
            try (InputStream is = new FileInputStream(args[0])) {
                cfg = new Config(is);

            }

    }

else {

    InputStream is = ServerMain.class.getClassLoader().getResourceAsStream("config.properties");

    if (is == null) throw new IllegalStateException("Cannot find config.properties on classpath. Pass a path as program argument.");

    cfg = new Config(is);

}

new ChatServer(cfg).start();

}

}


