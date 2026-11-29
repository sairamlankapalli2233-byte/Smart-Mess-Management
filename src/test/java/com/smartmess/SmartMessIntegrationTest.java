package com.smartmess;

import com.smartmess.entity.ComplaintCategory;
import com.smartmess.entity.ComplaintStatus;
import com.smartmess.entity.MealType;
import com.smartmess.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SmartMessIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private MealAttendanceRepository attendanceRepository;

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private FoodWasteRepository wasteRepository;

    @Test
    void publicPagesRenderCleanly() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());
        mockMvc.perform(get("/menu/today")).andExpect(status().isOk());
        mockMvc.perform(get("/menu/weekly")).andExpect(status().isOk());
        mockMvc.perform(get("/announcements")).andExpect(status().isOk());
    }

    @Test
    void unauthenticatedProtectedRoutesRedirectToLogin() throws Exception {
        mockMvc.perform(get("/student/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void studentRegistrationPersistsUserWithBcrypt() throws Exception {
        long before = userRepository.count();
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Neha Kulkarni")
                        .param("rollNumber", "CS2026099")
                        .param("email", "neha.k@college.edu")
                        .param("department", "Computer Science")
                        .param("year", "2nd Year")
                        .param("phone", "9876501234")
                        .param("password", "Pass@123")
                        .param("confirmPassword", "Pass@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        assertThat(userRepository.count()).isEqualTo(before + 1);
        var saved = userRepository.findByEmailIgnoreCase("neha.k@college.edu").orElseThrow();
        assertThat(saved.getPassword()).startsWith("$2");
    }

    @Test
    @WithUserDetails("student@smartmess.edu")
    void studentPagesAndActionsWorkAndAdminRoutesAreBlocked() throws Exception {
        mockMvc.perform(get("/student/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/student/feedback")).andExpect(status().isOk());
        mockMvc.perform(get("/student/complaints/new")).andExpect(status().isOk());
        mockMvc.perform(get("/student/complaints")).andExpect(status().isOk());
        mockMvc.perform(get("/student/attendance")).andExpect(status().isOk());
        mockMvc.perform(get("/student/announcements")).andExpect(status().isOk());
        mockMvc.perform(get("/student/profile")).andExpect(status().isOk());

        // Student blocked from Admin console
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/menus")).andExpect(status().isForbidden());

        // Submit feedback
        long fbBefore = feedbackRepository.count();
        mockMvc.perform(post("/student/feedback")
                        .with(csrf())
                        .param("mealType", MealType.LUNCH.name())
                        .param("feedbackDate", LocalDate.now().toString())
                        .param("tasteRating", "5")
                        .param("qualityRating", "5")
                        .param("quantityRating", "4")
                        .param("cleanlinessRating", "5")
                        .param("overallRating", "4.8")
                        .param("comments", "Delicious lunch"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/feedback"));
        assertThat(feedbackRepository.count()).isEqualTo(fbBefore + 1);

        // Submit complaint
        long compBefore = complaintRepository.count();
        mockMvc.perform(post("/student/complaints/new")
                        .with(csrf())
                        .param("title", "Need extra spoons at counter")
                        .param("category", ComplaintCategory.OTHER.name())
                        .param("complaintDate", LocalDate.now().toString())
                        .param("description", "Spoons ran out during peak lunch hour."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/complaints"));
        assertThat(complaintRepository.count()).isEqualTo(compBefore + 1);

        // Mark attendance for tomorrow twice -> upsert without duplicate row
        String tomorrow = LocalDate.now().plusDays(1).toString();
        long attBefore = attendanceRepository.count();
        mockMvc.perform(post("/student/attendance")
                        .with(csrf())
                        .param("attendanceDate", tomorrow)
                        .param("mealType", MealType.LUNCH.name())
                        .param("attending", "true"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/student/attendance")
                        .with(csrf())
                        .param("attendanceDate", tomorrow)
                        .param("mealType", MealType.LUNCH.name())
                        .param("attending", "false"))
                .andExpect(status().is3xxRedirection());
        assertThat(attendanceRepository.count()).isEqualTo(attBefore + 1);
    }

    @Test
    @WithUserDetails("admin@smartmess.edu")
    void adminPagesAndCrudActionsWork() throws Exception {
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/menus")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/students")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/feedback")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/complaints")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/announcements")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/attendance")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/waste")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/reports")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/settings")).andExpect(status().isOk());
        mockMvc.perform(get("/menu/weekly")).andExpect(status().isOk());

        // Admin blocked from student-only dashboard
        mockMvc.perform(get("/student/dashboard")).andExpect(status().isForbidden());

        // Add menu for future date
        long menuBefore = menuRepository.count();
        mockMvc.perform(post("/admin/menus/save")
                        .with(csrf())
                        .param("menuDate", LocalDate.now().plusDays(40).toString())
                        .param("mealType", MealType.DINNER.name())
                        .param("foodItems", "Veg Pulao, Dal Makhani, Salad")
                        .param("timing", "07:30 PM - 09:30 PM")
                        .param("specialMenu", "true")
                        .param("specialNote", "Test Special"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/menus"));
        assertThat(menuRepository.count()).isEqualTo(menuBefore + 1);

        // Save food waste
        long wasteBefore = wasteRepository.count();
        mockMvc.perform(post("/admin/waste/save")
                        .with(csrf())
                        .param("wasteDate", LocalDate.now().toString())
                        .param("mealType", MealType.DINNER.name())
                        .param("foodName", "Pulao")
                        .param("preparedQuantity", "50")
                        .param("remainingQuantity", "3")
                        .param("wastedQuantity", "2")
                        .param("remarks", "Minimal waste"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/waste"));
        assertThat(wasteRepository.count()).isEqualTo(wasteBefore + 1);

        // Update a seeded complaint
        var firstComplaint = complaintRepository.findAll().get(0);
        mockMvc.perform(post("/admin/complaints/" + firstComplaint.getId() + "/update")
                        .with(csrf())
                        .param("status", ComplaintStatus.RESOLVED.name())
                        .param("adminResponse", "Fixed water cooler thermostat."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/complaints"));

        // Export CSV
        mockMvc.perform(get("/admin/reports/export").param("type", "waste"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));
    }
}
