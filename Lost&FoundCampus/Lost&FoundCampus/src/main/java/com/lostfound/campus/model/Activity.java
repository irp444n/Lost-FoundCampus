package com.lostfound.campus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name="activity")
public class Activity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false) @JoinColumn(name="actor_id")
    private Pengguna actor;

    @Column(nullable=false,length=100)
    private String action;

    @Column(nullable=false,length=150)
    private String target;

    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Pengguna getActor() { return actor; }
    public void setActor(Pengguna actor) { this.actor = actor; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
}
