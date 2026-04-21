public class ElectricVehicle extends Vehicle {
    private boolean needsCharging;

    public ElectricVehicle(String licensePlate, boolean needsCharging) {
        super(licensePlate);
        this.needsCharging = needsCharging;
    }

    @Override
    public String getVehicleType() { return "EV"; }

    @Override
    public boolean requiresCharging() { return needsCharging; }
}