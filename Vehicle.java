public abstract class Vehicle {
    protected String licensePlate;

    public Vehicle(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getLicensePlate() { return licensePlate; }
    public abstract String getVehicleType();
    public abstract boolean requiresCharging(); // The new conditional check
}