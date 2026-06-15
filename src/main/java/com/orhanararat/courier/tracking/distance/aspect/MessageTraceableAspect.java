package com.orhanararat.courier.tracking.distance.aspect;


import com.orhanararat.courier.tracking.distance.exception.TraceableException;
import com.orhanararat.courier.tracking.distance.model.couchbase.BrokerMessage;
import com.orhanararat.courier.tracking.distance.model.event.BaseEvent;
import com.orhanararat.courier.tracking.distance.service.CacheService;
import com.orhanararat.courier.tracking.distance.util.ObjectMapperUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;


@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class MessageTraceableAspect {

    private final CacheService cacheService;

    private final ObjectMapperUtil objectMapperUtil;

    public static final String HYPHEN = "-";

    @SuppressWarnings("checkstyle:IllegalThrows")
    @Around(
            value = "@annotation(com.orhanararat.courier.tracking.distance.annotation.MessageTraceable) && args(topic, partition, offset, event)",
            argNames = "joinPoint,topic,partition,offset,event"
    )
    public Object aroundMessageTraceable(ProceedingJoinPoint joinPoint, String topic, String partition,
                                         String offset, BaseEvent event) throws Throwable {
        var id = topic + HYPHEN + event.getId();
        var message = objectMapperUtil.toJson(event);
        log.info("Receive starting message {} with keys {}, partition {} and offset {}", message, id, partition, offset);

        createIfNotExists(id);

        Object result;
        try {
            result = joinPoint.proceed();
            log.info("Finished processing message {} with keys {}, partition {}, offset {}", message, id, partition, offset);

        } catch (Throwable throwable) {
            updateMessage(id);
            log.error("An error occurred while processing. ID : {} Error details: {}", id, throwable.getMessage());
            throw throwable;
        }
        return result;
    }

    private void createIfNotExists(String id) {

        cacheService.findById(id).ifPresentOrElse(existingMessage -> {
                    if (existingMessage.isSuccess()) {
                        throw new TraceableException("Message has already been processed. Key:" + id);
                    }
                    existingMessage.setSuccess(true);
                    cacheService.saveBrokerMessage(existingMessage);
                }, () -> cacheService.saveBrokerMessage(
                        BrokerMessage.builder()
                                .id(id)
                                .success(true)
                                .build()
                )
        );
    }

    private void updateMessage(String id) {
        cacheService.findById(id)
                .ifPresent(message -> {
                    message.setSuccess(false);
                    cacheService.saveBrokerMessage(message);
                });
    }
}
