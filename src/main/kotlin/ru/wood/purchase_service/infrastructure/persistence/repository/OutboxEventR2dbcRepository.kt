package ru.wood.purchase_service.infrastructure.persistence.repository

import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import ru.wood.purchase_service.infrastructure.persistence.entity.OutboxEvent
import ru.wood.purchase_service.infrastructure.persistence.entity.OutboxStatus

interface OutboxEventR2dbcRepository : CoroutineCrudRepository<OutboxEvent, Long> {

    @Query("SELECT * FROM outbox_events WHERE status = :status ORDER BY created_at ASC")
    suspend fun findByStatusOrderByCreatedAtAsc(status: OutboxStatus): List<OutboxEvent>
}
