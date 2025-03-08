plugins {
    id("java")
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":engine-bukkit"))

    compileOnly(
        files(
            "../apis/spigot.jar",
            "../apis/slime.jar"
        )
    )
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}