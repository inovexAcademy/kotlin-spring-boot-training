package de.inovex.servicelayer

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.transaction.annotation.EnableTransactionManagement

@SpringBootApplication
@EnableTransactionManagement
class ServiceLayerApplication

fun main(args: Array<String>) {
    runApplication<ServiceLayerApplication>(*args)
}
