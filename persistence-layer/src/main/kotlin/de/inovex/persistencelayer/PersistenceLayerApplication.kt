package de.inovex.persistencelayer

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class PersistenceLayerApplication

fun main(args: Array<String>) {
    runApplication<PersistenceLayerApplication>(*args)
}
