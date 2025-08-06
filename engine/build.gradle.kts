plugins {
    id("java")
}

repositories {
    maven("https://libraries.minecraft.net/")
}

dependencies {
    implementation("redis.clients:jedis:5.1.2")
    implementation("org.mongodb:mongodb-driver-sync:5.1.0")
    implementation("com.mojang:authlib:1.5.25")

    implementation("com.github.ben-manes.caffeine:caffeine:2.9.2")

    // Pix APIs
    implementation("com.google.zxing:core:3.5.1")
    implementation("com.google.zxing:javase:3.5.1")
    implementation("net.dv8tion:JDA:5.6.1")

    compileOnly(
        files(
            "C://API/LandsSpigot.jar",
            "C://API/Zartema.jar",
            "C://API/slimeworldmanager-plugin-2.2.1.jar",
        )
    )
}