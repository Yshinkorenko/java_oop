package factory;

public final class Motor {
    private final long id = IdGenerator.nextId();

    public long getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Motor#" + id;
    }
}
