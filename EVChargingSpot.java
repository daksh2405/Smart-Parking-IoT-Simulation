public class EVChargingSpot extends ParkingSpot {
    public EVChargingSpot(int spotNumber) { super(spotNumber); }

    @Override
    public String getSpotType() { return "EV_CHARGING"; }
}