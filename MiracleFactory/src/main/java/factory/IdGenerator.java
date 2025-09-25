package factory;

import java.util.concurrent.atomic.AtomicLong;

public final class IdGenerator {
    private static final AtomicLong GEN = new AtomicLong(1);

    public static long nextId() {
        return GEN.getAndIncrement();
    }
}
