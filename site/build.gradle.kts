import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication
import kotlinx.html.link
import kotlinx.html.script
import kotlinx.html.unsafe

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
            description.set("Susana Córdoba - Senior Android Engineer & Tech Lead. Kotlin, Jetpack Compose, Clean Architecture, and deterministic agentic workflows.")
            head.add {
                link(rel = "preconnect", href = "https://fonts.googleapis.com")
                link(rel = "preconnect", href = "https://fonts.gstatic.com") {
                    attributes["crossorigin"] = ""
                }
                link(
                    rel = "stylesheet",
                    href = "https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500;600;700&display=swap"
                )
                script {
                    async = true
                    src = "https://www.googletagmanager.com/gtag/js?id=G-RWDK35L1YX"
                }
                script {
                    unsafe {
                        raw(
                            """
                            window.dataLayer = window.dataLayer || [];
                            function gtag(){dataLayer.push(arguments);}
                            gtag('js', new Date());
                            gtag('config', 'G-RWDK35L1YX');
                            """.trimIndent()
                        )
                    }
                }
                script {
                    unsafe {
                        raw(
                            """
                            (function() {
                              try {
                                if (localStorage.getItem('devsusana:colorMode') === 'DARK') {
                                  document.documentElement.style.backgroundColor = '#111113';
                                  var s = document.createElement('style');
                                  s.id = 'pre-dark-mask';
                                  s.textContent = 'body{background-color:#111113!important;opacity:0;}';
                                  document.head.appendChild(s);
                                }
                              } catch (e) {}
                            })();
                            """.trimIndent()
                        )
                    }
                }
            }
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
