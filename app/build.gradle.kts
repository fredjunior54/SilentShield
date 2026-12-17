plugins {
    base
    id("com.android.application") version "9.4.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21" apply false
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
    id("com.diffplug.spotless") version "8.10.4"
}

detekt {
    config.setFrom("config/detekt/detekt.yml")
    buildUponDefaultConfig = true
    source.setFrom("app/src/main/java", "app/src/test/java")
}

spotless {
    kotlin {
        target("app/src/**/*.kt")
        ktfmt().kotlinlangStyle()
    }
    kotlinGradle {
        target("*.gradle.kts", "app/*.gradle.kts")
        ktfmt().kotlinlangStyle()
    }
}

val detektDesign by tasks.registering {
    group = "verification"
    dependsOn(tasks.named("detekt"))
    val sources =
        fileTree("app/src/main/java") {
            include("**/ui/**/*.kt")
            exclude("**/ui/theme/**")
        }
    inputs.files(sources)
    doLast {
        val literals =
            Regex(
                """\b\d+(?:\.\d+)?\.(?:dp|sp)\b|Color\(0x|Brush\.\w*Gradient|rememberInfiniteTransition""",
            )
        sources.forEach { file ->
            check(!literals.containsMatchIn(file.readText())) {
                "Use shared design tokens and Material motion in ${file.relativeTo(rootDir)}."
            }
        }
    }
}

tasks.named("check") { dependsOn(detektDesign) }
