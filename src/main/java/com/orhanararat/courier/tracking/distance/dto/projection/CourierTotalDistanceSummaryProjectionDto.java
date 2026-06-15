package com.orhanararat.courier.tracking.distance.dto.projection;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourierTotalDistanceSummaryProjectionDto {

    private Double totalDistanceMeters;

    private Instant lastUpdated;
}
