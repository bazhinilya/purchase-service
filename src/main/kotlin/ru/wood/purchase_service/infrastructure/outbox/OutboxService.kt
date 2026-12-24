package ru.wood.purchase_service.infrastructure.outbox

import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.node.ObjectNode
import org.springframework.stereotype.Service
import ru.wood.purchase_service.domain.events.PurchaseDomainEvent
import java.time.Instant

/**
 * Infrastructure service for managing the outbox pattern.
 * Handles serialization of domain events with type information.
 */
@Service
class OutboxService(
    private val outboxEventRepository: OutboxEventR2dbcRepository,
    private val objectMapper: ObjectMapper
) {

    private val eventTypes = mapOf(
        ru.wood.purchase_service.domain.events.PurchaseCreated::class to "purchase.created",
        ru.wood.purchase_service.domain.events.PurchaseDeleted::class to "purchase.deleted",
        ru.wood.purchase_service.domain.events.PurchaseUpdated::class to "purchase.updated"
    )

    suspend fun save(event: PurchaseDomainEvent) {
        val payloadJson = serializeWithTypeInfo(event)
        val eventType = eventTypes[event::class] ?: "unknown"

        outboxEventRepository.save(OutboxEvent(
            aggregateId = event.purchaseId,
            eventType = eventType,
            payload = payloadJson,
            correlationId = extractCorrelationId(event)
        ))
    }

    suspend fun markAsPublished(event: OutboxEvent) {
        event.publishedAt = Instant.now()
        event.status = OutboxStatus.SENT
        outboxEventRepository.save(event)
    }

    private fun serializeWithTypeInfo(event: PurchaseDomainEvent): String {
        val jsonNode: JsonNode = objectMapper.valueToTree(event)
        val objectNode = jsonNode as ObjectNode
        val eventType = eventTypes[event::class] ?: "unknown"
        objectNode.put("type", eventType)
        return objectMapper.writeValueAsString(objectNode)
    }

    private fun extractCorrelationId(event: PurchaseDomainEvent): String {
        return when (event) {
            is ru.wood.purchase_service.domain.events.PurchaseCreated -> event.createdBy
            is ru.wood.purchase_service.domain.events.PurchaseDeleted -> event.deletedBy
            is ru.wood.purchase_service.domain.events.PurchaseUpdated -> event.changedBy
        }
    }
}
