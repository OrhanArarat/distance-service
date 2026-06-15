package com.orhanararat.courier.tracking.distance.service;


import com.orhanararat.courier.tracking.distance.model.couchbase.BrokerMessage;
import com.orhanararat.courier.tracking.distance.repository.BrokerMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CacheService {

    private final BrokerMessageRepository brokerMessageRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveBrokerMessage(BrokerMessage brokerMessage) {
        brokerMessageRepository.save(brokerMessage);
    }

    public Optional<BrokerMessage> findById(String id) {
        return brokerMessageRepository.findById(id);
    }

}
