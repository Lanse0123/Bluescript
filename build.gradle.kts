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

    // reflection! fun!
    implementation("org.atteo.classindex:classindex:3.13")
    annotationProcessor("org.atteo.classindex:classindex:3.13") // for gradle 5.0+

    // json for gson :p
    implementation("org.json:json:20251224")
    implementation ("com.google.code.gson:gson:2.14.0")

    // %appdata%
    implementation("dev.dirs:directories:26")
}

tasks.test {
    useJUnitPlatform()
}