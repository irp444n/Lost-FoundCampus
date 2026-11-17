package com.lostfound.campus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name="claim")
public class Claim {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @ManyToOne(optional=false) @JoinColumn(name="lost_id")
    private Report lost;

    @ManyToOne(optional=false) @JoinColumn(name="found_id")
    private Report found;

    @Column(nullable=false,length=2000)
    private String evidence;

    @Enumerated(EnumType.STRING) @Column(nullable=false,length=25)
    private ClaimStatus status = ClaimStatus.PENDING;

    @Column(nullable=false,length=1000)
    private String note = "";

    @Column(nullable=false,length=100)
    private String recipient = "";

    @ManyToOne @JoinColumn(name="reviewer_id")
    private Pengguna reviewer;

    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

    
    private LocalDateTime reviewedAt;

    
    private LocalDateTime completedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public Report getLost() { return lost; }
    public void setLost(Report lost) { this.lost = lost; }
    public Report getFound() { return found; }
    public void setFound(Report found) { this.found = found; }
    public String getEvidence() { return evidence; }
    public void setEvidence(String evidence) { this.evidence = evidence; }
    public ClaimStatus getStatus() { return status; }
    public void setStatus(ClaimStatus status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public Pengguna getReviewer() { return reviewer; }
    public void setReviewer(Pengguna reviewer) { this.reviewer = reviewer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public String getCode() { return "KL-" + String.format("%06d", id); }
}
