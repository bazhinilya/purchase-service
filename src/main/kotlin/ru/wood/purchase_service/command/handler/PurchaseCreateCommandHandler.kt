package ru.wood.purchase_service.command.handler

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.transaction.reactive.TransactionalOperator
import org.springframework.transaction.reactive.executeAndAwait
import ru.wood.purchase_service.command.model.PurchaseCreateCommand
import ru.wood.purchase_service.domain.model.events.PurchaseCreated
import ru.wood.purchase_service.domain.model.purchase.PurchaseAggregate
import ru.wood.purchase_service.domain.model.purchase.PurchaseMapper
import ru.wood.purchase_service.infrastructure.outbox.OutboxService
import ru.wood.purchase_service.infrastructure.persistence.repository.PurchaseR2dbcRepository

@Component
class PurchaseCreateCommandHandler(
    private val purchaseRepository: PurchaseR2dbcRepository,
    private val purchaseMapper: PurchaseMapper,
    private val outboxService: OutboxService,
    private val transactionalOperator: TransactionalOperator
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun handle(command: PurchaseCreateCommand): Any? {
        log.info("Handling create command: purchaseId={}, correlationId={}", command.aggregateId, command.correlationId)

        val exists = purchaseRepository.existsByAggregateIdQuery(command.aggregateId)
        if (exists) {
            log.warn(
                "Purchase already exists, skipping create: purchaseId={}, correlationId={}",
                command.aggregateId, command.correlationId
            )
            return null
        }

        val aggregate = PurchaseAggregate(
            id = command.aggregateId,
            title = command.payload.title,
            price = command.payload.price,
            category = command.payload.category,
            priority = command.payload.priority,
            correlationId = command.correlationId
        )

        transactionalOperator.executeAndAwait {
            purchaseRepository.save(purchaseMapper.toEntity(aggregate))
            outboxService.save(PurchaseCreated(
                purchaseId = command.aggregateId,
                correlationId = command.correlationId,
                occurredAt = command.occurredAt
            ))
        }

        log.info("Purchase created: purchaseId={}, correlationId={}", command.aggregateId, command.correlationId)
        return null
    }
}
