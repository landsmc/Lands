subprojects {
    apply(plugin = "java")

    group = "net.server.lands"
    version = "1.0.0-SNAPSHOT"

    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion.set(JavaLanguageVersion.of(17))
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release.set(17)
    }

    repositories {
        mavenCentral()

        maven("https://repo.codemc.io/repository/maven-snapshots/") {
            name = "codemc-snapshots"
        }
    }

    dependencies {
        val lombok = "org.projectlombok:lombok:1.18.36"

        "implementation"(lombok)
        "annotationProcessor"(lombok)
    }
}