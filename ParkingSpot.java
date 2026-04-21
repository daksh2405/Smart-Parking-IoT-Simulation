public class ParkingSpot {
    protected int spotNumber;
    protected boolean isOccupied;
    protected Vehicle parkedVehicle;

    public ParkingSpot(int spotNumber) {
        this.spotNumber = spotNumber;
        this.isOccupied = false;
        this.parkedVehicle = null;
    }

    public int getSpotNumber() { return spotNumber; }
    public boolean isOccupied() { return isOccupied; }
    public Vehicle getParkedVehicle() { return parkedVehicle; }
    public String getSpotType() { return "STANDARD"; }

    public void parkCar(Vehicle v) {
        this.isOccupied = true;
        this.parkedVehicle = v;
    }

    public void removeCar() {
        this.isOccupied = false;
        this.parkedVehicle = null;
    }
}