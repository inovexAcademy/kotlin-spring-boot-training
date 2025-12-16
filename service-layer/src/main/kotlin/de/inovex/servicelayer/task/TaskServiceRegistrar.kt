package de.inovex.servicelayer.task

import de.inovex.servicelayer.task.helper.TaskServiceImpl
import de.inovex.servicelayer.task.repository.TaskRepository
import de.inovex.servicelayer.task.repository.TaskRepositoryImpl
import kotlinx.serialization.json.Json
import org.springframework.beans.factory.BeanRegistrarDsl
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.http.converter.json.KotlinSerializationJsonHttpMessageConverter

class TaskServiceRegistrar: BeanRegistrarDsl ({
    registerBean<TaskService> {
        TaskServiceImpl(bean<TaskRepository>())
    }

    registerBean<TaskRepository> {
        TaskRepositoryImpl()
    }

    registerBean<Json> {
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            isLenient = true
        }
    }

    registerBean<KotlinSerializationJsonHttpMessageConverter> {
        KotlinSerializationJsonHttpMessageConverter(bean<Json>())
    }
})

@Configuration
@Import(TaskServiceRegistrar::class)
class TaskConfiguration

