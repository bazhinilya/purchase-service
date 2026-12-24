package ru.wood.purchase_service.infrastructure.outbox

import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository

interface OutboxEventR2dbcRepository : CoroutineCrudRepository<OutboxEvent, Long> {

    @Query("SELECT * FROM outbox_events WHERE status = :status ORDER BY created_at ASC")
    suspend fun findByStatusOrderByCreatedAtAsc(status: OutboxStatus): List<OutboxEvent>
}
