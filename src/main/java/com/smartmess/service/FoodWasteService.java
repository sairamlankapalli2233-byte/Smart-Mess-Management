package com.smartmess.service;

import com.smartmess.dto.FoodWasteFormDto;
import com.smartmess.entity.FoodWaste;
import com.smartmess.entity.MealType;
import com.smartmess.exception.ResourceNotFoundException;
import com.smartmess.repository.FoodWasteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class FoodWasteService {

    private final FoodWasteRepository wasteRepository;

    public FoodWasteService(FoodWasteRepository wasteRepository) {
        this.wasteRepository = wasteRepository;
    }

    @Transactional
    public FoodWaste saveWasteRecord(FoodWasteFormDto dto) {
        FoodWaste waste = dto.getId() != null ? getById(dto.getId()) : new FoodWaste();
        waste.setWasteDate(dto.getWasteDate());
        waste.setMealType(dto.getMealType());
        waste.setFoodName(dto.getFoodName().trim());
        waste.setPreparedQuantity(dto.getPreparedQuantity());
        waste.setRemainingQuantity(dto.getRemainingQuantity());
        waste.setWastedQuantity(dto.getWastedQuantity());
        waste.setRemarks(dto.getRemarks() != null ? dto.getRemarks().trim() : null);
        return wasteRepository.save(waste);
    }

    public FoodWaste getById(Long id) {
        return wasteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Food waste record not found with ID: " + id));
    }

    @Transactional
    public void deleteWasteRecord(Long id) {
        wasteRepository.delete(getById(id));
    }

    public Page<FoodWaste> searchWasteRecords(LocalDate date, MealType mealType, String keyword, int page, int size) {
        return wasteRepository.searchWasteRecords(date, mealType, keyword, PageRequest.of(page, size));
    }

    public double getTodayWasteKg() {
        return round2(wasteRepository.sumWastedByDate(LocalDate.now()));
    }

    public double getWeeklyWasteKg() {
        LocalDate end = LocalDate.now();
        return round2(wasteRepository.sumWastedBetween(end.minusDays(6), end));
    }

    public double getMonthlyWasteKg() {
        LocalDate end = LocalDate.now();
        return round2(wasteRepository.sumWastedBetween(end.minusDays(29), end));
    }

    public double getMonthlyPreparedKg() {
        LocalDate end = LocalDate.now();
        return round2(wasteRepository.sumPreparedBetween(end.minusDays(29), end));
    }

    public Map<String, Object> getDailyWasteChartData(int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1L);
        List<Object[]> rows = wasteRepository.findDailyWasteBetween(start, end);

        Map<LocalDate, Double> wastedMap = new LinkedHashMap<>();
        Map<LocalDate, Double> preparedMap = new LinkedHashMap<>();
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            wastedMap.put(d, 0.0);
            preparedMap.put(d, 0.0);
        }
        for (Object[] row : rows) {
            LocalDate d = (LocalDate) row[0];
            wastedMap.put(d, round2((Double) row[1]));
            preparedMap.put(d, round2((Double) row[2]));
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd");
        List<String> labels = new ArrayList<>();
        List<Double> wasted = new ArrayList<>();
        List<Double> prepared = new ArrayList<>();
        for (LocalDate d : wastedMap.keySet()) {
            labels.add(d.format(fmt));
            wasted.add(wastedMap.get(d));
            prepared.add(preparedMap.get(d));
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("labels", labels);
        data.put("wasted", wasted);
        data.put("prepared", prepared);
        return data;
    }

    public Map<String, Double> getWasteByMealType(int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1L);
        Map<String, Double> result = new LinkedHashMap<>();
        for (MealType mt : MealType.values()) {
            result.put(mt.getDisplayName(), 0.0);
        }
        for (Object[] row : wasteRepository.findWasteByMealTypeBetween(start, end)) {
            MealType mt = (MealType) row[0];
            result.put(mt.getDisplayName(), round2((Double) row[1]));
        }
        return result;
    }

    private double round2(Double val) {
        return val != null ? Math.round(val * 100.0) / 100.0 : 0.0;
    }
}
