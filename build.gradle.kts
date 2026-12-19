plugins {
    id("java")
    id("com.gradleup.shadow") version "9.2.2"
}

group = "com.novystxr"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    maven("https://jitpack.io")
}

tasks.shadowJar {
    archiveClassifier.set("")
    mergeServiceFiles()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.jar {
    manifest {
        attributes("Main-Class" to "com.novystxr.VMBusPanner")
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies {
    implementation("com.melloware:jintellitype:1.5.6")
    implementation("net.java.dev.jna:jna:4.5.1")
    implementation("com.github.novystar:Voicemeeter-JNA-Interface:1.0.0")
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}