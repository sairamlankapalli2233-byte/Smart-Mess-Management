package com.smartmess.repository;

import com.smartmess.entity.Role;
import com.smartmess.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    long countByRole(Role role);

    long countByRoleAndEnabledTrue(Role role);

    List<User> findByRoleOrderByCreatedAtDesc(Role role);

    @Query("""
            SELECT u FROM User u
            WHERE u.role = :role
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(u.rollNumber, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(u.department, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:department IS NULL OR :department = '' OR u.department = :department)
            ORDER BY u.createdAt DESC
            """)
    Page<User> searchStudents(@Param("role") Role role,
                              @Param("keyword") String keyword,
                              @Param("department") String department,
                              Pageable pageable);

    @Query("SELECT DISTINCT u.department FROM User u WHERE u.role = :role AND u.department IS NOT NULL AND u.department <> '' ORDER BY u.department")
    List<String> findDistinctDepartments(@Param("role") Role role);
}
