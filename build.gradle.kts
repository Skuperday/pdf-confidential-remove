plugins {
    id("java")
    application
}

group = "org.example"
version = "1.0.0"

repositories {
    maven {
        url = uri("https://repository.groupdocs.com/repo/")
    }
    mavenCentral()
}

dependencies {
    implementation("org.apache.pdfbox:pdfbox:3.0.2")
    implementation("org.yaml:snakeyaml:2.5")
}

application {
    mainClass.set("org.example.Main")
}

tasks.jar {
    archiveBaseName.set("pdf-redactor")
    manifest {
        attributes("Main-Class" to "org.example.Main")
    }
}

val stageDir = layout.buildDirectory.dir("stage")
val resourcesDir = layout.buildDirectory.dir("jpackage-resources")

tasks.register<Copy>("stageApp") {
    dependsOn(tasks.jar)
    into(stageDir)
    from(tasks.jar)
    from(configurations.runtimeClasspath)
}

tasks.register<Copy>("jpackageResources") {
    into(resourcesDir)
    from("src/main/resources/config.yaml")
}

tasks.register<Exec>("jpackageImage") {
    dependsOn("stageApp", "jpackageResources")

    val jarName = tasks.jar.get().archiveFileName.get()
    val inputDir = stageDir.get().asFile
    val resDir = resourcesDir.get().asFile
    val outDir = layout.buildDirectory.dir("jpackage").get().asFile

    doFirst {
        val appDir = outDir.resolve("pdf-redactor")
        if (appDir.exists()) {
            try {
                delete(appDir)
            } catch (e: Exception) {
                println("Не удалось удалить старую сборку: ${'$'}{e.message}")
            }
        }
    }

    commandLine(
        "jpackage",
        "--type", "app-image",
        "--dest", outDir.absolutePath,
        "--input", inputDir.absolutePath,
        "--name", "pdf-redactor",
        "--main-jar", jarName,
        "--main-class", "org.example.Main",
        "--resource-dir", resDir.absolutePath,
        "--app-version", project.version.toString(),
        "--win-console"
    )
}

tasks.register("printRuntimeClasspath") {
    doLast {
        println(sourceSets.main.get().runtimeClasspath.asPath)
    }
}
