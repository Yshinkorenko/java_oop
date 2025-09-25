package factory;

public final class Body {
    private final long id = IdGenerator.nextId();

    public long getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Body#" + id;
    }
}
