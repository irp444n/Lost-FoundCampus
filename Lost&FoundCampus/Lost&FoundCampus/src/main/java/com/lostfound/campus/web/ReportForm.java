package com.lostfound.campus.web;
import com.lostfound.campus.model.ReportKind;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

public class ReportForm {
    @NotNull(message="Pilih jenis laporan.")
    private ReportKind kind = ReportKind.LOST;
    @NotBlank @Size(max=100)
    private String title = "";
    @NotBlank @Size(min=20,max=2000,message="Deskripsi harus 20–2000 karakter.")
    private String description = "";
    @NotNull
    private Long categoryId;
    @NotNull
    private Long locationId;
    @Size(max=150)
    private String locationDetail = "";
    @Size(max=50)
    private String color = "";
    @Size(max=80)
    private String brand = "";
    @Size(max=1000)
    private String secretDetail = "";
    @Size(max=150)
    private String storageNote = "";
    @NotNull @DateTimeFormat(pattern="yyyy-MM-dd\'T\'HH:mm")
    private LocalDateTime occurredAt;
    
    private Long version;
    public ReportKind getKind() { return kind; }
    public void setKind(ReportKind value) { kind=value; }
    public String getTitle() { return title; }
    public void setTitle(String value) { title=value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description=value; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long value) { categoryId=value; }
    public Long getLocationId() { return locationId; }
    public void setLocationId(Long value) { locationId=value; }
    public String getLocationDetail() { return locationDetail; }
    public void setLocationDetail(String value) { locationDetail=value; }
    public String getColor() { return color; }
    public void setColor(String value) { color=value; }
    public String getBrand() { return brand; }
    public void setBrand(String value) { brand=value; }
    public String getSecretDetail() { return secretDetail; }
    public void setSecretDetail(String value) { secretDetail=value; }
    public String getStorageNote() { return storageNote; }
    public void setStorageNote(String value) { storageNote=value; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime value) { occurredAt=value; }
    public Long getVersion() { return version; }
    public void setVersion(Long value) { version=value; }
}
