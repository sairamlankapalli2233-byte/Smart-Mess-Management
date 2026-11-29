package com.smartmess.controller;

import com.smartmess.dto.AnnouncementFormDto;
import com.smartmess.dto.FoodWasteFormDto;
import com.smartmess.dto.MenuFormDto;
import com.smartmess.entity.*;
import com.smartmess.exception.BusinessValidationException;
import com.smartmess.service.*;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final MenuService menuService;
    private final FeedbackService feedbackService;
    private final ComplaintService complaintService;
    private final AnnouncementService announcementService;
    private final MealAttendanceService attendanceService;
    private final FoodWasteService wasteService;
    private final MessSettingService settingService;

    public AdminController(UserService userService,
                           MenuService menuService,
                           FeedbackService feedbackService,
                           ComplaintService complaintService,
                           AnnouncementService announcementService,
                           MealAttendanceService attendanceService,
                           FoodWasteService wasteService,
                           MessSettingService settingService) {
        this.userService = userService;
        this.menuService = menuService;
        this.feedbackService = feedbackService;
        this.complaintService = complaintService;
        this.announcementService = announcementService;
        this.attendanceService = attendanceService;
        this.wasteService = wasteService;
        this.settingService = settingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDate today = LocalDate.now();
        Map<MealType, Long> todayCounts = attendanceService.getDailyMealCounts(today);

        model.addAttribute("totalStudents", userService.countTotalStudents());
        model.addAttribute("breakfastCount", todayCounts.getOrDefault(MealType.BREAKFAST, 0L));
        model.addAttribute("lunchCount", todayCounts.getOrDefault(MealType.LUNCH, 0L));
        model.addAttribute("dinnerCount", todayCounts.getOrDefault(MealType.DINNER, 0L));
        model.addAttribute("totalComplaints", complaintService.countAll());
        model.addAttribute("pendingComplaints", complaintService.countByStatus(ComplaintStatus.PENDING));
        model.addAttribute("avgRating", feedbackService.getAverageOverallRating());
        model.addAttribute("wasteToday", wasteService.getTodayWasteKg());

        // Chart data
        model.addAttribute("weeklyAttendanceChart", attendanceService.getWeeklyAttendanceChartData(today));
        model.addAttribute("ratingByMealChart", feedbackService.getAverageRatingByMealType());
        model.addAttribute("complaintCategoryChart", complaintService.getComplaintCountsByCategory());
        model.addAttribute("wasteTrendChart", wasteService.getDailyWasteChartData(7));

        model.addAttribute("recentComplaints", complaintService.searchComplaints(null, null, null, 0, 5).getContent());
        model.addAttribute("recentFeedbacks", feedbackService.getRecentFeedbacks(4));
        return "admin/dashboard";
    }

    // ---- MENU MANAGEMENT ----
    @GetMapping("/menus")
    public String menusPage(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) MealType mealType,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate menuDate,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        Page<Menu> menuPage = menuService.searchMenus(keyword, mealType, menuDate, page, 12);
        if (!model.containsAttribute("menuForm")) {
            MenuFormDto form = new MenuFormDto();
            form.setMenuDate(LocalDate.now());
            form.setMealType(MealType.LUNCH);
            form.setTiming(MealType.LUNCH.getDefaultTiming());
            model.addAttribute("menuForm", form);
        }
        model.addAttribute("menuPage", menuPage);
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedMealType", mealType);
        model.addAttribute("selectedDate", menuDate);
        return "admin/menus";
    }

    @PostMapping("/menus/save")
    public String saveMenu(@Valid @ModelAttribute("menuForm") MenuFormDto menuForm,
                           BindingResult bindingResult,
                           @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all required menu fields.");
            return "redirect:/admin/menus";
        }
        try {
            menuService.saveOrUpdateMenu(menuForm, imageFile);
            redirectAttributes.addFlashAttribute("successMessage",
                    menuForm.getId() != null ? "Menu updated successfully." : "Menu added successfully.");
        } catch (BusinessValidationException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/menus";
    }

    @PostMapping("/menus/delete/{id}")
    public String deleteMenu(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        menuService.deleteMenu(id);
        redirectAttributes.addFlashAttribute("successMessage", "Menu deleted successfully.");
        return "redirect:/admin/menus";
    }

    // ---- STUDENT MANAGEMENT ----
    @GetMapping("/students")
    public String studentsPage(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String department,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        model.addAttribute("studentPage", userService.searchStudents(keyword, department, page, 12));
        model.addAttribute("departments", userService.getDistinctDepartments());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedDepartment", department);
        return "admin/students";
    }

    @PostMapping("/students/toggle/{id}")
    public String toggleStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.toggleStudentStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student account status updated.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/students";
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student account removed.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete student with linked activity; disable the account instead.");
        }
        return "redirect:/admin/students";
    }

    // ---- FEEDBACK MANAGEMENT ----
    @GetMapping("/feedback")
    public String feedbackPage(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                               @RequestParam(required = false) MealType mealType,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        model.addAttribute("feedbackPage", feedbackService.searchFeedbacks(date, mealType, keyword, page, 10));
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedMealType", mealType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("avgRating", feedbackService.getAverageOverallRating());
        model.addAttribute("categoryAverages", feedbackService.getCategoryAverages());
        model.addAttribute("ratingByMeal", feedbackService.getAverageRatingByMealType());
        model.addAttribute("mostLiked", feedbackService.getMostLikedMenu().orElse(null));
        model.addAttribute("leastRated", feedbackService.getLeastRatedMenu().orElse(null));
        return "admin/feedback";
    }

    // ---- COMPLAINT MANAGEMENT ----
    @GetMapping("/complaints")
    public String complaintsPage(@RequestParam(required = false) ComplaintStatus status,
                                 @RequestParam(required = false) ComplaintCategory category,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(defaultValue = "0") int page,
                                 Model model) {
        model.addAttribute("complaintPage", complaintService.searchComplaints(status, category, keyword, page, 10));
        model.addAttribute("statuses", ComplaintStatus.values());
        model.addAttribute("categories", ComplaintCategory.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("keyword", keyword);
        model.addAttribute("pendingCount", complaintService.countByStatus(ComplaintStatus.PENDING));
        model.addAttribute("inProgressCount", complaintService.countByStatus(ComplaintStatus.IN_PROGRESS));
        model.addAttribute("resolvedCount", complaintService.countByStatus(ComplaintStatus.RESOLVED));
        return "admin/complaints";
    }

    @PostMapping("/complaints/{id}/update")
    public String updateComplaint(@PathVariable Long id,
                                  @RequestParam ComplaintStatus status,
                                  @RequestParam(required = false) String adminResponse,
                                  RedirectAttributes redirectAttributes) {
        complaintService.updateComplaintStatus(id, status, adminResponse);
        redirectAttributes.addFlashAttribute("successMessage", "Complaint #" + id + " updated to " + status.getDisplayName() + ".");
        return "redirect:/admin/complaints";
    }

    // ---- ANNOUNCEMENT MANAGEMENT ----
    @GetMapping("/announcements")
    public String announcementsPage(@RequestParam(required = false) AnnouncementPriority priority,
                                    @RequestParam(required = false) String keyword,
                                    Model model) {
        model.addAttribute("announcements", announcementService.searchAnnouncements(priority, false, keyword));
        model.addAttribute("priorities", AnnouncementPriority.values());
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("keyword", keyword);
        if (!model.containsAttribute("announcementForm")) {
            model.addAttribute("announcementForm", new AnnouncementFormDto());
        }
        return "admin/announcements";
    }

    @PostMapping("/announcements/save")
    public String saveAnnouncement(@Valid @ModelAttribute("announcementForm") AnnouncementFormDto form,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in title, message, priority, and expiry date.");
            return "redirect:/admin/announcements";
        }
        announcementService.saveAnnouncement(form);
        redirectAttributes.addFlashAttribute("successMessage",
                form.getId() != null ? "Announcement updated." : "Announcement published.");
        return "redirect:/admin/announcements";
    }

    @PostMapping("/announcements/delete/{id}")
    public String deleteAnnouncement(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        announcementService.deleteAnnouncement(id);
        redirectAttributes.addFlashAttribute("successMessage", "Announcement deleted.");
        return "redirect:/admin/announcements";
    }

    // ---- ATTENDANCE MANAGEMENT ----
    @GetMapping("/attendance")
    public String attendancePage(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam(required = false) MealType mealType,
                                 Model model) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        model.addAttribute("selectedDate", targetDate);
        model.addAttribute("selectedMealType", mealType);
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("mealCounts", attendanceService.getDailyMealCounts(targetDate));
        model.addAttribute("records", attendanceService.getAttendanceRecords(targetDate, mealType));
        model.addAttribute("weeklyChart", attendanceService.getWeeklyAttendanceChartData(targetDate));
        return "admin/attendance";
    }

    // ---- FOOD WASTE MANAGEMENT ----
    @GetMapping("/waste")
    public String wastePage(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                            @RequestParam(required = false) MealType mealType,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        model.addAttribute("wastePage", wasteService.searchWasteRecords(date, mealType, keyword, page, 10));
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedMealType", mealType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("todayWaste", wasteService.getTodayWasteKg());
        model.addAttribute("weeklyWaste", wasteService.getWeeklyWasteKg());
        model.addAttribute("monthlyWaste", wasteService.getMonthlyWasteKg());
        model.addAttribute("dailyWasteChart", wasteService.getDailyWasteChartData(14));
        model.addAttribute("wasteByMealChart", wasteService.getWasteByMealType(30));
        if (!model.containsAttribute("wasteForm")) {
            FoodWasteFormDto form = new FoodWasteFormDto();
            form.setMealType(MealType.LUNCH);
            model.addAttribute("wasteForm", form);
        }
        return "admin/waste";
    }

    @PostMapping("/waste/save")
    public String saveWaste(@Valid @ModelAttribute("wasteForm") FoodWasteFormDto wasteForm,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please verify food waste quantities and fields.");
            return "redirect:/admin/waste";
        }
        wasteService.saveWasteRecord(wasteForm);
        redirectAttributes.addFlashAttribute("successMessage", "Food waste record saved.");
        return "redirect:/admin/waste";
    }

    @PostMapping("/waste/delete/{id}")
    public String deleteWaste(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        wasteService.deleteWasteRecord(id);
        redirectAttributes.addFlashAttribute("successMessage", "Food waste record deleted.");
        return "redirect:/admin/waste";
    }

    // ---- REPORTS & CSV EXPORT ----
    @GetMapping("/reports")
    public String reportsPage(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("totalStudents", userService.countTotalStudents());
        model.addAttribute("avgRating", feedbackService.getAverageOverallRating());
        model.addAttribute("categoryAverages", feedbackService.getCategoryAverages());
        model.addAttribute("totalComplaints", complaintService.countAll());
        model.addAttribute("pendingComplaints", complaintService.countByStatus(ComplaintStatus.PENDING));
        model.addAttribute("resolvedComplaints", complaintService.countByStatus(ComplaintStatus.RESOLVED));
        model.addAttribute("weeklyWaste", wasteService.getWeeklyWasteKg());
        model.addAttribute("monthlyWaste", wasteService.getMonthlyWasteKg());
        model.addAttribute("monthlyPrepared", wasteService.getMonthlyPreparedKg());
        model.addAttribute("weeklyAttendanceChart", attendanceService.getWeeklyAttendanceChartData(today));
        model.addAttribute("wasteTrendChart", wasteService.getDailyWasteChartData(14));
        model.addAttribute("complaintCategoryChart", complaintService.getComplaintCountsByCategory());
        return "admin/reports";
    }

    @GetMapping("/reports/export")
    public void exportCsv(@RequestParam String type, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        String filename = "smartmess-" + type + "-" + LocalDate.now() + ".csv";
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");

        try (PrintWriter writer = response.getWriter()) {
            switch (type.toLowerCase()) {
                case "feedback" -> {
                    writer.println("ID,Date,Meal,Student,RollNumber,Taste,Quality,Quantity,Cleanliness,Overall,Comments");
                    feedbackService.searchFeedbacks(null, null, null, 0, 500).forEach(f ->
                        writer.printf("%d,%s,%s,\"%s\",\"%s\",%d,%d,%d,%d,%.1f,\"%s\"%n",
                            f.getId(), f.getFeedbackDate(), f.getMealType(),
                            csvSafe(f.getUser().getFullName()), csvSafe(f.getUser().getRollNumber()),
                            f.getTasteRating(), f.getQualityRating(), f.getQuantityRating(),
                            f.getCleanlinessRating(), f.getOverallRating(), csvSafe(f.getComments()))
                    );
                }
                case "complaints" -> {
                    writer.println("ID,Date,Student,RollNumber,Category,Title,Status,AdminResponse");
                    complaintService.searchComplaints(null, null, null, 0, 500).forEach(c ->
                        writer.printf("%d,%s,\"%s\",\"%s\",%s,\"%s\",%s,\"%s\"%n",
                            c.getId(), c.getComplaintDate(),
                            csvSafe(c.getUser().getFullName()), csvSafe(c.getUser().getRollNumber()),
                            c.getCategory(), csvSafe(c.getTitle()), c.getStatus(), csvSafe(c.getAdminResponse()))
                    );
                }
                case "waste" -> {
                    writer.println("ID,Date,Meal,FoodName,PreparedKg,RemainingKg,WastedKg,Remarks");
                    wasteService.searchWasteRecords(null, null, null, 0, 500).forEach(w ->
                        writer.printf("%d,%s,%s,\"%s\",%.2f,%.2f,%.2f,\"%s\"%n",
                            w.getId(), w.getWasteDate(), w.getMealType(),
                            csvSafe(w.getFoodName()), w.getPreparedQuantity(),
                            w.getRemainingQuantity(), w.getWastedQuantity(), csvSafe(w.getRemarks()))
                    );
                }
                default -> {
                    writer.println("ID,Date,Meal,Student,RollNumber,Attending");
                    attendanceService.getAttendanceRecords(LocalDate.now(), null).forEach(a ->
                        writer.printf("%d,%s,%s,\"%s\",\"%s\",%s%n",
                            a.getId(), a.getAttendanceDate(), a.getMealType(),
                            csvSafe(a.getUser().getFullName()), csvSafe(a.getUser().getRollNumber()),
                            a.isAttending())
                    );
                }
            }
        }
    }

    // ---- SETTINGS ----
    @GetMapping("/settings")
    public String settingsPage(Model model) {
        model.addAttribute("settings", settingService.getAllSettingsMap());
        return "admin/settings";
    }

    @PostMapping("/settings")
    public String saveSettings(@RequestParam Map<String, String> allParams, RedirectAttributes redirectAttributes) {
        allParams.remove("_csrf");
        settingService.updateSettings(allParams);
        redirectAttributes.addFlashAttribute("successMessage", "Mess settings and cutoff deadlines updated.");
        return "redirect:/admin/settings";
    }

    private String csvSafe(String s) {
        return s == null ? "" : s.replace("\"", "\"\"").replaceAll("[\\r\\n]+", " ");
    }
}
