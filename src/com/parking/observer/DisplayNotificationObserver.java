package com.parking.observer;

/**
 * Observer that displays notifications on screen/console
 */
public class DisplayNotificationObserver implements Observer {
    private final String displayId;
    
    public DisplayNotificationObserver(String displayId) {
        this.displayId = displayId;
    }
    
    @Override
    public void update(String message) {
        displayMessage(message);
    }
    
    private void displayMessage(String message) {
        // Simulate displaying on screen
        System.out.println("🖥️  Display [" + displayId + "]: " + message);
    }
    
    public String getDisplayId() {
        return displayId;
    }
}
