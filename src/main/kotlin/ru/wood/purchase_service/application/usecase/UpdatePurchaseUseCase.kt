package ru.wood.purchase_service.application.usecase

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.reactive.TransactionalOperator
import org.springframework.transaction.reactive.executeAndAwait
import ru.wood.purchase_service.application.command.UpdatePurchaseCommand
import ru.wood.purchase_service.infrastructure.grpc.GrpcPurchaseResponse
import ru.wood.purchase_service.domain.entity.PurchaseAggregate
import ru.wood.purchase_service.domain.events.PurchaseUpdated
import ru.wood.purchase_service.domain.repository.PurchaseRepository
import ru.wood.purchase_service.domain.valueobject.Category
import ru.wood.purchase_service.domain.valueobject.Money
import ru.wood.purchase_service.domain.valueobject.Priority
import ru.wood.purchase_service.domain.valueobject.ReceiptUrl
import ru.wood.purchase_service.domain.valueobject.Tags
import ru.wood.purchase_service.domain.valueobject.Title
import ru.wood.purchase_service.infrastructure.outbox.OutboxService
import ru.wood.purchase_service.infrastructure.grpc.ProtoMapper

@Service
class UpdatePurchaseUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val outboxService: OutboxService,
    private val transactionalOperator: TransactionalOperator,
    private val mapper: ProtoMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun execute(command: UpdatePurchaseCommand): GrpcPurchaseResponse {
        log.info("UpdatePurchase: id={}", command.id)

        val existing = purchaseRepository.findById(command.id)
            ?: throw IllegalArgumentException("Purchase not found: ${command.id}")

        val updated = PurchaseAggregate(
            id = existing.id,
            title = command.name?.let { Title.of(it) } ?: existing.title,
            money = command.amount?.let { Money.of(it, existing.money.currency.value) } ?: existing.money,
            category = command.category?.let { Category.of(it) } ?: existing.category,
            priority = command.priority?.let { Priority.of(it) } ?: existing.priority,
            receiptUrl = command.receiptUrl?.let { ReceiptUrl.of(it) } ?: existing.receiptUrl,
            tags = Tags.update(existing.tags, command.tags, command.clearTags),
            createdBy = existing.createdBy,
            status = existing.status,
            createdAt = existing.createdAt,
            updatedAt = java.time.Instant.now(),
            purchasedAt = existing.purchasedAt
        )

        transactionalOperator.executeAndAwait {
            purchaseRepository.save(updated)
            outboxService.save(PurchaseUpdated(updated.id, command.id.toString(), updated.updatedAt))
        }

        log.info("UpdatePurchase: success, id={}", command.id)
        return mapper.toGrpcResponse(updated)
    }
}
