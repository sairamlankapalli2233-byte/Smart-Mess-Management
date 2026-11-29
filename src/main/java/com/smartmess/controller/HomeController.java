package com.smartmess.controller;

import com.smartmess.dto.RegisterRequest;
import com.smartmess.entity.AnnouncementPriority;
import com.smartmess.entity.MealType;
import com.smartmess.entity.Menu;
import com.smartmess.exception.BusinessValidationException;
import com.smartmess.service.AnnouncementService;
import com.smartmess.service.FeedbackService;
import com.smartmess.service.MenuService;
import com.smartmess.service.MessSettingService;
import com.smartmess.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final MenuService menuService;
    private final FeedbackService feedbackService;
    private final AnnouncementService announcementService;
    private final UserService userService;
    private final MessSettingService settingService;

    public HomeController(MenuService menuService,
                          FeedbackService feedbackService,
                          AnnouncementService announcementService,
                          UserService userService,
                          MessSettingService settingService) {
        this.menuService = menuService;
        this.feedbackService = feedbackService;
        this.announcementService = announcementService;
        this.userService = userService;
        this.settingService = settingService;
    }

    @GetMapping("/")
    public String landingPage(Model model) {
        LocalDate today = LocalDate.now();
        Map<MealType, Menu> todayMenus = menuService.getMenusByDateAsMap(today);
        model.addAttribute("today", today);
        model.addAttribute("todayMenus", todayMenus);
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("avgRating", feedbackService.getAverageOverallRating());
        model.addAttribute("recentFeedbacks", feedbackService.getRecentFeedbacks(4));
        model.addAttribute("announcements", announcementService.getActiveAnnouncements());
        model.addAttribute("totalStudents", userService.countTotalStudents());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    public String handleRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest registerRequest,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            userService.registerStudent(registerRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please sign in with your college email.");
            return "redirect:/login";
        } catch (BusinessValidationException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/menu/today")
    public String todaysMenuPage(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam(required = false) MealType mealType,
                                 Model model) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        List<Menu> menus = menuService.getMenusForDate(targetDate);
        if (mealType != null) {
            menus = menus.stream().filter(m -> m.getMealType() == mealType).toList();
        }
        model.addAttribute("selectedDate", targetDate);
        model.addAttribute("selectedMealType", mealType);
        model.addAttribute("menus", menus);
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("timings", Map.of(
                MealType.BREAKFAST, settingService.getMealTiming(MealType.BREAKFAST),
                MealType.LUNCH, settingService.getMealTiming(MealType.LUNCH),
                MealType.DINNER, settingService.getMealTiming(MealType.DINNER)
        ));
        return "menu-today";
    }

    @GetMapping("/menu/weekly")
    public String weeklyMenuPage(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekDate,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate selectedDay,
                                 Model model) {
        LocalDate today = LocalDate.now();
        LocalDate ref = weekDate != null ? weekDate : today;
        Map<LocalDate, Map<MealType, Menu>> weekMenus = menuService.getWeeklyMenus(ref);
        LocalDate activeDay = selectedDay != null && weekMenus.containsKey(selectedDay)
                ? selectedDay
                : (weekMenus.containsKey(today) ? today : weekMenus.keySet().iterator().next());

        model.addAttribute("today", today);
        model.addAttribute("weekMenus", weekMenus);
        model.addAttribute("activeDay", activeDay);
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("prevWeek", ref.minusWeeks(1));
        model.addAttribute("nextWeek", ref.plusWeeks(1));
        model.addAttribute("currentRef", ref);
        return "menu-weekly";
    }

    @GetMapping("/announcements")
    public String announcementsPage(@RequestParam(required = false) AnnouncementPriority priority,
                                    @RequestParam(required = false) String keyword,
                                    Model model) {
        model.addAttribute("announcements", announcementService.searchAnnouncements(priority, true, keyword));
        model.addAttribute("priorities", AnnouncementPriority.values());
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("keyword", keyword);
        return "announcements";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}
