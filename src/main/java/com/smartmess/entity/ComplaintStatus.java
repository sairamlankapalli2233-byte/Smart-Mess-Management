package com.smartmess.entity;

public enum ComplaintStatus {
    PENDING("Pending", "warning"),
    IN_PROGRESS("In Progress", "info"),
    RESOLVED("Resolved", "success");

    private final String displayName;
    private final String badgeClass;

    ComplaintStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
