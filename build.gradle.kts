plugins {
    application
    alias(libs.plugins.javafx)
    alias(libs.plugins.jlink)
}

version = "0.5"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(libs.versions.java.get())
    }
}

javafx {
    version = libs.versions.javafx.get()
    modules("javafx.controls", "javafx.fxml")
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// JavaFX loads native libraries, which JDK 24+ warns about unless it is allowed explicitly.
val nativeAccess = listOf("--enable-native-access=javafx.graphics")

application {
    mainModule = "amthauer"
    mainClass = "org.mystic.amthauer.AmthauerTest"
    applicationDefaultJvmArgs = nativeAccess
}

jlink {
    options = listOf("--strip-debug", "--compress", "zip-6", "--no-header-files", "--no-man-pages")
    launcher {
        name = "Amthauer-test"
        jvmArgs = nativeAccess
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-Xlint:all")
}

tasks.test {
    useJUnitPlatform()
    // Tests run on the classpath, so JavaFX is in the unnamed module here.
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}
