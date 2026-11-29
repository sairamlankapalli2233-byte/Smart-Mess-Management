package com.smartmess.entity;

public enum AnnouncementPriority {
    LOW("Low", "secondary"),
    NORMAL("Normal", "success"),
    HIGH("High", "warning"),
    URGENT("Urgent", "danger");

    private final String displayName;
    private final String badgeClass;

    AnnouncementPriority(String displayName, String badgeClass) {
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
