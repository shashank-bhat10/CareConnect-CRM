package com.careconnect.service;
import org.springframework.stereotype.Component;
@Component
public class MockNotificationProvider implements NotificationProvider {
    public void send(String recipient,String subject,boolean simulateFailure) {
        if(!recipient.endsWith("@example.com")) throw new IllegalArgumentException("Only synthetic recipients permitted");
        if(simulateFailure) throw new IllegalStateException("Simulated provider unavailable");
    }
    public String name() { return "MOCK"; }
}
