plugins {
    id("java")
}

dependencies {
    implementation("redis.clients:jedis:5.1.2")
    implementation("org.mongodb:mongodb-driver-sync:5.1.0")

    implementation("com.github.ben-manes.caffeine:caffeine:2.9.2")

    compileOnly(
        files(
            "../apis/spigot.jar",
            "../apis/bungee.jar",
            "../apis/slime.jar",
        )
    )
}