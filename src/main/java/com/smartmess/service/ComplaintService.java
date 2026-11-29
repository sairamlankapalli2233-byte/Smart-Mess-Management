package com.smartmess.service;

import com.smartmess.dto.ComplaintFormDto;
import com.smartmess.entity.Complaint;
import com.smartmess.entity.ComplaintCategory;
import com.smartmess.entity.ComplaintStatus;
import com.smartmess.entity.User;
import com.smartmess.exception.ResourceNotFoundException;
import com.smartmess.repository.ComplaintRepository;
import com.smartmess.util.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final FileStorageService fileStorageService;

    public ComplaintService(ComplaintRepository complaintRepository, FileStorageService fileStorageService) {
        this.complaintRepository = complaintRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Complaint submitComplaint(User student, ComplaintFormDto dto, MultipartFile imageFile) {
        Complaint complaint = new Complaint();
        complaint.setUser(student);
        complaint.setTitle(dto.getTitle().trim());
        complaint.setCategory(dto.getCategory());
        complaint.setDescription(dto.getDescription().trim());
        complaint.setComplaintDate(dto.getComplaintDate());
        complaint.setStatus(ComplaintStatus.PENDING);

        if (imageFile != null && !imageFile.isEmpty()) {
            complaint.setImagePath(fileStorageService.storeImage(imageFile, "complaints"));
        }
        return complaintRepository.save(complaint);
    }

    public List<Complaint> getStudentComplaints(User student) {
        return complaintRepository.findByUserOrderByCreatedAtDesc(student);
    }

    public Page<Complaint> searchComplaints(ComplaintStatus status, ComplaintCategory category, String keyword, int page, int size) {
        return complaintRepository.searchComplaints(status, category, keyword, PageRequest.of(page, size));
    }

    public Complaint getComplaintById(Long id) {
        return complaintRepository.findByIdWithUser(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with ID: " + id));
    }

    @Transactional
    public Complaint updateComplaintStatus(Long id, ComplaintStatus status, String adminResponse) {
        Complaint complaint = getComplaintById(id);
        complaint.setStatus(status);
        if (adminResponse != null) {
            complaint.setAdminResponse(adminResponse.trim());
        }
        return complaintRepository.save(complaint);
    }

    public long countAll() {
        return complaintRepository.count();
    }

    public long countByStatus(ComplaintStatus status) {
        return complaintRepository.countByStatus(status);
    }

    public long countStudentPendingComplaints(User student) {
        return complaintRepository.countByUserAndStatus(student, ComplaintStatus.PENDING);
    }

    public Map<String, Long> getComplaintCountsByCategory() {
        Map<String, Long> map = new LinkedHashMap<>();
        for (ComplaintCategory cat : ComplaintCategory.values()) {
            map.put(cat.getDisplayName(), 0L);
        }
        for (Object[] row : complaintRepository.countByCategory()) {
            ComplaintCategory cat = (ComplaintCategory) row[0];
            Long count = (Long) row[1];
            map.put(cat.getDisplayName(), count);
        }
        return map;
    }
}
