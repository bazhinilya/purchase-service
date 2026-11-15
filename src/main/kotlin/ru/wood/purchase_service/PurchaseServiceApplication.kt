package ru.wood.purchase_service

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@EnableScheduling
@SpringBootApplication
class PurchaseServiceApplication

fun main(args: Array<String>) {
	runApplication<PurchaseServiceApplication>(*args)
}
