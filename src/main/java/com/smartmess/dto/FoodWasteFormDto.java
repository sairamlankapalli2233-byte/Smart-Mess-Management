package com.smartmess.dto;

import com.smartmess.entity.MealType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class FoodWasteFormDto {

    private Long id;

    @NotNull(message = "Date is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate wasteDate = LocalDate.now();

    @NotNull(message = "Meal type is required")
    private MealType mealType;

    @NotBlank(message = "Food name is required")
    private String foodName;

    @Min(value = 0, message = "Prepared quantity cannot be negative")
    private double preparedQuantity;

    @Min(value = 0, message = "Remaining quantity cannot be negative")
    private double remainingQuantity;

    @Min(value = 0, message = "Wasted quantity cannot be negative")
    private double wastedQuantity;

    private String remarks;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getWasteDate() {
        return wasteDate;
    }

    public void setWasteDate(LocalDate wasteDate) {
        this.wasteDate = wasteDate;
    }

    public MealType getMealType() {
        return mealType;
    }

    public void setMealType(MealType mealType) {
        this.mealType = mealType;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public double getPreparedQuantity() {
        return preparedQuantity;
    }

    public void setPreparedQuantity(double preparedQuantity) {
        this.preparedQuantity = preparedQuantity;
    }

    public double getRemainingQuantity() {
        return remainingQuantity;
    }

    public void setRemainingQuantity(double remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }

    public double getWastedQuantity() {
        return wastedQuantity;
    }

    public void setWastedQuantity(double wastedQuantity) {
        this.wastedQuantity = wastedQuantity;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
