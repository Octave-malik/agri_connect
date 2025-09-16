package com.agri.controller;

import com.agri.dto.EquipmentSeasonDTO;
import com.agri.dto.FarmerStats;
import com.agri.dto.SeasonalStatsDTO;
import com.agri.model.EquipmentRequest;
import com.agri.model.User;
import com.agri.repository.EquipmentRequestRepository;
import com.agri.repository.UserRepository;
import com.agri.service.EquipmentRequestService;
import com.agri.service.FeedbackService;
import com.agri.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller responsible for handling admin report endpoints.
 * Provides various analytics and reporting functionalities for system administrators.
 * 
 * All endpoints are secured and require ADMIN role access.
 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminReportController {

    private final EquipmentRequestService equipmentRequestService;
    private final FeedbackService feedbackService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final EquipmentRequestRepository equipmentRequestRepository;

    /**
     * Displays seasonal equipment request statistics and breakdown.
     * Shows distribution of requests across different agricultural seasons.
     * 
     * @param model Spring MVC model for passing data to view
     * @return View name for seasonal equipment requests report
     */
    @GetMapping("/reports/equipment-requests")
    public String seasonalReport(Model model) {
        try {
            log.debug("Loading seasonal equipment requests report");
            
            List<SeasonalStatsDTO> seasonalStats = equipmentRequestService.getRequestStatsBySeason();
            List<EquipmentSeasonDTO> equipmentStats = equipmentRequestService.getEquipmentBreakdownBySeason();

            // Calculate seasonal totals with null-safe operations
            int longRains = seasonalStats.stream()
                    .filter(s -> "LONG_RAINS".equals(s.getSeason()))
                    .mapToInt(SeasonalStatsDTO::getTotalCount)
                    .sum();
            
            int shortRains = seasonalStats.stream()
                    .filter(s -> "SHORT_RAINS".equals(s.getSeason()))
                    .mapToInt(SeasonalStatsDTO::getTotalCount)
                    .sum();
            
            int drySeason = seasonalStats.stream()
                    .filter(s -> "DRY_SEASON".equals(s.getSeason()))
                    .mapToInt(SeasonalStatsDTO::getTotalCount)
                    .sum();
            
            int totalRequests = longRains + shortRains + drySeason;

            // Add all required model attributes for the view
            model.addAttribute("seasonalData", seasonalStats);
            model.addAttribute("equipmentBySeasonData", equipmentStats);
            model.addAttribute("longRainsTotal", longRains);
            model.addAttribute("shortRainsTotal", shortRains);
            model.addAttribute("drySeasonTotal", drySeason);
            model.addAttribute("totalRequests", totalRequests);

            log.info("Seasonal report loaded successfully - Total requests: {}", totalRequests);
            return "admin/reports/equipment-requests";
            
        } catch (Exception e) {
            log.error("Error loading equipment requests report: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load equipment request data. Please try again.");
            return "admin/reports/equipment-requests";
        }
    }

    /**
     * Displays feedback status summary and trends.
     * Shows breakdown of approved, rejected, and pending feedback.
     * 
     * @param model Spring MVC model for passing data to view
     * @return View name for feedback report
     */
    @GetMapping("/reports/feedback")
    public String feedbackReport(Model model) {
        try {
            log.debug("Loading feedback report");
            
            Map<String, Long> feedbackSummary = feedbackService.getFeedbackStatusSummary();
            model.addAttribute("feedbackSummary", feedbackSummary);
            
            long totalFeedback = feedbackSummary.values().stream().mapToLong(Long::longValue).sum();
            log.info("Feedback report loaded successfully - Total feedback: {}", totalFeedback);
            
            return "admin/reports/feedback";
            
        } catch (Exception e) {
            log.error("Error loading feedback report: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load feedback data. Please try again.");
            return "admin/reports/feedback";
        }
    }

    /**
     * Displays equipment usage statistics and popularity metrics.
     * Shows which equipment types are most frequently requested.
     * 
     * @param model Spring MVC model for passing data to view
     * @return View name for equipment usage report
     */
    @GetMapping("/reports/equipment-usage")
    public String equipmentUsage(Model model) {
        try {
            log.debug("Loading equipment usage report");
            
            Map<String, Long> equipmentStats = equipmentRequestService.getEquipmentUsageSummary();
            long totalRequests = equipmentRequestService.getAllRequests().size();
            
            model.addAttribute("equipmentStats", equipmentStats);
            model.addAttribute("totalRequests", totalRequests);
            
            log.info("Equipment usage report loaded successfully - {} equipment types tracked", 
                    equipmentStats.size());
            
            return "admin/reports/equipment-usage";
            
        } catch (Exception e) {
            log.error("Error loading equipment usage report: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load equipment usage data. Please try again.");
            return "admin/reports/equipment-usage";
        }
    }
    //users reports
    @GetMapping("/reports/users")
    public String usersReport(Model model) {
        try {
            Map<String, Long> userCounts = userService.getUserRoleCounts();
            model.addAttribute("userCounts", userCounts);
            return "admin/reports/users-report";
        } catch (Exception e) {
            log.error("Error loading user report: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load user report data.");
            return "admin/reports/users-report";
        }
    }


    /**
     * Displays farmer participation metrics and engagement rates.
     * Shows participation rates for both equipment requests and feedback submission.
     * 
     * @param model Spring MVC model for passing data to view
     * @return View name for farmer participation report
     */

    // FIXED: This method now correctly fetches and displays farmer participation data
    @GetMapping("/reports/farmer-participation")
    public String farmerParticipation(Model model) {
        try {
            log.debug("Loading farmer participation report");

            var allRequests = equipmentRequestService.getAllRequests();
            var allFeedback = feedbackService.getAllFeedback();

            long requestFarmers = userService.countFarmersWithRequests(allRequests);
            long feedbackFarmers = userService.countFarmersWithFeedback(allFeedback);
            long totalFarmers = userService.getUsersByRole(User.Role.FARMER).size();

            double requestParticipationRate = totalFarmers > 0 ?
                    (double) requestFarmers / totalFarmers * 100 : 0;
            double feedbackParticipationRate = totalFarmers > 0 ?
                    (double) feedbackFarmers / totalFarmers * 100 : 0;

            model.addAttribute("requestFarmers", requestFarmers);
            model.addAttribute("feedbackFarmers", feedbackFarmers);
            model.addAttribute("totalFarmers", totalFarmers);
            model.addAttribute("requestParticipationRate", String.format("%.1f", requestParticipationRate));
            model.addAttribute("feedbackParticipationRate", String.format("%.1f", feedbackParticipationRate));

            // Get actual participation stats per farmer
            Map<User, FarmerStats> farmerParticipationStats = userService.getFarmerParticipationStats();

            // Precompute values for chart to avoid Thymeleaf stream issues
            List<String> farmerLabels = farmerParticipationStats.keySet().stream()
                    .map(f -> f.getFirstName() + " " + f.getLastName())
                    .toList();

            List<Long> farmerRequestCounts = farmerParticipationStats.values().stream()
                    .map(s -> s.getTotalRequests() != null ? s.getTotalRequests() : 0L)
                    .toList();

            List<Long> farmerApprovalCounts = farmerParticipationStats.values().stream()
                    .map(s -> s.getApproved() != null ? s.getApproved() : 0L)
                    .toList();

            model.addAttribute("farmerParticipationStats", farmerParticipationStats);
            model.addAttribute("farmerLabels", farmerLabels);
            model.addAttribute("farmerRequestCounts", farmerRequestCounts);
            model.addAttribute("farmerApprovalCounts", farmerApprovalCounts);

            log.info("Farmer participation report loaded successfully");
            return "admin/reports/farmer-participation";

        } catch (Exception e) {
            log.error("Error loading farmer participation report: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load farmer participation data. Please try again.");
            return "admin/reports/farmer-participation";
        }
    }

    /**
     * FIXED: Displays officer activity and approval statistics.
     * Shows workload distribution and performance metrics for government officers.
     * 
     * @param model Spring MVC model for passing data to view
     * @return View name for officer activity report
     */

    // FIXED: This method now correctly fetches and displays officer activity data
    @GetMapping("/reports/officer-activity")
    public String officerActivity(Model model) {
        try {
            log.debug("Loading officer activity report");

            List<User> officers = userRepository.findByRole(User.Role.OFFICER);
            Map<User, Long> officerApprovalStats = new LinkedHashMap<>();

            // Store User object as key so template can access firstName & lastName
            for (User officer : officers) {
                Long approvalCount = equipmentRequestRepository.countByApprovedById(officer.getId());
                officerApprovalStats.put(officer, approvalCount != null ? approvalCount : 0L);

                log.debug("Officer {} {} has {} approvals",
                        officer.getFirstName(), officer.getLastName(), approvalCount);
            }

            model.addAttribute("officerApprovalStats", officerApprovalStats);

            long totalApprovals = officerApprovalStats.values().stream()
                    .mapToLong(Long::longValue)
                    .sum();

            log.info("Officer activity report loaded successfully - {} officers, {} total approvals",
                    officers.size(), totalApprovals);

            return "admin/reports/officer-activity";

        } catch (Exception e) {
            log.error("Error loading officer activity report: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load officer activity data. Please contact support.");
            return "admin/reports/officer-activity";
        }
    }



    /**
     * Displays comprehensive system performance metrics.
     * Shows approval rates, request status breakdown, and overall system health.
     * 
     * @param model Spring MVC model for passing data to view
     * @return View name for system performance report
     */
    @GetMapping("/reports/system-performance")
    public String systemPerformance(Model model) {
        try {
            log.debug("Loading system performance report");
            
            var allRequests = equipmentRequestService.getAllRequests();
            var allFeedback = feedbackService.getAllFeedback();

            // Calculate request statistics
            long totalRequests = allRequests.size();
            long approvedRequests = allRequests.stream()
                .filter(req -> Boolean.TRUE.equals(req.getApproved()))
                .count();
            long rejectedRequests = allRequests.stream()
                .filter(req -> Boolean.FALSE.equals(req.getApproved()))
                .count();
            long pendingRequests = allRequests.stream()
                .filter(req -> req.getApproved() == null)
                .count();

            // Calculate approval rate with division by zero protection
            double approvalRate = totalRequests > 0 ? 
                (double) approvedRequests / totalRequests * 100 : 0;

            model.addAttribute("totalRequests", totalRequests);
            model.addAttribute("approvedRequests", approvedRequests);
            model.addAttribute("rejectedRequests", rejectedRequests);
            model.addAttribute("pendingRequests", pendingRequests);
            model.addAttribute("approvalRate", approvalRate); // <-- Pass as double
            model.addAttribute("totalFeedback", allFeedback.size());

            log.info("System performance report loaded - Approval rate: {}%, Pending requests: {}", 
                    String.format("%.1f", approvalRate), pendingRequests);
            
            return "admin/reports/system-performance";
            
        } catch (Exception e) {
            log.error("Error loading system performance report: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load system performance data. Please try again.");
            return "admin/reports/system-performance";
        }
    }
}