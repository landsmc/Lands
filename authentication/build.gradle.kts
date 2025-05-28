plugins {
    id("java")
    id("net.minecrell.plugin-yml.bukkit") version "0.6.0"
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":engine:bukkit"))

    implementation("de.mkammerer:argon2-jvm:2.11")

    compileOnly(
        files(
            "${rootProject.projectDir}/libs/spigot.jar"
        )
    )
}

bukkit {
    name = "auth"
    main = "br.lands.dev.auth.Auth"
    author = "Cássio Martim"
    version = project.version as String
    apiVersion = "1.8.8"
}

tasks.register<Copy>("copyJar") {
    dependsOn("jar")

    from("build/libs/hub-1.0.0-SNAPSHOT.jar")
    into("../server/auth/plugins")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}