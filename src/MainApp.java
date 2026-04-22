public class MainApp {
    
    public static void main(String[] args) {
        
        System.out.println("Laundry System is booting up...");
        
        // --- NEW: Initialize Database First ---
        DatabaseManager.initializeDatabase();
        
        // Start the brand new API Web Server on port 8080!
        WebServer.startServer();
        
    }
}
