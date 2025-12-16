package de.inovex.weblayer.task

import de.inovex.weblayer.task.helper.TaskServiceImpl
import org.springframework.beans.factory.BeanRegistrarDsl
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import

class TaskServiceRegistrar: BeanRegistrarDsl ({
    registerBean<TaskService> {
        TaskServiceImpl()
    }
})

@Configuration
@Import(TaskServiceRegistrar::class)
class TaskConfiguration {

}