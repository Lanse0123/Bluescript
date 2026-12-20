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

    // vorbis to play ogg files to save space because java doesn't natively support it I guess
    implementation("com.googlecode.soundlibs:mp3spi:1.9.5.4")
    implementation("com.googlecode.soundlibs:vorbisspi:1.0.3.3")
    implementation("com.googlecode.soundlibs:jorbis:0.0.17")

    // I wanted to measure the size of an object... What a rabbit hole
    implementation("org.openjdk.jol:jol-core:0.17")
}

tasks.test {
    useJUnitPlatform()
}