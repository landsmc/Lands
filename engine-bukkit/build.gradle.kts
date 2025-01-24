plugins {
    id("java")
}

dependencies {
    implementation(project(":engine"))

    compileOnly("redis.clients:jedis:5.1.2")

    compileOnly(
        files(
            "../apis/spigot.jar",
            "../apis/protocol.jar"
        )
    )
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(
        configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        }
    )
}