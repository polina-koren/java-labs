package org.example.application.service;

import org.example.infrastructure.persistence.entity.ProcessedMessageEntity;
import org.example.infrastructure.persistence.repository.JpaProcessedMessageRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

class ProcessedMessageServiceTest {

    private final JpaProcessedMessageRepository processedMessageRepository =
            mock(JpaProcessedMessageRepository.class);

    private final ProcessedMessageService service =
            new ProcessedMessageService(processedMessageRepository);

    @Test
    void isProcessedShouldDelegateToRepository() {
        UUID eventId = UUID.randomUUID();

        when(processedMessageRepository.existsById(eventId)).thenReturn(true);

        assertThat(service.isProcessed(eventId)).isTrue();
    }

    @Test
    void markProcessedShouldSaveProcessedMessage() {
        UUID eventId = UUID.randomUUID();

        service.markProcessed(eventId, "OrderApproved");

        ArgumentCaptor<ProcessedMessageEntity> captor =
                ArgumentCaptor.forClass(ProcessedMessageEntity.class);

        verify(processedMessageRepository).save(captor.capture());

        ProcessedMessageEntity saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo(eventId);
        assertThat(saved.getEventType()).isEqualTo("OrderApproved");
        assertThat(saved.getProcessedAt()).isNotNull();
    }
}
