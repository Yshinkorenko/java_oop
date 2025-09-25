package factory;

import threadpool.ThreadPool;

public class Controller implements Runnable {
    private final Storage<Auto> autoStorage;
    private final Storage<Body> bodyStorage;
    private final Storage<Motor> motorStorage;
    private final Storage<Accessory> accessoryStorage;
    private final ThreadPool pool;
    private final double targetRatio;
    private volatile boolean running = true;

    public Controller(Storage<Auto> autoStorage,
                      Storage<Body> bodyStorage,
                      Storage<Motor> motorStorage,
                      Storage<Accessory> accessoryStorage,
                      ThreadPool pool,
                      double targetRatio) {
        this.autoStorage = autoStorage;
        this.bodyStorage = bodyStorage;
        this.motorStorage = motorStorage;
        this.accessoryStorage = accessoryStorage;
        this.pool = pool;
        this.targetRatio = targetRatio;
    }

    public synchronized void notifyCarSold() {
        this.notifyAll();
    }

    public void stop() {
        running = false;
        synchronized (this) {
            this.notifyAll();
        }
    }

    @Override
    public void run() {
        // Initial planning to avoid "lost notify" at startup
        plan();
        while (running) {
            try {
                synchronized (this) {
                    this.wait();
                }
                if (!running) break;
                plan();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void plan() {
        int desired = (int) Math.round(autoStorage.capacity() * targetRatio);
        int toMake;
        synchronized (autoStorage) {
            toMake = Math.max(0, desired - autoStorage.size());
        }
        for (int i = 0; i < toMake; i++) {
            pool.submit(new AssemblerTask(bodyStorage, motorStorage, accessoryStorage, autoStorage));
        }
    }
}
