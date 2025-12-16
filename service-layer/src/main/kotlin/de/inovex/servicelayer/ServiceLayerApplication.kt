package de.inovex.servicelayer

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories

@SpringBootApplication
@EnableR2dbcRepositories
class ServiceLayerApplication

fun main(args: Array<String>) {
    runApplication<ServiceLayerApplication>(*args)
}

