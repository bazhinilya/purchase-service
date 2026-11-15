package ru.wood.purchase_service.command.handler

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.wood.purchase_service.command.model.PurchaseGetAllCommand
import ru.wood.purchase_service.command.model.PurchaseGetAllResponse
import ru.wood.purchase_service.domain.model.purchase.PurchaseMapper
import ru.wood.purchase_service.infrastructure.persistence.repository.PurchaseR2dbcRepository
import kotlinx.coroutines.flow.toList

@Component
class PurchaseGetAllCommandHandler(
    private val purchaseRepository: PurchaseR2dbcRepository,
    private val purchaseMapper: PurchaseMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun handle(command: PurchaseGetAllCommand): PurchaseGetAllResponse {
        log.info("Handler: get-all, correlationId={}", command.correlationId)

        val purchases = purchaseRepository.findAllFlow().toList()
        log.info("Handler: fetched {} purchases", purchases.size)

        return PurchaseGetAllResponse(
            correlationId = command.correlationId,
            purchases = purchases.map { purchaseMapper.toDto(it) }
        )
    }
}
