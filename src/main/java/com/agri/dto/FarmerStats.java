package com.agri.dto;

public class FarmerStats {
    private Long totalRequests;
    private Long approved;
    private Long rejected;

    public FarmerStats(Long totalRequests, Long approved, Long rejected) {
        this.totalRequests = totalRequests;
        this.approved = approved;
        this.rejected = rejected;
    }

    public Long getTotalRequests() {
        return totalRequests;
    }

    public Long getApproved() {
        return approved;
    }

    public Long getRejected() {
        return rejected;
    }
}
