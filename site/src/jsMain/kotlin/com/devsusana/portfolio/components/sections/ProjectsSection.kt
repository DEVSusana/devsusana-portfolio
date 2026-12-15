package com.devsusana.portfolio.components.sections

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.widgets.BadgeTone
import com.devsusana.portfolio.components.widgets.TechBadge
import com.devsusana.portfolio.data.LocalProjectsData
import com.devsusana.portfolio.i18n.rememberStrings
import com.devsusana.portfolio.styles.SitePalette
import com.devsusana.portfolio.styles.fontMono
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.components.graphics.Image
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.UncoloredLinkVariant
import com.varabyte.kobweb.silk.components.navigation.UndecoratedLinkVariant
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.P

/**
 * Case study section for HomeTutorPro: architecture pillars, technical decisions,
 * and Play Store UI screenshots.
 */
@Composable
fun ProjectsSection(modifier: Modifier = Modifier) {
    val project = LocalProjectsData.homeTutorPro
    val colorMode = ColorMode.current
    val strings = rememberStrings()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .id("hometutorpro")
            .classNames("editorial-reveal")
            .styleModifier { property("scroll-margin-top", "5rem") }
            .padding(topBottom = 3.5.cssRem)
            .borderBottom(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode)),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(1.5.cssRem)
    ) {
        // Section Header with monospace index
        Column(verticalArrangement = Arrangement.spacedBy(0.5.cssRem)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.6.cssRem)
            ) {
                SpanText(
                    text = "01 /",
                    modifier = Modifier
                        .color(SitePalette.primaryAction(colorMode))
                        .fontMono()
                        .fontSize(0.9.cssRem)
                        .fontWeight(FontWeight.SemiBold)
                )
                SpanText(
                    text = strings.htpEyebrow,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontMono()
                        .fontSize(0.85.cssRem)
                )
            }

            H2(attrs = { style { property("margin", "0") } }) {
                SpanText(
                    text = "${project.title}: ${strings.htpSubtitle}",
                    modifier = Modifier
                        .color(SitePalette.textPrimary(colorMode))
                        .styleModifier { property("font-size", "clamp(1.35rem, 3.5vw, 1.85rem)") }
                        .fontWeight(FontWeight.Bold)
                )
            }

            P(attrs = { style { property("margin", "0") } }) {
                SpanText(
                    text = strings.htpDescription,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontSize(1.cssRem)
                        .lineHeight(1.6.cssRem)
                )
            }
        }

        // Tags
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .styleModifier {
                    property("flex-wrap", "wrap")
                    property("gap", "0.5rem")
                }
        ) {
            project.tags.forEach { tag ->
                TechBadge(text = tag)
            }
        }

        // Flat Editorial Details Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .backgroundColor(SitePalette.surface(colorMode))
                .borderRadius(8.px)
                .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                .styleModifier {
                    property("padding", "clamp(1.25rem, 3vw, 2rem)")
                    property("min-width", "0")
                    property("overflow", "hidden")
                    property("box-sizing", "border-box")
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .styleModifier { property("min-width", "0") },
                verticalArrangement = Arrangement.spacedBy(2.cssRem)
            ) {
                // Problem Statement
                Column(verticalArrangement = Arrangement.spacedBy(0.5.cssRem)) {
                    H3(attrs = { style { property("margin", "0") } }) {
                        SpanText(
                            text = strings.htpWhyTitle,
                            modifier = Modifier
                                .color(SitePalette.textPrimary(colorMode))
                                .fontSize(1.15.cssRem)
                                .fontWeight(FontWeight.SemiBold)
                        )
                    }
                    SpanText(
                        text = strings.htpWhyText,
                        modifier = Modifier
                            .color(SitePalette.textSecondary(colorMode))
                            .fontSize(0.95.cssRem)
                            .lineHeight(1.6.cssRem)
                    )
                }

                // Architecture & Features Grid (Architecture first)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .styleModifier {
                            property("display", "grid")
                            property("grid-template-columns", "repeat(auto-fit, minmax(min(100%, 320px), 1fr))")
                            property("gap", "2rem")
                        }
                ) {
                    // Architecture Pillars
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.6.cssRem)
                    ) {
                        H3(attrs = { style { property("margin", "0") } }) {
                            SpanText(
                                text = strings.htpArchitecturePillarsTitle,
                                modifier = Modifier
                                    .color(SitePalette.textPrimary(colorMode))
                                    .fontSize(1.1.cssRem)
                                    .fontWeight(FontWeight.SemiBold)
                            )
                        }
                        strings.htpArchitectureHighlights.forEach { highlight ->
                            SpanText(
                                text = "• $highlight",
                                modifier = Modifier
                                    .color(SitePalette.textSecondary(colorMode))
                                    .fontSize(0.92.cssRem)
                                    .lineHeight(1.55.cssRem)
                            )
                        }
                    }

                    // Key Features
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.6.cssRem)
                    ) {
                        H3(attrs = { style { property("margin", "0") } }) {
                            SpanText(
                                text = strings.htpKeyFeaturesTitle,
                                modifier = Modifier
                                    .color(SitePalette.textPrimary(colorMode))
                                    .fontSize(1.1.cssRem)
                                    .fontWeight(FontWeight.SemiBold)
                            )
                        }
                        strings.htpKeyFeatures.forEach { feature ->
                            SpanText(
                                text = "• $feature",
                                modifier = Modifier
                                    .color(SitePalette.textSecondary(colorMode))
                                    .fontSize(0.92.cssRem)
                                    .lineHeight(1.55.cssRem)
                            )
                        }
                    }
                }

                // Banner Image (subtle 1px frame, capped height so it doesn't dominate)
                Image(
                    src = project.bannerPath,
                    alt = "HomeTutorPro Feature Graphic",
                    modifier = Modifier
                        .fillMaxWidth()
                        .borderRadius(6.px)
                        .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                        .styleModifier {
                            property("max-height", "240px")
                            property("object-fit", "cover")
                        }
                )

                // Screenshots Gallery (compact horizontal strip keeping all 8 screenshots)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .styleModifier { property("min-width", "0") },
                    verticalArrangement = Arrangement.spacedBy(0.75.cssRem)
                ) {
                    H3(attrs = { style { property("margin", "0") } }) {
                        SpanText(
                            text = strings.htpScreenshotsTitle,
                            modifier = Modifier
                                .color(SitePalette.textPrimary(colorMode))
                                .fontSize(1.1.cssRem)
                                .fontWeight(FontWeight.SemiBold)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .styleModifier {
                                property("max-width", "100%")
                                property("min-width", "0")
                                property("flex-wrap", "nowrap")
                                property("overflow-x", "auto")
                                property("justify-content", "flex-start")
                                property("gap", "0.85rem")
                                property("padding-bottom", "0.5rem")
                            },
                        horizontalArrangement = Arrangement.Start
                    ) {
                        strings.htpScreenshots.forEach { (path, caption) ->
                            val isLandscape = path.contains("landscape") || path.contains("panoramico")
                            Column(
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(0.35.cssRem),
                                modifier = Modifier
                                    .styleModifier {
                                        if (isLandscape) {
                                            property("flex", "0 0 320px")
                                        } else {
                                            property("flex", "0 0 135px")
                                        }
                                    }
                            ) {
                                Image(
                                    src = path,
                                    alt = caption,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .classNames("editorial-thumb")
                                        .borderRadius(6.px)
                                        .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                                )
                                SpanText(
                                    text = caption,
                                    modifier = Modifier
                                        .color(SitePalette.textSecondary(colorMode))
                                        .fontMono()
                                        .fontSize(0.75.cssRem)
                                )
                            }
                        }
                    }
                }

                // GitHub CTA
                project.githubUrl?.let { url ->
                    Row(
                        modifier = Modifier.padding(top = 0.5.cssRem),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Link(
                            path = url,
                            variant = UndecoratedLinkVariant.then(UncoloredLinkVariant),
                            modifier = Modifier
                                .classNames("editorial-btn")
                                .backgroundColor(SitePalette.background(colorMode))
                                .border(1.px, LineStyle.Solid, SitePalette.primaryAction(colorMode))
                                .borderRadius(6.px)
                                .padding(leftRight = 1.25.cssRem, topBottom = 0.6.cssRem)
                        ) {
                            SpanText(
                                text = strings.htpCtaGithub,
                                modifier = Modifier
                                    .color(SitePalette.primaryAction(colorMode))
                                    .fontMono()
                                    .fontSize(0.85.cssRem)
                                    .fontWeight(FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }
    }
}
