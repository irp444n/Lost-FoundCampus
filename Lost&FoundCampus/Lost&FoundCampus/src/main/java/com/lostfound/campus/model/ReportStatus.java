package com.lostfound.campus.model;

public enum ReportStatus {
    OPEN("Menunggu kecocokan"), IN_REVIEW("Dalam proses klaim"), COMPLETED("Sudah dikembalikan"), CANCELLED("Dibatalkan");
    private final String label;
    ReportStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
