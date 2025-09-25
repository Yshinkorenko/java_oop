package factory;

import java.util.concurrent.atomic.AtomicInteger;

public class Delays {
    public final AtomicInteger body = new AtomicInteger();
    public final AtomicInteger motor = new AtomicInteger();
    public final AtomicInteger accessory = new AtomicInteger();
    public final AtomicInteger dealer = new AtomicInteger();

    public Delays(int b, int m, int a, int d) {
        body.set(b);
        motor.set(m);
        accessory.set(a);
        dealer.set(d);
    }
}
