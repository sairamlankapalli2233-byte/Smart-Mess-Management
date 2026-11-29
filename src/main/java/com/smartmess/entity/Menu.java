package com.smartmess.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "menus", uniqueConstraints = {
        @UniqueConstraint(name = "uk_menus_date_meal", columnNames = {"menu_date", "meal_type"})
})
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Menu date is required")
    @Column(name = "menu_date", nullable = false)
    private LocalDate menuDate;

    @NotNull(message = "Meal type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 20)
    private MealType mealType;

    @NotBlank(message = "Food items are required")
    @Column(name = "food_items", nullable = false, columnDefinition = "TEXT")
    private String foodItems;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 500)
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @NotBlank(message = "Meal timing is required")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String timing;

    @Column(name = "special_menu", nullable = false)
    private boolean specialMenu = false;

    @Size(max = 150)
    @Column(name = "special_note", length = 150)
    private String specialNote;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getMenuDate() {
        return menuDate;
    }

    public void setMenuDate(LocalDate menuDate) {
        this.menuDate = menuDate;
    }

    public MealType getMealType() {
        return mealType;
    }

    public void setMealType(MealType mealType) {
        this.mealType = mealType;
    }

    public String getFoodItems() {
        return foodItems;
    }

    public void setFoodItems(String foodItems) {
        this.foodItems = foodItems;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return (imageUrl != null && !imageUrl.isBlank())
                ? imageUrl
                : (mealType != null ? mealType.getDefaultImageUrl() : "/images/meal-lunch.jpg");
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTiming() {
        return timing;
    }

    public void setTiming(String timing) {
        this.timing = timing;
    }

    public boolean isSpecialMenu() {
        return specialMenu;
    }

    public void setSpecialMenu(boolean specialMenu) {
        this.specialMenu = specialMenu;
    }

    public String getSpecialNote() {
        return specialNote;
    }

    public void setSpecialNote(String specialNote) {
        this.specialNote = specialNote;
    }
}
