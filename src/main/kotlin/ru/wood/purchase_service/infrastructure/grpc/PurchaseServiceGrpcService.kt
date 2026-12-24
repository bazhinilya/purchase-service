package ru.wood.purchase_service.infrastructure.grpc

import io.grpc.Status
import org.springframework.grpc.server.service.GrpcService
import ru.wood.purchases.proto.CreatePurchaseRequest
import ru.wood.purchases.proto.DeletePurchaseRequest
import ru.wood.purchases.proto.DeletePurchaseResponse
import ru.wood.purchases.proto.GetPurchaseRequest
import ru.wood.purchases.proto.ListPurchasesRequest
import ru.wood.purchases.proto.ListPurchasesResponse
import ru.wood.purchases.proto.PurchaseResponse
import ru.wood.purchases.proto.PurchaseServiceGrpcKt
import ru.wood.purchases.proto.UpdatePurchaseRequest
import ru.wood.purchase_service.application.usecase.CreatePurchaseUseCase
import ru.wood.purchase_service.application.usecase.DeletePurchaseUseCase
import ru.wood.purchase_service.application.usecase.GetPurchaseUseCase
import ru.wood.purchase_service.application.usecase.ListPurchasesUseCase
import ru.wood.purchase_service.application.usecase.UpdatePurchaseUseCase
import ru.wood.purchase_service.infrastructure.grpc.ProtoMapper

@GrpcService
class PurchaseServiceGrpcService(
    private val createPurchaseUseCase: CreatePurchaseUseCase,
    private val getPurchaseUseCase: GetPurchaseUseCase,
    private val updatePurchaseUseCase: UpdatePurchaseUseCase,
    private val deletePurchaseUseCase: DeletePurchaseUseCase,
    private val listPurchasesUseCase: ListPurchasesUseCase,
    private val protoMapper: ProtoMapper
) : PurchaseServiceGrpcKt.PurchaseServiceCoroutineImplBase() {

    override suspend fun createPurchase(request: CreatePurchaseRequest): PurchaseResponse {
        val command = protoMapper.toCreateCommand(request)
        val response = createPurchaseUseCase.execute(command)
        return protoMapper.toProto(response)
    }

    override suspend fun getPurchase(request: GetPurchaseRequest): PurchaseResponse {
        val command = protoMapper.toGetCommand(request)
        val response = getPurchaseUseCase.execute(command)
        if (response != null) {
            return protoMapper.toProto(response)
        }
        throw Status.NOT_FOUND.withDescription("Purchase not found: ${request.id}").asRuntimeException()
    }

    override suspend fun updatePurchase(request: UpdatePurchaseRequest): PurchaseResponse {
        val command = protoMapper.toUpdateCommand(request)
        val response = updatePurchaseUseCase.execute(command)
        return protoMapper.toProto(response)
    }

    override suspend fun deletePurchase(request: DeletePurchaseRequest): DeletePurchaseResponse {
        val command = protoMapper.toDeleteCommand(request)
        val deleted = deletePurchaseUseCase.execute(command)
        return DeletePurchaseResponse.newBuilder().setDeleted(deleted).build()
    }

    override suspend fun listPurchases(request: ListPurchasesRequest): ListPurchasesResponse {
        val command = protoMapper.toListCommand(request)
        val response = listPurchasesUseCase.execute(command)
        return protoMapper.toProto(response)
    }
}
