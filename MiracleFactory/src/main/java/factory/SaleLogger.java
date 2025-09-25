package factory;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SaleLogger implements Closeable {
    private final boolean enabled;
    private final PrintWriter out;

    public SaleLogger(File file) throws IOException {
        this.enabled = true;
        this.out = new PrintWriter(new BufferedWriter(new FileWriter(file, true)), true);
    }

    public SaleLogger() {
        this.enabled = false;
        this.out = null;
    }

    public synchronized void logSale(int dealerNumber, Auto auto) {
        if (!enabled) return;
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        out.printf("%s: Dealer %d: Auto %d (Body: %d, Motor: %d, Accessory: %d)%n",
                time, dealerNumber, auto.getId(), auto.getBody().getId(), auto.getMotor().getId(), auto.getAccessory().getId());
    }

    @Override
    public void close() {
        if (out != null) out.close();
    }
}
