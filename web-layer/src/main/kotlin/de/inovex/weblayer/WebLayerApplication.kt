package de.inovex.weblayer

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class WebLayerApplication

fun main(args: Array<String>) {
    runApplication<WebLayerApplication>(*args)
}
