package ru.wood.purchase_service.infrastructure.kafka

import tools.jackson.databind.ObjectMapper
import kotlinx.coroutines.CancellationException
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import ru.wood.purchase_service.infrastructure.events.model.EventEnvelope
import ru.wood.purchase_service.infrastructure.outbox.OutboxService
import ru.wood.purchase_service.infrastructure.persistence.entity.OutboxEvent
import ru.wood.purchase_service.infrastructure.persistence.entity.OutboxStatus
import ru.wood.purchase_service.infrastructure.persistence.repository.OutboxEventR2dbcRepository
import tools.jackson.core.JacksonException

@Component
class EventPublisher(
    private val outboxEventRepository: OutboxEventR2dbcRepository,
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    private val outboxService: OutboxService,
    private val objectMapper: ObjectMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    private val batchSize = 10

    @Scheduled(fixedDelayString = $$"${outbox.poll-interval:2000}")
    suspend fun relay() {
        val pendingEvents = outboxEventRepository.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING)
            .take(batchSize)

        if (pendingEvents.isEmpty())
            return

        log.debug("Publisher: found {} pending outbox events", pendingEvents.size)

        for (event in pendingEvents) {
            publish(event)
        }
    }

    private suspend fun publish(event: OutboxEvent) {
        val envelope = deserializeEnvelope(event)

        try {
            kafkaTemplate.send("purchases.events", event.aggregateId.toString(), envelope)
                .get()
            outboxService.markAsPublished(event)
            log.debug("Publisher: published event id={}, type={}", event.id, envelope.type)
        } catch (e: CancellationException) {
            throw e
        } catch (e: RuntimeException) {
            log.error("Publisher: failed to publish event id={}, retrying...", event.id, e)
        }
    }

    private fun deserializeEnvelope(event: OutboxEvent): EventEnvelope {
        return try {
            objectMapper.readValue(event.payload, EventEnvelope::class.java)
        } catch (e: JacksonException) {
            throw IllegalArgumentException("Failed to deserialize outbox event id=${event.id}", e)
        }
    }
}
