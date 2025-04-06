plugins {
    id("java")
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":engine-bukkit"))

    compileOnly(
        files(
            "${rootProject.projectDir}/apis/spigot.jar",
            "${rootProject.projectDir}/apis/slime.jar"
        )
    )
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}