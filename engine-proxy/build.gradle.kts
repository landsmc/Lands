plugins {
    id("java")
}

dependencies {
    implementation(project(":engine"))

    compileOnly("redis.clients:jedis:5.1.2")
    compileOnly("com.github.ben-manes.caffeine:caffeine:2.9.2")

    compileOnly(
        files(
            "${rootProject.projectDir}/apis/bungee.jar"
        )
    )
}

tasks.register<Copy>("copyJar") {
    dependsOn("jar")

    from("build/libs/engine-proxy-1.0.0-SNAPSHOT.jar")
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