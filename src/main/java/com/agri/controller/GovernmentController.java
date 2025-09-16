package com.agri.controller;

import com.agri.model.*;
import com.agri.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.format.annotation.DateTimeFormat;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/government")
@RequiredArgsConstructor
public class GovernmentController {

    private final WarehouseService warehouseService;
    private final EquipmentService equipmentService;
    private final EquipmentRequestService equipmentRequestService;
    private final FeedbackService feedbackService;
    private final AnnouncementService announcementService;
    private final DistributionService distributionService;
    private final SeasonService seasonService;
    private final UserService userService;
    private final InventoryService inventoryService;
    private final PasswordEncoder passwordEncoder; // Add this line


    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Get current officer details
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        if (currentOfficer == null) {
            return "redirect:/login";
        }

        model.addAttribute("officerName", 
            currentOfficer.getFirstName() + " " + currentOfficer.getLastName());

        // Get officer's assigned warehouses
        List<Warehouse> assignedWarehouses = warehouseService.getAllWarehouses();
        List<Long> warehouseIds = assignedWarehouses.stream()
            .map(Warehouse::getId)
            .collect(Collectors.toList());

        // PERSONAL METRICS ONLY - requests in officer's jurisdiction
        List<EquipmentRequest> allRequests = equipmentRequestService.getAllRequests();
        List<EquipmentRequest> myPendingRequests = allRequests.stream()
            .filter(req -> req.getApproved() == null)
            .collect(Collectors.toList());

        List<EquipmentRequest> myApprovedRequests = allRequests.stream()
            .filter(req -> req.getApprovedBy() != null && 
                        req.getApprovedBy().getId().equals(currentOfficer.getId()) &&
                        Boolean.TRUE.equals(req.getApproved()))
            .collect(Collectors.toList());

        List<EquipmentRequest> myRejectedRequests = allRequests.stream()
            .filter(req -> req.getApprovedBy() != null && 
                        req.getApprovedBy().getId().equals(currentOfficer.getId()) &&
                        Boolean.FALSE.equals(req.getApproved()))
            .collect(Collectors.toList());

        // Officer's inventory from assigned warehouses
        List<Inventory> myInventory = inventoryService.findAll().stream()
            .filter(inv -> warehouseIds.contains(inv.getWarehouse().getId()))
            .collect(Collectors.toList());

        // Calculate low stock items (< 10% of 1000 initial stock OR < 100 units)
        List<Inventory> lowStockItems = myInventory.stream()
            .filter(inv -> {
                double threshold = Math.max(100, 1000 * 0.1); // 10% of assumed 1000 initial OR 100 minimum
                return inv.getQuantityAvailable() < threshold;
            })
            .collect(Collectors.toList());

        // Due returns (reusable equipment approved 7+ days ago by this officer)
        List<EquipmentRequest> dueReturns = myApprovedRequests.stream()
            .filter(req -> req.getEquipment().getIsReusable() &&
                        req.getRequestedAt().isBefore(LocalDate.now().minusDays(7)))
            .collect(Collectors.toList());

        // Overdue returns (> 10 days)
        List<EquipmentRequest> overdueReturns = myApprovedRequests.stream()
            .filter(req -> req.getEquipment().getIsReusable() &&
                        req.getRequestedAt().isBefore(LocalDate.now().minusDays(10)))
            .collect(Collectors.toList());

        // Today's metrics
        long myApprovalsToday = myApprovedRequests.stream()
            .filter(req -> req.getRequestedAt().equals(LocalDate.now()))
            .count();

        long myRejectionsToday = myRejectedRequests.stream()
            .filter(req -> req.getRequestedAt().equals(LocalDate.now()))
            .count();

        // FETCH ANNOUNCEMENTS FOR DASHBOARD
        try {
            // Get announcements visible to officers (OFFICER and ALL)
            List<Announcement> allAnnouncements = announcementService.getAllAnnouncements();
            
            List<Announcement> visibleAnnouncements = allAnnouncements.stream()
                .filter(announcement -> 
                    announcement.getVisibleTo() == Announcement.Audience.OFFICER || 
                    announcement.getVisibleTo() == Announcement.Audience.ALL)
                .sorted((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt())) // Newest first
                .collect(Collectors.toList());
            
            // Get recent announcements for dashboard (last 5)
            List<Announcement> recentAnnouncements = visibleAnnouncements.stream()
                .limit(5)
                .collect(Collectors.toList());
            
            model.addAttribute("recentAnnouncements", recentAnnouncements);
            model.addAttribute("totalAnnouncements", visibleAnnouncements.size());
            model.addAttribute("currentOfficer", currentOfficer);
            
        } catch (Exception e) {
            System.err.println("Error loading announcements for dashboard: " + e.getMessage());
            e.printStackTrace();
            // Set empty lists to prevent template errors
            model.addAttribute("recentAnnouncements", new ArrayList<>());
            model.addAttribute("totalAnnouncements", 0);
            model.addAttribute("currentOfficer", currentOfficer);
        }

        // Chart data preparation
        Map<String, Object> chartData = prepareChartData(myApprovedRequests, myRejectedRequests, 
                                                        myPendingRequests, dueReturns);

        // Add all attributes to model
        model.addAttribute("pendingRequests", myPendingRequests.size());
        model.addAttribute("myTotalApprovals", myApprovedRequests.size());
        model.addAttribute("myTotalRejections", myRejectedRequests.size());
        model.addAttribute("myApprovalsToday", myApprovalsToday);
        model.addAttribute("myRejectionsToday", myRejectionsToday);
        model.addAttribute("dueReturns", dueReturns.size());
        model.addAttribute("overdueReturns", overdueReturns.size());
        model.addAttribute("lowStockItems", lowStockItems.size());
        model.addAttribute("lowStockDetails", lowStockItems);
        model.addAttribute("assignedWarehouses", assignedWarehouses);
        model.addAttribute("chartData", chartData);

        // Recent pending requests for quick action (limit 5)
        List<EquipmentRequest> recentPendingRequests = myPendingRequests.stream()
            .sorted((r1, r2) -> r2.getRequestedAt().compareTo(r1.getRequestedAt()))
            .limit(5)
            .collect(Collectors.toList());
        model.addAttribute("recentPendingRequests", recentPendingRequests);
        return "government/government_home";
    }

    // Temporary method to simulate low stock items until InventoryService is available
    private List<Map<String, Object>> simulateLowStockItems() {
        List<Map<String, Object>> lowStock = new ArrayList<>();
        
        // Simulate 1-2 low stock items based on high request volume
        Map<String, Long> equipmentUsage = equipmentRequestService.getEquipmentUsageSummary();
        List<Equipment> allEquipment = equipmentService.getAllEquipment();
        
        for (Equipment equipment : allEquipment) {
            Long usageCount = equipmentUsage.getOrDefault(equipment.getName(), 0L);
            if (usageCount > 5) { // Simulate low stock for frequently requested items
                Map<String, Object> item = new HashMap<>();
                item.put("equipment", equipment);
                item.put("quantityAvailable", Math.max(0, 100 - usageCount.intValue() * 10)); // Simulate declining stock
                item.put("warehouse", warehouseService.getAllWarehouses().get(0)); // Use first warehouse
                lowStock.add(item);
            }
        }
        
        return lowStock.stream().limit(3).collect(Collectors.toList()); // Limit to 3 items
    }

    private Map<String, Object> prepareChartData(List<EquipmentRequest> approved, 
                                                List<EquipmentRequest> rejected,
                                                List<EquipmentRequest> pending,
                                                List<EquipmentRequest> dueReturns) {
        Map<String, Object> data = new HashMap<>();

        // Requests vs Approvals chart data
        Map<String, Integer> requestsVsApprovals = new HashMap<>();
        requestsVsApprovals.put("Total Requests", approved.size() + rejected.size() + pending.size());
        requestsVsApprovals.put("Approved", approved.size());
        requestsVsApprovals.put("Rejected", rejected.size());
        requestsVsApprovals.put("Pending", pending.size());
        data.put("requestsVsApprovals", requestsVsApprovals);

        // Equipment distribution by category (approved requests only)
        Map<String, Long> equipmentByCategory = approved.stream()
            .collect(Collectors.groupingBy(
                req -> req.getEquipment().getCategory().toString(),
                Collectors.counting()
            ));
        data.put("equipmentByCategory", equipmentByCategory);

        // Returns status
        Map<String, Integer> returnsStatus = new HashMap<>();
        long completedReturns = approved.stream()
            .filter(req -> req.getEquipment().getIsReusable())
            .count() - dueReturns.size(); // Simplified calculation
        returnsStatus.put("Pending Returns", dueReturns.size());
        returnsStatus.put("Completed Returns", (int) Math.max(0, completedReturns));
        data.put("returnsStatus", returnsStatus);

        return data;
    }

    @GetMapping("/requests")
    public String listRequests(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        List<EquipmentRequest> allRequests = equipmentRequestService.getAllRequests();
        
        // Group requests by status for officer review
        Map<String, List<EquipmentRequest>> requestsByStatus = new HashMap<>();
        requestsByStatus.put("pending", allRequests.stream()
            .filter(req -> req.getApproved() == null)
            .collect(Collectors.toList()));
        requestsByStatus.put("approved", allRequests.stream()
            .filter(req -> Boolean.TRUE.equals(req.getApproved()))
            .collect(Collectors.toList()));
        requestsByStatus.put("rejected", allRequests.stream()
            .filter(req -> Boolean.FALSE.equals(req.getApproved()))
            .collect(Collectors.toList()));

        model.addAttribute("requestsByStatus", requestsByStatus);
        model.addAttribute("currentOfficer", currentOfficer);
        return "government/requests";
    }

    @PostMapping("/requests/{id}/approve")
    public String approveRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        try {
            // Find the request
            EquipmentRequest request = equipmentRequestService.getAllRequests().stream()
                .filter(req -> req.getId().equals(id))
                .findFirst()
                .orElse(null);
                
            if (request == null) {
                redirectAttributes.addFlashAttribute("error", "Request not found");
                return "redirect:/government/requests";
            }

            if (request.getApproved() != null) {
                redirectAttributes.addFlashAttribute("error", "Request has already been processed");
                return "redirect:/government/requests";
            }

            // Check inventory availability
            Inventory inventory = findInventoryForEquipment(request.getEquipment().getId());
            
            if (inventory == null) {
                redirectAttributes.addFlashAttribute("error", 
                    "No inventory record found for " + request.getEquipment().getName());
                return "redirect:/government/requests";
            }

            if (inventory.getQuantityAvailable() < 1) {
                redirectAttributes.addFlashAttribute("error", 
                    "Insufficient stock for " + request.getEquipment().getName() + 
                    ". Available: " + inventory.getQuantityAvailable().intValue() + " " + request.getEquipment().getUnit());
                return "redirect:/government/requests";
            }

            // Approve the request and deduct from inventory
            request.setApproved(true);
            request.setApprovedBy(currentOfficer);
            
            // Deduct 1 unit from inventory (assuming 1 unit per request)
            inventory.setQuantityAvailable(inventory.getQuantityAvailable() - 1);
            inventory.setLastUpdated(java.time.LocalDateTime.now());
            inventoryService.save(inventory);
            
            redirectAttributes.addFlashAttribute("success", 
                "Request approved successfully! 1 " + request.getEquipment().getUnit() + 
                " of " + request.getEquipment().getName() + " allocated. Remaining stock: " + 
                inventory.getQuantityAvailable().intValue());
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to approve request: " + e.getMessage());
        }
        
        return "redirect:/government/requests";
    }

    @PostMapping("/requests/{id}/reject")
    public String rejectRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        try {
            // Find the request
            EquipmentRequest request = equipmentRequestService.getAllRequests().stream()
                .filter(req -> req.getId().equals(id))
                .findFirst()
                .orElse(null);
                
            if (request == null) {
                redirectAttributes.addFlashAttribute("error", "Request not found");
                return "redirect:/government/requests";
            }

            if (request.getApproved() != null) {
                redirectAttributes.addFlashAttribute("error", "Request has already been processed");
                return "redirect:/government/requests";
            }

            // Reject the request
            request.setApproved(false);
            request.setApprovedBy(currentOfficer);
            
            redirectAttributes.addFlashAttribute("success", "Request rejected successfully.");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to reject request: " + e.getMessage());
        }
        
        return "redirect:/government/requests";
    }

    // Helper method to find inventory for equipment
    private Inventory findInventoryForEquipment(Long equipmentId) {
        return inventoryService.findAll().stream()
            .filter(inv -> inv.getEquipment().getId().equals(equipmentId))
            .findFirst()
            .orElse(null);
    }

    @GetMapping("/inventory")
    public String viewInventory(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        // Officer's assigned warehouses
        List<Warehouse> assignedWarehouses = warehouseService.getAllWarehouses();
        List<Long> warehouseIds = assignedWarehouses.stream()
            .map(Warehouse::getId)
            .collect(Collectors.toList());

        // Get officer's inventory
        List<Inventory> myInventory = inventoryService.findAll().stream()
            .filter(inv -> warehouseIds.contains(inv.getWarehouse().getId()))
            .collect(Collectors.toList());

        // Calculate statistics
        long totalItems = myInventory.size();
        long lowStockCount = myInventory.stream()
            .filter(inv -> inv.getQuantityAvailable() < Math.max(100, 1000 * 0.1))
            .count();
        double totalValue = myInventory.stream()
            .mapToDouble(inv -> inv.getQuantityAvailable())
            .sum();

        model.addAttribute("inventory", myInventory);
        model.addAttribute("assignedWarehouses", assignedWarehouses);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("totalValue", totalValue);
        model.addAttribute("allEquipment", equipmentService.getAllEquipment());
        model.addAttribute("currentOfficer", currentOfficer);
        
        return "government/inventory";
    }

    @PostMapping("/inventory/{id}/update")
    public String updateInventory(@PathVariable Long id, 
                                 @RequestParam Double newQuantity, 
                                 RedirectAttributes redirectAttributes) {
        try {
            Inventory inventory = inventoryService.findAll().stream()
                .filter(inv -> inv.getId().equals(id))
                .findFirst()
                .orElse(null);

            if (inventory == null) {
                redirectAttributes.addFlashAttribute("error", "Inventory item not found");
                return "redirect:/government/inventory";
            }

            Double oldQuantity = inventory.getQuantityAvailable();
            inventory.setQuantityAvailable(newQuantity);
            inventory.setLastUpdated(java.time.LocalDateTime.now());
            inventoryService.save(inventory);

            redirectAttributes.addFlashAttribute("success", 
                inventory.getEquipment().getName() + " updated: " + 
                oldQuantity.intValue() + " → " + newQuantity.intValue() + " " + 
                inventory.getEquipment().getUnit());
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update inventory: " + e.getMessage());
        }
        
        return "redirect:/government/inventory";
    }

    @PostMapping("/inventory/{id}/return")
    public String markReturned(@PathVariable Long id, 
                              @RequestParam Double quantityReturned, 
                              RedirectAttributes redirectAttributes) {
        try {
            Inventory inventory = inventoryService.findAll().stream()
                .filter(inv -> inv.getId().equals(id))
                .findFirst()
                .orElse(null);

            if (inventory == null) {
                redirectAttributes.addFlashAttribute("error", "Inventory item not found");
                return "redirect:/government/inventory";
            }

            // Add returned quantity back to inventory
            Double oldQuantity = inventory.getQuantityAvailable();
            inventory.setQuantityAvailable(oldQuantity + quantityReturned);
            inventory.setLastUpdated(java.time.LocalDateTime.now());
            inventoryService.save(inventory);

            redirectAttributes.addFlashAttribute("success", 
                quantityReturned.intValue() + " " + inventory.getEquipment().getUnit() + 
                " of " + inventory.getEquipment().getName() + " returned to inventory. " +
                "New total: " + inventory.getQuantityAvailable().intValue());
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to process return: " + e.getMessage());
        }
        
        return "redirect:/government/inventory";
    }

    @GetMapping("/warehouses")
    public String listWarehouses(Model model) {
        model.addAttribute("warehouses", warehouseService.getAllWarehouses());
        return "government/warehouses";
    }

    @GetMapping("/equipment")
    public String listEquipment(Model model) {
        model.addAttribute("equipmentList", equipmentService.getAllEquipment());
        return "government/equipment";
    }

    // UPDATED FEEDBACK METHOD - Fixed to work properly
    // UPDATED FEEDBACK METHOD - Fixed to match your actual data structure
    // DEBUG METHOD - Remove in production
@GetMapping("/feedback/debug")
@ResponseBody
public Map<String, Object> debugFeedback() {
    Map<String, Object> debug = new HashMap<>();
    try {
        List<Feedback> feedback = feedbackService.getAllFeedback();
        debug.put("feedbackCount", feedback != null ? feedback.size() : 0);
        debug.put("feedbackServiceClass", feedbackService.getClass().getSimpleName());
        
        if (feedback != null && !feedback.isEmpty()) {
            Feedback sample = feedback.get(0);
            debug.put("sampleFeedback", Map.of(
                "id", sample.getId(),
                "content", sample.getContent(),
                "approved", sample.getApproved(),
                "createdAt", sample.getCreatedAt(),
                "hasFarmer", sample.getFarmer() != null,
                "hasSeason", sample.getSeason() != null,
                "farmerName", sample.getFarmer() != null ? 
                    sample.getFarmer().getFirstName() + " " + sample.getFarmer().getLastName() : "No farmer",
                "seasonName", sample.getSeason() != null ? sample.getSeason().getName() : "No season"
            ));
        }
        
        debug.put("status", "success");
    } catch (Exception e) {
        debug.put("error", e.getMessage());
        debug.put("stackTrace", Arrays.toString(e.getStackTrace()));
    }
    return debug;
}

// UPDATED FEEDBACK METHOD - Fixed to match your actual data structure
@GetMapping("/feedback")
public String listFeedback(Model model) {
    try {
        // Get current officer details
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        if (currentOfficer == null) {
            model.addAttribute("error", "Officer authentication failed");
            model.addAttribute("feedbackList", new ArrayList<>());
            model.addAttribute("currentOfficer", null);
            return "government/feedback";
        }
        
        // Get all feedback - officers can view all feedback for transparency
        List<Feedback> allFeedback = null;
        try {
            allFeedback = feedbackService.getAllFeedback();
            
            // If null, initialize as empty list
            if (allFeedback == null) {
                allFeedback = new ArrayList<>();
            }
            
            // Sort feedback by creation date (newest first) - already done in service
            
        } catch (Exception e) {
            System.err.println("Error fetching feedback: " + e.getMessage());
            e.printStackTrace();
            allFeedback = new ArrayList<>();
            model.addAttribute("error", "Unable to load feedback at this time. Please try again later.");
        }
        
        model.addAttribute("feedbackList", allFeedback);
        model.addAttribute("currentOfficer", currentOfficer);
        
        // Add metrics based on your actual data structure
        if (!allFeedback.isEmpty()) {
            long totalFeedback = allFeedback.size();
            long approvedFeedback = allFeedback.stream()
                .filter(f -> f.getApproved() != null && f.getApproved())
                .count();
            long pendingFeedback = allFeedback.stream()
                .filter(f -> f.getApproved() == null)
                .count();
            long rejectedFeedback = allFeedback.stream()
                .filter(f -> f.getApproved() != null && !f.getApproved())
                .count();
            
            model.addAttribute("totalFeedback", totalFeedback);
            model.addAttribute("approvedFeedback", approvedFeedback);
            model.addAttribute("pendingFeedback", pendingFeedback);
            model.addAttribute("rejectedFeedback", rejectedFeedback);
        }
        
    } catch (Exception e) {
        System.err.println("Unexpected error in feedback controller: " + e.getMessage());
        e.printStackTrace();
        model.addAttribute("error", "An unexpected error occurred. Please contact support.");
        model.addAttribute("feedbackList", new ArrayList<>());
        model.addAttribute("currentOfficer", null);
    }
    
    return "government/feedback";
}

   

    @GetMapping("/returns")
    public String viewReturns(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        // Get all approved reusable equipment by this officer
        List<EquipmentRequest> myApprovedReusables = equipmentRequestService.getAllRequests().stream()
            .filter(req -> req.getApprovedBy() != null && 
                        req.getApprovedBy().getId().equals(currentOfficer.getId()) &&
                        Boolean.TRUE.equals(req.getApproved()) &&
                        req.getEquipment().getIsReusable())
            .collect(Collectors.toList());

        model.addAttribute("reusableEquipment", myApprovedReusables);
        model.addAttribute("currentOfficer", currentOfficer); 
        return "government/returns";
    }

    @PostMapping("/returns/{id}/complete")
    public String completeReturn(@PathVariable Long id, 
                                @RequestParam String condition,
                                @RequestParam LocalDate returnDate,
                                @RequestParam(required = false) String notes,
                                RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        
        try {
            // Find the equipment request
            EquipmentRequest request = equipmentRequestService.getAllRequests().stream()
                .filter(req -> req.getId().equals(id) && 
                            Boolean.TRUE.equals(req.getApproved()) &&
                            req.getEquipment().getIsReusable())
                .findFirst()
                .orElse(null);
                
            if (request == null) {
                redirectAttributes.addFlashAttribute("error", "Equipment request not found or not eligible for return");
                return "redirect:/government/returns";
            }

            // Update the equipment request to mark as returned
            // Note: You may need to add fields to EquipmentRequest model for return tracking
            // request.setReturnDate(returnDate);
            // request.setReturnCondition(condition);
            // request.setReturnNotes(notes);
            // request.setReturnedBy(currentOfficer);
            
            // For now, we'll add the quantity back to inventory as this indicates return
            Inventory inventory = findInventoryForEquipment(request.getEquipment().getId());
            
            if (inventory != null) {
                // Add the equipment back to inventory
                inventory.setQuantityAvailable(inventory.getQuantityAvailable() + 1);
                inventory.setLastUpdated(java.time.LocalDateTime.now());
                inventoryService.save(inventory);
            }
            
            redirectAttributes.addFlashAttribute("success", 
                request.getEquipment().getName() + " returned by " + 
                request.getFarmer().getFirstName() + " " + request.getFarmer().getLastName() + 
                " in " + condition + " condition. Added back to inventory.");
                
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to process return: " + e.getMessage());
        }
        
        return "redirect:/government/returns";
    }

    @PostMapping("/returns/{id}/remind")
    @ResponseBody
    public Map<String, Object> sendReturnReminder(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Find the equipment request
            EquipmentRequest request = equipmentRequestService.getAllRequests().stream()
                .filter(req -> req.getId().equals(id) && 
                            Boolean.TRUE.equals(req.getApproved()) &&
                            req.getEquipment().getIsReusable())
                .findFirst()
                .orElse(null);
                
            if (request == null) {
                response.put("success", false);
                response.put("message", "Equipment request not found");
                return response;
            }

            // In a real implementation, you would:
            // 1. Send SMS via SMS service (Twilio, etc.)
            // 2. Send email notification
            // 3. Create notification record in database
            
            // For demo purposes, we'll just return success
            response.put("success", true);
            response.put("message", "Return reminder sent to " + 
                request.getFarmer().getFirstName() + " " + request.getFarmer().getLastName());
                
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send reminder: " + e.getMessage());
        }
        
        return response;
    }

    @PostMapping("/returns/bulk-remind")
    @ResponseBody
    public Map<String, Object> sendBulkReminders() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentOfficer = userService.getByEmail(auth.getName());
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Get overdue returns (approved reusable equipment > 10 days ago by this officer)
            List<EquipmentRequest> overdueReturns = equipmentRequestService.getAllRequests().stream()
                .filter(req -> req.getApprovedBy() != null && 
                            req.getApprovedBy().getId().equals(currentOfficer.getId()) &&
                            Boolean.TRUE.equals(req.getApproved()) &&
                            req.getEquipment().getIsReusable() &&
                            req.getRequestedAt().isBefore(LocalDate.now().minusDays(10)))
                .collect(Collectors.toList());

            if (overdueReturns.isEmpty()) {
                response.put("success", false);
                response.put("message", "No overdue returns found");
                return response;
            }

            // In a real implementation, send bulk SMS/email reminders
            int remindersSent = overdueReturns.size();
            
            response.put("success", true);
            response.put("message", "Bulk return reminders sent to " + remindersSent + " farmers");
            response.put("count", remindersSent);
                
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send bulk reminders: " + e.getMessage());
        }
        
        return response;
    }
     
    // Add these methods to your existing GovernmentController class

@PostMapping("/distributions/{id}/distribute")
public String distributeEquipment(@PathVariable Long id,
                                @RequestParam Long warehouseId,
                                @RequestParam Double quantity,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate distributionDate,
                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expectedReturnDate,
                                RedirectAttributes redirectAttributes) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    try {
        // Find the equipment request
        EquipmentRequest request = equipmentRequestService.getAllRequests().stream()
            .filter(req -> req.getId().equals(id))
            .findFirst()
            .orElse(null);
            
        if (request == null || !Boolean.TRUE.equals(request.getApproved())) {
            redirectAttributes.addFlashAttribute("error", "Request not found or not approved");
            return "redirect:/government/distributions";
        }

        // Find warehouse
        Warehouse warehouse = warehouseService.getAllWarehouses().stream()
            .filter(w -> w.getId().equals(warehouseId))
            .findFirst()
            .orElse(null);
            
        if (warehouse == null) {
            redirectAttributes.addFlashAttribute("error", "Warehouse not found");
            return "redirect:/government/distributions";
        }

        // Check inventory availability
        Inventory inventory = inventoryService.findAll().stream()
            .filter(inv -> inv.getEquipment().getId().equals(request.getEquipment().getId()) &&
                         inv.getWarehouse().getId().equals(warehouseId))
            .findFirst()
            .orElse(null);

        if (inventory == null || inventory.getQuantityAvailable() < quantity) {
            redirectAttributes.addFlashAttribute("error", 
                "Insufficient inventory. Available: " + 
                (inventory != null ? inventory.getQuantityAvailable() : 0) + 
                " " + request.getEquipment().getUnit());
            return "redirect:/government/distributions";
        }

        // Create distribution record
        Distribution distribution = new Distribution();
        distribution.setFarmer(request.getFarmer());
        distribution.setEquipment(request.getEquipment());
        distribution.setWarehouse(warehouse);
        distribution.setSeason(seasonService.getCurrentSeason()); // You'll need this method
        distribution.setQuantityGiven(quantity);
        distribution.setDateDistributed(distributionDate);
        distribution.setExpectedReturnDate(expectedReturnDate);
        distribution.setReturned(false);

        // Save distribution
        distributionService.save(distribution);

        // Update inventory
        inventory.setQuantityAvailable(inventory.getQuantityAvailable() - quantity);
        inventory.setLastUpdated(java.time.LocalDateTime.now());
        inventoryService.save(inventory);

        redirectAttributes.addFlashAttribute("success", 
            "Equipment distributed successfully! " + quantity + " " + request.getEquipment().getUnit() + 
            " of " + request.getEquipment().getName() + " distributed to " + 
            request.getFarmer().getFirstName() + " " + request.getFarmer().getLastName());
            
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Failed to distribute equipment: " + e.getMessage());
        e.printStackTrace();
    }
    
    return "redirect:/government/distributions";
}

@PostMapping("/distributions/{id}/return")
public String processReturn(@PathVariable Long id,
                          @RequestParam Double quantityReturned,
                          @RequestParam String condition,
                          @RequestParam(required = false) String notes,
                          RedirectAttributes redirectAttributes) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    try {
        // Find the distribution
        Distribution distribution = distributionService.findById(id).orElse(null);
        
        if (distribution == null) {
            redirectAttributes.addFlashAttribute("error", "Distribution not found");
            return "redirect:/government/distributions";
        }

        if (Boolean.TRUE.equals(distribution.getReturned())) {
            redirectAttributes.addFlashAttribute("error", "Equipment already returned");
            return "redirect:/government/distributions";
        }

        // Mark as returned
        distribution.setReturned(true);
        distributionService.save(distribution);

        // Add back to inventory if reusable
        if (distribution.getEquipment().getIsReusable()) {
            Inventory inventory = inventoryService.findAll().stream()
                .filter(inv -> inv.getEquipment().getId().equals(distribution.getEquipment().getId()) &&
                             inv.getWarehouse().getId().equals(distribution.getWarehouse().getId()))
                .findFirst()
                .orElse(null);

            if (inventory != null) {
                inventory.setQuantityAvailable(inventory.getQuantityAvailable() + quantityReturned);
                inventory.setLastUpdated(java.time.LocalDateTime.now());
                inventoryService.save(inventory);
            }
        }

        redirectAttributes.addFlashAttribute("success", 
            quantityReturned + " " + distribution.getEquipment().getUnit() + 
            " of " + distribution.getEquipment().getName() + " returned by " + 
            distribution.getFarmer().getFirstName() + " " + distribution.getFarmer().getLastName() + 
            " in " + condition + " condition.");
            
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", "Failed to process return: " + e.getMessage());
        e.printStackTrace();
    }
    
    return "redirect:/government/distributions";
}

// Update the existing listDistributions method - REPLACE the existing one completely
@GetMapping("/distributions")
public String listDistributions(Model model) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    if (currentOfficer == null) {
        return "redirect:/login";
    }

    try {
        // Get officer's assigned warehouses
        List<Warehouse> assignedWarehouses = warehouseService.getAllWarehouses();
        List<Long> warehouseIds = assignedWarehouses.stream()
            .map(Warehouse::getId)
            .collect(Collectors.toList());

        // Get ALL distributions from database
        List<Distribution> allDistributions = distributionService.getAllDistributions();

        // Get approved requests
        List<EquipmentRequest> approvedRequests = equipmentRequestService.getAllRequests().stream()
            .filter(req -> Boolean.TRUE.equals(req.getApproved()))
            .collect(Collectors.toList());

        // Find approved requests without distributions (pending distribution)
        List<EquipmentRequest> pendingRequests = approvedRequests.stream()
            .filter(request -> !hasDistributionForRequest(request, allDistributions))
            .collect(Collectors.toList());

        // Active distributions (not returned)
        List<Distribution> activeDistributions = allDistributions.stream()
            .filter(dist -> dist.getReturned() == null || !dist.getReturned())
            .collect(Collectors.toList());

        // Overdue distributions
        LocalDate today = LocalDate.now();
        List<Distribution> overdueDistributions = activeDistributions.stream()
            .filter(dist -> dist.getExpectedReturnDate() != null && 
                        dist.getExpectedReturnDate().isBefore(today))
            .collect(Collectors.toList());

        // Calculate statistics
        int pendingDistributions = pendingRequests.size();
        int activeDistributionsCount = activeDistributions.size();
        int overdueReturns = overdueDistributions.size();
        int onTime = Math.max(0, activeDistributions.size() - overdueReturns);

        // Debug logging
        System.out.println("=== DISTRIBUTIONS DEBUG ===");
        System.out.println("Officer: " + currentOfficer.getFirstName() + " " + currentOfficer.getLastName());
        System.out.println("Total approved requests: " + approvedRequests.size());
        System.out.println("All distributions from DB: " + allDistributions.size());
        System.out.println("Pending distributions: " + pendingDistributions);
        System.out.println("Active distributions: " + activeDistributionsCount);
        System.out.println("Overdue returns: " + overdueReturns);

        // Add attributes to model - using correct names expected by template
        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("activeDistributionsList", activeDistributions);
        model.addAttribute("overdueReturnsList", overdueDistributions);
        model.addAttribute("assignedWarehouses", assignedWarehouses);
        model.addAttribute("currentOfficer", currentOfficer);
        
        // Statistics
        model.addAttribute("pendingDistributions", pendingDistributions);
        model.addAttribute("activeDistributions", activeDistributionsCount);
        model.addAttribute("overdueReturns", overdueReturns);
        model.addAttribute("onTime", onTime);

    } catch (Exception e) {
        e.printStackTrace();
        System.err.println("ERROR in listDistributions: " + e.getMessage());
        model.addAttribute("error", "Failed to load distribution data: " + e.getMessage());
        
        // Set default empty values
        model.addAttribute("pendingRequests", new ArrayList<>());
        model.addAttribute("activeDistributionsList", new ArrayList<>());
        model.addAttribute("overdueReturnsList", new ArrayList<>());
        model.addAttribute("assignedWarehouses", new ArrayList<>());
        model.addAttribute("pendingDistributions", 0);
        model.addAttribute("activeDistributions", 0);
        model.addAttribute("overdueReturns", 0);
        model.addAttribute("onTime", 0);
    }
    
    return "government/distributions";
}

// Helper method to check if a request has a corresponding distribution
private boolean hasDistributionForRequest(EquipmentRequest request, List<Distribution> distributions) {
    return distributions.stream()
        .anyMatch(dist -> 
            dist.getFarmer().getId().equals(request.getFarmer().getId()) &&
            dist.getEquipment().getId().equals(request.getEquipment().getId()) &&
            // Check if distribution was created within reasonable time of request approval
            dist.getDateDistributed().isAfter(request.getRequestedAt().minusDays(30)) &&
            dist.getDateDistributed().isBefore(request.getRequestedAt().plusDays(90))
        );
}

// Add these methods to your existing GovernmentController.java class:

@GetMapping("/announcements")
public String listAnnouncements(Model model) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    if (currentOfficer == null) {
        return "redirect:/login";
    }

    try {
        // Get all announcements visible to officers (OFFICER and ALL)
        List<Announcement> allAnnouncements = announcementService.getAllAnnouncements();
        
        List<Announcement> visibleAnnouncements = allAnnouncements.stream()
            .filter(announcement -> 
                announcement.getVisibleTo() == Announcement.Audience.OFFICER || 
                announcement.getVisibleTo() == Announcement.Audience.ALL)
            .sorted((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt())) // Newest first
            .collect(Collectors.toList());
        
        model.addAttribute("announcements", visibleAnnouncements);
        model.addAttribute("currentOfficer", currentOfficer);
        
        // Add statistics
        long officerOnly = visibleAnnouncements.stream()
            .filter(a -> a.getVisibleTo() == Announcement.Audience.OFFICER)
            .count();
        long forAll = visibleAnnouncements.stream()
            .filter(a -> a.getVisibleTo() == Announcement.Audience.ALL)
            .count();
        long myAnnouncements = visibleAnnouncements.stream()
            .filter(a -> a.getCreatedBy() != null && a.getCreatedBy().getId().equals(currentOfficer.getId()))
            .count();
            
        model.addAttribute("officerOnlyCount", officerOnly);
        model.addAttribute("forAllCount", forAll);
        model.addAttribute("myAnnouncementsCount", myAnnouncements);
        
    } catch (Exception e) {
        System.err.println("Error loading announcements: " + e.getMessage());
        e.printStackTrace();
        model.addAttribute("error", "Unable to load announcements at this time.");
        model.addAttribute("announcements", new ArrayList<>());
        model.addAttribute("currentOfficer", currentOfficer);
    }
    
    return "government/announcements";
}

@PostMapping("/announcements/create")
public String createAnnouncement(@RequestParam String title,
                               @RequestParam String message,
                               @RequestParam String visibleTo,
                               @RequestParam(required = false, defaultValue = "NORMAL") String priority,
                               RedirectAttributes redirectAttributes) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    if (currentOfficer == null) {
        redirectAttributes.addFlashAttribute("errorMessage", "Authentication failed");
        return "redirect:/government/announcements";
    }

    try {
        // Create new announcement
        Announcement announcement = new Announcement();
        announcement.setTitle(title.trim());
        announcement.setMessage(message.trim());
        announcement.setVisibleTo(Announcement.Audience.valueOf(visibleTo));
        announcement.setCreatedBy(currentOfficer);
        announcement.setCreatedAt(LocalDateTime.now());
        
        // Save the announcement
        announcementService.save(announcement);
        
        redirectAttributes.addFlashAttribute("successMessage", 
            "Announcement '" + title + "' created successfully and is now visible to " + 
            (visibleTo.equals("FARMER") ? "farmers" : 
             visibleTo.equals("OFFICER") ? "officers" : "everyone") + ".");
             
    } catch (Exception e) {
        System.err.println("Error creating announcement: " + e.getMessage());
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("errorMessage", 
            "Failed to create announcement: " + e.getMessage());
    }
    
    return "redirect:/government/announcements";
}

@PostMapping("/announcements/update/{id}")
public String updateAnnouncement(@PathVariable Long id,
                               @RequestParam String title,
                               @RequestParam String message,
                               @RequestParam String visibleTo,
                               RedirectAttributes redirectAttributes) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    if (currentOfficer == null) {
        redirectAttributes.addFlashAttribute("errorMessage", "Authentication failed");
        return "redirect:/government/announcements";
    }

    try {
        // Find the announcement
        Announcement announcement = announcementService.getAllAnnouncements().stream()
            .filter(a -> a.getId().equals(id))
            .findFirst()
            .orElse(null);
            
        if (announcement == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Announcement not found");
            return "redirect:/government/announcements";
        }
        
        // Check if the current officer is the creator
        if (!announcement.getCreatedBy().getId().equals(currentOfficer.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "You can only edit your own announcements");
            return "redirect:/government/announcements";
        }
        
        // Update the announcement
        announcement.setTitle(title.trim());
        announcement.setMessage(message.trim());
        announcement.setVisibleTo(Announcement.Audience.valueOf(visibleTo));
        
        announcementService.save(announcement);
        
        redirectAttributes.addFlashAttribute("successMessage", 
            "Announcement '" + title + "' updated successfully.");
             
    } catch (Exception e) {
        System.err.println("Error updating announcement: " + e.getMessage());
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("errorMessage", 
            "Failed to update announcement: " + e.getMessage());
    }
    
    return "redirect:/government/announcements";
}

@PostMapping("/announcements/delete/{id}")
public String deleteAnnouncement(@PathVariable Long id, RedirectAttributes redirectAttributes) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    if (currentOfficer == null) {
        redirectAttributes.addFlashAttribute("errorMessage", "Authentication failed");
        return "redirect:/government/announcements";
    }

    try {
        // Find the announcement
        Announcement announcement = announcementService.getAllAnnouncements().stream()
            .filter(a -> a.getId().equals(id))
            .findFirst()
            .orElse(null);
            
        if (announcement == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Announcement not found");
            return "redirect:/government/announcements";
        }
        
        // Check if the current officer is the creator or has admin privileges
        if (!announcement.getCreatedBy().getId().equals(currentOfficer.getId())) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "You can only delete your own announcements");
            return "redirect:/government/announcements";
        }
        
        String title = announcement.getTitle();
        announcementService.delete(id);
        
        redirectAttributes.addFlashAttribute("successMessage", 
            "Announcement '" + title + "' deleted successfully.");
             
    } catch (Exception e) {
        System.err.println("Error deleting announcement: " + e.getMessage());
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("errorMessage", 
            "Failed to delete announcement: " + e.getMessage());
    }
    
    return "redirect:/government/announcements";
}
// Add these methods to your existing GovernmentController.java class:

@GetMapping("/profile")
public String viewProfile(Model model) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    if (currentOfficer == null) {
        return "redirect:/login";
    }
    
    model.addAttribute("currentOfficer", currentOfficer);
    return "government/profile";
}

@PostMapping("/profile/update")
public String updateProfile(@RequestParam String firstName,
                          @RequestParam String lastName,
                          @RequestParam String email,
                          @RequestParam String phone,
                          @RequestParam(required = false) String ward,
                          RedirectAttributes redirectAttributes) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    if (currentOfficer == null) {
        redirectAttributes.addFlashAttribute("error", "Authentication failed");
        return "redirect:/government/profile";
    }
    
    try {
        // Check if email is being changed and if it's already taken by another user
        if (!currentOfficer.getEmail().equals(email.trim())) {
            User existingUser = userService.getByEmail(email.trim());
            if (existingUser != null && !existingUser.getId().equals(currentOfficer.getId())) {
                redirectAttributes.addFlashAttribute("error", "Email address is already in use by another user");
                return "redirect:/government/profile";
            }
        }
        
        // Validate phone number format
        String cleanPhone = phone.trim();
        if (!cleanPhone.matches("^\\+254[17]\\d{8}$")) {
            redirectAttributes.addFlashAttribute("error", "Please enter a valid Kenyan phone number (format: +254XXXXXXXXX)");
            return "redirect:/government/profile";
        }
        
        // Update user information
        currentOfficer.setFirstName(firstName.trim());
        currentOfficer.setLastName(lastName.trim());
        currentOfficer.setEmail(email.trim());
        currentOfficer.setPhone(cleanPhone);
        currentOfficer.setWard(ward != null ? ward.trim() : null);
        
        // Save updated user
        userService.save(currentOfficer);
        
        redirectAttributes.addFlashAttribute("success", 
            "Profile updated successfully! Your information has been saved.");
            
    } catch (Exception e) {
        System.err.println("Error updating profile: " + e.getMessage());
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("error", 
            "Failed to update profile: " + e.getMessage());
    }
    
    return "redirect:/government/profile";
}

@PostMapping("/profile/change-password")
public String changePassword(@RequestParam String currentPassword,
                           @RequestParam String newPassword,
                           @RequestParam String confirmPassword,
                           RedirectAttributes redirectAttributes) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    if (currentOfficer == null) {
        redirectAttributes.addFlashAttribute("error", "Authentication failed");
        return "redirect:/government/profile";
    }
    
    try {
        // Verify passwords match
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "New passwords do not match");
            return "redirect:/government/profile";
        }
        
        // Validate password strength
        if (newPassword.length() < 8) {
            redirectAttributes.addFlashAttribute("error", "New password must be at least 8 characters long");
            return "redirect:/government/profile";
        }
        
        // Verify current password (you'll need to inject PasswordEncoder)
        if (!passwordEncoder.matches(currentPassword, currentOfficer.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "Current password is incorrect");
            return "redirect:/government/profile";
        }
        
        // Ensure new password is different from current
        if (passwordEncoder.matches(newPassword, currentOfficer.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "New password must be different from current password");
            return "redirect:/government/profile";
        }
        
        // Update password
        currentOfficer.setPassword(passwordEncoder.encode(newPassword));
        userService.save(currentOfficer);
        
        // Create audit log entry (if you have audit logging)
        try {
            // Log password change activity
            System.out.println("Password changed for user: " + currentOfficer.getEmail() + 
                             " at " + LocalDateTime.now());
        } catch (Exception e) {
            System.err.println("Failed to log password change: " + e.getMessage());
        }
        
        redirectAttributes.addFlashAttribute("success", 
            "Password changed successfully! Please use your new password for future logins.");
            
    } catch (Exception e) {
        System.err.println("Error changing password: " + e.getMessage());
        e.printStackTrace();
        redirectAttributes.addFlashAttribute("error", 
            "Failed to change password: " + e.getMessage());
    }
    
    return "redirect:/government/profile";
}

// Optional: Add a method to get user activity/statistics if you want to populate the activity tab
@GetMapping("/profile/activity")
@ResponseBody
public Map<String, Object> getUserActivity() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    User currentOfficer = userService.getByEmail(auth.getName());
    
    Map<String, Object> activity = new HashMap<>();
    
    if (currentOfficer == null) {
        activity.put("error", "User not found");
        return activity;
    }
    
    try {
        // Get officer's request approvals count
        List<EquipmentRequest> myApprovals = equipmentRequestService.getAllRequests().stream()
            .filter(req -> req.getApprovedBy() != null && 
                         req.getApprovedBy().getId().equals(currentOfficer.getId()) &&
                         Boolean.TRUE.equals(req.getApproved()))
            .collect(Collectors.toList());
        
        // Get officer's announcements count
        List<Announcement> myAnnouncements = announcementService.getAllAnnouncements().stream()
            .filter(ann -> ann.getCreatedBy() != null && 
                         ann.getCreatedBy().getId().equals(currentOfficer.getId()))
            .collect(Collectors.toList());
        
        // Calculate statistics
        activity.put("totalApprovals", myApprovals.size());
        activity.put("totalAnnouncements", myAnnouncements.size());
        activity.put("approvalsThisMonth", myApprovals.stream()
            .filter(req -> req.getRequestedAt().isAfter(LocalDate.now().minusMonths(1)))
            .count());
        activity.put("announcementsThisMonth", myAnnouncements.stream()
            .filter(ann -> ann.getCreatedAt().isAfter(LocalDateTime.now().minusMonths(1)))
            .count());
            
        // Recent activities (last 10)
        List<Map<String, Object>> recentActivities = new ArrayList<>();
        
        // Add recent approvals
        myApprovals.stream()
            .sorted((r1, r2) -> r2.getRequestedAt().compareTo(r1.getRequestedAt()))
            .limit(5)
            .forEach(req -> {
                Map<String, Object> act = new HashMap<>();
                act.put("type", "approval");
                act.put("description", "Approved " + req.getEquipment().getName() + 
                       " request for " + req.getFarmer().getFirstName() + " " + req.getFarmer().getLastName());
                act.put("date", req.getRequestedAt());
                act.put("icon", "fas fa-check-circle");
                recentActivities.add(act);
            });
        
        // Add recent announcements
        myAnnouncements.stream()
            .sorted((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt()))
            .limit(5)
            .forEach(ann -> {
                Map<String, Object> act = new HashMap<>();
                act.put("type", "announcement");
                act.put("description", "Created announcement: " + ann.getTitle());
                act.put("date", ann.getCreatedAt().toLocalDate());
                act.put("icon", "fas fa-bullhorn");
                recentActivities.add(act);
            });
        
        // Sort all activities by date
        recentActivities.sort((a1, a2) -> {
            LocalDate date1 = (LocalDate) a1.get("date");
            LocalDate date2 = (LocalDate) a2.get("date");
            return date2.compareTo(date1);
        });
        
        activity.put("recentActivities", recentActivities.stream().limit(10).collect(Collectors.toList()));
        activity.put("success", true);
        
    } catch (Exception e) {
        System.err.println("Error fetching user activity: " + e.getMessage());
        e.printStackTrace();
        activity.put("error", "Failed to load activity data");
    }
    
    return activity;
}


}