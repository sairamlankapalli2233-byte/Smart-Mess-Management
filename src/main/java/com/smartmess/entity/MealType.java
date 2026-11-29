package com.smartmess.entity;

public enum MealType {
    BREAKFAST("Tiffin (Breakfast)", "07:30 AM - 09:30 AM", "/images/tiffin-vada.jpg", "bi-sunrise"),
    LUNCH("Lunch", "12:15 PM - 02:15 PM", "/images/meal-lunch.jpg", "bi-sun"),
    DINNER("Supper (Dinner)", "07:30 PM - 09:30 PM", "/images/meal-dinner.jpg", "bi-moon-stars");

    private final String displayName;
    private final String defaultTiming;
    private final String defaultImageUrl;
    private final String iconClass;

    MealType(String displayName, String defaultTiming, String defaultImageUrl, String iconClass) {
        this.displayName = displayName;
        this.defaultTiming = defaultTiming;
        this.defaultImageUrl = defaultImageUrl;
        this.iconClass = iconClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDefaultTiming() {
        return defaultTiming;
    }

    public String getDefaultImageUrl() {
        return defaultImageUrl;
    }

    public String getIconClass() {
        return iconClass;
    }
}
