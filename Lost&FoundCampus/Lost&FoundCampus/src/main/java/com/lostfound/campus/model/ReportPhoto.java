package com.lostfound.campus.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name="report_photo")
public class ReportPhoto {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false) @JoinColumn(name="report_id")
    private Report report;

    @Lob @Column(nullable=false,columnDefinition="MEDIUMBLOB")
    private byte[] data;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Report getReport() { return report; }
    public void setReport(Report report) { this.report = report; }
    public byte[] getData() { return data; }
    public void setData(byte[] data) { this.data = data; }
    
}
