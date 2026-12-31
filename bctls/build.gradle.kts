plugins {
    `java-library`
}

group = "com.github.zhkl0228"
version = "1.12.0"

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

dependencies {
    api("org.bouncycastle:bcutil-jdk18on:1.87")
    implementation("org.brotli:dec:0.1.2")
    implementation("io.airlift:aircompressor:2.0.3")
    implementation("org.slf4j:slf4j-api:2.0.20")

    testImplementation("junit:junit:4.13.2")
}
