import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        
        ParkingLot myLot = new ParkingLot();
        Scanner scanner = new Scanner(System.in);
        boolean isRunning = true;

        System.out.println("=== IoT Automated Parking System Initialized ===");

        while (isRunning) {
            myLot.displayGrid();
            
            System.out.println("\n--- Sensor Trigger Menu ---");
            System.out.println("1. Standard Vehicle Arrived");
            System.out.println("2. Electric Vehicle (EV) Arrived");
            System.out.println("3. Vehicle Exited a Spot");
            System.out.println("4. Shut Down System");
            System.out.print("Select an event trigger: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); 

            switch (choice) {
                case 1:
                    System.out.print("Enter Standard Vehicle license plate: ");
                    String stdPlate = scanner.nextLine();
                    Vehicle stdCar = new StandardVehicle(stdPlate);
                    myLot.assignSpot(stdCar);
                    break;

                case 2:
                    System.out.print("Enter EV license plate: ");
                    String evPlate = scanner.nextLine();
                    
                    System.out.print("Does this EV require a charging port? (yes/no): ");
                    String needsChargeStr = scanner.nextLine();
                    boolean needsCharge = needsChargeStr.equalsIgnoreCase("yes");
                    
                    Vehicle evCar = new ElectricVehicle(evPlate, needsCharge);
                    myLot.assignSpot(evCar);
                    break;

                case 3:
                    System.out.print("Enter the spot number the vehicle is exiting: ");
                    int spot = scanner.nextInt();
                    myLot.freeSpot(spot);
                    break;

                case 4:
                    // --- NEW: TRIGGER SHUTDOWN LOG ---
                    myLot.shutdownSystem();
                    System.out.println("Shutting down. Check telemetry_log.txt for session data.");
                    isRunning = false;
                    break;

                default:
                    System.out.println("ERROR: Invalid input.");
            }
        }
        scanner.close(); 
    }
}