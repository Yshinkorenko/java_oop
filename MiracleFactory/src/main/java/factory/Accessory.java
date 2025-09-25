package factory;

public final class Accessory {
    private final long id = IdGenerator.nextId();

    public long getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Accessory#" + id;
    }
}
