package com.smartmess.service;

import com.smartmess.entity.MealAttendance;
import com.smartmess.entity.MealType;
import com.smartmess.entity.User;
import com.smartmess.exception.BusinessValidationException;
import com.smartmess.repository.MealAttendanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class MealAttendanceService {

    private final MealAttendanceRepository attendanceRepository;
    private final MessSettingService settingService;

    public MealAttendanceService(MealAttendanceRepository attendanceRepository,
                                 MessSettingService settingService) {
        this.attendanceRepository = attendanceRepository;
        this.settingService = settingService;
    }

    @Transactional
    public MealAttendance markAttendance(User student, LocalDate date, MealType mealType, boolean attending) {
        if (!settingService.isAttendanceOpen(date, mealType)) {
            throw new BusinessValidationException("Attendance deadline (" + settingService.getCutoffTime(mealType)
                    + ") has passed for " + mealType.getDisplayName() + " on " + date + ".");
        }
        MealAttendance record = attendanceRepository
                .findByUserAndAttendanceDateAndMealType(student, date, mealType)
                .orElseGet(() -> {
                    MealAttendance a = new MealAttendance();
                    a.setUser(student);
                    a.setAttendanceDate(date);
                    a.setMealType(mealType);
                    return a;
                });
        record.setAttending(attending);
        return attendanceRepository.save(record);
    }

    public Map<MealType, Boolean> getStudentAttendanceMap(User student, LocalDate date) {
        Map<MealType, Boolean> map = new EnumMap<>(MealType.class);
        for (MealAttendance a : attendanceRepository.findByUserAndAttendanceDate(student, date)) {
            map.put(a.getMealType(), a.isAttending());
        }
        return map;
    }

    public List<MealAttendance> getStudentAttendanceHistory(User student) {
        return attendanceRepository.findByUserOrderByAttendanceDateDescMealTypeAsc(student);
    }

    public Map<MealType, Long> getDailyMealCounts(LocalDate date) {
        Map<MealType, Long> counts = new EnumMap<>(MealType.class);
        for (MealType mt : MealType.values()) {
            counts.put(mt, attendanceRepository.countByAttendanceDateAndMealTypeAndAttendingTrue(date, mt));
        }
        return counts;
    }

    public List<MealAttendance> getAttendanceRecords(LocalDate date, MealType mealType) {
        return attendanceRepository.findByDateAndMealWithUser(date, mealType);
    }

    public Map<String, Object> getWeeklyAttendanceChartData(LocalDate endDate) {
        LocalDate startDate = endDate.minusDays(6);
        List<Object[]> raw = attendanceRepository.countDailyAttendingBetween(startDate, endDate);

        Map<LocalDate, Map<MealType, Long>> grid = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = startDate.plusDays(i);
            Map<MealType, Long> m = new EnumMap<>(MealType.class);
            for (MealType mt : MealType.values()) {
                m.put(mt, 0L);
            }
            grid.put(d, m);
        }
        for (Object[] row : raw) {
            LocalDate d = (LocalDate) row[0];
            MealType mt = (MealType) row[1];
            Long count = (Long) row[2];
            if (grid.containsKey(d)) {
                grid.get(d).put(mt, count);
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEE dd");
        List<String> labels = new ArrayList<>();
        List<Long> breakfast = new ArrayList<>();
        List<Long> lunch = new ArrayList<>();
        List<Long> dinner = new ArrayList<>();

        for (Map.Entry<LocalDate, Map<MealType, Long>> entry : grid.entrySet()) {
            labels.add(entry.getKey().format(fmt));
            breakfast.add(entry.getValue().get(MealType.BREAKFAST));
            lunch.add(entry.getValue().get(MealType.LUNCH));
            dinner.add(entry.getValue().get(MealType.DINNER));
        }

        Map<String, Object> chart = new LinkedHashMap<>();
        chart.put("labels", labels);
        chart.put("breakfast", breakfast);
        chart.put("lunch", lunch);
        chart.put("dinner", dinner);
        return chart;
    }
}
