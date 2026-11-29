package com.smartmess.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "food_waste")
public class FoodWaste {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Waste date is required")
    @Column(name = "waste_date", nullable = false)
    private LocalDate wasteDate;

    @NotNull(message = "Meal type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 20)
    private MealType mealType;

    @NotBlank(message = "Food name is required")
    @Size(max = 120)
    @Column(name = "food_name", nullable = false, length = 120)
    private String foodName;

    @Min(value = 0, message = "Prepared quantity cannot be negative")
    @Column(name = "prepared_quantity", nullable = false)
    private double preparedQuantity;

    @Min(value = 0, message = "Remaining quantity cannot be negative")
    @Column(name = "remaining_quantity", nullable = false)
    private double remainingQuantity;

    @Min(value = 0, message = "Wasted quantity cannot be negative")
    @Column(name = "wasted_quantity", nullable = false)
    private double wastedQuantity;

    @Size(max = 500)
    @Column(length = 500)
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
