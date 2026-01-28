package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.enam.TripType;
import com.technonext.tripfinder.model.dto.request.ServiceCriteriaDTO;
import com.technonext.tripfinder.model.dto.response.SuggestedServiceTypeOptionNameDTO;

import java.util.List;

public class ServiceDetailsSearchConverter {

    public static List<ServiceCriteriaDTO> convertToServiceDetailsSearchDTOs(
            List<SuggestedServiceTypeOptionNameDTO> services) {
        return services.stream()
                .map(s -> new ServiceCriteriaDTO(
                        s.getServiceType(),
                        s.getServiceOption(),
                        s.getBookingType(),
                        s.getServiceCategory(),
                        s.getTripType(),
                        s.getScheduleType()))
                .toList();
    }
}
