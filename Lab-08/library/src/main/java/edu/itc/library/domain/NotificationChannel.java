package edu.itc.library.domain;

public interface NotificationChannel {
    boolean supports(ContactPreference preference);

    void send(Member to, Notification notification);
}