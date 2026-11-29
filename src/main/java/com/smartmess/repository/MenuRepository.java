package com.smartmess.repository;

import com.smartmess.entity.MealType;
import com.smartmess.entity.Menu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    List<Menu> findByMenuDateOrderByMealTypeAsc(LocalDate menuDate);

    Optional<Menu> findByMenuDateAndMealType(LocalDate menuDate, MealType mealType);

    List<Menu> findByMenuDateBetweenOrderByMenuDateAscMealTypeAsc(LocalDate startDate, LocalDate endDate);

    List<Menu> findByMenuDateAndSpecialMenuTrue(LocalDate menuDate);

    @Query("""
            SELECT m FROM Menu m
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(m.foodItems) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(m.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(m.specialNote, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:mealType IS NULL OR m.mealType = :mealType)
              AND (:menuDate IS NULL OR m.menuDate = :menuDate)
            ORDER BY m.menuDate DESC, m.mealType ASC
            """)
    Page<Menu> searchMenus(@Param("keyword") String keyword,
                           @Param("mealType") MealType mealType,
                           @Param("menuDate") LocalDate menuDate,
                           Pageable pageable);
}
