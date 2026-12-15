import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication
import kotlinx.html.link
import kotlinx.html.script
import kotlinx.html.style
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
                                  document.documentElement.setAttribute('data-theme', 'dark');
                                  document.documentElement.style.backgroundColor = '#111113';
                                  var s = document.createElement('style');
                                  s.id = 'pre-dark-mask';
                                  s.textContent = 'body{background-color:#111113!important;opacity:0;}';
                                  document.head.appendChild(s);
                                } else {
                                  document.documentElement.setAttribute('data-theme', 'light');
                                }
                              } catch (e) {}
                            })();
                            """.trimIndent()
                        )
                    }
                }
                style {
                    unsafe {
                        raw(
                            """
                            :root {
                              --ed-accent: #1D4ED8;
                              --ed-border-hover: #A1A1AA;
                              --ed-surface-hover: rgba(29, 78, 216, 0.04);
                              --ed-shadow-hover: 0 6px 20px -12px rgba(24, 24, 27, 0.18);
                              --ed-ease: cubic-bezier(0.22, 1, 0.36, 1);
                            }
                            html[data-theme="dark"] {
                              --ed-accent: #60A5FA;
                              --ed-border-hover: #3F3F46;
                              --ed-surface-hover: rgba(96, 165, 250, 0.05);
                              --ed-shadow-hover: 0 8px 24px -14px rgba(0, 0, 0, 0.65);
                            }
                            @keyframes editorialFadeUp {
                              from { opacity: 0; transform: translateY(8px); }
                              to { opacity: 1; transform: translateY(0); }
                            }
                            .editorial-fade-up {
                              animation: editorialFadeUp 380ms var(--ed-ease) both;
                            }
                            .editorial-delay-1 { animation-delay: 45ms; }
                            .editorial-delay-2 { animation-delay: 90ms; }
                            .editorial-delay-3 { animation-delay: 135ms; }
                            .editorial-delay-4 { animation-delay: 180ms; }
                            html.has-reveal .editorial-reveal {
                              opacity: 0;
                              transform: translateY(10px);
                              transition: opacity 420ms var(--ed-ease), transform 420ms var(--ed-ease);
                            }
                            html.has-reveal .editorial-reveal.is-visible {
                              opacity: 1;
                              transform: translateY(0);
                            }
                            .editorial-nav-link {
                              transition: background-color 160ms ease, color 160ms ease;
                            }
                            .editorial-nav-link:hover {
                              background-color: var(--ed-surface-hover);
                            }
                            .editorial-btn {
                              transition: transform 160ms var(--ed-ease), opacity 160ms ease, border-color 160ms ease, box-shadow 160ms ease;
                            }
                            .editorial-btn:hover {
                              transform: translateY(-1px);
                              border-color: var(--ed-accent);
                              box-shadow: var(--ed-shadow-hover);
                            }
                            .editorial-btn:active {
                              transform: translateY(0);
                            }
                            .editorial-card {
                              transition: transform 180ms var(--ed-ease), border-color 180ms ease, box-shadow 180ms ease;
                            }
                            .editorial-card:hover {
                              transform: translateY(-2px);
                              border-color: var(--ed-border-hover);
                              box-shadow: var(--ed-shadow-hover);
                            }
                            .editorial-card-arrow {
                              display: inline-block;
                              transition: transform 180ms var(--ed-ease);
                            }
                            .editorial-card:hover .editorial-card-arrow {
                              transform: translateX(3px);
                            }
                            .editorial-link-arrow {
                              display: inline-block;
                              transition: transform 160ms var(--ed-ease);
                            }
                            .editorial-link-arrow:hover {
                              transform: translateX(3px);
                            }
                            .editorial-milestone {
                              transition: border-color 180ms ease, box-shadow 180ms ease;
                            }
                            .editorial-milestone:hover {
                              border-color: var(--ed-border-hover);
                              box-shadow: var(--ed-shadow-hover);
                            }
                            .editorial-stage-row {
                              transition: background-color 160ms ease;
                            }
                            .editorial-stage-row:hover {
                              background-color: var(--ed-surface-hover);
                            }
                            .editorial-thumb {
                              transition: transform 200ms var(--ed-ease), border-color 200ms ease;
                            }
                            .editorial-thumb:hover {
                              transform: scale(1.02);
                              border-color: var(--ed-border-hover);
                            }
                            .article-reading-progress {
                              position: fixed;
                              top: 0;
                              left: 0;
                              width: 100%;
                              height: 2px;
                              background-color: var(--ed-accent);
                              transform-origin: left center;
                              transform: scaleX(0);
                              z-index: 200;
                              pointer-events: none;
                              will-change: transform;
                            }
                            @media (prefers-reduced-motion: reduce) {
                              .editorial-fade-up,
                              html.has-reveal .editorial-reveal {
                                animation: none !important;
                                transition: none !important;
                                opacity: 1 !important;
                                transform: none !important;
                              }
                              .editorial-btn,
                              .editorial-card,
                              .editorial-card-arrow,
                              .editorial-link-arrow,
                              .editorial-milestone,
                              .editorial-stage-row,
                              .editorial-thumb,
                              .editorial-nav-link {
                                transition: none !important;
                              }
                              .editorial-btn:hover,
                              .editorial-card:hover,
                              .editorial-card:hover .editorial-card-arrow,
                              .editorial-link-arrow:hover,
                              .editorial-thumb:hover {
                                transform: none !important;
                              }
                            }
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
