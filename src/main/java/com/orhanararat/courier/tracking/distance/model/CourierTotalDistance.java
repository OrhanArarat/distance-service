package com.orhanararat.courier.tracking.distance.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Document(collection = "courier_total_distances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CourierTotalDistance extends BaseEntity<UUID> implements Serializable {

    @Id
    private UUID id;

    @NotNull
    private Double totalDistanceMeters;

    @NotNull
    private Instant lastUpdated;

    private Long courierId;
}
