package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.model.dto.SuggestedServiceTypeOptionDTO;
import com.technonext.tripfinder.model.entity.SuggestedService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface SuggestedServiceRepository extends JpaRepository<SuggestedService, Integer> {
    Optional<SuggestedService> findBySuggestedServiceCode(String suggestedServiceCode);

    List<SuggestedService> findAllByOrderByIsAdminBoostedDesc();

    @Modifying
    @Transactional
    @Query("UPDATE SuggestedService s SET s.isAdminBoosted = false")
    int resetAllAdminBoostedFlags();

    @Query("""
        SELECT DISTINCT new com.technonext.tripfinder.model.dto.SuggestedServiceTypeOptionDTO(ss.suggestedServiceCode, ssm.serviceType, ssm.serviceOption)
               FROM SuggestedServiceMapping ssm
               JOIN ssm.suggestedService ss
        """)
    List<SuggestedServiceTypeOptionDTO> findSuggestedServiceWithOptions();
}
