package ru.wood.purchase_service.infrastructure.persistence.repository

import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import ru.wood.purchase_service.infrastructure.persistence.entity.Purchase
import java.util.UUID

interface PurchaseR2dbcRepository : CoroutineCrudRepository<Purchase, Long> {

    @Query("SELECT EXISTS(SELECT 1 FROM purchases WHERE aggregate_id = $1)")
    suspend fun existsByAggregateIdQuery(aggregateId: UUID): Boolean

    @Query("SELECT * FROM purchases WHERE aggregate_id = :aggregateId")
    suspend fun findByAggregateIdQuery(aggregateId: UUID): Purchase?

    @Query("SELECT * FROM purchases WHERE aggregate_id = :aggregateId")
    suspend fun deleteByAggregateIdQuery(aggregateId: UUID): Int

    override fun findAll(): Flow<Purchase>

    @Query("SELECT * FROM purchases ORDER BY created_at DESC")
    fun findAllFlow(): Flow<Purchase>
}
