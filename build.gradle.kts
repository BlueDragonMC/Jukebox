plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.dokka) apply false
    alias(libs.plugins.shadow) apply false
}

allprojects {
    group = "com.bluedragonmc"
    version = "1.0-SNAPSHOT"
}

subprojects {
    repositories {
        mavenCentral()
        maven(url = "https://repo.papermc.io/repository/maven-public/")
        maven(url = "https://mvn.exceptionflug.de/repository/exceptionflug-public/")
        mavenLocal()
    }
}
