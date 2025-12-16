package de.inovex.weblayer

import de.inovex.weblayer.task.TaskServiceRegistrar
import org.springframework.beans.factory.BeanRegistrarDsl
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.support.beans

@SpringBootApplication
class WebLayerApplication

fun main(args: Array<String>) {
    runApplication<WebLayerApplication>(*args) {
        addInitializers(

        )
    }
}
