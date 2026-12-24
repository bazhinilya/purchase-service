package ru.wood.purchase_service.infrastructure.outbox

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.node.ObjectNode
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import ru.wood.purchase_service.domain.events.PurchaseCreated
import ru.wood.purchase_service.domain.events.PurchaseDeleted
import ru.wood.purchase_service.domain.events.PurchaseDomainEvent
import ru.wood.purchase_service.domain.events.PurchaseUpdated
import java.time.Instant
import java.util.UUID
import java.util.concurrent.TimeUnit

@Component
class OutboxRelay(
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

        log.debug("OutboxRelay: found {} pending outbox events", pendingEvents.size)

        pendingEvents.forEach { event ->
            try {
                publish(event)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.error("OutboxRelay: failed to publish event id={}, skipping", event.id, e)
            }
        }
    }

    private suspend fun publish(event: OutboxEvent) {
        val domainEvent = deserializeDomainEvent(event)

        try {
            withContext(Dispatchers.IO) {
                kafkaTemplate.send("purchases.events", event.aggregateId.toString(), domainEvent)
                    .get(30, TimeUnit.SECONDS)
            }
            outboxService.markAsPublished(event)
            log.debug("OutboxRelay: published event id={}, type={}", event.id, domainEvent.javaClass.simpleName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: RuntimeException) {
            log.error("OutboxRelay: failed to publish event id={}, retrying on next tick", event.id, e)
        }
    }

    private fun deserializeDomainEvent(event: OutboxEvent): PurchaseDomainEvent {
        val node = objectMapper.readTree(event.payload) as ObjectNode
        val type = node.get("type")?.asText() ?: "unknown"
        val purchaseId = UUID.fromString(node.get("purchaseId")?.asText())
        val occurredAt = node.get("occurredAt")?.asText()
            ?.let { Instant.parse(it) }
            ?: Instant.now()

        return when (type) {
            "purchase.created" -> {
                val createdBy = node.get("createdBy")?.asText() ?: ""
                PurchaseCreated(purchaseId, createdBy, occurredAt)
            }
            "purchase.deleted" -> {
                val deletedBy = node.get("deletedBy")?.asText() ?: ""
                PurchaseDeleted(purchaseId, deletedBy, occurredAt)
            }
            "purchase.updated" -> {
                val changedBy = node.get("changedBy")?.asText() ?: ""
                PurchaseUpdated(purchaseId, changedBy, occurredAt)
            }
            else -> throw IllegalArgumentException("Unknown event type: $type")
        }
    }
}
