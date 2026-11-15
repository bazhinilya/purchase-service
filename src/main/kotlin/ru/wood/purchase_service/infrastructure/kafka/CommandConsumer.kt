package ru.wood.purchase_service.infrastructure.kafka

import kotlinx.coroutines.CancellationException
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component
import ru.wood.purchase_service.command.handler.CommandHandler
import ru.wood.purchase_service.command.model.PurchaseCommand

@Component
class CommandConsumer(
    private val commandHandler: CommandHandler
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @KafkaListener(
        topics = ["purchases.commands"],
        groupId = $$"${spring.kafka.consumer.group-id:purchases-service}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    suspend fun consume(
        @Payload command: PurchaseCommand,
        acknowledgment: Acknowledgment
    ) {
        log.info(
            "Received command: type={}, commandId={}, aggregateId={}, correlationId={}",
            command.type, command.id, command.aggregateId, command.correlationId
        )

        try {
            commandHandler.handle(command)
            acknowledgment.acknowledge()
            log.info("Command processed successfully: type={}, commandId={}", command.type, command.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: RuntimeException) {
            log.error(
                "Command processing failed: type={}, commandId={}, aggregateId={}, correlationId={}",
                command.type, command.id, command.aggregateId, command.correlationId, e
            )
        }
    }
}
