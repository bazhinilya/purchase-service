package ru.wood.purchase_service.application.usecase

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.reactive.TransactionalOperator
import org.springframework.transaction.reactive.executeAndAwait
import ru.wood.purchase_service.application.command.CreatePurchaseCommand
import ru.wood.purchase_service.infrastructure.grpc.GrpcPurchaseResponse
import ru.wood.purchase_service.domain.entity.PurchaseAggregate
import ru.wood.purchase_service.domain.events.PurchaseCreated
import ru.wood.purchase_service.domain.repository.PurchaseRepository
import ru.wood.purchase_service.infrastructure.grpc.ProtoMapper
import ru.wood.purchase_service.infrastructure.outbox.OutboxService

@Service
class CreatePurchaseUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val outboxService: OutboxService,
    private val transactionalOperator: TransactionalOperator,
    private val mapper: ProtoMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun execute(command: CreatePurchaseCommand): GrpcPurchaseResponse {
        log.info("CreatePurchase: id={}, createdBy={}", command.id, command.createdBy)

        val exists = purchaseRepository.existsById(command.id)
        if (exists) {
            log.warn("CreatePurchase: purchase already exists, id={}", command.id)
            throw IllegalArgumentException("Purchase already exists: ${command.id}")
        }

        val aggregate = PurchaseAggregate.create(
            name = command.name,
            amount = command.amount,
            category = command.category,
            priority = command.priority,
            currency = command.currency,
            receiptUrl = command.receiptUrl,
            tags = command.tags,
            createdBy = command.createdBy
        )

        transactionalOperator.executeAndAwait {
            purchaseRepository.save(aggregate)
            outboxService.save(PurchaseCreated(aggregate.id, command.createdBy, aggregate.createdAt))
        }

        log.info("CreatePurchase: success, id={}", command.id)
        return mapper.toGrpcResponse(aggregate)
    }
}
