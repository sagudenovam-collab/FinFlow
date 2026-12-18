
package pet.proect.finflow.service;

import org.springframework.stereotype.Component;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;

import pet.proect.finflow.entity.OutboxEvent;
import pet.proect.finflow.repository.OutboxEventRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class OutboxRelay {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxRelay(
            OutboxEventRepository outboxEventRepository,
            KafkaTemplate<String, String> kafkaTemplate
    ) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 5000)
    public void relayEvents() {

        // 1. Находим все необработанные события
        List<OutboxEvent> unprocessed =
                outboxEventRepository.findByProcessedAtIsNull();

        // 2. Обрабатываем каждое событие
        for (OutboxEvent event : unprocessed) {

            // 3. Отправляем событие в Kafka
            kafkaTemplate.send(
                    event.getEventType(),
                    event.getPayload()
            ).whenComplete((result, exception) -> {

                // 4. Если отправка успешна
                if (exception == null) {

                    event.setProcessedAt(OffsetDateTime.now());

                    // 5. Сохраняем обновлённое событие
                    outboxEventRepository.save(event);

                } else {
                    // 6. Если отправка не удалась
                    System.err.println(
                            "Failed to send event "
                                    + event.getId()
                                    + ": "
                                    + exception.getMessage()
                    );
                }
            });
        }
    }
}
