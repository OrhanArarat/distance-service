package com.orhanararat.courier.tracking.distance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TotalDistanceResponse {
    private Long courierId;
    private Double totalDistanceMeters;
    private Double totalDistanceKilometers;
    private Instant lastUpdated;
}
