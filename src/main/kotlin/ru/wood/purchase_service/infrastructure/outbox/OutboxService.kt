package ru.wood.purchase_service.infrastructure.outbox

import tools.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import ru.wood.purchase_service.domain.model.events.PurchaseDomainEvent
import ru.wood.purchase_service.infrastructure.events.model.EventEnvelope
import ru.wood.purchase_service.infrastructure.persistence.entity.OutboxEvent
import ru.wood.purchase_service.infrastructure.persistence.entity.OutboxStatus
import ru.wood.purchase_service.infrastructure.persistence.repository.OutboxEventR2dbcRepository
import tools.jackson.core.JacksonException
import java.time.Instant

@Service
class OutboxService(
    private val outboxEventRepository: OutboxEventR2dbcRepository,
    private val objectMapper: ObjectMapper
) {

    suspend fun save(event: PurchaseDomainEvent) {
        val envelope = event.toEnvelope()
        val payloadJson = serializeEnvelope(envelope)
        outboxEventRepository.save(OutboxEvent(
            aggregateId = event.purchaseId,
            eventType = envelope.type,
            payload = payloadJson,
            correlationId = event.correlationId
        ))
    }

    suspend fun markAsPublished(event: OutboxEvent) {
        event.publishedAt = Instant.now()
        event.status = OutboxStatus.SENT
        outboxEventRepository.save(event)
    }

    private fun serializeEnvelope(envelope: EventEnvelope): String {
        return try {
            objectMapper.writeValueAsString(envelope)
        } catch (e: JacksonException) {
            throw IllegalStateException("Failed to serialize event envelope", e)
        }
    }
}
