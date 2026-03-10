import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

plugins {
    id("java")
    id("application")
    id("com.gradleup.shadow") version "9.3.2"
}

group = "dev.alnoer"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

application {
    mainClass.set("dev.alnoer.Main")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation("ch.qos.logback:logback-classic:1.5.32")
    implementation("org.slf4j:slf4j-api:2.0.17")

    implementation(project(":string-utils"))
}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    manifest {
        attributes(Pair("Main-Class", "dev.alnoer.Main"))
    }
}

abstract class PrintInfoTask : DefaultTask() {
    @TaskAction
    fun print() {
        println("======================================")
        println("Это моя первая пользовательская задача!")
        println("Проект: ${project.name}")
        println("Версия Gradle: ${project.gradle.gradleVersion}")
        println("======================================")
    }
}

abstract class GenerateBuildInfoTask : DefaultTask() {
    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @get:Input
    abstract val gitCommitHash: Property<String>

    @get:Input
    abstract val buildNumber: Property<String>

    @TaskAction
    fun generate() {
        val username = System.getenv("USERNAME") ?: "unknown"
        val osName = System.getProperty("os.name") ?: "unknown"
        val javaVersion = System.getProperty("java.version") ?: "unknown"
        val buildTime = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"))

        val props = Properties().apply {
            setProperty("build.user", username)
            setProperty("build.os", osName)
            setProperty("build.java.version", javaVersion)
            setProperty("build.time", buildTime)
            setProperty("build.message", "hi")
            setProperty("build.git.commit", gitCommitHash.get())
            setProperty("build.number", buildNumber.get())
        }

        val file = outputFile.get().asFile
        file.parentFile.mkdirs()

        file.outputStream().use { out ->
            props.store(out, "Build passport")
        }
    }
}

tasks.register<PrintInfoTask>("printInfo") {
    group = "Custom"
    description = "Выводит информацию о проекте"
}

tasks.register<GenerateBuildInfoTask>("generateBuildInfo") {
    group = "Custom"
    description = "Генерация файла с информацией о сборке"

    outputFile.set(file("src/main/resources/build-passport.properties"))

    val hash = providers.exec {
        commandLine("git", "log", "-n", "1", "--pretty=format:%H")
    }.standardOutput.asText.map { it.trim() }
    gitCommitHash.set(hash)

    buildNumber.set(
        providers.provider {
            val f = file("src/main/resources/buildNumber")
            if (f.exists()) f.readText().trim() else "0"
        }
    )

    dependsOn("incrementBuildNumber")
}

tasks.named("processResources") {
    dependsOn(
        tasks.named("generateBuildInfo")
    )
}

tasks.register("incrementBuildNumber") {
    val buildNumberFile = layout.projectDirectory.file("src/main/resources/buildNumber")

    outputs.file(buildNumberFile)
    outputs.upToDateWhen { false }

    doLast {
        val file = buildNumberFile.asFile

        val current = if (file.exists()) {
            file.readText().trim().toIntOrNull() ?: 0
        } else {
            file.parentFile.mkdirs()
            0
        }

        file.writeText((current + 1).toString())
    }
}
