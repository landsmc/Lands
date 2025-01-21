plugins {
    id("java")
}

dependencies {
    implementation(project(":pylon"))

    compileOnly("redis.clients:jedis:5.1.2")

    compileOnly(
        files(
            "../apis/spigot.jar",
            "../apis/slime.jar",
            "../apis/protocol.jar"
        )
    )
}

tasks.register<Copy>("copyJar") {
    dependsOn("jar")

    from("build/libs/pylon-bukkit-1.0.0-SNAPSHOT.jar")
    into("../server/hub/plugins")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(
        configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        }
    )
}