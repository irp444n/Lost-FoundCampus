package com.lostfound.campus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name="match_suggestion")
public class MatchSuggestion {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false) @JoinColumn(name="lost_id")
    private Report lost;

    @ManyToOne(optional=false) @JoinColumn(name="found_id")
    private Report found;

    @Column(nullable=false)
    private int score;

    @Column(nullable=false,length=500)
    private String reasons;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Report getLost() { return lost; }
    public void setLost(Report lost) { this.lost = lost; }
    public Report getFound() { return found; }
    public void setFound(Report found) { this.found = found; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getReasons() { return reasons; }
    public void setReasons(String reasons) { this.reasons = reasons; }
    
}
