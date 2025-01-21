plugins {
    id("java")
}

dependencies {
    implementation(":pylon")
    implementation(":pylon-bukkit")

    compileOnly(files(
        "../apis/spigot.jar"
    ))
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