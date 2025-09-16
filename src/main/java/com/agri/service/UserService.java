package com.agri.service;

import com.agri.dto.FarmerStats;
import com.agri.model.User;
import com.agri.model.EquipmentRequest;
import com.agri.model.Feedback;
import com.agri.repository.UserRepository;
import com.agri.repository.EquipmentRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final EquipmentRequestRepository equipmentRequestRepository;

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User save(User user) {
        return userRepository.save(user);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    // REPORT: Count of farmers who submitted equipment requests
    public long countFarmersWithRequests(List<EquipmentRequest> allRequests) {
        return allRequests.stream()
            .map(req -> req.getFarmer().getId())
            .distinct()
            .count();
    }

    // REPORT: Count of farmers who submitted feedback
    public long countFarmersWithFeedback(List<Feedback> feedbackList) {
        return feedbackList.stream()
            .map(fb -> fb.getFarmer().getId())
            .distinct()
            .count();
    }

    // NEW: Get detailed farmer participation stats for reports
    public Map<User, FarmerStats> getFarmerParticipationStats() {
        List<User> farmers = getUsersByRole(User.Role.FARMER);
        Map<User, FarmerStats> statsMap = new HashMap<>();

        for (User farmer : farmers) {
            List<EquipmentRequest> requests = equipmentRequestRepository.findByFarmer(farmer);

            long total = requests.size();
            long approved = requests.stream().filter(r -> Boolean.TRUE.equals(r.getApproved())).count();
            long rejected = requests.stream().filter(r -> Boolean.FALSE.equals(r.getApproved())).count();

            statsMap.put(farmer, new FarmerStats(total, approved, rejected));
        }
        return statsMap;
    }

    public Map<String, Long> getUserRoleCounts() {
    Map<String, Long> counts = new HashMap<>();
    counts.put("Farmers", (long) getUsersByRole(User.Role.FARMER).size());
    counts.put("Officers", (long) getUsersByRole(User.Role.OFFICER).size());
    counts.put("Admins", (long) getUsersByRole(User.Role.ADMIN).size());
    return counts;
}

}
