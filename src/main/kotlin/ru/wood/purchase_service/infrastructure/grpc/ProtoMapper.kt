package ru.wood.purchase_service.infrastructure.grpc

import org.springframework.stereotype.Component
import ru.wood.purchases.proto.CreatePurchaseRequest
import ru.wood.purchases.proto.DeletePurchaseRequest
import ru.wood.purchases.proto.GetPurchaseRequest
import ru.wood.purchases.proto.ListPurchasesRequest
import ru.wood.purchases.proto.ListPurchasesResponse
import ru.wood.purchases.proto.PurchaseResponse
import ru.wood.purchases.proto.UpdatePurchaseRequest
import ru.wood.purchase_service.application.command.CreatePurchaseCommand
import ru.wood.purchase_service.application.command.DeletePurchaseCommand
import ru.wood.purchase_service.application.command.GetPurchaseCommand
import ru.wood.purchase_service.application.command.ListPurchasesCommand
import ru.wood.purchase_service.application.command.UpdatePurchaseCommand
import ru.wood.purchase_service.domain.entity.PurchaseAggregate
import java.math.BigDecimal
import java.util.UUID
import ru.wood.purchase_service.infrastructure.grpc.ListPurchasesResponse as ListPurchasesKotlinResponse

@Component
class ProtoMapper {

    fun toCreateCommand(request: CreatePurchaseRequest): CreatePurchaseCommand {
        return CreatePurchaseCommand(
            category = request.category,
            name = request.name,
            amount = BigDecimal.valueOf(request.amount),
            priority = request.priority,
            currency = request.currency,
            receiptUrl = request.receiptUrl,
            tags = request.tags,
            createdBy = request.createdBy
        )
    }

    fun toGetCommand(request: GetPurchaseRequest): GetPurchaseCommand {
        return GetPurchaseCommand(
            id = UUID.fromString(request.id)
        )
    }

    fun toUpdateCommand(request: UpdatePurchaseRequest): UpdatePurchaseCommand {
        return UpdatePurchaseCommand(
            id = UUID.fromString(request.id),
            category = if (request.hasCategory()) request.category else null,
            name = if (request.hasName()) request.name else null,
            amount = if (request.hasAmount()) BigDecimal.valueOf(request.amount) else null,
            priority = null,
            currency = if (request.hasCurrency()) request.currency else null,
            receiptUrl = if (request.hasReceiptUrl()) request.receiptUrl else null,
            tags = if (request.hasTags()) request.tags else null,
            clearTags = request.clearTags
        )
    }

    fun toDeleteCommand(request: DeletePurchaseRequest): DeletePurchaseCommand {
        return DeletePurchaseCommand(
            id = UUID.fromString(request.id)
        )
    }

    fun toListCommand(request: ListPurchasesRequest): ListPurchasesCommand {
        return ListPurchasesCommand(
            page = request.page,
            size = request.size,
            sort = request.sort
        )
    }

    fun toProto(response: GrpcPurchaseResponse): PurchaseResponse {
        return PurchaseResponse.newBuilder()
            .setId(response.id)
            .setCategory(response.category)
            .setName(response.name)
            .setAmount(response.amount)
            .setCurrency(response.currency)
            .setStatus(response.status)
            .setReceiptUrl(response.receiptUrl)
            .setTags(response.tags)
            .setCreatedBy(response.createdBy)
            .setCreatedAt(response.createdAt)
            .setUpdatedAt(response.updatedAt)
            .build()
    }

    fun toProto(response: ListPurchasesKotlinResponse): ListPurchasesResponse {
        return ListPurchasesResponse.newBuilder()
            .addAllItems(response.items.map { toProto(it) })
            .setTotalElements(response.totalElements)
            .setTotalPages(response.totalPages)
            .setCurrentPage(response.currentPage)
            .setPageSize(response.pageSize)
            .build()
    }
    
    fun toGrpcResponse(aggregate: PurchaseAggregate): GrpcPurchaseResponse {
        return GrpcPurchaseResponse(
            id = aggregate.id.toString(),
            category = aggregate.category.value,
            name = aggregate.title.value,
            amount = aggregate.money.amount.toDouble(),
            currency = aggregate.money.currency.value,
            status = aggregate.status.name,
            receiptUrl = aggregate.receiptUrl.value,
            tags = aggregate.tags.toString(),
            createdBy = aggregate.createdBy,
            createdAt = aggregate.createdAt.toString(),
            updatedAt = aggregate.updatedAt.toString()
        )
    }
}
