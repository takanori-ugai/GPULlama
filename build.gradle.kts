import io.gitlab.arturbosch.detekt.Detekt
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

plugins {
    kotlin("jvm") version "2.5.0"
    java
    id("com.gradleup.shadow") version "9.6.1"
    id("org.jetbrains.dokka") version "2.3.1"
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
    id("org.jlleitschuh.gradle.ktlint") version "15.0.1"
    id("com.github.jk1.dependency-license-report") version "3.1.6"
    id("com.diffplug.spotless") version "8.12.0"
    application
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    maven {
        url = uri("https://raw.githubusercontent.com/beehive-lab/tornado/maven-tornadovm")
    }
    mavenCentral()
}

dependencies {
    implementation("dev.langchain4j:langchain4j:1.25.0")
    implementation("dev.langchain4j:langchain4j-gpu-llama3:1.24.1-beta34")
    implementation("dev.langchain4j:langchain4j-open-ai:1.25.0")
    implementation("tornado:tornado-matrices:1.1.1")
    implementation("tornado:tornado-api:1.1.1")
    testImplementation(kotlin("test"))
}

tasks {
    compileKotlin {
        compilerOptions.jvmTarget = JvmTarget.JVM_21
    }

    compileTestKotlin {
        compilerOptions.jvmTarget = JvmTarget.JVM_21
    }

    compileJava {
        options.encoding = "UTF-8"
        sourceCompatibility = "21"
        targetCompatibility = "21"
        options.compilerArgs.add("--enable-preview")
    }

    compileTestJava {
        options.encoding = "UTF-8"
        sourceCompatibility = "21"
        targetCompatibility = "21"
        options.compilerArgs.add("--enable-preview")
    }

    test {
        useJUnitPlatform()
    }

    withType<Detekt>().configureEach {
        // Target version of the generated JVM bytecode. It is used for type resolution.
        jvmTarget = "21"
        reports {
            html.required.set(true)
            xml.required.set(true)
            txt.required.set(true)
            sarif.required.set(true)
        }
    }

    val execute by registering(JavaExec::class) {
        group = "application"
        mainClass.set(
            if (project.hasProperty("mainClass")) {
                project.property("mainClass") as String
            } else {
                application.mainClass.get()
            },
        )
        classpath = sourceSets.main.get().runtimeClasspath
    }
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("org.example.MainKt")
    applicationDefaultJvmArgs = listOf("--add-modules=jdk.incubator.vector", "--enable-preview")
}

ktlint {
    verbose.set(true)
    version.set("2.0.0")
    outputToConsole.set(true)
    coloredOutput.set(true)
    reporters {
        reporter(ReporterType.CHECKSTYLE)
        reporter(ReporterType.JSON)
        reporter(ReporterType.HTML)
    }
    filter {
        exclude("**/style-violations.kt")
    }
}

detekt {
    buildUponDefaultConfig = true // preconfigure defaults
    allRules = false // activate all available (even unstable) rules.
    config.setFrom("$projectDir/config/detekt.yml")
}

dokka.dokkaSourceSets {
    configureEach {
        jdkVersion.set(21)
        enableJdkDocumentationLink.set(false)
        enableKotlinStdLibDocumentationLink.set(false)
    }
}

spotless {
    java {
        target("src/*/java/**/*.java")
        // Use the default importOrder configuration
        importOrder()
        removeUnusedImports()
        // Spotless runs on Gradle's JVM, independently of the Java 21 toolchain.
        googleJavaFormat(if (JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_25)) "1.30.0" else "1.28.0")
        formatAnnotations()
    }
}
