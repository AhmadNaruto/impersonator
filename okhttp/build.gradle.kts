import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `java-library`
    kotlin("jvm") version "2.1.21"
}

group = "com.github.zhkl0228"
version = "1.12.0"

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_1_8)
        freeCompilerArgs.addAll(
            "-opt-in=okhttp3.internal.OkHttpInternalApi",
            "-Xjvm-default=all",
        )
    }
}

dependencies {
    api(project(":impersonator-bctls"))
    api("com.squareup.okio:okio:3.18.1")
    compileOnly("org.codehaus.mojo:animal-sniffer-annotations:1.27")
    implementation("org.slf4j:slf4j-api:2.0.20")

    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:2.1.21")
    testImplementation("com.alibaba:fastjson:2.0.65")
}
