package com.orhanararat.courier.tracking.distance.handler;

import com.orhanararat.courier.tracking.distance.model.event.LocationEvent;
import com.orhanararat.courier.tracking.distance.service.DistanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class LocationEventHandler implements EventHandler<LocationEvent> {

    private final DistanceService distanceService;

    @Override
    public void handle(LocationEvent event) {
        try {
            distanceService.accumulateDistance(event);
        } catch (Exception ex) {
            log.error("Error accumulating distance for courier={}", event.getCourierId(), ex);
        }
    }
}
