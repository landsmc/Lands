plugins {
    id("java")
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":engine-bukkit"))

    compileOnly(
        files(
            "${rootProject.projectDir}/apis/spigot.jar"
        )
    )
}

tasks.register<Copy>("copyJar") {
    dependsOn("jar")

    from("build/libs/hub-1.0.0-SNAPSHOT.jar")
    into("../server/hubs/normal/plugins")
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}