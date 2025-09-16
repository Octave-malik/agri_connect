package com.agri.service;

import com.agri.dto.EquipmentSeasonDTO;
import com.agri.dto.SeasonalStatsDTO;
import com.agri.model.EquipmentRequest;
import com.agri.model.Season;
import com.agri.model.User;
import com.agri.repository.EquipmentRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EquipmentRequestService {

    private final EquipmentRequestRepository equipmentRequestRepository;

    @Autowired
    private SeasonService seasonService;

    public EquipmentRequest saveRequest(EquipmentRequest request) {
        return equipmentRequestRepository.save(request);
    }

    public List<EquipmentRequest> getAllRequests() {
        return equipmentRequestRepository.findAll();
    }

    public List<EquipmentRequest> getRequestsByUser(User user) {
        return equipmentRequestRepository.findByFarmer(user);
    }

    public EquipmentRequest getById(Long id) {
        return equipmentRequestRepository.findById(id).orElse(null);
    }

    public Map<String, Long> getEquipmentUsageSummary() {
        return equipmentRequestRepository.findAll().stream()
                .filter(req -> Boolean.TRUE.equals(req.getApproved()))
                .collect(Collectors.groupingBy(
                        req -> req.getEquipment().getName(),
                        Collectors.counting()
                ));
    }

    public Map<String, Long> getOfficerApprovalStats() {
        return equipmentRequestRepository.findAll().stream()
                .filter(req -> req.getApprovedBy() != null)
                .collect(Collectors.groupingBy(
                        req -> req.getApprovedBy().getUsername(),
                        Collectors.counting()
                ));
    }

    public List<SeasonalStatsDTO> getRequestStatsBySeason() {
        List<EquipmentRequest> all = equipmentRequestRepository.findAll();
        Map<Season.SeasonName, SeasonalStatsDTO> grouped = new HashMap<>();

        for (EquipmentRequest req : all) {
            Season.SeasonName season = seasonService.resolveSeason(req.getRequestedAt());
            if (season == null) continue;

            grouped.putIfAbsent(season, new SeasonalStatsDTO(season.name()));
            SeasonalStatsDTO stats = grouped.get(season);
            stats.incrementTotal();

            if (Boolean.TRUE.equals(req.getApproved())) {
                stats.incrementApproved();
            } else if (Boolean.FALSE.equals(req.getApproved())) {
                stats.incrementRejected();
            } else {
                stats.incrementPending();
            }
        }

        return new ArrayList<>(grouped.values());
    }

    public List<EquipmentSeasonDTO> getEquipmentBreakdownBySeason() {
        List<EquipmentRequest> all = equipmentRequestRepository.findAll();
        Map<String, EquipmentSeasonDTO> map = new HashMap<>();

        for (EquipmentRequest req : all) {
            String name = req.getEquipment().getName();
            Season.SeasonName season = seasonService.resolveSeason(req.getRequestedAt());
            if (name == null || season == null) continue;

            map.putIfAbsent(name, new EquipmentSeasonDTO(name));
            EquipmentSeasonDTO dto = map.get(name);

            switch (season) {
                case LONG_RAINS -> dto.incrementLongRains();
                case SHORT_RAINS -> dto.incrementShortRains();
                case DRY_SEASON -> dto.incrementDrySeason();
                default -> {} // Ignore OFF_SEASON and unknowns
            }
        }

        return new ArrayList<>(map.values());
    }

    /**
     * Get all requests processed (approved/rejected) by a specific officer
     * 
     * @param officerId The officer ID to filter by
     * @return List of equipment requests processed by the officer
     */
    public List<EquipmentRequest> getRequestsByOfficer(Long officerId) {
        return equipmentRequestRepository.findByApprovedByIdOrderByRequestedAtDesc(officerId);
    }

    /**
     * Get recent activities for a specific officer (last N actions)
     * 
     * @param officerId The officer ID
     * @param limit Maximum number of activities to return
     * @return List of recent activities by the officer
     */
    public List<EquipmentRequest> getRecentActivitiesByOfficer(Long officerId, int limit) {
        List<EquipmentRequest> requests = equipmentRequestRepository.findByApprovedByIdOrderByRequestedAtDesc(officerId);
        return requests.subList(0, Math.min(limit, requests.size()));
    }

    /**
     * Get officer-specific statistics
     * 
     * @param officerId The officer ID
     * @return Map containing officer statistics
     */
    public Map<String, Long> getOfficerStats(Long officerId) {
        List<EquipmentRequest> officerRequests = getRequestsByOfficer(officerId);
        
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalProcessed", (long) officerRequests.size());
        stats.put("totalApproved", officerRequests.stream()
                .filter(req -> Boolean.TRUE.equals(req.getApproved()))
                .count());
        stats.put("totalRejected", officerRequests.stream()
                .filter(req -> Boolean.FALSE.equals(req.getApproved()))
                .count());
        stats.put("todayProcessed", officerRequests.stream()
                .filter(req -> req.getRequestedAt().equals(LocalDate.now()))
                .count());
        stats.put("todayApproved", officerRequests.stream()
                .filter(req -> Boolean.TRUE.equals(req.getApproved()) &&
                            req.getRequestedAt().equals(LocalDate.now()))
                .count());
        
        return stats;
    }
}