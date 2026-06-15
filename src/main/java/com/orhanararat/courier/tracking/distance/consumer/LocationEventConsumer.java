package com.orhanararat.courier.tracking.distance.consumer;

import com.orhanararat.courier.tracking.distance.annotation.MessageTraceable;
import com.orhanararat.courier.tracking.distance.model.event.LocationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LocationEventConsumer {
    private final ApplicationEventPublisher publisher;

    @KafkaListener(
            topics = "${kafka.topics.location-events}",
            groupId = "${spring.kafka.consumer.group-id}",
            autoStartup = "true",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @MessageTraceable
    public void onLocationEvent(
            @Payload LocationEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            Acknowledgment ack) {

        log.debug("Distance consumer received event: courier={} delta={}m",
                event.getCourierId(), event.getDistanceFromPrevious());

        try {
            publisher.publishEvent(event);
            ack.acknowledge();
        } catch (Exception e) {
            throw new KafkaException(
                    String.format(
                            "Exception occurred at user created updated event for key: %s Ex: %s", event.getId(), e.getMessage()));
        }

    }
}
