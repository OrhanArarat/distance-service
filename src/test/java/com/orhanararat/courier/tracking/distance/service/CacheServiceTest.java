package com.orhanararat.courier.tracking.distance.service;

import com.orhanararat.courier.tracking.distance.model.couchbase.BrokerMessage;
import com.orhanararat.courier.tracking.distance.repository.BrokerMessageRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CacheServiceTest {

    @Mock
    private BrokerMessageRepository brokerMessageRepository;

    @InjectMocks
    private CacheService cacheService;


    @Test
    void saveBrokerMessage_callsRepositorySave() {
        BrokerMessage message = BrokerMessage.builder()
                .id("msg-1")
                .build();

        cacheService.saveBrokerMessage(message);

        verify(brokerMessageRepository).save(message);
    }

    @Test
    void saveBrokerMessage_repositoryThrows_propagatesException() {
        BrokerMessage message = BrokerMessage.builder().build();

        doThrow(new RuntimeException("DB error"))
                .when(brokerMessageRepository).save(message);

        assertThatThrownBy(() -> cacheService.saveBrokerMessage(message))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("DB error");
    }


    @Test
    void findById_recordExists_returnsOptional() {
        BrokerMessage message = BrokerMessage.builder()
                .id("msg-1")
                .build();

        when(brokerMessageRepository.findById("msg-1"))
                .thenReturn(Optional.of(message));

        Optional<BrokerMessage> result = cacheService.findById("msg-1");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo("msg-1");
    }

    @Test
    void findById_recordNotFound_returnsEmpty() {
        when(brokerMessageRepository.findById("not-found"))
                .thenReturn(Optional.empty());

        Optional<BrokerMessage> result = cacheService.findById("not-found");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findById → repository exception fırlatırsa yayılır")
    void findById_repositoryThrows_propagatesException() {
        when(brokerMessageRepository.findById(any()))
                .thenThrow(new RuntimeException("DB error"));

        assertThatThrownBy(() -> cacheService.findById("msg-1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("DB error");
    }
}