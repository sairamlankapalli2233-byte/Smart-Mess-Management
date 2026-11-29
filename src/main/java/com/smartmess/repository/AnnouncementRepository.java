package com.smartmess.repository;

import com.smartmess.entity.Announcement;
import com.smartmess.entity.AnnouncementPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("SELECT a FROM Announcement a WHERE a.expiryDate >= :today ORDER BY CASE a.priority WHEN 'URGENT' THEN 0 WHEN 'HIGH' THEN 1 WHEN 'NORMAL' THEN 2 ELSE 3 END, a.createdAt DESC")
    List<Announcement> findActiveAnnouncements(@Param("today") LocalDate today);

    List<Announcement> findAllByOrderByCreatedAtDesc();

    @Query("""
            SELECT a FROM Announcement a
            WHERE (:priority IS NULL OR a.priority = :priority)
              AND (:activeOnly = false OR a.expiryDate >= :today)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(a.message) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY a.createdAt DESC
            """)
    List<Announcement> searchAnnouncements(@Param("priority") AnnouncementPriority priority,
                                           @Param("activeOnly") boolean activeOnly,
                                           @Param("today") LocalDate today,
                                           @Param("keyword") String keyword);
}
