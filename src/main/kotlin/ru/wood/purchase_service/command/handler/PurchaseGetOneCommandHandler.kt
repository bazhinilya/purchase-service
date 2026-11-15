package ru.wood.purchase_service.command.handler

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.wood.purchase_service.command.model.PurchaseGetOneCommand
import ru.wood.purchase_service.command.model.PurchaseGetOneResponse
import ru.wood.purchase_service.domain.model.purchase.PurchaseMapper
import ru.wood.purchase_service.infrastructure.persistence.repository.PurchaseR2dbcRepository

@Component
class PurchaseGetOneCommandHandler(
    private val purchaseRepository: PurchaseR2dbcRepository,
    private val purchaseMapper: PurchaseMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun handle(command: PurchaseGetOneCommand): PurchaseGetOneResponse {
        log.info("Handler: get-one, purchaseId={}, correlationId={}", command.aggregateId, command.correlationId)

        val purchase = purchaseRepository.findByAggregateIdQuery(command.aggregateId)
        log.info("Handler: purchase found={}, id={}", purchase != null, command.aggregateId)

        return PurchaseGetOneResponse(
            correlationId = command.correlationId,
            purchase = purchase?.let { purchaseMapper.toDto(it) }
        )
    }
}
