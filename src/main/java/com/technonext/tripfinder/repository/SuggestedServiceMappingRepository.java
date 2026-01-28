package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.dto.response.ServiceConfigurationResponseDTO;
import com.technonext.tripfinder.model.dto.response.SuggestedServiceTypeOptionNameDTO;
import com.technonext.tripfinder.model.entity.SuggestedServiceMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface SuggestedServiceMappingRepository extends JpaRepository<SuggestedServiceMapping, Integer>, SuggestedServiceMappingCustomRepository {

    @Query("""
        SELECT new com.technonext.tripfinder.model.dto.response.SuggestedServiceTypeOptionNameDTO(
            ssm.serviceType, ssm.serviceOption, ssm.displayName,
            ssm.scheduleType, ssm.serviceCategory, ssm.bookingType, ssm.tripType,
            ss.suggestedServiceName, ss.suggestedServiceCode)
            FROM SuggestedServiceMapping ssm
            JOIN ssm.suggestedService ss
            WHERE (:tripType IS NULL OR ssm.tripType = :tripType)
            AND (:bookingType IS NULL OR ssm.bookingType = :bookingType)
            AND (:serviceCategory IS NULL OR ssm.serviceCategory = :serviceCategory)
            AND (:scheduleType IS NULL OR ssm.scheduleType = :scheduleType)
        """)
    List<SuggestedServiceTypeOptionNameDTO> findByTripType(
        @Param("tripType") TripType tripType,
        @Param("bookingType") BookingType bookingType,
        @Param("serviceCategory") ServiceCategory serviceCategory,
        @Param("scheduleType") ScheduleType scheduleType);


    List<SuggestedServiceMapping> findAllByServiceType(ServiceType serviceType);

    List<SuggestedServiceMapping> findAllByServiceTypeAndServiceOption(ServiceType serviceType, ServiceOption serviceOption);


    @Modifying
    @Transactional
    @Query("UPDATE SuggestedServiceMapping s SET s.isStAdminBoosted = false")
    int resetAllServiceTypeAdminBoostedFlags();

    @Modifying
    @Transactional
    @Query("UPDATE SuggestedServiceMapping s SET s.isStoAdminBoosted = false")
    int resetAllStoAdminBoostedFlags();

    @Query("""
    SELECT new com.technonext.tripfinder.model.dto.response.ServiceConfigurationResponseDTO(
        s.id,
        s.serviceType,
        s.serviceOption,
        s.bookingType,
        s.scheduleType,
        s.serviceCategory,
        s.tripType
    )
    FROM SuggestedServiceMapping s
    ORDER BY s.isStAdminBoosted DESC
    """)
    List<ServiceConfigurationResponseDTO> getServiceConfigurationsOrderedByStAdminBoost();

    @Query("""
    SELECT new com.technonext.tripfinder.model.dto.response.ServiceConfigurationResponseDTO(
        s.id,
        s.serviceType,
        s.serviceOption,
        s.bookingType,
        s.scheduleType,
        s.serviceCategory,
        s.tripType
    )
    FROM SuggestedServiceMapping s
    ORDER BY s.isStoAdminBoosted DESC
    """)
    List<ServiceConfigurationResponseDTO> getServiceConfigurationsOrderedByStoAdminBoost();

    @Query("""
    SELECT new com.technonext.tripfinder.model.dto.response.ServiceConfigurationResponseDTO(
        s.id,
        s.serviceType,
        s.serviceOption,
        s.bookingType,
        s.scheduleType,
        s.serviceCategory,
        s.tripType
    )
    FROM SuggestedServiceMapping s
    ORDER BY s.isStAdminBoosted DESC, s.isStoAdminBoosted DESC
    """)
    List<ServiceConfigurationResponseDTO> getServiceConfigurationsOrderedByBothStAndStoAdminBoost();
}
