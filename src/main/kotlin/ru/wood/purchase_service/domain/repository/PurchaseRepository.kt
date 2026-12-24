package ru.wood.purchase_service.domain.repository

import ru.wood.purchase_service.domain.entity.PurchaseAggregate
import java.util.UUID

interface PurchaseRepository {

    suspend fun findById(id: UUID): PurchaseAggregate?

    suspend fun existsById(id: UUID): Boolean

    suspend fun save(aggregate: PurchaseAggregate): PurchaseAggregate

    suspend fun deleteById(id: UUID): Boolean

    suspend fun countAll(): Long

    suspend fun findAllPaged(size: Int, offset: Int): List<PurchaseAggregate>
}
