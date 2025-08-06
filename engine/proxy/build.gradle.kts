plugins {
    id("java")
}

repositories {
    maven("https://libraries.minecraft.net/")
}

dependencies {
    implementation(project(":engine"))

    compileOnly("redis.clients:jedis:5.1.2")
    compileOnly("com.github.ben-manes.caffeine:caffeine:2.9.2")

    compileOnly(
        files(
            "C://API/Zartema.jar"
        )
    )
    implementation("net.dv8tion:JDA:5.6.1")
    implementation("club.minnced:discord-webhooks:0.8.2")
    implementation("org.springframework.boot:spring-boot-starter-web:3.5.3")
    implementation("com.mojang:authlib:1.5.25")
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