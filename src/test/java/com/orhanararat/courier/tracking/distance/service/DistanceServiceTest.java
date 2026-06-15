package com.orhanararat.courier.tracking.distance.service;

import com.orhanararat.courier.tracking.distance.dto.TotalDistanceResponse;
import com.orhanararat.courier.tracking.distance.dto.projection.CourierTotalDistanceSummaryProjectionDto;
import com.orhanararat.courier.tracking.distance.model.CourierTotalDistance;
import com.orhanararat.courier.tracking.distance.model.event.LocationEvent;
import com.orhanararat.courier.tracking.distance.repository.CourierTotalDistanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DistanceServiceTest {

    @Mock
    private CourierTotalDistanceRepository distanceRepository;

    @InjectMocks
    private DistanceService distanceService;

    private LocationEvent event;

    @BeforeEach
    void setUp() {
        event = LocationEvent.builder()
                .courierId(1L)
                .distanceFromPrevious(200.0)
                .time(Instant.now())
                .build();
    }

    @Test
    void accumulateDistance_nullDelta_doesNotSave() {
        event.setDistanceFromPrevious(null);

        distanceService.accumulateDistance(event);

        verifyNoInteractions(distanceRepository);
    }

    @Test
    void accumulateDistance_zeroDelta_doesNotSave() {
        event.setDistanceFromPrevious(0.0);

        distanceService.accumulateDistance(event);

        verifyNoInteractions(distanceRepository);
    }

    @Test
    void accumulateDistance_negativeDelta_doesNotSave() {
        event.setDistanceFromPrevious(-50.0);

        distanceService.accumulateDistance(event);

        verifyNoInteractions(distanceRepository);
    }

    @Test
    void accumulateDistance_existingRecord_accumulatesDistance() {
        CourierTotalDistance existing = CourierTotalDistance.builder()
                .courierId(1L)
                .totalDistanceMeters(500.0)
                .build();

        when(distanceRepository.findByCourierId(1L)).thenReturn(Optional.of(existing));

        distanceService.accumulateDistance(event);

        assertThat(existing.getTotalDistanceMeters()).isEqualTo(700.0);
        verify(distanceRepository).save(existing);
    }

    @Test
    void accumulateDistance_noExistingRecord_createsNewEntry() {
        when(distanceRepository.findByCourierId(1L)).thenReturn(Optional.empty());

        distanceService.accumulateDistance(event);

        verify(distanceRepository).save(argThat(saved ->
                saved.getCourierId().equals(1L)
                        && saved.getTotalDistanceMeters().equals(200.0)
                        && saved.getId() != null
                        && saved.getLastUpdated() != null
        ));
    }


    @Test
    void getTotalTravelDistance_recordExists_returnsTotal() {
        CourierTotalDistance distance = CourierTotalDistance.builder()
                .totalDistanceMeters(1500.0)
                .build();

        when(distanceRepository.findByCourierId(1L)).thenReturn(Optional.of(distance));

        Double result = distanceService.getTotalTravelDistance(1L);

        assertThat(result).isEqualTo(1500.0);
    }

    @Test
    void getTotalTravelDistance_noRecord_returnsZero() {
        when(distanceRepository.findByCourierId(1L)).thenReturn(Optional.empty());

        Double result = distanceService.getTotalTravelDistance(1L);

        assertThat(result).isEqualTo(0.0);
    }


    @Test
    void getTotalDistanceResponse_projectionExists_returnsMappedResponse() {
        Instant lastUpdated = Instant.now();
        CourierTotalDistanceSummaryProjectionDto projection = CourierTotalDistanceSummaryProjectionDto.builder()
                .totalDistanceMeters(3000.0)
                .lastUpdated(lastUpdated)
                .build();

        when(distanceRepository.findByCourierIdSummaryProjectionDto(1L))
                .thenReturn(Optional.of(projection));

        TotalDistanceResponse result = distanceService.getTotalDistanceResponse(1L);

        assertThat(result.getCourierId()).isEqualTo(1L);
        assertThat(result.getTotalDistanceMeters()).isEqualTo(3000.0);
        assertThat(result.getTotalDistanceKilometers()).isEqualTo(3.0);
        assertThat(result.getLastUpdated()).isEqualTo(lastUpdated);
    }

    @Test
    void getTotalDistanceResponse_noProjection_returnsDefaults() {
        when(distanceRepository.findByCourierIdSummaryProjectionDto(1L))
                .thenReturn(Optional.empty());

        Instant before = Instant.now();
        TotalDistanceResponse result = distanceService.getTotalDistanceResponse(1L);
        Instant after = Instant.now();

        assertThat(result.getCourierId()).isEqualTo(1L);
        assertThat(result.getTotalDistanceMeters()).isEqualTo(0.0);
        assertThat(result.getTotalDistanceKilometers()).isEqualTo(0.0);
        assertThat(result.getLastUpdated()).isBetween(before, after);
    }

    @Test
    @DisplayName("Kilometre dönüşümü doğru hesaplanır")
    void getTotalDistanceResponse_kilometersCalculatedCorrectly() {
        CourierTotalDistanceSummaryProjectionDto projection = CourierTotalDistanceSummaryProjectionDto.builder()
                .totalDistanceMeters(5500.0)
                .lastUpdated(Instant.now())
                .build();

        when(distanceRepository.findByCourierIdSummaryProjectionDto(1L))
                .thenReturn(Optional.of(projection));

        TotalDistanceResponse result = distanceService.getTotalDistanceResponse(1L);

        assertThat(result.getTotalDistanceKilometers()).isEqualTo(5.5);
    }
}
