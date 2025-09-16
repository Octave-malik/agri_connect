package com.agri.service;

import com.agri.model.Season;
import com.agri.repository.SeasonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeasonService {

    private final SeasonRepository seasonRepository;

    public List<Season> getAllSeasons() {
        return seasonRepository.findAll();
    }

    public Season.SeasonName resolveSeason(LocalDate date) {
        int month = date.getMonthValue();
        return seasonRepository.findAll().stream()
            .filter(s -> month >= s.getStartDate() && month <= s.getEndDate())
            .map(Season::getName)
            .findFirst()
            .orElse(null); // Do not use UNKNOWN. Null means no match.
    }

    // Add this method to your SeasonService class
    public Season getCurrentSeason() {
        // Get current month
        int currentMonth = LocalDate.now().getMonthValue();
        
        // Based on your seasons data:
        // LONG_RAINS: months 3-5 (March-May)
        // SHORT_RAINS: months 9-12 (Sept-Dec) 
        // DRY_SEASON: months 6-8 (June-Aug)
        // OFF_SEASON: months 1-2 (Jan-Feb)
        
        if (currentMonth >= 3 && currentMonth <= 5) {
            return findByName("LONG_RAINS");
        } else if (currentMonth >= 9 && currentMonth <= 12) {
            return findByName("SHORT_RAINS");
        } else if (currentMonth >= 6 && currentMonth <= 8) {
            return findByName("DRY_SEASON");
        } else {
            return findByName("OFF_SEASON");
        }
    }

    public Season findByName(String name) {
        // Assuming you have a method to find by name, or implement this:
        return seasonRepository.findByName(name)
            .orElse(seasonRepository.findAll().get(0)); // fallback to first season
    }

}
