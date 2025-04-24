plugins {
    id("java")
}

repositories {
    maven("https://repo.codemc.io/repository/maven-public/") {
        name = "CodeMC"
    }
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":engine:bukkit"))

    implementation("xyz.xenondevs:particle:1.8.4")
    implementation("de.tr7zw:item-nbt-api:2.13.2")

    compileOnly(
        files(
            "${rootProject.projectDir}/libs/spigot.jar",
            "${rootProject.projectDir}/libs/protocol.jar",
            "${rootProject.projectDir}/libs/slime.jar"
        )
    )
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}