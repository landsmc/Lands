plugins {
    id("java")
}

dependencies {
    implementation(project(":pylon"))

    compileOnly("redis.clients:jedis:5.1.2")

    compileOnly(
        files(
            "../apis/bungee.jar"
        )
    )
}

tasks.register<Copy>("copyJar") {
    dependsOn("jar")

    from("build/libs/pylon-proxy-1.0.0-SNAPSHOT.jar")
    into("../server/proxy/plugins")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(
        configurations.runtimeClasspath.get().map {
            if (it.isDirectory) it else zipTree(it)
        }
    )
}