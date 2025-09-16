package com.agri.repository;

import com.agri.model.EquipmentRequest;
import com.agri.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;

public interface EquipmentRequestRepository extends JpaRepository<EquipmentRequest, Long> {
        List<EquipmentRequest> findByFarmer(User farmer);
        Long countByApprovedById(Long officerId);

        // Add these methods to your EquipmentRequestRepository interface

        /**
         * Find all requests processed by a specific officer
         */
        List<EquipmentRequest> findByApprovedByIdOrderByRequestedAtDesc(Long officerId);

        /**
         * Find recent requests processed by officer with limit
         */
        @Query("SELECT er FROM EquipmentRequest er WHERE er.approvedBy.id = :officerId AND er.approved IS NOT NULL ORDER BY er.requestedAt DESC")
        List<EquipmentRequest> findRecentByOfficerId(@Param("officerId") Long officerId, Pageable pageable);

        /**
         * Count requests approved by officer today
         */
        @Query("SELECT COUNT(er) FROM EquipmentRequest er WHERE er.approvedBy.id = :officerId AND er.approved = true AND er.requestedAt = :date")
        Long countApprovedByOfficerToday(@Param("officerId") Long officerId, @Param("date") LocalDate date);

        /**
         * Count total approved requests by officer
         */
        Long countByApprovedByIdAndApproved(Long officerId, Boolean approved);

}


