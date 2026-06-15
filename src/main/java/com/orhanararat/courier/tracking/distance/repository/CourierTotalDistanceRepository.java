package com.orhanararat.courier.tracking.distance.repository;

import com.orhanararat.courier.tracking.distance.dto.projection.CourierTotalDistanceSummaryProjectionDto;
import com.orhanararat.courier.tracking.distance.model.CourierTotalDistance;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourierTotalDistanceRepository extends MongoRepository<CourierTotalDistance, UUID> {

    Optional<CourierTotalDistance> findByCourierId(Long courierId);

    @Query(value = "{'courierId': ?0, 'deleted': false}",
            fields = "{totalDistanceMeters: 1, lastUpdated: 1}")
    Optional<CourierTotalDistanceSummaryProjectionDto> findByCourierIdSummaryProjectionDto(Long courierId);
}
