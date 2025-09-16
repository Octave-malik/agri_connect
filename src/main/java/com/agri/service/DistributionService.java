package com.agri.service;

import com.agri.model.Distribution;
import com.agri.repository.DistributionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DistributionService {
    private final DistributionRepository distributionRepository;

    public List<Distribution> findAll() {
        return distributionRepository.findAll();
    }

    public List<Distribution> getAllDistributions() {
        return distributionRepository.findAll();
    }

    public Distribution save(Distribution distribution) {
        return distributionRepository.save(distribution);
    }

    public Optional<Distribution> findById(Long id) {
        return distributionRepository.findById(id);
    }

    public List<Distribution> findActiveDistributions() {
        return distributionRepository.findAll().stream()
                .filter(dist -> dist.getReturned() == null || !dist.getReturned())
                .toList();
    }

    public List<Distribution> findOverdueDistributions() {
        LocalDate today = LocalDate.now();
        return distributionRepository.findAll().stream()
                .filter(dist -> dist.getExpectedReturnDate() != null && 
                              dist.getExpectedReturnDate().isBefore(today) && 
                              (dist.getReturned() == null || !dist.getReturned()))
                .toList();
    }

    public void deleteById(Long id) {
        distributionRepository.deleteById(id);
    }

        // import java.time.LocalDate;
        // import java.util.stream.Collectors;

        // Add these methods to your DistributionService class (if not already present):
        public List<Distribution> findActiveDistributions() {
            return distributionRepository.findAll().stream()
                    .filter(dist -> dist.getReturned() == null || !dist.getReturned())
                    .collect(Collectors.toList());
        }

        public List<Distribution> findOverdueDistributions() {
            LocalDate today = LocalDate.now();
            return distributionRepository.findAll().stream()
                    .filter(dist -> dist.getExpectedReturnDate() != null && 
                                dist.getExpectedReturnDate().isBefore(today) && 
                                (dist.getReturned() == null || !dist.getReturned()))
                    .collect(Collectors.toList());
        }

        // Make sure this method exists in DistributionService:
        public Distribution save(Distribution distribution) {
            return distributionRepository.save(distribution);
        }
}