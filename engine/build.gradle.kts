plugins {
    id("java")
}

dependencies {
    implementation("redis.clients:jedis:5.1.2")
    implementation("org.mongodb:mongodb-driver-sync:5.1.0")

    implementation("com.github.ben-manes.caffeine:caffeine:2.9.2")

    // Pix APIs
    implementation("com.google.zxing:core:3.5.1")
    implementation("com.google.zxing:javase:3.5.1")

    compileOnly(
        files(
            "${rootProject.projectDir}/apis/spigot.jar",
            "${rootProject.projectDir}/apis/bungee.jar",
            "${rootProject.projectDir}/apis/slime.jar",
        )
    )
}