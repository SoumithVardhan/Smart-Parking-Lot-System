package com.parking.observer;

/**
 * Observer interface for notification system
 */
public interface Observer {
    /**
     * Update method called when an event occurs
     * 
     * @param message Notification message
     */
    void update(String message);
}
