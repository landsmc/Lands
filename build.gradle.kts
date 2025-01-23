subprojects {
    apply(plugin = "java")

    group = "net.minecraft.nord"
    version = "1.0.0-SNAPSHOT"

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    repositories {
        mavenCentral()
    }

    dependencies {
        val lombok = "org.projectlombok:lombok:1.18.36"

        "implementation"(lombok)
        "annotationProcessor"(lombok)
    }
}