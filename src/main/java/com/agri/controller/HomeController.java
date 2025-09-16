package com.agri.controller;

import com.agri.model.*;
import com.agri.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final EquipmentRequestService equipmentRequestService;
    private final FeedbackService feedbackService;
    private final UserService userService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "Welcome to Agri Distribution");
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/admin/home")
    public String adminHome() {
        return "admin/admin_dashboard"; // templates/admin/admin_dashboard.html
    }

    // REMOVED: Conflicting /farmer/home mapping
    // The FarmerController.dashboard() method will handle /farmer/home
    
    @GetMapping("/government/home")
    public String governmentHome(Model model) {
        // Get current officer details
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        if (currentOfficer != null) {
            model.addAttribute("officerName", currentOfficer.getFirstName() + " " + currentOfficer.getLastName());
        }

        // Get all requests and calculate metrics
        List<EquipmentRequest> allRequests = equipmentRequestService.getAllRequests();
        List<Feedback> allFeedback = feedbackService.getAllFeedback();
        
        // Dashboard metrics
        long pendingRequests = allRequests.stream()
            .filter(req -> req.getApproved() == null)
            .count();
            
        long todaysApprovals = allRequests.stream()
            .filter(req -> Boolean.TRUE.equals(req.getApproved()) && 
                          req.getRequestedAt().equals(LocalDate.now()))
            .count();
            
        // Calculate due returns (reusable equipment approved 7+ days ago)
        long dueReturns = allRequests.stream()
            .filter(req -> Boolean.TRUE.equals(req.getApproved()) && 
                          req.getEquipment().getIsReusable() &&
                          req.getRequestedAt().isBefore(LocalDate.now().minusDays(7)))
            .count();
            
        long overdueReturns = allRequests.stream()
            .filter(req -> Boolean.TRUE.equals(req.getApproved()) && 
                          req.getEquipment().getIsReusable() &&
                          req.getRequestedAt().isBefore(LocalDate.now().minusDays(10)))
            .count();

        // Low stock simulation (equipment requested more than 10 times)
        Map<String, Long> equipmentUsage = equipmentRequestService.getEquipmentUsageSummary();
        long lowStockItems = equipmentUsage.values().stream()
            .filter(count -> count > 10)
            .count();

        // Recent Activities (last 10 approved/rejected requests)
        List<Map<String, String>> recentActivities = allRequests.stream()
            .filter(req -> req.getApproved() != null)
            .sorted((r1, r2) -> r2.getRequestedAt().compareTo(r1.getRequestedAt()))
            .limit(10)
            .map(req -> {
                Map<String, String> activity = new HashMap<>();
                String action = Boolean.TRUE.equals(req.getApproved()) ? "Request Approved" : "Request Rejected";
                String description = String.format("%s for %s - %s", 
                    req.getEquipment().getName(),
                    req.getFarmer().getFirstName() + " " + req.getFarmer().getLastName(),
                    formatTimeAgo(req.getRequestedAt()));
                    
                activity.put("action", action);
                activity.put("description", description);
                activity.put("status", Boolean.TRUE.equals(req.getApproved()) ? "success" : "danger");
                return activity;
            })
            .collect(Collectors.toList());

        // Add all attributes to model
        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("todaysApprovals", todaysApprovals);
        model.addAttribute("dueReturns", dueReturns);
        model.addAttribute("overdueReturns", overdueReturns);
        model.addAttribute("lowStockItems", lowStockItems);
        model.addAttribute("recentActivities", recentActivities);
        
        // Additional stats for dashboard
        model.addAttribute("totalRequests", allRequests.size());
        model.addAttribute("totalFeedback", allFeedback.size());
        model.addAttribute("approvedToday", todaysApprovals);
        
        return "government/government_home"; // templates/government/government_home.html
    }

    // Officer mappings (new) - these can stay as they redirect to government/home
    @GetMapping("/officer/home")
    public String officerHome(Model model) {
        return governmentHome(model); // Reuses same logic and template
    }

    @GetMapping("/officer/government_home")
    public String officerGovernmentHome(Model model) {
        return governmentHome(model); // Reuses same logic and template
    }

    // Helper method to format time ago
    private String formatTimeAgo(LocalDate date) {
        long daysAgo = LocalDate.now().toEpochDay() - date.toEpochDay();
        
        if (daysAgo == 0) {
            return "Today";
        } else if (daysAgo == 1) {
            return "Yesterday";
        } else if (daysAgo < 7) {
            return daysAgo + " days ago";
        } else if (daysAgo < 30) {
            return (daysAgo / 7) + " weeks ago";
        } else {
            return date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        }
    }
}