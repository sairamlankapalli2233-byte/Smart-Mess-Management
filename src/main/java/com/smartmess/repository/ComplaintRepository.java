package com.smartmess.repository;

import com.smartmess.entity.Complaint;
import com.smartmess.entity.ComplaintCategory;
import com.smartmess.entity.ComplaintStatus;
import com.smartmess.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    @Query("SELECT c FROM Complaint c JOIN FETCH c.user WHERE c.user = :user ORDER BY c.createdAt DESC")
    List<Complaint> findByUserOrderByCreatedAtDesc(@Param("user") User user);

    @Query("SELECT c FROM Complaint c JOIN FETCH c.user WHERE c.id = :id")
    Optional<Complaint> findByIdWithUser(@Param("id") Long id);

    @Query(value = """
            SELECT c FROM Complaint c JOIN FETCH c.user
            WHERE (:status IS NULL OR c.status = :status)
              AND (:category IS NULL OR c.category = :category)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(c.user.rollNumber, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY c.createdAt DESC
            """,
            countQuery = """
            SELECT COUNT(c) FROM Complaint c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:category IS NULL OR c.category = :category)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.user.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(c.user.rollNumber, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Complaint> searchComplaints(@Param("status") ComplaintStatus status,
                                     @Param("category") ComplaintCategory category,
                                     @Param("keyword") String keyword,
                                     Pageable pageable);

    long countByStatus(ComplaintStatus status);

    @Query("SELECT c.category, COUNT(c) FROM Complaint c GROUP BY c.category")
    List<Object[]> countByCategory();

    long countByUserAndStatus(User user, ComplaintStatus status);
}
