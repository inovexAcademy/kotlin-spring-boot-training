package de.inovex.servicelayer

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class ServiceLayerApplication

fun main(args: Array<String>) {
    runApplication<ServiceLayerApplication>(*args)
}
