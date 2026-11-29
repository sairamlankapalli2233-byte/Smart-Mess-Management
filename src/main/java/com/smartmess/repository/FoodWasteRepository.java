package com.smartmess.repository;

import com.smartmess.entity.FoodWaste;
import com.smartmess.entity.MealType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FoodWasteRepository extends JpaRepository<FoodWaste, Long> {

    @Query("""
            SELECT w FROM FoodWaste w
            WHERE (:wasteDate IS NULL OR w.wasteDate = :wasteDate)
              AND (:mealType IS NULL OR w.mealType = :mealType)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(w.foodName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(w.remarks, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY w.wasteDate DESC, w.createdAt DESC
            """)
    Page<FoodWaste> searchWasteRecords(@Param("wasteDate") LocalDate wasteDate,
                                       @Param("mealType") MealType mealType,
                                       @Param("keyword") String keyword,
                                       Pageable pageable);

    @Query("SELECT COALESCE(SUM(w.wastedQuantity), 0.0) FROM FoodWaste w WHERE w.wasteDate = :date")
    Double sumWastedByDate(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(w.wastedQuantity), 0.0) FROM FoodWaste w WHERE w.wasteDate BETWEEN :start AND :end")
    Double sumWastedBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COALESCE(SUM(w.preparedQuantity), 0.0) FROM FoodWaste w WHERE w.wasteDate BETWEEN :start AND :end")
    Double sumPreparedBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT w.wasteDate, COALESCE(SUM(w.wastedQuantity), 0.0), COALESCE(SUM(w.preparedQuantity), 0.0) FROM FoodWaste w WHERE w.wasteDate BETWEEN :start AND :end GROUP BY w.wasteDate ORDER BY w.wasteDate ASC")
    List<Object[]> findDailyWasteBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT w.mealType, COALESCE(SUM(w.wastedQuantity), 0.0) FROM FoodWaste w WHERE w.wasteDate BETWEEN :start AND :end GROUP BY w.mealType")
    List<Object[]> findWasteByMealTypeBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
