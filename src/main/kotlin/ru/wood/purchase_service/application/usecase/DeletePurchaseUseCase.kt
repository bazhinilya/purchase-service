package ru.wood.purchase_service.application.usecase

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.reactive.TransactionalOperator
import org.springframework.transaction.reactive.executeAndAwait
import ru.wood.purchase_service.application.command.DeletePurchaseCommand
import ru.wood.purchase_service.domain.entity.PurchaseAggregate
import ru.wood.purchase_service.domain.events.PurchaseDeleted
import ru.wood.purchase_service.domain.repository.PurchaseRepository
import ru.wood.purchase_service.domain.valueobject.PurchaseStatus
import ru.wood.purchase_service.infrastructure.outbox.OutboxService

@Service
class DeletePurchaseUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val outboxService: OutboxService,
    private val transactionalOperator: TransactionalOperator
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun execute(command: DeletePurchaseCommand): Boolean {
        log.info("DeletePurchase: id={}", command.id)

        val existing = purchaseRepository.findById(command.id)
            ?: run {
                log.warn("DeletePurchase: purchase not found, id={}", command.id)
                return false
            }

        val deleted = PurchaseAggregate(
            id = existing.id,
            title = existing.title,
            money = existing.money,
            category = existing.category,
            priority = existing.priority,
            receiptUrl = existing.receiptUrl,
            tags = existing.tags,
            createdBy = existing.createdBy,
            status = PurchaseStatus.DELETED,
            createdAt = existing.createdAt,
            updatedAt = java.time.Instant.now(),
            purchasedAt = java.time.Instant.now()
        )

        transactionalOperator.executeAndAwait {
            purchaseRepository.save(deleted)
            outboxService.save(PurchaseDeleted(deleted.id, command.id.toString(), deleted.updatedAt))
        }

        log.info("DeletePurchase: success, id={}", command.id)
        return true
    }
}
