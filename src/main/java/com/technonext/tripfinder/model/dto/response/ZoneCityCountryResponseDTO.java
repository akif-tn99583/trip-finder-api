package com.technonext.tripfinder.model.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.technonext.tripfinder.enam.ServiceType;
import com.technonext.tripfinder.enam.ZoneCategory;
import com.technonext.tripfinder.enam.ZoneTag;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO representing a zone along with associated city and country information")
public class ZoneCityCountryResponseDTO {

    @JsonProperty("zone_city_country_responses")
    List<ZoneCityCountryResponse> zoneCityCountryResponses;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ZoneCityCountryResponse{

        @JsonProperty("service_type")
        @Schema(description = "Service type like car, bike, cng")
        private ServiceType serviceType;

        @JsonProperty("country")
        @Schema(description = "Geofence information of the country")
        private CountryDTO country;

        @JsonProperty("city")
        @Schema(description = "Geofence information of the city")
        private CityDTO city;

        @JsonProperty("zone_list")
        @Schema(description = "Geofence information of the list of zone")
        private List<ZoneDTO> zoneList;


        @Getter
        @Setter
        @SuperBuilder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Geofence {

            @JsonProperty("id")
            private Long id;

            @JsonProperty("name")
            private String name;

            @JsonProperty("code")
            private String code;
        }

        @Getter
        @Setter
        @SuperBuilder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CountryDTO extends Geofence {

            @JsonProperty("dialing_code")
            private String dialingCode;
        }

        @Getter
        @Setter
        @SuperBuilder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class CityDTO extends Geofence {

            @JsonProperty("global_code")
            private String globalCode;
        }

        @Getter
        @Setter
        @SuperBuilder
        @NoArgsConstructor
        public static class ZoneDTO extends Geofence {

        }
    }

    @JsonIgnore
    @JsonProperty("stoppage_order")
    private Integer stoppageOrder;

}
