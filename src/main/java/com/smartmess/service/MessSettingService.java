package com.smartmess.service;

import com.smartmess.entity.MealType;
import com.smartmess.entity.MessSetting;
import com.smartmess.repository.MessSettingRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class MessSettingService {

    public static final String KEY_MESS_NAME = "mess.name";
    public static final String KEY_CUTOFF_BREAKFAST = "attendance.cutoff.BREAKFAST";
    public static final String KEY_CUTOFF_LUNCH = "attendance.cutoff.LUNCH";
    public static final String KEY_CUTOFF_DINNER = "attendance.cutoff.DINNER";
    public static final String KEY_TIMING_BREAKFAST = "meal.timing.BREAKFAST";
    public static final String KEY_TIMING_LUNCH = "meal.timing.LUNCH";
    public static final String KEY_TIMING_DINNER = "meal.timing.DINNER";

    private final MessSettingRepository settingRepository;

    @Value("${smartmess.attendance.cutoff.breakfast:07:00}")
    private String defaultBreakfastCutoff;

    @Value("${smartmess.attendance.cutoff.lunch:11:00}")
    private String defaultLunchCutoff;

    @Value("${smartmess.attendance.cutoff.dinner:18:30}")
    private String defaultDinnerCutoff;

    public MessSettingService(MessSettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    public String getSetting(String key, String fallback) {
        return settingRepository.findBySettingKey(key)
                .map(MessSetting::getSettingValue)
                .orElse(fallback);
    }

    public Map<String, String> getAllSettingsMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put(KEY_MESS_NAME, getSetting(KEY_MESS_NAME, "AU MESS MATE — Andhra University Engineering Hostels"));
        map.put(KEY_CUTOFF_BREAKFAST, getSetting(KEY_CUTOFF_BREAKFAST, defaultBreakfastCutoff));
        map.put(KEY_CUTOFF_LUNCH, getSetting(KEY_CUTOFF_LUNCH, defaultLunchCutoff));
        map.put(KEY_CUTOFF_DINNER, getSetting(KEY_CUTOFF_DINNER, defaultDinnerCutoff));
        map.put(KEY_TIMING_BREAKFAST, getSetting(KEY_TIMING_BREAKFAST, MealType.BREAKFAST.getDefaultTiming()));
        map.put(KEY_TIMING_LUNCH, getSetting(KEY_TIMING_LUNCH, MealType.LUNCH.getDefaultTiming()));
        map.put(KEY_TIMING_DINNER, getSetting(KEY_TIMING_DINNER, MealType.DINNER.getDefaultTiming()));
        return map;
    }

    @Transactional
    public void updateSettings(Map<String, String> values) {
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (entry.getValue() == null || entry.getValue().isBlank()) {
                continue;
            }
            MessSetting setting = settingRepository.findBySettingKey(entry.getKey())
                    .orElseGet(() -> new MessSetting(entry.getKey(), entry.getValue().trim(), entry.getKey()));
            setting.setSettingValue(entry.getValue().trim());
            settingRepository.save(setting);
        }
    }

    public LocalTime getCutoffTime(MealType mealType) {
        String key = switch (mealType) {
            case BREAKFAST -> KEY_CUTOFF_BREAKFAST;
            case LUNCH -> KEY_CUTOFF_LUNCH;
            case DINNER -> KEY_CUTOFF_DINNER;
        };
        String fallback = switch (mealType) {
            case BREAKFAST -> defaultBreakfastCutoff;
            case LUNCH -> defaultLunchCutoff;
            case DINNER -> defaultDinnerCutoff;
        };
        String value = getSetting(key, fallback);
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException e) {
            return LocalTime.parse(fallback);
        }
    }

    public String getMealTiming(MealType mealType) {
        String key = switch (mealType) {
            case BREAKFAST -> KEY_TIMING_BREAKFAST;
            case LUNCH -> KEY_TIMING_LUNCH;
            case DINNER -> KEY_TIMING_DINNER;
        };
        return getSetting(key, mealType.getDefaultTiming());
    }

    public boolean isAttendanceOpen(LocalDate date, MealType mealType) {
        LocalDate today = LocalDate.now();
        if (date.isBefore(today)) {
            return false;
        }
        if (date.isAfter(today)) {
            return true;
        }
        return LocalTime.now().isBefore(getCutoffTime(mealType));
    }
}
