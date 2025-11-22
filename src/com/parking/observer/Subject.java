package com.parking.observer;

/**
 * Subject interface for notification system
 */
public interface Subject {
    /**
     * Attach an observer
     */
    void attach(Observer observer);
    
    /**
     * Detach an observer
     */
    void detach(Observer observer);
    
    /**
     * Notify all observers
     */
    void notifyObservers(String message);
}
