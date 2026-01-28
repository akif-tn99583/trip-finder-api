package com.technonext.tripfinder.repository;

import com.technonext.tripfinder.enam.*;
import com.technonext.tripfinder.model.entity.SuggestedServiceMapping;

import java.util.List;

public interface SuggestedServiceMappingCustomRepository {
    List<SuggestedServiceMapping> search(
            List<ServiceType> serviceTypeList,
            List<ServiceOption> serviceOptionList,
            List<BookingType> bookingTypeList,
            List<ScheduleType> scheduleTypeList,
            List<ServiceCategory> serviceCategoryList,
            List<TripType> tripTypeList
    );

    Long countSearch(
            List<ServiceType> serviceTypeList,
            List<ServiceOption> serviceOptionList,
            List<BookingType> bookingTypeList,
            List<ScheduleType> scheduleTypeList,
            List<ServiceCategory> serviceCategoryList,
            List<TripType> tripTypeList);

    void deleteMatchedSuggestedServiceMapping(
            ServiceType serviceType,
            ServiceOption serviceOption,
            BookingType bookingType,
            ScheduleType scheduleType,
            ServiceCategory serviceCategory,
            TripType tripType);
}
