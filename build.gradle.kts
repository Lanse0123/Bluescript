plugins {
    id("java")
}

group = "lanse.bluescript"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // because @NotNull / @Nullable are not standardized
    compileOnly("org.jetbrains:annotations:13.0")

    // because BigDecimal doesn't support trig
    implementation("ch.obermuhlner:big-math:2.3.2")
}

tasks.test {
    useJUnitPlatform()
}