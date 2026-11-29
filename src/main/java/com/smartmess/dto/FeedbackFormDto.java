package com.smartmess.dto;

import com.smartmess.entity.MealType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class FeedbackFormDto {

    @NotNull(message = "Meal type is required")
    private MealType mealType;

    @NotNull(message = "Date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate feedbackDate = LocalDate.now();

    @Min(value = 1, message = "Taste rating must be 1 to 5")
    @Max(value = 5, message = "Taste rating must be 1 to 5")
    private int tasteRating = 5;

    @Min(value = 1, message = "Quality rating must be 1 to 5")
    @Max(value = 5, message = "Quality rating must be 1 to 5")
    private int qualityRating = 5;

    @Min(value = 1, message = "Quantity rating must be 1 to 5")
    @Max(value = 5, message = "Quantity rating must be 1 to 5")
    private int quantityRating = 5;

    @Min(value = 1, message = "Cleanliness rating must be 1 to 5")
    @Max(value = 5, message = "Cleanliness rating must be 1 to 5")
    private int cleanlinessRating = 5;

    @Min(value = 1, message = "Overall rating must be 1 to 5")
    @Max(value = 5, message = "Overall rating must be 1 to 5")
    private double overallRating = 5.0;

    private String comments;

    public MealType getMealType() {
        return mealType;
    }

    public void setMealType(MealType mealType) {
        this.mealType = mealType;
    }

    public LocalDate getFeedbackDate() {
        return feedbackDate;
    }

    public void setFeedbackDate(LocalDate feedbackDate) {
        this.feedbackDate = feedbackDate;
    }

    public int getTasteRating() {
        return tasteRating;
    }

    public void setTasteRating(int tasteRating) {
        this.tasteRating = tasteRating;
    }

    public int getQualityRating() {
        return qualityRating;
    }

    public void setQualityRating(int qualityRating) {
        this.qualityRating = qualityRating;
    }

    public int getQuantityRating() {
        return quantityRating;
    }

    public void setQuantityRating(int quantityRating) {
        this.quantityRating = quantityRating;
    }

    public int getCleanlinessRating() {
        return cleanlinessRating;
    }

    public void setCleanlinessRating(int cleanlinessRating) {
        this.cleanlinessRating = cleanlinessRating;
    }

    public double getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(double overallRating) {
        this.overallRating = overallRating;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }
}
