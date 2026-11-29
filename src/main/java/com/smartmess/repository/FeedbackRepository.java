package com.smartmess.repository;

import com.smartmess.entity.Feedback;
import com.smartmess.entity.MealType;
import com.smartmess.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    @Query("SELECT f FROM Feedback f JOIN FETCH f.user LEFT JOIN FETCH f.menu WHERE f.user = :user ORDER BY f.createdAt DESC")
    List<Feedback> findByUserWithDetails(@Param("user") User user);

    @Query(value = """
            SELECT f FROM Feedback f JOIN FETCH f.user LEFT JOIN FETCH f.menu
            WHERE (:feedbackDate IS NULL OR f.feedbackDate = :feedbackDate)
              AND (:mealType IS NULL OR f.mealType = :mealType)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(COALESCE(f.comments, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(f.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY f.createdAt DESC
            """,
            countQuery = """
            SELECT COUNT(f) FROM Feedback f
            WHERE (:feedbackDate IS NULL OR f.feedbackDate = :feedbackDate)
              AND (:mealType IS NULL OR f.mealType = :mealType)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(COALESCE(f.comments, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(f.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Feedback> searchFeedbacks(@Param("feedbackDate") LocalDate feedbackDate,
                                   @Param("mealType") MealType mealType,
                                   @Param("keyword") String keyword,
                                   Pageable pageable);

    @Query("SELECT f FROM Feedback f JOIN FETCH f.user ORDER BY f.createdAt DESC")
    List<Feedback> findTopRecent(Pageable pageable);

    @Query("SELECT COALESCE(AVG(f.overallRating), 0.0) FROM Feedback f")
    Double findAverageOverallRating();

    @Query("SELECT COALESCE(AVG(f.tasteRating), 0.0) FROM Feedback f")
    Double findAverageTasteRating();

    @Query("SELECT COALESCE(AVG(f.qualityRating), 0.0) FROM Feedback f")
    Double findAverageQualityRating();

    @Query("SELECT COALESCE(AVG(f.quantityRating), 0.0) FROM Feedback f")
    Double findAverageQuantityRating();

    @Query("SELECT COALESCE(AVG(f.cleanlinessRating), 0.0) FROM Feedback f")
    Double findAverageCleanlinessRating();

    @Query("SELECT f.mealType, AVG(f.overallRating), COUNT(f) FROM Feedback f GROUP BY f.mealType")
    List<Object[]> findAverageRatingByMealType();

    @Query("SELECT m.foodItems, m.mealType, m.menuDate, AVG(f.overallRating), COUNT(f) FROM Feedback f JOIN f.menu m GROUP BY m.id, m.foodItems, m.mealType, m.menuDate ORDER BY AVG(f.overallRating) DESC")
    List<Object[]> findMenuRatingsOrderedDesc();
}
