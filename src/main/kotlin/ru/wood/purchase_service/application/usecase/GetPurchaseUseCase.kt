package ru.wood.purchase_service.application.usecase

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import ru.wood.purchase_service.application.command.GetPurchaseCommand
import ru.wood.purchase_service.infrastructure.grpc.GrpcPurchaseResponse
import ru.wood.purchase_service.domain.repository.PurchaseRepository
import ru.wood.purchase_service.infrastructure.grpc.ProtoMapper

@Service
class GetPurchaseUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val mapper: ProtoMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun execute(command: GetPurchaseCommand): GrpcPurchaseResponse? {
        log.info("GetPurchase: id={}", command.id)

        val aggregate = purchaseRepository.findById(command.id)
        log.info("GetPurchase: found={}, id={}", aggregate != null, command.id)

        return aggregate?.let { mapper.toGrpcResponse(it) }
    }
}
