package com.orhanararat.courier.tracking.distance.repository;

import com.orhanararat.courier.tracking.distance.model.couchbase.BrokerMessage;
import org.springframework.data.couchbase.repository.CouchbaseRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BrokerMessageRepository extends CouchbaseRepository<BrokerMessage, String> {
}
