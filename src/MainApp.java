/**
 * STEP 3 (Part 2): THE ENTRY POINT
 * 
 * Every desktop Java program MUST have a "public static void main(String[] args)" method.
 * Think of it as the Engine Starter. When you hit "Run" in VS Code, this is the 
 * EXACT spot the computer looks for to start the engine.
 */
public class MainApp {
    
    public static void main(String[] args) {
        
        System.out.println("Laundry System is booting up...");
        
        // This is all it does!
        // It says "Hey Java, build a new MenuScreen window in the computer's memory..."
        MenuScreen mainMenu = new MenuScreen();
        
        // "...and physically show it on the monitor."
        mainMenu.setVisible(true);
        
    }
}
