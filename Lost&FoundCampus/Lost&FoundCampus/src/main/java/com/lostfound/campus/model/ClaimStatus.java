package com.lostfound.campus.model;

public enum ClaimStatus {
    PENDING("Menunggu verifikasi"), APPROVED("Siap diambil"), REJECTED("Ditolak"), COMPLETED("Selesai"), CANCELLED("Dibatalkan");
    private final String label;
    ClaimStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
