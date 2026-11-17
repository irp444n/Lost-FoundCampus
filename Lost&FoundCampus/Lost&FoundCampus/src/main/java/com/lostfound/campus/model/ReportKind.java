package com.lostfound.campus.model;

public enum ReportKind {
    LOST("Kehilangan"), FOUND("Penemuan");
    private final String label;
    ReportKind(String label) { this.label = label; }
    public String getLabel() { return label; }
}
