package com.parking.observer;

/**
 * Observer that sends email notifications
 */
public class EmailNotificationObserver implements Observer {
    private final String email;
    
    public EmailNotificationObserver(String email) {
        this.email = email;
    }
    
    @Override
    public void update(String message) {
        sendEmail(message);
    }
    
    private void sendEmail(String message) {
        // Simulate sending email
        System.out.println("📧 Email sent to " + email + ": " + message);
    }
    
    public String getEmail() {
        return email;
    }
}
