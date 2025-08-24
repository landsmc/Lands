plugins {
    id("java")
    id("net.minecrell.plugin-yml.bukkit") version "0.6.0"
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":engine:bukkit"))
    compileOnly(project(":engine"))
    compileOnly(project(":engine:bukkit"))

    compileOnly(
        files(
            "C://API/LandsSpigot.jar",
            "C://API/slimeworldmanager-plugin-2.2.1.jar"
        )
    )
}

bukkit {
    name = "hub"
    main = "br.lands.dev.hub.Hub"
    author = "Cássio Martim"
    version = project.version as String
    apiVersion = "1.8.8"
    depend = listOf("SlimeWorldManager")
}

tasks.register<Copy>("copyJar") {
    dependsOn("jar")

    from("build/libs/hub-1.0.0-SNAPSHOT.jar")
    into("../server/hubs/normal/plugins")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}