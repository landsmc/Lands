plugins {
    id("java")
}

dependencies {
    implementation("redis.clients:jedis:5.1.2")
    implementation("org.mongodb:mongodb-driver-sync:5.1.0")

    compileOnly(
        files(
            "../apis/spigot.jar",
            "../apis/bungee.jar",
            "../apis/slime.jar",
        )
    )
}