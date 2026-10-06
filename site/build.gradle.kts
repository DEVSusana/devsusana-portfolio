import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kobweb.application)
    alias(libs.plugins.kobwebx.markdown)
}

group = "com.devsusana.portfolio"
version = "1.0.0"

kobweb {
    app {
        index {
            description.set("Susana Córdoba - Senior Android Engineer / Tech Lead. Building production-grade mobile systems & mastering Agentic Programming.")
        }
    }
}

kotlin {
    configAsKobwebApplication("site")

    sourceSets {
        jsMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.html.core)
            implementation(libs.kobweb.core)
            implementation(libs.kobweb.silk)
            implementation(libs.silk.icons.fa)
            implementation(libs.kobwebx.markdown)
        }
    }
}

// Packages Kobweb static export into public/ directory for Firebase Hosting deployment
tasks.register<Copy>("packageForFirebase") {
    dependsOn("kobwebExport")
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    from(".kobweb/site/system")
    from(".kobweb/site/resources")
    from(".kobweb/site/pages")
    into(rootProject.layout.projectDirectory.dir("public"))
}
