import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "com.abrandt.plugins.ColorAdditions"
version = "0.0.5"

val webstormVersion = "2026.2"
val latestWebstormVersion = "2026.3.0.1"
val webstormHome = providers.gradleProperty("webstormHome")
val latestWebstormHome = providers.gradleProperty("latestWebstormHome")

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        if (webstormHome.isPresent) {
            local(webstormHome)
        } else {
            webstorm(webstormVersion)
        }
        bundledPlugin("JavaScript")
        testFramework(TestFrameworkType.Platform)
        pluginVerifier()
        zipSigner()
    }
    testImplementation("junit:junit:4.13.2")
}

intellijPlatform {
    instrumentCode = false

    pluginConfiguration {
        ideaVersion {
            sinceBuild = "262"
        }
    }

    pluginVerification {
        freeArgs = listOf("-offline")
        ides {
            current()
            if (latestWebstormHome.isPresent) {
                local(latestWebstormHome)
            } else {
                create(IntelliJPlatformType.WebStorm, latestWebstormVersion)
            }
        }
    }

    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
        val channel = project.version.toString().substringAfter('-', "default").substringBefore('.')
        channels = listOf(channel)
    }
}
