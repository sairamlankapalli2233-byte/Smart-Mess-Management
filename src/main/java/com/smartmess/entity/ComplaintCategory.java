package com.smartmess.entity;

public enum ComplaintCategory {
    FOOD_QUALITY("Food Quality"),
    DRINKING_WATER("Drinking Water"),
    CLEANLINESS("Cleanliness"),
    FOOD_QUANTITY("Food Quantity"),
    LATE_SERVING("Late Serving"),
    MENU("Menu"),
    OTHER("Other");

    private final String displayName;

    ComplaintCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
