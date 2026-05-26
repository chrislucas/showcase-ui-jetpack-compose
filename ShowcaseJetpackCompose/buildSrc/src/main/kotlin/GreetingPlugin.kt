import org.gradle.api.Plugin
import org.gradle.api.Project

/*
    https://docs.gradle.org/current/userguide/writing_plugins.html

    Introduction to Plugins
    https://docs.gradle.org/current/userguide/plugins.html


    qual a diferença em criar plugin gradle com .kts e kotlin-dsl ?
    https://share.google/aimode/cD6oc3KJ14dve2wqg

    Ciclo de vida da API AGP
    https://developer.android.com/build/extend-agp?hl=pt-br

 */

class GreetingPlugin: Plugin<Project> {
    override fun apply(project: Project) {
        project.tasks.register("greeting") {
            description = "Prints a greeting message to the console."
            doLast {
                println("Hello from the GreetingPlugin!")
            }
        }
    }
}
