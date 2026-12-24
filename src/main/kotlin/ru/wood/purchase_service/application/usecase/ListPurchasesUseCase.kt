package ru.wood.purchase_service.application.usecase

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import ru.wood.purchase_service.application.command.ListPurchasesCommand
import ru.wood.purchase_service.infrastructure.grpc.ListPurchasesResponse
import ru.wood.purchase_service.domain.repository.PurchaseRepository
import ru.wood.purchase_service.infrastructure.grpc.ProtoMapper

@Service
class ListPurchasesUseCase(
    private val purchaseRepository: PurchaseRepository,
    private val mapper: ProtoMapper
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun execute(command: ListPurchasesCommand): ListPurchasesResponse {
        log.info("ListPurchases: page={}, size={}", command.page, command.size)

        val page = maxOf(0, command.page - 1)
        val size = maxOf(1, command.size)
        val offset = page * size

        val totalElements = purchaseRepository.countAll()
        val totalPages = if (size == 0) 0 else ((totalElements + size - 1) / size).toInt()

        val aggregates = purchaseRepository.findAllPaged(size, offset)

        log.info("ListPurchases: fetched {} purchases, total={}", aggregates.size, totalElements)

        return ListPurchasesResponse(
            items = aggregates.map { mapper.toGrpcResponse(it) },
            totalElements = totalElements.toInt(),
            totalPages = totalPages,
            currentPage = command.page,
            pageSize = size
        )
    }
}
