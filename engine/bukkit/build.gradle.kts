plugins {
    id("java")
    id("net.minecrell.plugin-yml.bukkit") version "0.6.0"
}

dependencies {
    implementation(project(":engine"))

    implementation("net.wesjd:anvilgui:1.10.4-SNAPSHOT")

    // Pix APIs
    compileOnly("com.google.zxing:core:3.5.1")
    compileOnly("com.google.zxing:javase:3.5.1")

    compileOnly("redis.clients:jedis:5.1.2")
    compileOnly("xyz.xenondevs:particle:1.8.4")

    compileOnly(
        files(
            "${rootProject.projectDir}/libs/spigot.jar",
            "${rootProject.projectDir}/libs/protocol.jar",
            "${rootProject.projectDir}/libs/viaversion.jar"
        )
    )
}

bukkit {
    name = "engine-bukkit"
    main = "br.lands.dev.engine.bukkit.BukkitEngine"
    author = "Cássio Martim"
    version = project.version as String
    apiVersion = "1.8.8"
    depend = listOf("ProtocolLib")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(
        configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        }
    )
}