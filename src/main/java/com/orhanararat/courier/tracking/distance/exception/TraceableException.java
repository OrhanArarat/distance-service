package com.orhanararat.courier.tracking.distance.exception;

import java.io.Serial;
import java.io.Serializable;

public class TraceableException extends RuntimeException implements Serializable {

    @Serial
    private static final long serialVersionUID = -8195863911481731639L;

    public TraceableException(String description) {
        super(description);
    }
}
