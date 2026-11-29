package com.smartmess.service;

import com.smartmess.dto.ProfileUpdateDto;
import com.smartmess.dto.RegisterRequest;
import com.smartmess.entity.Role;
import com.smartmess.entity.User;
import com.smartmess.exception.BusinessValidationException;
import com.smartmess.exception.ResourceNotFoundException;
import com.smartmess.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerStudent(RegisterRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        String roll = req.getRollNumber().trim().toUpperCase();

        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new BusinessValidationException("Passwords do not match.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessValidationException("An account with this college email already exists.");
        }
        if (userRepository.existsByRollNumberIgnoreCase(roll)) {
            throw new BusinessValidationException("This roll number is already registered.");
        }

        User student = new User();
        student.setFullName(req.getFullName().trim());
        student.setRollNumber(roll);
        student.setEmail(email);
        student.setDepartment(req.getDepartment().trim());
        student.setYear(req.getYear().trim());
        student.setPhone(req.getPhone().trim());
        student.setPassword(passwordEncoder.encode(req.getPassword()));
        student.setRole(Role.ROLE_STUDENT);
        student.setEnabled(true);
        return userRepository.save(student);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student account not found."));
    }

    @Transactional
    public User updateProfile(User currentUser, ProfileUpdateDto dto) {
        User user = findById(currentUser.getId());
        user.setFullName(dto.getFullName().trim());
        user.setDepartment(dto.getDepartment().trim());
        user.setYear(dto.getYear().trim());
        user.setPhone(dto.getPhone().trim());
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(User currentUser, String currentPassword, String newPassword, String confirmPassword) {
        User user = findById(currentUser.getId());
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessValidationException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessValidationException("New password must be at least 6 characters.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BusinessValidationException("New password and confirm password do not match.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public Page<User> searchStudents(String keyword, String department, int page, int size) {
        return userRepository.searchStudents(Role.ROLE_STUDENT, keyword, department, PageRequest.of(page, size));
    }

    public List<String> getDistinctDepartments() {
        return userRepository.findDistinctDepartments(Role.ROLE_STUDENT);
    }

    public long countTotalStudents() {
        return userRepository.countByRole(Role.ROLE_STUDENT);
    }

    @Transactional
    public void toggleStudentStatus(Long id) {
        User student = findById(id);
        if (student.getRole() == Role.ROLE_ADMIN) {
            throw new BusinessValidationException("Cannot disable an administrator account.");
        }
        student.setEnabled(!student.isEnabled());
        userRepository.save(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        User student = findById(id);
        if (student.getRole() == Role.ROLE_ADMIN) {
            throw new BusinessValidationException("Cannot delete an administrator account.");
        }
        userRepository.delete(student);
    }
}
