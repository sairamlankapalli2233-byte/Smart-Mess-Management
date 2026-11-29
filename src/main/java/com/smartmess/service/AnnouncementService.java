package com.smartmess.service;

import com.smartmess.dto.AnnouncementFormDto;
import com.smartmess.entity.Announcement;
import com.smartmess.entity.AnnouncementPriority;
import com.smartmess.exception.ResourceNotFoundException;
import com.smartmess.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    public List<Announcement> getActiveAnnouncements() {
        return announcementRepository.findActiveAnnouncements(LocalDate.now());
    }

    public List<Announcement> searchAnnouncements(AnnouncementPriority priority, boolean activeOnly, String keyword) {
        return announcementRepository.searchAnnouncements(priority, activeOnly, LocalDate.now(), keyword);
    }

    public Announcement getById(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with ID: " + id));
    }

    @Transactional
    public Announcement saveAnnouncement(AnnouncementFormDto dto) {
        Announcement announcement = dto.getId() != null ? getById(dto.getId()) : new Announcement();
        announcement.setTitle(dto.getTitle().trim());
        announcement.setMessage(dto.getMessage().trim());
        announcement.setPriority(dto.getPriority());
        announcement.setExpiryDate(dto.getExpiryDate());
        return announcementRepository.save(announcement);
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        announcementRepository.delete(getById(id));
    }
}
