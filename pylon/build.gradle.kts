plugins {
    id("java")
}

dependencies {
    compileOnly(files(
        "../apis/spigot.jar",
        "../apis/bungee.jar"
    ))
}