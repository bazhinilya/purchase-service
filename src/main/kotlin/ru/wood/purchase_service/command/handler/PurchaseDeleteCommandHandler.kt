package ru.wood.purchase_service.command.handler

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.wood.purchase_service.command.model.PurchaseDeleteCommand
import ru.wood.purchase_service.domain.model.events.PurchaseDeleted
import ru.wood.purchase_service.infrastructure.outbox.OutboxService
import ru.wood.purchase_service.infrastructure.persistence.repository.PurchaseR2dbcRepository
import java.time.Instant

@Component
class PurchaseDeleteCommandHandler(
    private val purchaseRepository: PurchaseR2dbcRepository,
    private val outboxService: OutboxService
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun handle(command: PurchaseDeleteCommand): Any? {
        log.info("Handling delete command: purchaseId={}, correlationId={}", command.aggregateId, command.correlationId)

        val exists = purchaseRepository.existsByAggregateIdQuery(command.aggregateId)
        if (!exists) {
            log.warn("Purchase not found for deletion (idempotent skip): purchaseId={}, correlationId={}",
                command.aggregateId, command.correlationId)
            return null
        }

        purchaseRepository.deleteByAggregateIdQuery(command.aggregateId)

        outboxService.save(PurchaseDeleted(
            purchaseId = command.aggregateId,
            correlationId = command.correlationId,
            occurredAt = command.occurredAt
        ))

        log.info("Purchase deleted: purchaseId={}, correlationId={}", command.aggregateId, command.correlationId)
        return null
    }
}
