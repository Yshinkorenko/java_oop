package factory;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

public abstract class SupplierBase<T> implements Runnable {
    protected final Storage<T> storage;
    protected final Supplier<T> factory;
    protected final java.util.concurrent.atomic.AtomicInteger delayMs;
    protected volatile boolean running = true;
    private final AtomicLong produced = new AtomicLong();

    public SupplierBase(Storage<T> storage, Supplier<T> factory, java.util.concurrent.atomic.AtomicInteger delayMs) {
        this.storage = storage;
        this.factory = factory;
        this.delayMs = delayMs;
    }

    public long getProduced() {
        return produced.get();
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try {
            while (running) {
                Thread.sleep(Math.max(0, delayMs.get()));
                T item = factory.get();
                storage.put(item);
                produced.incrementAndGet();
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }
}
