package com.agri.controller;

import com.agri.model.*;
import com.agri.service.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller handling farmer-specific operations and dashboard views.
 * Provides functionality for equipment requests, feedback submission, and dashboard analytics.
 */
@Controller
@RequestMapping("/farmer")
@RequiredArgsConstructor
@Slf4j
public class FarmerController {

    private final EquipmentService equipmentService;
    private final EquipmentRequestService equipmentRequestService;
    private final AnnouncementService announcementService;
    private final FeedbackService feedbackService;
    private final SeasonService seasonService;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;


    /**
     * Enhanced farmer dashboard with comprehensive statistics and recent activity
     * 
     * @param model Spring MVC model for data binding
     * @param session HTTP session to get current user
     * @return farmer dashboard view
     */
    @GetMapping({"/dashboard", "/home"})
    public String dashboard(Model model, HttpSession session) {
        try {
            // Get current farmer from session or security context
            User currentFarmer = getCurrentFarmer(session);
            if (currentFarmer == null) {
                log.warn("No farmer found in session, redirecting to login");
                return "redirect:/login";
            }

            // Get farmer's request statistics
            List<EquipmentRequest> farmerRequests = equipmentRequestService.getRequestsByUser(currentFarmer);
            Map<String, Long> requestStats = calculateRequestStats(farmerRequests);
            
            // Determine current season based on current date
            Season currentSeason = determineCurrentSeason();
            String currentSeasonName = currentSeason != null ? formatSeasonName(currentSeason.getName()) : "Unknown Season";
            
            // Get recent announcements (last 3)
            List<Announcement> recentAnnouncements = announcementService.getAllAnnouncements()
                    .stream()
                    .filter(a -> "ALL".equals(a.getVisibleTo()) || "FARMER".equals(a.getVisibleTo()))
                    .sorted((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt()))
                    .limit(3)
                    .collect(Collectors.toList());
            
            // Get farmer's recent activity (last 5 requests)
            List<Map<String, Object>> recentActivity = getRecentActivity(farmerRequests, 5);
            
            // Check if farmer can make new requests (based on current season and pending requests)
            boolean canMakeNewRequest = canFarmerMakeNewRequest(farmerRequests, currentSeason);
            
            // Ensure farmer name is properly displayed
            String farmerDisplayName = (currentFarmer.getFirstName() != null ? currentFarmer.getFirstName() : "") + 
                                     " " + (currentFarmer.getLastName() != null ? currentFarmer.getLastName() : "");
            farmerDisplayName = farmerDisplayName.trim();
            if (farmerDisplayName.isEmpty()) {
                farmerDisplayName = currentFarmer.getUsername() != null ? currentFarmer.getUsername() : "Farmer";
            }
            
            // Ensure ward is properly displayed
            String farmerWard = currentFarmer.getWard() != null && !currentFarmer.getWard().trim().isEmpty() 
                              ? currentFarmer.getWard() 
                              : "Not specified";
            
            // Add model attributes for dashboard display
            model.addAttribute("farmerName", farmerDisplayName);
            model.addAttribute("farmerWard", farmerWard);
            model.addAttribute("currentSeason", currentSeasonName);
            model.addAttribute("totalRequests", requestStats.get("total"));
            model.addAttribute("pendingRequests", requestStats.get("pending"));
            model.addAttribute("approvedRequests", requestStats.get("approved"));
            model.addAttribute("rejectedRequests", requestStats.get("rejected"));
            model.addAttribute("canMakeNewRequest", canMakeNewRequest);
            model.addAttribute("recentAnnouncements", recentAnnouncements);
            model.addAttribute("recentActivity", recentActivity);
            
            log.info("Farmer dashboard loaded successfully for user: {} (Ward: {})", 
                    currentFarmer.getUsername(), farmerWard);
            return "farmer/farmer_home";
            
        } catch (Exception e) {
            log.error("Error loading farmer dashboard: {}", e.getMessage(), e);
            
            // Set default values to prevent template errors
            model.addAttribute("farmerName", "Farmer");
            model.addAttribute("farmerWard", "Not specified");
            model.addAttribute("currentSeason", "Unknown Season");
            model.addAttribute("totalRequests", 0L);
            model.addAttribute("pendingRequests", 0L);
            model.addAttribute("approvedRequests", 0L);
            model.addAttribute("rejectedRequests", 0L);
            model.addAttribute("canMakeNewRequest", false);
            model.addAttribute("recentAnnouncements", new ArrayList<>());
            model.addAttribute("recentActivity", new ArrayList<>());
            model.addAttribute("error", "Failed to load dashboard data. Please try again.");
            
            return "farmer/farmer_home";
        }
    }

    /**
     * Display available equipment catalog
     */
    @GetMapping("/equipment")
    public String viewEquipment(Model model, HttpSession session) {
        try {
            User currentFarmer = getCurrentFarmer(session);
            if (currentFarmer == null) {
                return "redirect:/login";
            }

            List<Equipment> equipmentList = equipmentService.getAllEquipment();
            Season currentSeason = determineCurrentSeason();
            
            model.addAttribute("equipmentList", equipmentList);
            model.addAttribute("currentSeason", currentSeason);
            model.addAttribute("farmerName", getFarmerDisplayName(currentFarmer));
            
            log.info("Equipment catalog loaded for farmer: {}", currentFarmer.getUsername());
            return "farmer/equipment";
            
        } catch (Exception e) {
            log.error("Error loading equipment catalog: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load equipment data");
            return "farmer/equipment";
        }
    }

    /**
     * Show equipment request form
     */
    @GetMapping("/request")
    public String requestForm(Model model, HttpSession session) {
        try {
            User currentFarmer = getCurrentFarmer(session);
            if (currentFarmer == null) {
                return "redirect:/login";
            }

            // Check if farmer can make requests in current season
            Season currentSeason = determineCurrentSeason();
            List<EquipmentRequest> farmerRequests = equipmentRequestService.getRequestsByUser(currentFarmer);
            boolean canMakeRequest = canFarmerMakeNewRequest(farmerRequests, currentSeason);
            
            if (!canMakeRequest) {
                model.addAttribute("error", "Cannot make new requests at this time. Please check your pending requests or current season restrictions.");
            }

            model.addAttribute("request", new EquipmentRequest());
            model.addAttribute("equipmentList", equipmentService.getAllEquipment());
            model.addAttribute("seasons", seasonService.getAllSeasons());
            model.addAttribute("currentSeason", currentSeason);
            model.addAttribute("canMakeRequest", canMakeRequest);
            model.addAttribute("farmerWard", currentFarmer.getWard());
            
            return "farmer/requests";
            
        } catch (Exception e) {
            log.error("Error loading request form: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load request form");
            return "farmer/requests";
        }
    }

    /**
     * Process equipment request submission with enhanced validation
     */
    @PostMapping("/request")
    public String submitRequest(@ModelAttribute EquipmentRequest request, 
                               HttpSession session, 
                               RedirectAttributes redirectAttributes) {
        try {
            User currentFarmer = getCurrentFarmer(session);
            if (currentFarmer == null) {
                return "redirect:/login";
            }

            // Business rule validation
            String validationError = validateEquipmentRequest(request, currentFarmer);
            if (validationError != null) {
                redirectAttributes.addFlashAttribute("errorMessage", validationError);
                return "redirect:/farmer/request";
            }

            // Set request properties
            request.setFarmer(currentFarmer);
            request.setRequestedAt(LocalDate.now());
            request.setWard(currentFarmer.getWard()); // Auto-populate ward from farmer profile
            
            equipmentRequestService.saveRequest(request);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Equipment request submitted successfully! You can track its status in 'My Requests'.");
            
            log.info("Equipment request submitted by farmer: {} for equipment: {}", 
                    currentFarmer.getUsername(), request.getEquipment().getName());
            
            return "redirect:/farmer/requests";
            
        } catch (Exception e) {
            log.error("Error submitting equipment request: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to submit request. Please try again.");
            return "redirect:/farmer/request";
        }
    }

    /**
     * View farmer's request history with enhanced filtering and status information
     */
    @GetMapping({"/requests", "/my-requests"})
    public String viewMyRequests(Model model, HttpSession session) {
        try {
            User currentFarmer = getCurrentFarmer(session);
            if (currentFarmer == null) {
                return "redirect:/login";
            }

            List<EquipmentRequest> allRequests = equipmentRequestService.getRequestsByUser(currentFarmer);
            
            // Sort by request date (newest first)
            allRequests.sort((r1, r2) -> r2.getRequestedAt().compareTo(r1.getRequestedAt()));
            
            // Categorize requests by status for better display
            Map<String, List<EquipmentRequest>> categorizedRequests = categorizeRequestsByStatus(allRequests);
            Map<String, Long> statusCounts = calculateRequestStats(allRequests);
            
            model.addAttribute("allRequests", allRequests);
            model.addAttribute("pendingRequests", categorizedRequests.get("pending"));
            model.addAttribute("approvedRequests", categorizedRequests.get("approved"));
            model.addAttribute("rejectedRequests", categorizedRequests.get("rejected"));
            model.addAttribute("statusCounts", statusCounts);
            model.addAttribute("farmerName", getFarmerDisplayName(currentFarmer));
            
            log.info("Request history loaded for farmer: {} ({} total requests)", 
                    currentFarmer.getUsername(), allRequests.size());
            
            return "farmer/my-requests";
            
        } catch (Exception e) {
            log.error("Error loading farmer requests: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load request history");
            return "farmer/my-requests";
        }
    }

    /**
     * Show feedback submission form
     */
    @GetMapping("/feedback")
    public String feedbackForm(Model model, HttpSession session) {
        try {
            User currentFarmer = getCurrentFarmer(session);
            if (currentFarmer == null) {
                return "redirect:/login";
            }

            // Get farmer's submitted feedback for reference
            List<Feedback> farmerFeedback = feedbackService.getAllFeedback().stream()
                    .filter(f -> f.getFarmer().getId().equals(currentFarmer.getId()))
                    .sorted((f1, f2) -> f2.getCreatedAt().compareTo(f1.getCreatedAt()))
                    .collect(Collectors.toList());

            model.addAttribute("feedback", new Feedback());
            model.addAttribute("seasons", seasonService.getAllSeasons());
            model.addAttribute("currentSeason", determineCurrentSeason());
            model.addAttribute("farmerFeedback", farmerFeedback);
            model.addAttribute("farmerName", getFarmerDisplayName(currentFarmer));
            
            return "farmer/feedback";
            
        } catch (Exception e) {
            log.error("Error loading feedback form: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load feedback form");
            return "farmer/feedback";
        }
    }

    /**
     * Process feedback submission with validation
     */
    @PostMapping("/feedback")
    public String submitFeedback(@ModelAttribute Feedback feedback, 
                                HttpSession session, 
                                RedirectAttributes redirectAttributes) {
        try {
            User currentFarmer = getCurrentFarmer(session);
            if (currentFarmer == null) {
                return "redirect:/login";
            }

            // Validate feedback content
            if (feedback.getContent() == null || feedback.getContent().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Feedback content cannot be empty");
                return "redirect:/farmer/feedback";
            }

            // Set feedback properties
            feedback.setFarmer(currentFarmer);
            feedback.setCreatedAt(LocalDateTime.now());
            feedback.setApproved(false); // Default to pending approval
            
            feedbackService.saveFeedback(feedback);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Feedback submitted successfully! It will be reviewed and published once approved.");
            
            log.info("Feedback submitted by farmer: {} for season: {}", 
                    currentFarmer.getUsername(), 
                    feedback.getSeason() != null ? feedback.getSeason().getName() : "Unknown");
            
            return "redirect:/farmer/feedback";
            
        } catch (Exception e) {
            log.error("Error submitting feedback: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to submit feedback. Please try again.");
            return "redirect:/farmer/feedback";
        }
    }

    /**
     * View public announcements relevant to farmers
     */
   @GetMapping("/announcements")
    public String viewAnnouncements(Model model, HttpSession session) {
        try {
            User currentFarmer = getCurrentFarmer(session);
            if (currentFarmer == null) {
                return "redirect:/login";
            }

            // Get ALL announcements first
            List<Announcement> allAnnouncements = announcementService.getAllAnnouncements();
            
            log.info("Total announcements in database: {}", allAnnouncements.size());
            
            // Debug: Log all announcements
            for (Announcement ann : allAnnouncements) {
                log.info("Announcement ID: {}, Title: {}, VisibleTo: {}", 
                        ann.getId(), ann.getTitle(), ann.getVisibleTo());
            }

            // Filter announcements visible to farmers
            // Note: Changed from string comparison to enum comparison
            List<Announcement> announcements = allAnnouncements.stream()
                    .filter(a -> {
                        if (a.getVisibleTo() == null) {
                            log.warn("Announcement {} has null visibleTo field", a.getId());
                            return false;
                        }
                        
                        // Check if announcement is visible to ALL or specifically to FARMER
                        boolean isVisible = a.getVisibleTo() == Announcement.Audience.ALL || 
                                        a.getVisibleTo() == Announcement.Audience.FARMER;
                        
                        log.info("Announcement {}: visibleTo = {}, isVisible = {}", 
                                a.getId(), a.getVisibleTo(), isVisible);
                        
                        return isVisible;
                    })
                    .sorted((a1, a2) -> {
                        // Sort by creation date, newest first
                        if (a1.getCreatedAt() == null && a2.getCreatedAt() == null) return 0;
                        if (a1.getCreatedAt() == null) return 1;
                        if (a2.getCreatedAt() == null) return -1;
                        return a2.getCreatedAt().compareTo(a1.getCreatedAt());
                    })
                    .collect(Collectors.toList());

            log.info("Filtered announcements for farmer {}: {} out of {} total", 
                    currentFarmer.getUsername(), announcements.size(), allAnnouncements.size());

            model.addAttribute("announcements", announcements);
            model.addAttribute("farmerName", getFarmerDisplayName(currentFarmer));
            
            return "farmer/announcements";
            
        } catch (Exception e) {
            log.error("Error loading announcements for farmer: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load announcements. Please try again.");
            model.addAttribute("announcements", new ArrayList<>());
            model.addAttribute("farmerName", "Farmer");
            return "farmer/announcements";
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Get current farmer from session or security context
     */
    private User getCurrentFarmer(HttpSession session) {
        // Try to get from session first
        User user = (User) session.getAttribute("user");
        if (user != null && user.getRole() == User.Role.FARMER) {
            return user;
        }

        // Fallback to security context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getName() != null) {
            User foundUser = userService.getByEmail(auth.getName());
            if (foundUser != null && foundUser.getRole() == User.Role.FARMER) {
                session.setAttribute("user", foundUser); // Cache in session
                return foundUser;
            }
        }

        return null;
    }

    /**
     * Determine current season based on current date and database seasons
     * DB seasons: LONG_RAINS (3-5), SHORT_RAINS (9-12), DRY_SEASON (6-8), OFF_SEASON (1-2)
     */
    private Season determineCurrentSeason() {
        try {
            int currentMonth = LocalDate.now().getMonthValue();
            List<Season> allSeasons = seasonService.getAllSeasons();
            
            for (Season season : allSeasons) {
                int startMonth = season.getStartDate();
                int endMonth = season.getEndDate();
                
                // Handle season ranges that might cross year boundary
                if (startMonth <= endMonth) {
                    // Normal range (e.g., 3-5, 6-8, 9-12)
                    if (currentMonth >= startMonth && currentMonth <= endMonth) {
                        return season;
                    }
                } else {
                    // Range that crosses year boundary (e.g., 12-2 would be stored as end < start)
                    // But based on your data, all ranges are normal, so this is just safety
                    if (currentMonth >= startMonth || currentMonth <= endMonth) {
                        return season;
                    }
                }
            }
            
            // Fallback: if no season matches, return OFF_SEASON or create a default
            return allSeasons.stream()
                    .filter(s -> s.getName() == Season.SeasonName.OFF_SEASON)
                    .findFirst()
                    .orElse(null);
                    
        } catch (Exception e) {
            log.error("Error determining current season: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Format season name for display
     */
    private String formatSeasonName(Season.SeasonName seasonName) {
        if (seasonName == null) return "Unknown Season";
        
        switch (seasonName) {
            case LONG_RAINS:
                return "Long Rains Season";
            case SHORT_RAINS:
                return "Short Rains Season";
            case DRY_SEASON:
                return "Dry Season";
            case OFF_SEASON:
                return "Off Season";
            default:
                return seasonName.toString().replace("_", " ");
        }
    }

    /**
     * Get farmer display name with proper null handling
     */
    private String getFarmerDisplayName(User farmer) {
        if (farmer == null) return "Farmer";
        
        String displayName = (farmer.getFirstName() != null ? farmer.getFirstName() : "") + 
                           " " + (farmer.getLastName() != null ? farmer.getLastName() : "");
        displayName = displayName.trim();
        
        if (displayName.isEmpty()) {
            return farmer.getUsername() != null ? farmer.getUsername() : "Farmer";
        }
        
        return displayName;
    }

    /**
     * Calculate comprehensive request statistics
     */
    private Map<String, Long> calculateRequestStats(List<EquipmentRequest> requests) {
        Map<String, Long> stats = new HashMap<>();
        
        long total = requests != null ? requests.size() : 0;
        long pending = requests != null ? requests.stream()
                .filter(r -> r.getApproved() == null)
                .count() : 0;
        long approved = requests != null ? requests.stream()
                .filter(r -> Boolean.TRUE.equals(r.getApproved()))
                .count() : 0;
        long rejected = requests != null ? requests.stream()
                .filter(r -> Boolean.FALSE.equals(r.getApproved()))
                .count() : 0;
        
        stats.put("total", total);
        stats.put("pending", pending);
        stats.put("approved", approved);
        stats.put("rejected", rejected);
        
        return stats;
    }

    /**
     * Categorize requests by status for organized display
     */
    private Map<String, List<EquipmentRequest>> categorizeRequestsByStatus(List<EquipmentRequest> requests) {
        Map<String, List<EquipmentRequest>> categorized = new HashMap<>();
        
        if (requests != null) {
            categorized.put("pending", requests.stream()
                    .filter(r -> r.getApproved() == null)
                    .collect(Collectors.toList()));
            categorized.put("approved", requests.stream()
                    .filter(r -> Boolean.TRUE.equals(r.getApproved()))
                    .collect(Collectors.toList()));
            categorized.put("rejected", requests.stream()
                    .filter(r -> Boolean.FALSE.equals(r.getApproved()))
                    .collect(Collectors.toList()));
        } else {
            categorized.put("pending", new ArrayList<>());
            categorized.put("approved", new ArrayList<>());
            categorized.put("rejected", new ArrayList<>());
        }
        
        return categorized;
    }

    /**
     * Generate recent activity timeline for dashboard
     */
    private List<Map<String, Object>> getRecentActivity(List<EquipmentRequest> requests, int limit) {
        if (requests == null || requests.isEmpty()) {
            return new ArrayList<>();
        }
        
        return requests.stream()
                .sorted((r1, r2) -> r2.getRequestedAt().compareTo(r1.getRequestedAt()))
                .limit(limit)
                .map(req -> {
                    Map<String, Object> activity = new HashMap<>();
                    String status = req.getApproved() == null ? "Pending" :
                            Boolean.TRUE.equals(req.getApproved()) ? "Approved" : "Rejected";
                    String statusClass = req.getApproved() == null ? "pending" :
                            Boolean.TRUE.equals(req.getApproved()) ? "approved" : "rejected";
                    
                    activity.put("description", String.format("Requested %s", req.getEquipment().getName()));
                    activity.put("date", req.getRequestedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
                    activity.put("status", status);
                    activity.put("statusClass", statusClass);
                    activity.put("purpose", req.getPurpose());
                    
                    return activity;
                })
                .collect(Collectors.toList());
    }

    /**
     * Business rule: Check if farmer can make new requests
     * - No more than 5 pending requests at a time
     * - Must be in active season
     * - No duplicate equipment requests in same season (for reusable equipment)
     */
    private boolean canFarmerMakeNewRequest(List<EquipmentRequest> farmerRequests, Season currentSeason) {
        try {
            if (farmerRequests == null) {
                return true; // No requests yet, so can make new ones
            }
            
            // Check pending request limit
            long pendingCount = farmerRequests.stream()
                    .filter(r -> r.getApproved() == null)
                    .count();
            
            if (pendingCount >= 5) {
                return false;
            }

            // Check if in active season (implementation depends on business rules)
            // For now, allow requests in all seasons except OFF_SEASON
            if (currentSeason != null && currentSeason.getName() == Season.SeasonName.OFF_SEASON) {
                return false;
            }

            return true;
        } catch (Exception e) {
            log.error("Error checking if farmer can make new request: {}", e.getMessage());
            return false; // Safe default
        }
    }

    /**
     * Validate equipment request against business rules
     */
    private String validateEquipmentRequest(EquipmentRequest request, User farmer) {
        if (request.getEquipment() == null) {
            return "Equipment selection is required";
        }
        
        if (request.getPurpose() == null || request.getPurpose().trim().isEmpty()) {
            return "Purpose description is required";
        }
        
        if (request.getPurpose().length() < 10) {
            return "Purpose description must be at least 10 characters long";
        }

        // Check for duplicate requests in current season for reusable equipment
        if (request.getEquipment().getIsReusable()) {
            List<EquipmentRequest> farmerRequests = equipmentRequestService.getRequestsByUser(farmer);
            boolean hasPendingReusableRequest = farmerRequests.stream()
                    .anyMatch(r -> r.getEquipment().getId().equals(request.getEquipment().getId()) &&
                                  r.getApproved() == null);
            
            if (hasPendingReusableRequest) {
                return "You already have a pending request for this reusable equipment. Please wait for approval.";
            }
        }

        return null; // No validation errors
    }

    @GetMapping("/profile")
public String farmerProfile(Model model, HttpSession session) {
    try {
        User currentFarmer = getCurrentFarmer(session);
        if (currentFarmer == null) {
            log.warn("No farmer found in session, redirecting to login");
            return "redirect:/login";
        }

        // Get farmer's request statistics
        List<EquipmentRequest> farmerRequests = equipmentRequestService.getRequestsByUser(currentFarmer);
        Map<String, Long> requestStats = calculateRequestStats(farmerRequests);
        
        // Get recent activity (last 5 requests)
        List<Map<String, Object>> recentActivity = getRecentActivity(farmerRequests, 5);
        
        // Determine current season
        String currentSeason = getCurrentSeasonName();
        
        // Add model attributes
        model.addAttribute("currentFarmer", currentFarmer);
        model.addAttribute("requestStats", requestStats);
        model.addAttribute("recentActivity", recentActivity);
        model.addAttribute("currentSeason", currentSeason);
        
        log.info("Farmer profile loaded successfully for user: {}", currentFarmer.getUsername());
        return "farmer/profile";
        
    } catch (Exception e) {
        log.error("Error loading farmer profile: {}", e.getMessage(), e);
        model.addAttribute("error", "Failed to load profile data. Please try again.");
        return "farmer/profile";
    }
}

/**
 * Update farmer profile information
 */
@PostMapping("/profile/update")
public String updateProfile(@RequestParam String firstName,
                           @RequestParam String lastName,
                           @RequestParam String email,
                           @RequestParam String phone,
                           @RequestParam(required = false) String ward,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
    try {
        User currentFarmer = getCurrentFarmer(session);
        if (currentFarmer == null) {
            return "redirect:/login";
        }

        // Validate input
        String validationError = validateProfileUpdate(firstName, lastName, email, phone, ward);
        if (validationError != null) {
            redirectAttributes.addFlashAttribute("error", validationError);
            return "redirect:/farmer/profile";
        }

        // Check if email is already taken by another user
        User existingUser = userService.getByEmail(email);
        if (existingUser != null && !existingUser.getId().equals(currentFarmer.getId())) {
            redirectAttributes.addFlashAttribute("error", "Email is already registered to another account");
            return "redirect:/farmer/profile";
        }

        // Update farmer information
        currentFarmer.setFirstName(firstName.trim());
        currentFarmer.setLastName(lastName.trim());
        currentFarmer.setEmail(email.trim().toLowerCase());
        currentFarmer.setPhone(phone.trim());
        currentFarmer.setWard(ward != null ? ward.trim() : null);

        userService.save(currentFarmer);
        
        // Update session
        session.setAttribute("user", currentFarmer);
        
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        log.info("Profile updated for farmer: {}", currentFarmer.getUsername());
        
        return "redirect:/farmer/profile";
        
    } catch (Exception e) {
        log.error("Error updating farmer profile: {}", e.getMessage(), e);
        redirectAttributes.addFlashAttribute("error", "Failed to update profile. Please try again.");
        return "redirect:/farmer/profile";
    }
}

/**
 * Change farmer password
 */
@PostMapping("/profile/change-password")
public String changePassword(@RequestParam String currentPassword,
                            @RequestParam String newPassword,
                            @RequestParam String confirmPassword,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
    try {
        User currentFarmer = getCurrentFarmer(session);
        if (currentFarmer == null) {
            return "redirect:/login";
        }

        // Validate password change request
        String validationError = validatePasswordChange(currentPassword, newPassword, confirmPassword, currentFarmer);
        if (validationError != null) {
            redirectAttributes.addFlashAttribute("error", validationError);
            return "redirect:/farmer/profile";
        }

        // Update password
        currentFarmer.setPassword(passwordEncoder.encode(newPassword));
        userService.save(currentFarmer);
        
        // Update session
        session.setAttribute("user", currentFarmer);
        
        redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
        log.info("Password changed for farmer: {}", currentFarmer.getUsername());
        
        return "redirect:/farmer/profile";
        
    } catch (Exception e) {
        log.error("Error changing farmer password: {}", e.getMessage(), e);
        redirectAttributes.addFlashAttribute("error", "Failed to change password. Please try again.");
        return "redirect:/farmer/profile";
    }
}

/**
 * Get current season name - add this if not already present
 */
private String getCurrentSeasonName() {
    try {
        int currentMonth = LocalDate.now().getMonthValue();
        
        // Determine season based on month
        if (currentMonth >= 3 && currentMonth <= 5) {
            return "Long Rains Season";
        } else if (currentMonth >= 6 && currentMonth <= 8) {
            return "Dry Season";
        } else if (currentMonth >= 9 && currentMonth <= 12) {
            return "Short Rains Season";
        } else {
            return "Off Season";
        }
    } catch (Exception e) {
        log.error("Error determining current season: {}", e.getMessage());
        return "Unknown Season";
    }
}

/**
 * Validate profile update data
 */
private String validateProfileUpdate(String firstName, String lastName, String email, String phone, String ward) {
    if (firstName == null || firstName.trim().isEmpty()) {
        return "First name is required";
    }
    
    if (lastName == null || lastName.trim().isEmpty()) {
        return "Last name is required";
    }
    
    if (email == null || email.trim().isEmpty()) {
        return "Email is required";
    }
    
    if (!email.contains("@") || !email.contains(".")) {
        return "Please enter a valid email address";
    }
    
    if (phone == null || phone.trim().isEmpty()) {
        return "Phone number is required";
    }
    
    // Validate Kenyan phone number format
    String cleanPhone = phone.replaceAll("[^0-9]", "");
    if (!cleanPhone.startsWith("254") || cleanPhone.length() != 12) {
        return "Please enter a valid Kenyan phone number (e.g., +254712345678)";
    }
    
    // Ward is required for farmers for equipment distribution
    if (ward == null || ward.trim().isEmpty()) {
        return "Ward information is required for equipment distribution";
    }
    
    return null; // No validation errors
}

/**
 * Validate password change request
 */
private String validatePasswordChange(String currentPassword, String newPassword, String confirmPassword, User farmer) {
    if (currentPassword == null || currentPassword.isEmpty()) {
        return "Current password is required";
    }
    
    if (!passwordEncoder.matches(currentPassword, farmer.getPassword())) {
        return "Current password is incorrect";
    }
    
    if (newPassword == null || newPassword.length() < 8) {
        return "New password must be at least 8 characters long";
    }
    
    if (!newPassword.equals(confirmPassword)) {
        return "New password and confirmation do not match";
    }
    
    if (newPassword.equals(currentPassword)) {
        return "New password must be different from current password";
    }
    
    return null; // No validation errors
}
}