package com.agri.controller;

import com.agri.dto.EquipmentUsageDTO;
import com.agri.model.Announcement;
import com.agri.model.EquipmentRequest;
import com.agri.model.Feedback;
import com.agri.model.User;
import com.agri.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import lombok.extern.slf4j.Slf4j;
import java.util.Collections;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final UserService userService;
    private final EquipmentService equipmentService;
    private final FeedbackService feedbackService;
    private final AnnouncementService announcementService;
    private final EquipmentRequestService equipmentRequestService;
    private final PasswordEncoder passwordEncoder;

    // --- Admin Dashboard ---
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        try {
            model.addAttribute("officers", userService.getUsersByRole(User.Role.OFFICER));
            model.addAttribute("farmers", userService.getUsersByRole(User.Role.FARMER));
            model.addAttribute("equipmentList", equipmentService.getAllEquipment());
            model.addAttribute("feedbackList", feedbackService.getAllFeedback());
            model.addAttribute("announcements", announcementService.getAllAnnouncements());
            log.info("Admin dashboard loaded successfully");
            return "admin/admin_dashboard";
        } catch (Exception e) {
            log.error("Error loading admin dashboard: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load dashboard data");
            return "admin/admin_dashboard";
        }
    }
    

    // --- FIXED: Reports Dashboard Mapping ---
    @GetMapping("/reports")
    public String reportsDashboard(Model model) {
        try {
            long totalRequests = equipmentRequestService.getAllRequests().size();
            long totalFeedback = feedbackService.getAllFeedback().size();
            long totalFarmers = userService.getUsersByRole(com.agri.model.User.Role.FARMER).size();
            long totalOfficers = userService.getUsersByRole(com.agri.model.User.Role.OFFICER).size();

            long pendingRequests = equipmentRequestService.getAllRequests().stream()
                .filter(req -> req.getApproved() == null)
                .count();
            long pendingFeedback = feedbackService.getPendingFeedbackCount();

            model.addAttribute("totalRequests", totalRequests);
            model.addAttribute("totalFeedback", totalFeedback);
            model.addAttribute("totalFarmers", totalFarmers);
            model.addAttribute("totalOfficers", totalOfficers);
            model.addAttribute("pendingRequests", pendingRequests);
            model.addAttribute("pendingFeedback", pendingFeedback);

            log.info("Reports index dashboard loaded");
            return "admin/reports/index";
        } catch (Exception e) {
            log.error("Error loading reports index: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load dashboard data");
            return "admin/reports/index";
        }
    }


    // --- Show form to register officer ---
    @GetMapping("/create-government")
    public String showOfficerForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/create-government";
    }

    // --- View list of farmers ---
    @GetMapping("/view-farmers")
    public String viewFarmers(Model model) {
        try {
            List<User> farmers = userService.getUsersByRole(User.Role.FARMER);
            model.addAttribute("farmers", farmers);
            log.info("Loaded {} farmers", farmers.size());
            return "admin/view-farmers";
        } catch (Exception e) {
            log.error("Error loading farmers: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load farmers data");
            return "admin/view-farmers";
        }
    }

    // --- View equipment requests ---
    @GetMapping("/view-requests")
    public String viewRequests(Model model) {
        try {
            List<EquipmentRequest> requests = equipmentRequestService.getAllRequests();
            model.addAttribute("requests", requests);
            log.info("Loaded {} equipment requests", requests.size());
            return "admin/view-requests";
        } catch (Exception e) {
            log.error("Error loading requests: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load requests data");
            return "admin/view-requests";
        }
    }

    // --- Approve or reject equipment requests ---
    @GetMapping("/approve-request/{id}")
    public String approveRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            EquipmentRequest request = equipmentRequestService.getById(id);
            if (request != null) {
                request.setApproved(true);
                equipmentRequestService.saveRequest(request);
                redirectAttributes.addFlashAttribute("successMessage", "Request approved successfully");
                log.info("Request {} approved", id);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Request not found");
                log.warn("Attempted to approve non-existent request: {}", id);
            }
        } catch (Exception e) {
            log.error("Error approving request {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to approve request");
        }
        return "redirect:/admin/view-requests";
    }

    @GetMapping("/reject-request/{id}")
    public String rejectRequest(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            EquipmentRequest request = equipmentRequestService.getById(id);
            if (request != null) {
                request.setApproved(false);
                equipmentRequestService.saveRequest(request);
                redirectAttributes.addFlashAttribute("successMessage", "Request rejected successfully");
                log.info("Request {} rejected", id);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Request not found");
                log.warn("Attempted to reject non-existent request: {}", id);
            }
        } catch (Exception e) {
            log.error("Error rejecting request {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to reject request");
        }
        return "redirect:/admin/view-requests";
    }

    @GetMapping("/view-announcements")
    public String viewAnnouncements(Model model) {
        try {
            List<Announcement> announcements = announcementService.getAllAnnouncements();
            model.addAttribute("announcements", announcements);
            log.info("Loaded {} announcements", announcements.size());
            return "admin/view-announcements";
        } catch (Exception e) {
            log.error("Error loading announcements: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load announcements");
            return "admin/view-announcements";
        }
    }

    @GetMapping("/create-announcement")
    public String showAnnouncementForm(Model model) {
        model.addAttribute("announcement", new Announcement());
        return "admin/create-announcement";
    }

    @PostMapping("/create-announcement")
    public String submitAnnouncement(@ModelAttribute("announcement") Announcement announcement, 
                                   RedirectAttributes redirectAttributes) {
        try {
            // Validate required fields
            if (announcement.getMessage() == null || announcement.getMessage().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Message is required");
                return "redirect:/admin/create-announcement";
            }

            // Set admin user (TODO: Get from security context instead of hardcoding)
            User admin = userService.findById(4L).orElse(null);
            if (admin != null) {
                announcement.setCreatedBy(admin);
            }

            // Generate title if not provided
            if (announcement.getTitle() == null || announcement.getTitle().trim().isEmpty()) {
                String preview = announcement.getMessage().length() > 30
                        ? announcement.getMessage().substring(0, 30) + "..."
                        : announcement.getMessage();
                announcement.setTitle("Announcement - " + preview);
            }

            announcement.setCreatedAt(LocalDateTime.now());
            announcementService.save(announcement);
            redirectAttributes.addFlashAttribute("successMessage", "Announcement created successfully");
            log.info("Announcement created: {}", announcement.getTitle());
            
            return "redirect:/admin/view-announcements";
        } catch (Exception e) {
            log.error("Error creating announcement: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create announcement");
            return "redirect:/admin/create-announcement";
        }
    }

    // --- Delete announcement ---
    @GetMapping("/delete-announcement/{id}")
    public String deleteAnnouncement(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            announcementService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Announcement deleted successfully");
            log.info("Announcement {} deleted", id);
        } catch (Exception e) {
            log.error("Error deleting announcement {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete announcement");
        }
        return "redirect:/admin/view-announcements";
    }

    // --- Show form to edit announcement ---
    @GetMapping("/edit-announcement/{id}")
    public String editAnnouncementForm(@PathVariable Long id, Model model) {
        try {
            Announcement announcement = announcementService.findById(id);
            if (announcement == null) {
                model.addAttribute("error", "Announcement not found");
                return "redirect:/admin/view-announcements";
            }
            model.addAttribute("announcement", announcement);
            return "admin/edit-announcement";
        } catch (Exception e) {
            log.error("Error loading announcement {} for edit: {}", id, e.getMessage(), e);
            model.addAttribute("error", "Failed to load announcement");
            return "redirect:/admin/view-announcements";
        }
    }

    @PostMapping("/edit-announcement/{id}")
    public String updateAnnouncement(@PathVariable Long id, 
                                   @ModelAttribute Announcement updated,
                                   RedirectAttributes redirectAttributes) {
        try {
            Announcement existing = announcementService.findById(id);
            if (existing == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Announcement not found");
                return "redirect:/admin/view-announcements";
            }
            
            existing.setTitle(updated.getTitle());
            existing.setMessage(updated.getMessage());
            existing.setVisibleTo(updated.getVisibleTo());
            announcementService.save(existing);
            
            redirectAttributes.addFlashAttribute("successMessage", "Announcement updated successfully");
            log.info("Announcement {} updated", id);
            
            return "redirect:/admin/view-announcements";
        } catch (Exception e) {
            log.error("Error updating announcement {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update announcement");
            return "redirect:/admin/edit-announcement/" + id;
        }
    }
    
    // --- View feedback ---
    @GetMapping("/view-feedback")
    public String viewFeedback(Model model) {
        try {
            List<Feedback> feedbackList = feedbackService.getAllFeedback();
            model.addAttribute("feedbackList", feedbackList);
            log.info("Loaded {} feedback entries", feedbackList.size());
            return "admin/view-feedback";
        } catch (Exception e) {
            log.error("Error loading feedback: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load feedback");
            return "admin/view-feedback";
        }
    }

    @GetMapping("/approve-feedback/{id}")
    public String approveFeedback(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean success = feedbackService.approveFeedback(id);
            if (success) {
                redirectAttributes.addFlashAttribute("successMessage", "Feedback approved successfully");
                log.info("Feedback {} approved", id);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Feedback not found");
                log.warn("Attempted to approve non-existent feedback: {}", id);
            }
        } catch (Exception e) {
            log.error("Error approving feedback {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to approve feedback");
        }
        return "redirect:/admin/view-feedback";
    }

    @GetMapping("/reject-feedback/{id}")
    public String rejectFeedback(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            boolean success = feedbackService.rejectFeedback(id);
            if (success) {
                redirectAttributes.addFlashAttribute("successMessage", "Feedback rejected successfully");
                log.info("Feedback {} rejected", id);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Feedback not found");
                log.warn("Attempted to reject non-existent feedback: {}", id);
            }
        } catch (Exception e) {
            log.error("Error rejecting feedback {}: {}", id, e.getMessage(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to reject feedback");
        }
        return "redirect:/admin/view-feedback";
    }

    // --- Process officer registration ---
    @PostMapping("/create-government")
    public String registerOfficer(@ModelAttribute("user") User user, Model model) {
        try {
            // Input validation
            if (user.getEmail() == null || user.getUsername() == null || user.getPassword() == null) {
                model.addAttribute("error", "All fields are required.");
                return "admin/create-government";
            }

            if (userService.findByEmail(user.getEmail()).isPresent()) {
                model.addAttribute("error", "Email already exists.");
                return "admin/create-government";
            }

            // Set role and encode password
            user.setRole(User.Role.OFFICER);
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userService.saveUser(user);

            model.addAttribute("message", "Government officer registered successfully.");
            model.addAttribute("user", new User()); // Clear form
            log.info("Officer registered: {}", user.getEmail());
            
            return "admin/create-government";
        } catch (Exception e) {
            log.error("Error registering officer: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to register officer. Please try again.");
            return "admin/create-government";
        }
    }

    // --- View officers list ---
    @GetMapping("/view-officers")
    public String listOfficers(Model model) {
        try {
            List<User> officers = userService.getUsersByRole(User.Role.OFFICER);
            model.addAttribute("officers", officers);
            log.info("Loaded {} officers", officers.size());
            return "admin/view-officers";
        } catch (Exception e) {
            log.error("Error loading officers: {}", e.getMessage(), e);
            model.addAttribute("error", "Failed to load officers data");
            return "admin/view-officers";
        }
    }

}