package com.parking.observer;

/**
 * Observer that sends SMS notifications
 */
public class SMSNotificationObserver implements Observer {
    private final String phoneNumber;
    
    public SMSNotificationObserver(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    @Override
    public void update(String message) {
        sendSMS(message);
    }
    
    private void sendSMS(String message) {
        // Simulate sending SMS
        System.out.println("📱 SMS sent to " + phoneNumber + ": " + message);
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
}
