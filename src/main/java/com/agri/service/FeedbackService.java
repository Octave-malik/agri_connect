package com.agri.service;
import java.util.Map;
import java.util.stream.Collectors;
import com.agri.model.Feedback;
import com.agri.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for managing feedback operations.
 * Handles all business logic related to farmer feedback processing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FeedbackService {
    
    private final FeedbackRepository feedbackRepository;

    /**
     * Saves feedback to the database with proper validation.
     * 
     * @param feedback The feedback entity to save
     * @return The saved feedback entity
     * @throws IllegalArgumentException if feedback is null or invalid
     */
    @Transactional
    public Feedback saveFeedback(Feedback feedback) {
        if (feedback == null) {
            throw new IllegalArgumentException("Feedback cannot be null");
        }
        
        if (feedback.getContent() == null || feedback.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("Feedback content cannot be empty");
        }
        
        // Ensure default approval status if not set
        if (feedback.getApproved() == null) {
            feedback.setApproved(false); // Default to not approved
        }
        
        log.info("Saving feedback from farmer: {}", 
                feedback.getFarmer() != null ? feedback.getFarmer().getUsername() : "Unknown");
        
        return feedbackRepository.save(feedback);
    }

    /**
     * Retrieves all feedback entries sorted by creation date (newest first).
     * 
     * @return List of all feedback entries
     */
    public List<Feedback> getAllFeedback() {
        log.debug("Retrieving all feedback entries");
        List<Feedback> feedbackList = feedbackRepository.findAll();
        
        // Sort by creation date descending (newest first)
        feedbackList.sort((f1, f2) -> {
            if (f1.getCreatedAt() == null && f2.getCreatedAt() == null) return 0;
            if (f1.getCreatedAt() == null) return 1;
            if (f2.getCreatedAt() == null) return -1;
            return f2.getCreatedAt().compareTo(f1.getCreatedAt());
        });
        
        log.info("Retrieved {} feedback entries", feedbackList.size());
        return feedbackList;
    }

    /**
     * Finds feedback by ID with proper error handling.
     * 
     * @param id The feedback ID to search for
     * @return Optional containing the feedback if found
     */
    public Optional<Feedback> findByIdOptional(Long id) {
        if (id == null) {
            log.warn("Attempted to find feedback with null ID");
            return Optional.empty();
        }
        
        return feedbackRepository.findById(id);
    }

    /**
     * Finds feedback by ID, returns null if not found.
     * 
     * @param id The feedback ID to search for
     * @return The feedback entity or null if not found
     */
    public Feedback findById(Long id) {
        return findByIdOptional(id).orElse(null);
    }

    /**
     * Approves feedback by ID.
     * 
     * @param id The feedback ID to approve
     * @return true if feedback was approved, false if not found
     */
    @Transactional
    public boolean approveFeedback(Long id) {
        Optional<Feedback> feedbackOpt = findByIdOptional(id);
        
        if (feedbackOpt.isPresent()) {
            Feedback feedback = feedbackOpt.get();
            feedback.setApproved(true);
            feedbackRepository.save(feedback);
            
            log.info("Approved feedback ID: {} from farmer: {}", 
                    id, feedback.getFarmer() != null ? feedback.getFarmer().getUsername() : "Unknown");
            return true;
        }
        
        log.warn("Attempted to approve non-existent feedback ID: {}", id);
        return false;
    }

    /**
     * Rejects feedback by ID.
     * 
     * @param id The feedback ID to reject
     * @return true if feedback was rejected, false if not found
     */
    @Transactional
    public boolean rejectFeedback(Long id) {
        Optional<Feedback> feedbackOpt = findByIdOptional(id);
        
        if (feedbackOpt.isPresent()) {
            Feedback feedback = feedbackOpt.get();
            feedback.setApproved(false);
            feedbackRepository.save(feedback);
            
            log.info("Rejected feedback ID: {} from farmer: {}", 
                    id, feedback.getFarmer() != null ? feedback.getFarmer().getUsername() : "Unknown");
            return true;
        }
        
        log.warn("Attempted to reject non-existent feedback ID: {}", id);
        return false;
    }

    /**
     * Gets count of pending feedback (not yet approved/rejected).
     * 
     * @return Number of pending feedback entries
     */
    public long getPendingFeedbackCount() {
        return getAllFeedback().stream()
                .filter(feedback -> feedback.getApproved() == null)
                .count();
    }

    /**
     * Gets count of approved feedback.
     * 
     * @return Number of approved feedback entries
     */
    public long getApprovedFeedbackCount() {
        return getAllFeedback().stream()
                .filter(feedback -> feedback.getApproved() != null && feedback.getApproved())
                .count();
    }

        // REPORT: Feedback summary by status
    public Map<String, Long> getFeedbackStatusSummary() {
        return getAllFeedback().stream()
            .collect(Collectors.groupingBy(
                fb -> {
                    Boolean approved = fb.getApproved();
                    if (approved == null) return "Pending";
                    return approved ? "Approved" : "Rejected";
                },
                Collectors.counting()
            ));
    }
}