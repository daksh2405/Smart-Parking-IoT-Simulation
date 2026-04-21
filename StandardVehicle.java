public class StandardVehicle extends Vehicle {
    public StandardVehicle(String licensePlate) { super(licensePlate); }
    
    @Override
    public String getVehicleType() { return "STANDARD"; }
    
    @Override
    public boolean requiresCharging() { return false; } // Standard cars never need chargers
}