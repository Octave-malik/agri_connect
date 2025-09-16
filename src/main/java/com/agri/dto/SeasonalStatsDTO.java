package com.agri.dto;

import lombok.Getter;

@Getter
public class SeasonalStatsDTO {
    private String season;
    private int approvedCount = 0;
    private int pendingCount = 0;
    private int rejectedCount = 0;
    private int totalCount = 0;

    public SeasonalStatsDTO(String season) {
        this.season = season;
    }

    public void incrementApproved() { approvedCount++; }
    public void incrementRejected() { rejectedCount++; }
    public void incrementPending() { pendingCount++; }
    public void incrementTotal() { totalCount++; }

    public double getApprovalRate() {
        return totalCount == 0 ? 0 : ((double) approvedCount / totalCount) * 100;
    }
}
