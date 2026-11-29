package com.smartmess.repository;

import com.smartmess.entity.MealAttendance;
import com.smartmess.entity.MealType;
import com.smartmess.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MealAttendanceRepository extends JpaRepository<MealAttendance, Long> {

    Optional<MealAttendance> findByUserAndAttendanceDateAndMealType(User user, LocalDate attendanceDate, MealType mealType);

    List<MealAttendance> findByUserAndAttendanceDate(User user, LocalDate attendanceDate);

    List<MealAttendance> findByUserOrderByAttendanceDateDescMealTypeAsc(User user);

    @Query("SELECT a FROM MealAttendance a JOIN FETCH a.user WHERE a.attendanceDate = :date AND (:mealType IS NULL OR a.mealType = :mealType) ORDER BY a.mealType ASC, a.user.fullName ASC")
    List<MealAttendance> findByDateAndMealWithUser(@Param("date") LocalDate date, @Param("mealType") MealType mealType);

    long countByAttendanceDateAndMealTypeAndAttendingTrue(LocalDate attendanceDate, MealType mealType);

    @Query("SELECT a.attendanceDate, a.mealType, COUNT(a) FROM MealAttendance a WHERE a.attendanceDate BETWEEN :start AND :end AND a.attending = true GROUP BY a.attendanceDate, a.mealType ORDER BY a.attendanceDate ASC")
    List<Object[]> countDailyAttendingBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
