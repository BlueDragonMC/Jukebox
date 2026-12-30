plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.shadow)
    `java-library`
}

dependencies {
    api(project(":jukebox-velocity-api"))
    implementation(project(":jukebox-core"))

    implementation(libs.kotlin.stdlib)
    testImplementation(kotlin("test"))

    compileOnly(libs.velocity.api)
    kapt(libs.velocity.api)

    compileOnly(libs.protocolize.api)
}

tasks.processResources {
    from(rootProject.file("LICENSE")) {
        into("META-INF")
    }
}

val javaVersion = libs.versions.jvm.get().toInt()

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xname-based-destructuring=complete")
    }
    jvmToolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
}

shadow {
    addShadowVariantIntoJavaComponent = false
}

tasks.test {
    useJUnitPlatform()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.shadowJar {
    archiveBaseName.set("jukebox-velocity")
    relocate("kotlin", "${rootProject.group}.${rootProject.name}.kotlin")
}
