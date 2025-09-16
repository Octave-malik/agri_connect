package com.agri.dto;

import lombok.Getter;

@Getter
public class EquipmentSeasonDTO {
    private String equipmentName;
    private int longRains = 0;
    private int shortRains = 0;
    private int drySeason = 0;

    public EquipmentSeasonDTO(String name) {
        this.equipmentName = name;
    }

    public void incrementLongRains() { longRains++; }
    public void incrementShortRains() { shortRains++; }
    public void incrementDrySeason() { drySeason++; }

    public int getTotal() {
        return longRains + shortRains + drySeason;
    }
}
