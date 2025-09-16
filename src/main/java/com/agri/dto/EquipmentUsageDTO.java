package com.agri.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for equipment usage statistics
 * Used in equipment usage reports to show which equipment is most requested
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EquipmentUsageDTO {
    private String equipmentName;
    private Integer requestCount;
    private Double percentage;
    
    // Constructor for manual calculation fallback
    public EquipmentUsageDTO(String equipmentName, Integer requestCount) {
        this.equipmentName = equipmentName;
        this.requestCount = requestCount;
        this.percentage = 0.0; // Will be calculated if needed
    }
}