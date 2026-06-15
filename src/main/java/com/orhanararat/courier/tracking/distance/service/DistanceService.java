package com.orhanararat.courier.tracking.distance.service;

import com.orhanararat.courier.tracking.distance.dto.TotalDistanceResponse;
import com.orhanararat.courier.tracking.distance.model.CourierTotalDistance;
import com.orhanararat.courier.tracking.distance.model.event.LocationEvent;
import com.orhanararat.courier.tracking.distance.repository.CourierTotalDistanceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DistanceService {

    private final CourierTotalDistanceRepository distanceRepository;

    @Transactional
    public void accumulateDistance(LocationEvent event) {
        if (event.getDistanceFromPrevious() == null || event.getDistanceFromPrevious() <= 0) {
            log.debug("No distance delta for courier={} (first location or zero movement)",
                    event.getCourierId());
            return;
        }

        var byCourierId = distanceRepository.findByCourierId(event.getCourierId());

        byCourierId
                .ifPresentOrElse(distanceInfo -> {
                            distanceInfo.setTotalDistanceMeters(distanceInfo.getTotalDistanceMeters()
                                    + event.getDistanceFromPrevious());
                            distanceRepository.save(distanceInfo);
                        },
                        () ->
                                distanceRepository.save(CourierTotalDistance.builder()
                                        .id(UUID.randomUUID())
                                        .totalDistanceMeters(event.getDistanceFromPrevious())
                                        .lastUpdated(Instant.now())
                                        .courierId(event.getCourierId())
                                        .build()));

        log.debug("Accumulated {}m for courier={}, new event at {}",
                event.getDistanceFromPrevious(), event.getCourierId(), event.getTime());
    }

    public Double getTotalTravelDistance(Long courierId) {
        return distanceRepository.findByCourierId(courierId)
                .map(CourierTotalDistance::getTotalDistanceMeters)
                .orElse(0.0);
    }

    public TotalDistanceResponse getTotalDistanceResponse(Long courierId) {
        var projectionDto =
                distanceRepository.findByCourierIdSummaryProjectionDto(courierId);
        double totalMeters;
        Instant lastUpdated;
        if (projectionDto.isPresent()) {
            totalMeters = projectionDto.get().getTotalDistanceMeters();
            lastUpdated = projectionDto.get().getLastUpdated();
        } else {
            totalMeters = 0.0;
            lastUpdated = Instant.now();
        }

        return TotalDistanceResponse.builder()
                .courierId(courierId)
                .totalDistanceMeters(totalMeters)
                .totalDistanceKilometers(totalMeters / 1000.0)
                .lastUpdated(lastUpdated)
                .build();
    }
}
