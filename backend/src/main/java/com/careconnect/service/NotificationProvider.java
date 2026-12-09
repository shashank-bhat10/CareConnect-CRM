package com.careconnect.service;
public interface NotificationProvider {
    void send(String recipient,String subject,boolean simulateFailure);
    String name();
}
