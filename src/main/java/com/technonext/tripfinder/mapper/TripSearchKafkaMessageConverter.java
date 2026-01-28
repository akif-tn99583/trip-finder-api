package com.technonext.tripfinder.mapper;

import com.technonext.tripfinder.model.dto.request.TripSearchKafkaMessageDTO;
import com.technonext.tripfinder.model.dto.request.TripSearchRequestDTO;
import com.technonext.tripfinder.model.dto.response.CityResponseDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TripSearchKafkaMessageConverter {

    public static TripSearchKafkaMessageDTO convertToKafkaMessage(TripSearchRequestDTO request, List<CityResponseDTO> cityResponse) {
        TripSearchKafkaMessageDTO kafkaMessage = new TripSearchKafkaMessageDTO();
        BeanUtils.copyProperties(request, kafkaMessage);

        TripSearchKafkaMessageDTO.TripDetails tripDetails = new TripSearchKafkaMessageDTO.TripDetails();
        BeanUtils.copyProperties(request.getTripDetails(), tripDetails);
        kafkaMessage.setTripDetails(tripDetails);
        kafkaMessage.setCity(cityResponse);
        kafkaMessage.setTripSearchId(request.getTripSearchId().toString());

        return kafkaMessage;
    }
}

