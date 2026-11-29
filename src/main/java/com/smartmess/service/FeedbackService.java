package com.smartmess.service;

import com.smartmess.dto.FeedbackFormDto;
import com.smartmess.entity.Feedback;
import com.smartmess.entity.MealType;
import com.smartmess.entity.User;
import com.smartmess.repository.FeedbackRepository;
import com.smartmess.repository.MenuRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final MenuRepository menuRepository;

    public FeedbackService(FeedbackRepository feedbackRepository, MenuRepository menuRepository) {
        this.feedbackRepository = feedbackRepository;
        this.menuRepository = menuRepository;
    }

    @Transactional
    public Feedback submitFeedback(User student, FeedbackFormDto dto) {
        Feedback feedback = new Feedback();
        feedback.setUser(student);
        feedback.setMealType(dto.getMealType());
        feedback.setFeedbackDate(dto.getFeedbackDate());
        feedback.setTasteRating(dto.getTasteRating());
        feedback.setQualityRating(dto.getQualityRating());
        feedback.setQuantityRating(dto.getQuantityRating());
        feedback.setCleanlinessRating(dto.getCleanlinessRating());
        double computedOverall = Math.round(((dto.getTasteRating() + dto.getQualityRating()
                + dto.getQuantityRating() + dto.getCleanlinessRating()) / 4.0) * 10.0) / 10.0;
        feedback.setOverallRating(dto.getOverallRating() > 0 ? dto.getOverallRating() : computedOverall);
        feedback.setComments(dto.getComments() != null ? dto.getComments().trim() : null);

        menuRepository.findByMenuDateAndMealType(dto.getFeedbackDate(), dto.getMealType())
                .ifPresent(feedback::setMenu);

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getStudentFeedbacks(User student) {
        return feedbackRepository.findByUserWithDetails(student);
    }

    public Page<Feedback> searchFeedbacks(LocalDate date, MealType mealType, String keyword, int page, int size) {
        return feedbackRepository.searchFeedbacks(date, mealType, keyword, PageRequest.of(page, size));
    }

    public List<Feedback> getRecentFeedbacks(int limit) {
        return feedbackRepository.findTopRecent(PageRequest.of(0, limit));
    }

    public double getAverageOverallRating() {
        Double avg = feedbackRepository.findAverageOverallRating();
        return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
    }

    public Map<String, Double> getCategoryAverages() {
        Map<String, Double> map = new LinkedHashMap<>();
        map.put("Taste", round1(feedbackRepository.findAverageTasteRating()));
        map.put("Quality", round1(feedbackRepository.findAverageQualityRating()));
        map.put("Quantity", round1(feedbackRepository.findAverageQuantityRating()));
        map.put("Cleanliness", round1(feedbackRepository.findAverageCleanlinessRating()));
        return map;
    }

    public Map<String, Double> getAverageRatingByMealType() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (MealType mt : MealType.values()) {
            map.put(mt.getDisplayName(), 0.0);
        }
        for (Object[] row : feedbackRepository.findAverageRatingByMealType()) {
            MealType mt = (MealType) row[0];
            Double avg = (Double) row[1];
            map.put(mt.getDisplayName(), round1(avg));
        }
        return map;
    }

    public Optional<Map<String, Object>> getMostLikedMenu() {
        List<Object[]> list = feedbackRepository.findMenuRatingsOrderedDesc();
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(toMenuRatingSummary(list.get(0)));
    }

    public Optional<Map<String, Object>> getLeastRatedMenu() {
        List<Object[]> list = feedbackRepository.findMenuRatingsOrderedDesc();
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(toMenuRatingSummary(list.get(list.size() - 1)));
    }

    private Map<String, Object> toMenuRatingSummary(Object[] row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("foodItems", row[0]);
        m.put("mealType", ((MealType) row[1]).getDisplayName());
        m.put("menuDate", row[2]);
        m.put("avgRating", round1((Double) row[3]));
        m.put("reviewCount", row[4]);
        return m;
    }

    private double round1(Double val) {
        return val != null ? Math.round(val * 10.0) / 10.0 : 0.0;
    }
}
