package com.smartmess.controller;

import com.smartmess.dto.ComplaintFormDto;
import com.smartmess.dto.FeedbackFormDto;
import com.smartmess.dto.ProfileUpdateDto;
import com.smartmess.entity.*;
import com.smartmess.exception.BusinessValidationException;
import com.smartmess.security.CustomUserDetails;
import com.smartmess.service.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserService userService;
    private final MenuService menuService;
    private final FeedbackService feedbackService;
    private final ComplaintService complaintService;
    private final AnnouncementService announcementService;
    private final MealAttendanceService attendanceService;
    private final MessSettingService settingService;

    public StudentController(UserService userService,
                             MenuService menuService,
                             FeedbackService feedbackService,
                             ComplaintService complaintService,
                             AnnouncementService announcementService,
                             MealAttendanceService attendanceService,
                             MessSettingService settingService) {
        this.userService = userService;
        this.menuService = menuService;
        this.feedbackService = feedbackService;
        this.complaintService = complaintService;
        this.announcementService = announcementService;
        this.attendanceService = attendanceService;
        this.settingService = settingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User student = userService.findById(principal.getId());
        LocalDate today = LocalDate.now();
        Map<MealType, Menu> todayMenus = menuService.getMenusByDateAsMap(today);

        model.addAttribute("student", student);
        model.addAttribute("today", today);
        model.addAttribute("todayMenus", todayMenus);
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("specialMenus", menuService.getSpecialMenusForDate(today));
        model.addAttribute("avgRating", feedbackService.getAverageOverallRating());
        model.addAttribute("announcements", announcementService.getActiveAnnouncements());
        model.addAttribute("todayAttendance", attendanceService.getStudentAttendanceMap(student, today));
        model.addAttribute("pendingComplaints", complaintService.countStudentPendingComplaints(student));
        model.addAttribute("mealTimings", getMealTimingsMap());
        return "student/dashboard";
    }

    @GetMapping("/feedback")
    public String feedbackPage(@AuthenticationPrincipal CustomUserDetails principal,
                               @RequestParam(required = false) MealType mealType,
                               Model model) {
        User student = userService.findById(principal.getId());
        if (!model.containsAttribute("feedbackForm")) {
            FeedbackFormDto form = new FeedbackFormDto();
            form.setMealType(mealType != null ? mealType : MealType.LUNCH);
            form.setFeedbackDate(LocalDate.now());
            model.addAttribute("feedbackForm", form);
        }
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("myFeedbacks", feedbackService.getStudentFeedbacks(student));
        model.addAttribute("avgRating", feedbackService.getAverageOverallRating());
        return "student/feedback";
    }

    @PostMapping("/feedback")
    public String submitFeedback(@AuthenticationPrincipal CustomUserDetails principal,
                                 @Valid @ModelAttribute("feedbackForm") FeedbackFormDto feedbackForm,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        User student = userService.findById(principal.getId());
        if (bindingResult.hasErrors()) {
            model.addAttribute("mealTypes", MealType.values());
            model.addAttribute("myFeedbacks", feedbackService.getStudentFeedbacks(student));
            model.addAttribute("avgRating", feedbackService.getAverageOverallRating());
            return "student/feedback";
        }
        feedbackService.submitFeedback(student, feedbackForm);
        redirectAttributes.addFlashAttribute("successMessage", "Thank you! Your food rating and feedback have been saved.");
        return "redirect:/student/feedback";
    }

    @GetMapping("/complaints/new")
    public String newComplaintPage(Model model) {
        if (!model.containsAttribute("complaintForm")) {
            model.addAttribute("complaintForm", new ComplaintFormDto());
        }
        model.addAttribute("categories", ComplaintCategory.values());
        return "student/complaint-submit";
    }

    @PostMapping("/complaints/new")
    public String submitComplaint(@AuthenticationPrincipal CustomUserDetails principal,
                                  @Valid @ModelAttribute("complaintForm") ComplaintFormDto complaintForm,
                                  BindingResult bindingResult,
                                  @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", ComplaintCategory.values());
            return "student/complaint-submit";
        }
        try {
            User student = userService.findById(principal.getId());
            complaintService.submitComplaint(student, complaintForm, imageFile);
            redirectAttributes.addFlashAttribute("successMessage", "Your complaint has been submitted and assigned for review.");
            return "redirect:/student/complaints";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", ComplaintCategory.values());
            return "student/complaint-submit";
        }
    }

    @GetMapping("/complaints")
    public String myComplaintsPage(@AuthenticationPrincipal CustomUserDetails principal,
                                   @RequestParam(required = false) ComplaintStatus status,
                                   Model model) {
        User student = userService.findById(principal.getId());
        var complaints = complaintService.getStudentComplaints(student);
        if (status != null) {
            complaints = complaints.stream().filter(c -> c.getStatus() == status).toList();
        }
        model.addAttribute("complaints", complaints);
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("selectedStatus", status);
        return "student/complaints";
    }

    @GetMapping("/attendance")
    public String attendancePage(@AuthenticationPrincipal CustomUserDetails principal,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 Model model) {
        User student = userService.findById(principal.getId());
        LocalDate targetDate = date != null ? date : LocalDate.now();
        Map<MealType, Boolean> statusMap = attendanceService.getStudentAttendanceMap(student, targetDate);
        Map<MealType, Boolean> openMap = new EnumMap<>(MealType.class);
        Map<MealType, String> cutoffMap = new EnumMap<>(MealType.class);
        for (MealType mt : MealType.values()) {
            openMap.put(mt, settingService.isAttendanceOpen(targetDate, mt));
            cutoffMap.put(mt, settingService.getCutoffTime(mt).toString());
        }

        model.addAttribute("selectedDate", targetDate);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("tomorrow", LocalDate.now().plusDays(1));
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("attendanceMap", statusMap);
        model.addAttribute("openMap", openMap);
        model.addAttribute("cutoffMap", cutoffMap);
        model.addAttribute("mealTimings", getMealTimingsMap());
        model.addAttribute("history", attendanceService.getStudentAttendanceHistory(student));
        return "student/attendance";
    }

    @PostMapping("/attendance")
    public String markAttendance(@AuthenticationPrincipal CustomUserDetails principal,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate attendanceDate,
                                 @RequestParam MealType mealType,
                                 @RequestParam boolean attending,
                                 RedirectAttributes redirectAttributes) {
        User student = userService.findById(principal.getId());
        try {
            attendanceService.markAttendance(student, attendanceDate, mealType, attending);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Marked " + (attending ? "Attending" : "Not Attending") + " for " + mealType.getDisplayName() + " on " + attendanceDate + ".");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/attendance?date=" + attendanceDate;
    }

    @GetMapping("/announcements")
    public String studentAnnouncements(@RequestParam(required = false) AnnouncementPriority priority,
                                       @RequestParam(required = false) String keyword,
                                       Model model) {
        model.addAttribute("announcements", announcementService.searchAnnouncements(priority, true, keyword));
        model.addAttribute("priorities", AnnouncementPriority.values());
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("keyword", keyword);
        return "announcements";
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        User student = userService.findById(principal.getId());
        if (!model.containsAttribute("profileForm")) {
            ProfileUpdateDto form = new ProfileUpdateDto();
            form.setFullName(student.getFullName());
            form.setDepartment(student.getDepartment());
            form.setYear(student.getYear());
            form.setPhone(student.getPhone());
            model.addAttribute("profileForm", form);
        }
        model.addAttribute("student", student);
        model.addAttribute("myFeedbacks", feedbackService.getStudentFeedbacks(student));
        model.addAttribute("myComplaints", complaintService.getStudentComplaints(student));
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails principal,
                                @Valid @ModelAttribute("profileForm") ProfileUpdateDto profileForm,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        User student = userService.findById(principal.getId());
        if (bindingResult.hasErrors()) {
            model.addAttribute("student", student);
            model.addAttribute("myFeedbacks", feedbackService.getStudentFeedbacks(student));
            model.addAttribute("myComplaints", complaintService.getStudentComplaints(student));
            return "student/profile";
        }
        userService.updateProfile(student, profileForm);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/student/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails principal,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        User student = userService.findById(principal.getId());
        try {
            userService.changePassword(student, currentPassword, newPassword, confirmPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Password updated successfully.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/student/profile";
    }

    private Map<MealType, String> getMealTimingsMap() {
        Map<MealType, String> timings = new EnumMap<>(MealType.class);
        for (MealType mt : MealType.values()) {
            timings.put(mt, settingService.getMealTiming(mt));
        }
        return timings;
    }
}
