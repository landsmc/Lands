subprojects {
    apply(plugin = "java")

    group = "net.minecraft.nord"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }

    dependencies {
        val lombok = "org.projectlombok:lombok:1.18.36"

        "implementation"(lombok)
        "annotationProcessor"(lombok)
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
    }
}