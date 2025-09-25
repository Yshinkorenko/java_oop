package factory;

public final class Auto {
    private final long id = IdGenerator.nextId();
    private final Body body;
    private final Motor motor;
    private final Accessory accessory;

    public Auto(Body body, Motor motor, Accessory accessory) {
        this.body = body;
        this.motor = motor;
        this.accessory = accessory;
    }

    public long getId() {
        return id;
    }

    public Body getBody() {
        return body;
    }

    public Motor getMotor() {
        return motor;
    }

    public Accessory getAccessory() {
        return accessory;
    }

    @Override
    public String toString() {
        return "Auto#" + id + " (Body:" + body.getId() + ", Motor:" + motor.getId() + ", Accessory:" + accessory.getId() + ")";
    }
}
