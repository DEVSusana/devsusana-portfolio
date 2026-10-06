// Root build.gradle.kts for devsusana-portfolio

tasks.register("kobwebRun") {
    group = "kobweb"
    description = "Alias for :site:kobwebStart"
    dependsOn(":site:kobwebStart")
}
