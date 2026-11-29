package com.smartmess.service;

import com.smartmess.dto.MenuFormDto;
import com.smartmess.entity.MealType;
import com.smartmess.entity.Menu;
import com.smartmess.exception.BusinessValidationException;
import com.smartmess.exception.ResourceNotFoundException;
import com.smartmess.repository.MenuRepository;
import com.smartmess.util.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class MenuService {

    private final MenuRepository menuRepository;
    private final FileStorageService fileStorageService;

    public MenuService(MenuRepository menuRepository, FileStorageService fileStorageService) {
        this.menuRepository = menuRepository;
        this.fileStorageService = fileStorageService;
    }

    public Map<MealType, Menu> getMenusByDateAsMap(LocalDate date) {
        List<Menu> menus = menuRepository.findByMenuDateOrderByMealTypeAsc(date);
        Map<MealType, Menu> map = new EnumMap<>(MealType.class);
        for (Menu m : menus) {
            map.put(m.getMealType(), m);
        }
        return map;
    }

    public List<Menu> getMenusForDate(LocalDate date) {
        return menuRepository.findByMenuDateOrderByMealTypeAsc(date);
    }

    public List<Menu> getSpecialMenusForDate(LocalDate date) {
        return menuRepository.findByMenuDateAndSpecialMenuTrue(date);
    }

    public Map<LocalDate, Map<MealType, Menu>> getWeeklyMenus(LocalDate referenceDate) {
        LocalDate monday = referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);
        List<Menu> menus = menuRepository.findByMenuDateBetweenOrderByMenuDateAscMealTypeAsc(monday, sunday);

        Map<LocalDate, Map<MealType, Menu>> weekMap = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            weekMap.put(monday.plusDays(i), new EnumMap<>(MealType.class));
        }
        for (Menu m : menus) {
            weekMap.computeIfAbsent(m.getMenuDate(), k -> new EnumMap<>(MealType.class))
                    .put(m.getMealType(), m);
        }
        return weekMap;
    }

    public Page<Menu> searchMenus(String keyword, MealType mealType, LocalDate date, int page, int size) {
        return menuRepository.searchMenus(keyword, mealType, date, PageRequest.of(page, size));
    }

    public Menu getMenuById(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu not found with ID: " + id));
    }

    @Transactional
    public Menu saveOrUpdateMenu(MenuFormDto dto, MultipartFile imageFile) {
        Menu menu;
        if (dto.getId() != null) {
            menu = getMenuById(dto.getId());
        } else {
            Optional<Menu> existing = menuRepository.findByMenuDateAndMealType(dto.getMenuDate(), dto.getMealType());
            if (existing.isPresent()) {
                throw new BusinessValidationException("A menu already exists for " + dto.getMenuDate() + " (" + dto.getMealType().getDisplayName() + "). Edit the existing entry instead.");
            }
            menu = new Menu();
        }

        menu.setMenuDate(dto.getMenuDate());
        menu.setMealType(dto.getMealType());
        menu.setFoodItems(dto.getFoodItems().trim());
        menu.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : null);
        menu.setTiming(dto.getTiming() != null && !dto.getTiming().isBlank()
                ? dto.getTiming().trim()
                : dto.getMealType().getDefaultTiming());
        menu.setSpecialMenu(dto.isSpecialMenu());
        menu.setSpecialNote(dto.getSpecialNote() != null ? dto.getSpecialNote().trim() : null);

        if (imageFile != null && !imageFile.isEmpty()) {
            menu.setImageUrl(fileStorageService.storeImage(imageFile, "menus"));
        } else if (dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) {
            menu.setImageUrl(dto.getImageUrl().trim());
        } else if (menu.getId() == null) {
            menu.setImageUrl(dto.getMealType().getDefaultImageUrl());
        }

        return menuRepository.save(menu);
    }

    @Transactional
    public void deleteMenu(Long id) {
        Menu menu = getMenuById(id);
        menuRepository.delete(menu);
    }
}
