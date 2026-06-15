package com.orhanararat.courier.tracking.distance.controller;

import com.orhanararat.courier.tracking.distance.dto.TotalDistanceResponse;
import com.orhanararat.courier.tracking.distance.service.DistanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/distances")
@RequiredArgsConstructor
public class DistanceController {

    private final DistanceService distanceService;

    @GetMapping("/{courierId}/total")
    public ResponseEntity<TotalDistanceResponse> getTotalDistance(
            @PathVariable("courierId") Long courierId) {
        return ResponseEntity.ok(distanceService.getTotalDistanceResponse(courierId));
    }
}
