package com.orhanararat.courier.tracking.distance.handler;

import org.springframework.context.event.EventListener;

public interface EventHandler<T> {

    @EventListener
    void handle(T event);
}
