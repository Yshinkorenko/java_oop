package factory;

import java.util.concurrent.atomic.AtomicInteger;

public class Dealer implements Runnable {
    private final int number;
    private final Storage<Auto> autoStorage;
    private final AtomicInteger delayMs;
    private final SaleLogger logger;
    private final Controller controller;
    private volatile boolean running = true;

    public Dealer(int number,
                  Storage<Auto> autoStorage,
                  AtomicInteger delayMs,
                  SaleLogger logger,
                  Controller controller) {
        this.number = number;
        this.autoStorage = autoStorage;
        this.delayMs = delayMs;
        this.logger = logger;
        this.controller = controller;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try {
            while (running) {
                Thread.sleep(Math.max(0, delayMs.get()));
                Auto car = autoStorage.take();
                logger.logSale(number, car);
                controller.notifyCarSold();
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
