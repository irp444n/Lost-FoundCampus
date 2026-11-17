package com.lostfound.campus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name="notification")
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false) @JoinColumn(name="user_id")
    private Pengguna user;

    @Column(nullable=false,length=500)
    private String message;

    @Column(nullable=false,length=150)
    private String target;

    @Column(name="is_read",nullable=false)
    private boolean read = false;

    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Pengguna getUser() { return user; }
    public void setUser(Pengguna user) { this.user = user; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
}
