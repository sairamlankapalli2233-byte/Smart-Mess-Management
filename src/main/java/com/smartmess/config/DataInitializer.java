package com.smartmess.config;

import com.smartmess.entity.*;
import com.smartmess.repository.*;
import com.smartmess.service.MessSettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MenuRepository menuRepository;
    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;
    private final AnnouncementRepository announcementRepository;
    private final MealAttendanceRepository attendanceRepository;
    private final FoodWasteRepository wasteRepository;
    private final MessSettingRepository settingRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${smartmess.seed.enabled:true}")
    private boolean seedEnabled;

    @Value("${smartmess.default.admin.email:admin@smartmess.edu}")
    private String adminEmail;

    @Value("${smartmess.default.admin.password:Admin@123}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository,
                           MenuRepository menuRepository,
                           FeedbackRepository feedbackRepository,
                           ComplaintRepository complaintRepository,
                           AnnouncementRepository announcementRepository,
                           MealAttendanceRepository attendanceRepository,
                           FoodWasteRepository wasteRepository,
                           MessSettingRepository settingRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.menuRepository = menuRepository;
        this.feedbackRepository = feedbackRepository;
        this.complaintRepository = complaintRepository;
        this.announcementRepository = announcementRepository;
        this.attendanceRepository = attendanceRepository;
        this.wasteRepository = wasteRepository;
        this.settingRepository = settingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        seedSettings();
        seedAdmin();
        List<User> students = seedStudents();
        seedAndhraUniversityMenus();
        seedAnnouncements();
        seedFeedbacks(students);
        seedComplaints(students);
        seedAttendance(students);
        seedFoodWaste();
    }

    private void seedSettings() {
        if (settingRepository.count() > 0) {
            return;
        }
        settingRepository.saveAll(List.of(
                new MessSetting(MessSettingService.KEY_MESS_NAME, "AU MESS MATE — Andhra University Engineering Hostels", "Campus dining hall display name"),
                new MessSetting(MessSettingService.KEY_CUTOFF_BREAKFAST, "07:00", "Tiffin / Breakfast attendance cutoff (HH:mm)"),
                new MessSetting(MessSettingService.KEY_CUTOFF_LUNCH, "11:00", "Lunch attendance cutoff (HH:mm)"),
                new MessSetting(MessSettingService.KEY_CUTOFF_DINNER, "18:30", "Supper / Dinner attendance cutoff (HH:mm)"),
                new MessSetting(MessSettingService.KEY_TIMING_BREAKFAST, MealType.BREAKFAST.getDefaultTiming(), "Tiffin serving hours"),
                new MessSetting(MessSettingService.KEY_TIMING_LUNCH, MealType.LUNCH.getDefaultTiming(), "Lunch serving hours"),
                new MessSetting(MessSettingService.KEY_TIMING_DINNER, MealType.DINNER.getDefaultTiming(), "Supper serving hours")
        ));
    }

    private User seedAdmin() {
        return userRepository.findByEmailIgnoreCase(adminEmail).orElseGet(() -> {
            User admin = new User();
            admin.setFullName("Chief Warden / Mess Admin");
            admin.setRollNumber("AU-ADMIN-01");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setDepartment("A.U. Engineering Hostels");
            admin.setYear("Staff");
            admin.setPhone("9876543210");
            admin.setRole(Role.ROLE_ADMIN);
            admin.setEnabled(true);
            return userRepository.save(admin);
        });
    }

    private List<User> seedStudents() {
        if (userRepository.countByRole(Role.ROLE_STUDENT) > 0) {
            return userRepository.findByRoleOrderByCreatedAtDesc(Role.ROLE_STUDENT);
        }
        User s1 = createStudent("Aarav Sharma", "AU2024CS001", "student@smartmess.edu", "Computer Science", "3rd Year", "9811122233");
        User s2 = createStudent("Priya Nair", "AU2024EC014", "priya.nair@college.edu", "Electronics & Comm", "2nd Year", "9822233344");
        User s3 = createStudent("Rohan Verma", "AU2023ME042", "rohan.verma@college.edu", "Mechanical Engg", "4th Year", "9833344455");
        User s4 = createStudent("Ananya Iyer", "AU2025IT008", "ananya.iyer@college.edu", "Information Tech", "1st Year", "9844455566");
        return userRepository.saveAll(List.of(s1, s2, s3, s4));
    }

    private User createStudent(String name, String roll, String email, String dept, String year, String phone) {
        User u = new User();
        u.setFullName(name);
        u.setRollNumber(roll);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode("Student@123"));
        u.setDepartment(dept);
        u.setYear(year);
        u.setPhone(phone);
        u.setRole(Role.ROLE_STUDENT);
        u.setEnabled(true);
        return u;
    }

    /**
     * Seeds the official Andhra University Engineering Hostels, Visakhapatnam (W.E.F. 10.09.2025)
     * weekly schedule mapped to calendar dates across 4 weeks (previous week through +2 weeks).
     */
    private void seedAndhraUniversityMenus() {
        if (menuRepository.count() > 0) {
            return;
        }
        LocalDate currentMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate start = currentMonday.minusWeeks(1);
        LocalDate end = currentMonday.plusWeeks(2).plusDays(6);

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            int dayIdx = date.getDayOfWeek().getValue() - 1; // 0=Mon .. 6=Sun
            for (MealType mt : MealType.values()) {
                menuRepository.save(createAuMenuForDate(date, dayIdx, mt));
            }
        }
    }

    private Menu createAuMenuForDate(LocalDate date, int dayIdx, MealType mt) {
        // Columns from AU Engineering Hostels Menu (W.E.F. 10.09.2025)
        String[] tiffinItems = {
                "Onion Vada with Chatni & Sambar",
                "Idly, Chutney & Sambar",
                "Masala Dosa, Coconut Chutney",
                "Onion Punugulu, Coconut + Bombay Chutney / Chapathi + Kurma",
                "Onion Dosa, Coconut + Tomato Chutney",
                "Puri + Potato Curry",
                "Bread with Omelet / Jam + Butter (or) Tomato Baath with Coconut Chatni"
        };
        String[] lunchItems = {
                "White Rice, Potato 65 Or Potato French Fry, Pappu + Gongura, Dosakaya (G), Rasam + Curd",
                "White Rice, Arati Curry Or Kauli Flower 65, Pappu + Tomato / Dosa, Vullikaram Chutney, Rasam + Curd",
                "White Rice, Chicken + Gongura (N.V) / Kabuli Chana + Panneeru Curry (Veg), Rasam + Curd",
                "White Rice, Potato + Tomato Curry, Pulihora with Coconut Chatni / Fried Rice / Tomato Rice + Kurma / Coconut Rice, Rasam + Curd",
                "White Rice, Brinjal Pakoda / Dondakaya Pakoda, Pappu + Palakura / Mamidi / Anaba, Rasam + Curd",
                "White Rice, Cabbage Pokada, Mudda Pappu with Aavakaya, Rasam + Curd",
                "White Rice, Chicken (N.V) & Kabuli Chana + Panneeru Curry (Veg), Basumathi Veg. Biriyani with Curd + Chatni, Sweet & Rasam + Curd"
        };
        String[] supperItems = {
                "White Rice, Egg + Guti Vankaya / Donda Fry, Nimma Pickle & Sambaru + Curd",
                "White Rice, Egg Curry (N.V) / Benda Fry (Veg.), Coconut (G) or Kottimeera, Sambaru + Curd",
                "White Rice, Barabati + Tomato / Munaga + Tomato / Kabuli Sana + Tomato, Thokkudu Pickle & Sambaru + Curd",
                "White Rice, Vankaya + Batani / Beens + Coconut / Kauli Flower + Tomato, Gongura (G) & Sambaru + Curd, Each one Banana",
                "White Rice, Egg (N.V) + Potato Fry (Veg), Tomato & Sambaru + Curd",
                "White Rice, Mixed Veg Or Beera + Sanaga Curry, Pandu Mirchi Pickle & Sambaru + Curd",
                "White Rice, Green Batani + Tomato / Chanaga + Tomato, Allam Pickle / Thokkudu Pickle & Sambaru + Curd"
        };

        String[] tiffinImgs = {
                "/images/tiffin-vada.jpg",
                "/images/tiffin-vada.jpg",
                "/images/tiffin-dosa.jpg",
                "/images/meal-breakfast.jpg",
                "/images/tiffin-dosa.jpg",
                "/images/meal-breakfast.jpg",
                "/images/meal-breakfast.jpg"
        };

        Menu menu = new Menu();
        menu.setMenuDate(date);
        menu.setMealType(mt);
        menu.setTiming(mt.getDefaultTiming());

        switch (mt) {
            case BREAKFAST -> {
                menu.setFoodItems(tiffinItems[dayIdx]);
                menu.setDescription("A.U. Engineering Hostels Morning Tiffin • Served hot with fresh chutney & sambar.");
                menu.setImageUrl(tiffinImgs[dayIdx]);
                menu.setSpecialMenu(dayIdx == 6);
                if (dayIdx == 6) {
                    menu.setSpecialNote("Sunday Tiffin");
                }
            }
            case LUNCH -> {
                menu.setFoodItems(lunchItems[dayIdx]);
                menu.setDescription("White rice available on all days • Curry, Pappu, Rasam & Curd included.");
                boolean specialLunch = (dayIdx == 2 || dayIdx == 6);
                menu.setSpecialMenu(specialLunch);
                menu.setImageUrl(specialLunch ? "/images/au-hero-meal.jpg" : "/images/meal-lunch.jpg");
                if (dayIdx == 2) {
                    menu.setSpecialNote("Wed N.V / Paneer Special");
                } else if (dayIdx == 6) {
                    menu.setSpecialNote("Sunday Biryani Feast");
                }
            }
            case DINNER -> {
                menu.setFoodItems(supperItems[dayIdx]);
                menu.setDescription("White rice available on all days • Supper curry, chatni/pickle, sambaru & curd.");
                menu.setImageUrl("/images/meal-dinner.jpg");
                if (dayIdx == 3) {
                    menu.setSpecialNote("Includes Banana");
                }
            }
        }
        return menu;
    }

    private void seedAnnouncements() {
        if (announcementRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        Announcement a1 = new Announcement();
        a1.setTitle("A.U. Engineering Hostels Menu Active (W.E.F. 10.09.2025)");
        a1.setMessage("The updated Andhra University Engineering Hostels weekly menu (Tiffin, Lunch & Supper) is live. White rice is available on all days for Lunch and Supper.");
        a1.setPriority(AnnouncementPriority.HIGH);
        a1.setExpiryDate(today.plusDays(30));

        Announcement a2 = new Announcement();
        a2.setTitle("National Festival Sweet & Attendance Cutoff Reminder");
        a2.setMessage("Sweet is served on every National Festival Day. Please mark your meal attendance before cutoff (Tiffin 7:00 AM, Lunch 11:00 AM, Supper 6:30 PM) to reduce food waste.");
        a2.setPriority(AnnouncementPriority.URGENT);
        a2.setExpiryDate(today.plusDays(14));

        Announcement a3 = new Announcement();
        a3.setTitle("UV+RO Cold Drinking Water Stations Operational");
        a3.setMessage("New chilled UV+RO drinking water dispensers are active near the A.U. Engineering Hostel dining hall entrances.");
        a3.setPriority(AnnouncementPriority.NORMAL);
        a3.setExpiryDate(today.plusDays(20));

        announcementRepository.saveAll(List.of(a1, a2, a3));
    }

    private void seedFeedbacks(List<User> students) {
        if (feedbackRepository.count() > 0 || students.isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();
        User s1 = students.get(0);
        User s2 = students.size() > 1 ? students.get(1) : s1;
        User s3 = students.size() > 2 ? students.get(2) : s1;

        saveFeedback(s1, today, MealType.BREAKFAST, 5, 5, 4, 5, "Hot tiffin with fresh coconut chutney and sambar!");
        saveFeedback(s2, today, MealType.LUNCH, 5, 4, 5, 5, "Authentic Andhra lunch taste, curd and rasam were very good.");
        saveFeedback(s3, today.minusDays(1), MealType.DINNER, 4, 4, 4, 4, "Good supper curry and sambaru; clean serving counter.");
        saveFeedback(s1, today.minusDays(1), MealType.LUNCH, 4, 5, 4, 5, "Great dal, rasam, and crispy fry.");
        saveFeedback(s2, today.minusDays(2), MealType.LUNCH, 5, 5, 5, 4, "Loved the pappu and crispy fry combination!");
    }

    private void saveFeedback(User user, LocalDate date, MealType mt, int taste, int quality, int qty, int clean, String comment) {
        Feedback f = new Feedback();
        f.setUser(user);
        f.setFeedbackDate(date);
        f.setMealType(mt);
        f.setTasteRating(taste);
        f.setQualityRating(quality);
        f.setQuantityRating(qty);
        f.setCleanlinessRating(clean);
        f.setOverallRating(Math.round(((taste + quality + qty + clean) / 4.0) * 10.0) / 10.0);
        f.setComments(comment);
        menuRepository.findByMenuDateAndMealType(date, mt).ifPresent(f::setMenu);
        feedbackRepository.save(f);
    }

    private void seedComplaints(List<User> students) {
        if (complaintRepository.count() > 0 || students.isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();
        User s1 = students.get(0);
        User s2 = students.size() > 1 ? students.get(1) : s1;
        User s3 = students.size() > 2 ? students.get(2) : s1;

        Complaint c1 = new Complaint();
        c1.setUser(s1);
        c1.setTitle("Drinking water cooler temperature near Block B");
        c1.setCategory(ComplaintCategory.DRINKING_WATER);
        c1.setDescription("The water cooler near the East serving counter was dispensing warm water during lunch peak hours.");
        c1.setComplaintDate(today);
        c1.setStatus(ComplaintStatus.PENDING);

        Complaint c2 = new Complaint();
        c2.setUser(s2);
        c2.setTitle("Delay in white rice replenishment at 1:30 PM");
        c2.setCategory(ComplaintCategory.LATE_SERVING);
        c2.setDescription("Students in the second batch had to wait about 10 minutes for fresh white rice.");
        c2.setComplaintDate(today.minusDays(1));
        c2.setStatus(ComplaintStatus.IN_PROGRESS);
        c2.setAdminResponse("Added an extra serving vessel for the 1:15 PM - 2:00 PM rush hour.");

        Complaint c3 = new Complaint();
        c3.setUser(s3);
        c3.setTitle("Tray drying rack sanitization needed");
        c3.setCategory(ComplaintCategory.CLEANLINESS);
        c3.setDescription("Some steel plates had water spots near the stack corner.");
        c3.setComplaintDate(today.minusDays(3));
        c3.setStatus(ComplaintStatus.RESOLVED);
        c3.setAdminResponse("Sanitized racks and instructed cleaning staff to dry trays thoroughly before stacking.");

        complaintRepository.saveAll(List.of(c1, c2, c3));
    }

    private void seedAttendance(List<User> students) {
        if (attendanceRepository.count() > 0 || students.isEmpty()) {
            return;
        }
        LocalDate today = LocalDate.now();
        for (int d = 0; d < 7; d++) {
            LocalDate date = today.minusDays(d);
            for (int i = 0; i < students.size(); i++) {
                User student = students.get(i);
                for (MealType mt : MealType.values()) {
                    MealAttendance att = new MealAttendance();
                    att.setUser(student);
                    att.setAttendanceDate(date);
                    att.setMealType(mt);
                    att.setAttending((i + d + mt.ordinal()) % 4 != 0);
                    attendanceRepository.save(att);
                }
            }
        }
    }

    private void seedFoodWaste() {
        if (wasteRepository.count() > 0) {
            return;
        }
        LocalDate today = LocalDate.now();
        List<FoodWaste> list = List.of(
                createWaste(today, MealType.BREAKFAST, "Tiffin (Vada / Bread Omelet)", 45.0, 5.0, 2.8, "Slightly lower morning turnout"),
                createWaste(today, MealType.LUNCH, "White Rice & Pappu", 80.0, 7.5, 4.1, "Leftover rice composted"),
                createWaste(today.minusDays(1), MealType.DINNER, "White Rice & Curry", 75.0, 6.0, 3.5, "Moderate plate waste"),
                createWaste(today.minusDays(2), MealType.LUNCH, "Pappu + Palakura & Rice", 90.0, 4.0, 1.8, "Well consumed"),
                createWaste(today.minusDays(3), MealType.LUNCH, "Tomato Rice & Kurma", 75.0, 6.5, 4.2, "Prepare slightly smaller batch on Thursdays"),
                createWaste(today.minusDays(4), MealType.DINNER, "Sambaru & Curd Rice", 70.0, 5.0, 2.4, "Well consumed"),
                createWaste(today.minusDays(5), MealType.BREAKFAST, "Idly & Sambar", 42.0, 4.5, 3.0, "Normal daily variance")
        );
        wasteRepository.saveAll(list);
    }

    private FoodWaste createWaste(LocalDate date, MealType mt, String food, double prep, double rem, double wasted, String remarks) {
        FoodWaste w = new FoodWaste();
        w.setWasteDate(date);
        w.setMealType(mt);
        w.setFoodName(food);
        w.setPreparedQuantity(prep);
        w.setRemainingQuantity(rem);
        w.setWastedQuantity(wasted);
        w.setRemarks(remarks);
        return w;
    }
}
