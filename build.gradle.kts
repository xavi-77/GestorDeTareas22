// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("com.google.gms.google-services") version "4.4.4" apply false
    id("org.sonarqube") version "6.2.0.5505"
}

sonar {
    properties {
        property("sonar.projectKey", "GestorDeTareas22")
        property("sonar.projectName", "GestorDeTareas22")
        property("sonar.host.url", "http://localhost:9000")
        property("sonar.token", "sqp_ec690fbc6b8877f784ac79282e3e941c7a33e29a")
    }
}