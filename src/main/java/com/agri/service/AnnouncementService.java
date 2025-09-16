package com.agri.service;

import com.agri.model.Announcement;
import com.agri.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {
    private final AnnouncementRepository announcementRepository;

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }

    public Announcement save(Announcement announcement) {
        return announcementRepository.save(announcement);
    }

    public void deleteById(Long id) {
    announcementRepository.deleteById(id);
    }

    public Announcement findById(Long id) {
    return announcementRepository.findById(id).orElseThrow();
    }

}
