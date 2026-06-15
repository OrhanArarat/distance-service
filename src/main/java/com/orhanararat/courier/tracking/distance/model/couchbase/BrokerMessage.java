package com.orhanararat.courier.tracking.distance.model.couchbase;

import com.orhanararat.courier.tracking.distance.model.BaseEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.couchbase.core.mapping.Document;
import org.springframework.data.couchbase.core.mapping.Field;
import org.springframework.data.couchbase.repository.Collection;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Builder
@Document
@Collection("broker_message")
public class BrokerMessage extends BaseEntity<String> implements Serializable {

    @Serial
    private static final long serialVersionUID = 7770033010533501840L;

    @Id
    private String id;

    @Field
    private boolean success;
}

