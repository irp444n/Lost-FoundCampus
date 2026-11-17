package com.lostfound.campus.service;
import com.lostfound.campus.model.*;
import com.lostfound.campus.repository.*;
import org.springframework.stereotype.Service;
@Service
public class Events {
    private final NotificationRepository notifications; private final ActivityRepository activities;
    public Events(NotificationRepository notifications, ActivityRepository activities) { this.notifications=notifications; this.activities=activities; }
    public void notify(Pengguna user, String message, String target) {
        Notification n=new Notification(); n.setUser(user); n.setMessage(message); n.setTarget(target); notifications.save(n);
    }
    public void log(Pengguna user, String action, String target) {
        Activity a=new Activity(); a.setActor(user); a.setAction(action); a.setTarget(target); activities.save(a);
    }
}
