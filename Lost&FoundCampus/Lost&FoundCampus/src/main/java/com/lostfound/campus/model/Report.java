package com.lostfound.campus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name="report")
public class Report {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @ManyToOne(optional=false) @JoinColumn(name="owner_id")
    private Pengguna owner;

    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20)
    private ReportKind kind;

    @Column(nullable=false,length=100)
    private String title;

    @Column(nullable=false,length=2000)
    private String description;

    @ManyToOne(optional=false) @JoinColumn(name="category_id")
    private MasterOption category;

    @ManyToOne(optional=false) @JoinColumn(name="location_id")
    private MasterOption location;

    @Column(nullable=false,length=150)
    private String locationDetail = "";

    @Column(nullable=false,length=50)
    private String color = "";

    @Column(nullable=false,length=80)
    private String brand = "";

    @Column(nullable=false,length=1000)
    private String secretDetail = "";

    @Column(nullable=false,length=150)
    private String storageNote = "";

    @Column(nullable=false)
    private LocalDateTime occurredAt;

    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

    @Enumerated(EnumType.STRING) @Column(nullable=false,length=25)
    private ReportStatus status = ReportStatus.OPEN;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public Pengguna getOwner() { return owner; }
    public void setOwner(Pengguna owner) { this.owner = owner; }
    public ReportKind getKind() { return kind; }
    public void setKind(ReportKind kind) { this.kind = kind; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public MasterOption getCategory() { return category; }
    public void setCategory(MasterOption category) { this.category = category; }
    public MasterOption getLocation() { return location; }
    public void setLocation(MasterOption location) { this.location = location; }
    public String getLocationDetail() { return locationDetail; }
    public void setLocationDetail(String locationDetail) { this.locationDetail = locationDetail; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getSecretDetail() { return secretDetail; }
    public void setSecretDetail(String secretDetail) { this.secretDetail = secretDetail; }
    public String getStorageNote() { return storageNote; }
    public void setStorageNote(String storageNote) { this.storageNote = storageNote; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime occurredAt) { this.occurredAt = occurredAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public ReportStatus getStatus() { return status; }
    public void setStatus(ReportStatus status) { this.status = status; }
    public String getCode() { return (kind == ReportKind.LOST ? "LH-" : "LT-") + String.format("%06d", id); }
    public boolean isOpen() { return status == ReportStatus.OPEN; }
}
