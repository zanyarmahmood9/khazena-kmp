import com.khazena.convention.lib
import com.khazena.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Compose modules with a live QR scanner: CameraX + ML Kit on Android; iOS uses AVFoundation, which needs no dependency. */
class CmpCameraConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.khazena.convention.cmp.library")

        dependencies {
            "androidMainImplementation"(libs.lib("camerax-camera2"))
            "androidMainImplementation"(libs.lib("camerax-lifecycle"))
            "androidMainImplementation"(libs.lib("camerax-view"))
            "androidMainImplementation"(libs.lib("camerax-mlkit-vision"))
            "androidMainImplementation"(libs.lib("mlkit-barcode-scanning"))
            "androidMainImplementation"(libs.lib("androidx-activity-compose"))
        }
    }
}
