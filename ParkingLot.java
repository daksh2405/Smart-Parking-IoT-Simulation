import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class ParkingLot {
    private ParkingSpot[] spots;
    private int capacity = 12;
    private static final String LOG_FILE = "telemetry_log.txt";
    private static final String HTML_FILE = "dashboard.html";

    public ParkingLot() {
        this.spots = new ParkingSpot[capacity];
        
        for (int i = 0; i < capacity; i++) {
            int spotNum = i + 1;
            if (spotNum >= 10) {
                spots[i] = new EVChargingSpot(spotNum);
            } else {
                spots[i] = new ParkingSpot(spotNum);
            }
        }
        
        initializeSession();
        generateHTMLDashboard(); 
    }

    // --- NEW: SESSION MANAGEMENT LOGIC ---
    private void initializeSession() {
        int sessionNum = 1;
        File logFile = new File(LOG_FILE);
        
        // Scan the existing file to find out what session we are currently on
        if (logFile.exists()) {
            try (Scanner fileScanner = new Scanner(logFile)) {
                while (fileScanner.hasNextLine()) {
                    if (fileScanner.nextLine().contains("=== SESSION")) {
                        sessionNum++;
                    }
                }
            } catch (Exception e) {
                System.out.println("LOG ERROR: Could not read previous sessions.");
            }
        }

        // Write the new session header with a 3-line break if it's not the first session
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            if (sessionNum > 1) {
                out.println("\n\n\n"); 
            }
            out.println("=== SESSION " + sessionNum + " ===");
        } catch (IOException e) {
            System.out.println("LOGGING ERROR.");
        }

        logEvent("SYSTEM_BOOT", "12-Spot Grid Initialized. Spots 10-12 active for charging.");
    }

    // --- NEW: SHUTDOWN LOGIC ---
    public void shutdownSystem() {
        logEvent("SYSTEM_SHUTDOWN", "Sensors offline. Session securely closed.");
    }

    private void logEvent(String eventType, String details) {
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String timestamp = LocalDateTime.now().format(dtf);
            out.println("[" + timestamp + "] [" + eventType + "] " + details);
        } catch (IOException e) {
            System.out.println("LOGGING ERROR.");
        }
    }

    public void displayGrid() {
        System.out.println("\n============================================================================================================");
        System.out.println("                                                LIVE LOT CAM                                                ");
        System.out.println("============================================================================================================");
        
        int[] odds = {1, 3, 5, 7, 9, 11};
        for (int spotNum : odds) { System.out.print(formatSpot(spotNum)); }
        System.out.println(); 
        
        int[] evens = {2, 4, 6, 8, 10, 12};
        for (int spotNum : evens) { System.out.print(formatSpot(spotNum)); }
        System.out.println("\n============================================================================================================");
    }

    private String formatSpot(int spotNum) {
        ParkingSpot spot = spots[spotNum - 1];
        String marker = spot instanceof EVChargingSpot ? "(EV)" : "    "; 
        String content = spot.isOccupied() ? spot.getParkedVehicle().getLicensePlate() : "EMPTY";
        if (content.length() > 6) content = content.substring(0, 6);
        return String.format("[%02d]%s %-6s | ", spotNum, marker, content);
    }

    public int findSpotForVehicle(Vehicle v) {
        if (v.requiresCharging()) {
            for (int i = 0; i < capacity; i++) {
                if (!spots[i].isOccupied() && spots[i] instanceof EVChargingSpot) return spots[i].getSpotNumber();
            }
            for (int i = 0; i < capacity; i++) {
                if (!spots[i].isOccupied() && !(spots[i] instanceof EVChargingSpot)) return spots[i].getSpotNumber();
            }
        } else {
            for (int i = 0; i < capacity; i++) {
                if (!spots[i].isOccupied() && !(spots[i] instanceof EVChargingSpot)) return spots[i].getSpotNumber();
            }
            for (int i = 0; i < capacity; i++) {
                if (!spots[i].isOccupied() && spots[i] instanceof EVChargingSpot) return spots[i].getSpotNumber();
            }
        }
        return -1; 
    }

    public boolean assignSpot(Vehicle v) {
        int availableSpot = findSpotForVehicle(v);
        if (availableSpot == -1) {
            System.out.println("ALERT: Lot Full!");
            return false;
        }

        spots[availableSpot - 1].parkCar(v);
        String logDetails = v.getVehicleType() + " " + v.getLicensePlate() + " assigned to Spot " + availableSpot;
        
        if (v instanceof ElectricVehicle) {
            if (spots[availableSpot - 1] instanceof EVChargingSpot) {
                logDetails += " [PLUGGED INTO CHARGER]";
            } else {
                logDetails += " [PARKED IN STANDARD BAY]";
            }
        }

        System.out.println("SUCCESS: " + logDetails);
        logEvent("ENTRANCE", logDetails);
        generateHTMLDashboard(); 
        return true;
    }

    public boolean freeSpot(int spotNumber) {
        if (spotNumber < 1 || spotNumber > capacity) return false;
        ParkingSpot spot = spots[spotNumber - 1];
        if (!spot.isOccupied()) return false;

        String plate = spot.getParkedVehicle().getLicensePlate();
        spot.removeCar();
        System.out.println("SUCCESS: Vehicle " + plate + " left Spot " + spotNumber);
        logEvent("EXIT", "Vehicle " + plate + " departed from Spot " + spotNumber);
        generateHTMLDashboard(); 
        return true;
    }

    private void generateHTMLDashboard() {
        try (PrintWriter out = new PrintWriter(new FileWriter(HTML_FILE))) {
            out.println("<!DOCTYPE html><html lang='en'><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta http-equiv='refresh' content='2'>"); 
            out.println("<title>Smart Parking Dashboard</title>");
            out.println("<style>");
            out.println("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #0d1117; color: #c9d1d9; text-align: center; margin: 0; padding: 20px; }");
            out.println("h1 { color: #58a6ff; text-transform: uppercase; letter-spacing: 2px; }");
            out.println(".lot-container { display: flex; flex-direction: column; align-items: center; gap: 20px; margin-top: 40px; }");
            out.println(".row { display: flex; gap: 15px; }");
            out.println(".spot { width: 130px; height: 110px; border-radius: 12px; display: flex; flex-direction: column; justify-content: center; align-items: center; font-weight: bold; transition: all 0.3s ease; box-shadow: 0 4px 6px rgba(0,0,0,0.3); }");
            out.println(".spot:hover { transform: translateY(-5px); box-shadow: 0 8px 15px rgba(88, 166, 255, 0.4); }");
            out.println(".empty { background-color: #21262d; border: 2px dashed #484f58; color: #8b949e; }");
            out.println(".occupied { background-color: #1f6feb; border: 2px solid #58a6ff; color: #ffffff; }");
            out.println(".ev { border-color: #3fb950; }");
            out.println(".ev.occupied { background-color: #238636; border-color: #2ea043; }");
            out.println(".plate { background: #f0edcc; color: #000; padding: 4px 10px; border-radius: 6px; margin-top: 12px; font-family: monospace; letter-spacing: 2px; font-size: 1.1em; }");
            
            // --- NEW: CSS FOR YOUR COPYRIGHT FOOTER ---
            out.println(".footer { margin-top: 50px; font-size: 0.9em; color: #484f58; letter-spacing: 1px; }");
            out.println("</style></head><body>");
            
            out.println("<h1>IoT Live Telemetry Dashboard</h1>");
            out.println("<div class='lot-container'>");
            
            out.println("<div class='row'>");
            int[] odds = {1, 3, 5, 7, 9, 11};
            for (int spotNum : odds) { out.println(generateSpotHTML(spotNum)); }
            out.println("</div>");
            
            out.println("<div class='row'>");
            int[] evens = {2, 4, 6, 8, 10, 12};
            for (int spotNum : evens) { out.println(generateSpotHTML(spotNum)); }
            out.println("</div>");
            
            out.println("</div>");

            // --- NEW: HTML FOR YOUR COPYRIGHT FOOTER ---
            out.println("<div class='footer'>&copy; 2026 Daksh Jain | Smart Parking System Architecture</div>");
            
            out.println("</body></html>");
        } catch (IOException e) {
            System.out.println("ERROR: Could not write HTML file.");
        }
    }

    private String generateSpotHTML(int spotNum) {
        ParkingSpot spot = spots[spotNum - 1];
        boolean isEV = spot instanceof EVChargingSpot;
        boolean isOcc = spot.isOccupied();
        
        String classes = "spot";
        if (isEV) classes += " ev";
        if (isOcc) classes += " occupied";
        else classes += " empty";
        
        String label = isEV ? "Spot " + String.format("%02d", spotNum) + " ⚡" : "Spot " + String.format("%02d", spotNum);
        
        String content = "<div class='" + classes + "'><div>" + label + "</div>";
        if (isOcc) {
            content += "<div class='plate'>" + spot.getParkedVehicle().getLicensePlate() + "</div>";
        } else {
            content += "<div style='margin-top: 15px; font-size: 0.85em;'>EMPTY</div>";
        }
        content += "</div>";
        return content;
    }
}