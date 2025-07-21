plugins {
    id("java")
    id("net.minecrell.plugin-yml.bukkit") version "0.6.0"
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":engine:bukkit"))

    compileOnly(
        files(
            "C://API/LandsSpigot.jar",
            "C://API/slimeworldmanager-plugin-2.2.1.jar"
        )
    )
}

bukkit {
    name = "lands-event"
    main = "br.lands.dev.event.Event"
    author = "Cássio Martim"
    version = project.version as String
    apiVersion = "1.8.8"
    depend = listOf("SlimeWorldManager")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}