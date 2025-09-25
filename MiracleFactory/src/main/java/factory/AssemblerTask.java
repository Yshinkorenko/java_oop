package factory;

public class AssemblerTask implements Runnable {
    private final Storage<Body> bodyStorage;
    private final Storage<Motor> motorStorage;
    private final Storage<Accessory> accessoryStorage;
    private final Storage<Auto> autoStorage;

    public AssemblerTask(Storage<Body> bodyStorage,
                         Storage<Motor> motorStorage,
                         Storage<Accessory> accessoryStorage,
                         Storage<Auto> autoStorage) {
        this.bodyStorage = bodyStorage;
        this.motorStorage = motorStorage;
        this.accessoryStorage = accessoryStorage;
        this.autoStorage = autoStorage;
    }

    @Override
    public void run() {
        try {
            Body b = bodyStorage.take();
            Motor m = motorStorage.take();
            Accessory a = accessoryStorage.take();
            Auto car = new Auto(b, m, a);
            autoStorage.put(car);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
