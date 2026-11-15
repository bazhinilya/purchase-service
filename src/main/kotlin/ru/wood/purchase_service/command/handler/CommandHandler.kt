package ru.wood.purchase_service.command.handler

import org.springframework.stereotype.Component
import ru.wood.purchase_service.command.model.PurchaseCommand
import ru.wood.purchase_service.command.model.PurchaseCreateCommand
import ru.wood.purchase_service.command.model.PurchaseDeleteCommand
import ru.wood.purchase_service.command.model.PurchaseGetAllCommand
import ru.wood.purchase_service.command.model.PurchaseGetOneCommand

@Component
class CommandHandler(
    private val createHandler: PurchaseCreateCommandHandler,
    private val deleteHandler: PurchaseDeleteCommandHandler,
    private val getAllHandler: PurchaseGetAllCommandHandler,
    private val getOneHandler: PurchaseGetOneCommandHandler
) {
    suspend fun handle(command: PurchaseCommand): Any? {
        return when (command) {
            is PurchaseCreateCommand -> createHandler.handle(command)
            is PurchaseDeleteCommand -> deleteHandler.handle(command)
            is PurchaseGetAllCommand -> getAllHandler.handle(command)
            is PurchaseGetOneCommand -> getOneHandler.handle(command)
        }
    }
}
