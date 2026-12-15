package com.devsusana.portfolio.components.sections

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.widgets.BadgeTone
import com.devsusana.portfolio.components.widgets.ProfileAvatar
import com.devsusana.portfolio.components.widgets.SocialLinks
import com.devsusana.portfolio.components.widgets.TechBadge
import com.devsusana.portfolio.i18n.rememberStrings
import com.devsusana.portfolio.styles.SitePalette
import com.devsusana.portfolio.styles.fontMono
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.UncoloredLinkVariant
import com.varabyte.kobweb.silk.components.navigation.UndecoratedLinkVariant
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.H1
import org.jetbrains.compose.web.dom.P

/**
 * Editorial hero section introducing Susana Córdoba, her current role, location,
 * technical stack, and primary navigation actions.
 */
@Composable
fun HeroSection(modifier: Modifier = Modifier) {
    val colorMode = ColorMode.current
    val strings = rememberStrings()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .id("home")
            .padding(top = 2.cssRem, bottom = 3.5.cssRem)
            .borderBottom(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode)),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(1.5.cssRem)
    ) {
        // Identity Row: Avatar + Role & Location
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.cssRem),
            modifier = Modifier
                .classNames("editorial-fade-up")
                .styleModifier {
                    property("flex-wrap", "wrap")
                }
        ) {
            ProfileAvatar(sizePx = 64)
            Column(verticalArrangement = Arrangement.spacedBy(0.2.cssRem)) {
                SpanText(
                    text = strings.heroTagline,
                    modifier = Modifier
                        .color(SitePalette.primaryAction(colorMode))
                        .fontMono()
                        .fontSize(0.85.cssRem)
                        .fontWeight(FontWeight.Medium)
                )
                SpanText(
                    text = strings.heroLocation,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontMono()
                        .fontSize(0.8.cssRem)
                )
            }
        }

        // Main Title (H1) — Flat high-contrast typography, left-aligned
        H1(attrs = {
            classes("editorial-fade-up", "editorial-delay-1")
            style {
                property("text-align", "left")
                property("margin", "0")
                property("line-height", "1.2")
            }
        }) {
            SpanText(
                text = strings.heroTitle,
                modifier = Modifier
                    .color(SitePalette.textPrimary(colorMode))
                    .styleModifier { property("font-size", "clamp(1.75rem, 4vw, 2.5rem)") }
                    .fontWeight(FontWeight.Bold)
            )
        }

        // Bio
        P(attrs = {
            classes("editorial-fade-up", "editorial-delay-2")
            style {
                property("margin", "0")
            }
        }) {
            SpanText(
                text = strings.heroSubtitle,
                modifier = Modifier
                    .color(SitePalette.textSecondary(colorMode))
                    .fontSize(1.cssRem)
                    .maxWidth(720.px)
                    .lineHeight(1.65.cssRem)
            )
        }

        // Stack Tags
        Row(
            modifier = Modifier
                .classNames("editorial-fade-up", "editorial-delay-3")
                .styleModifier {
                    property("flex-wrap", "wrap")
                    property("gap", "0.5rem")
                },
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TechBadge("Kotlin (Mobile, KMP & Web)")
            TechBadge("Clean Architecture")
            TechBadge("Legacy Modernization")
            TechBadge("Python & MCP")
            TechBadge("Agentic CI / Evals")
            TechBadge("Edge AI & LLMs")
        }

        // Action Buttons
        Row(
            modifier = Modifier
                .classNames("editorial-fade-up", "editorial-delay-4")
                .padding(top = 0.25.cssRem)
                .styleModifier {
                    property("flex-wrap", "wrap")
                    property("gap", "0.75rem")
                },
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Link(
                path = "#hometutorpro",
                variant = UndecoratedLinkVariant.then(UncoloredLinkVariant),
                modifier = Modifier
                    .classNames("editorial-btn")
                    .backgroundColor(SitePalette.primaryAction(colorMode))
                    .padding(leftRight = 1.25.cssRem, topBottom = 0.65.cssRem)
                    .borderRadius(6.px)
            ) {
                SpanText(
                    text = strings.heroCtaHomeTutor,
                    modifier = Modifier
                        .color(Color.rgb(0xFF, 0xFF, 0xFF))
                        .fontWeight(FontWeight.SemiBold)
                        .fontSize(0.95.cssRem)
                )
            }

            Link(
                path = "#agentic",
                variant = UndecoratedLinkVariant.then(UncoloredLinkVariant),
                modifier = Modifier
                    .classNames("editorial-btn")
                    .backgroundColor(SitePalette.surface(colorMode))
                    .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                    .padding(leftRight = 1.25.cssRem, topBottom = 0.65.cssRem)
                    .borderRadius(6.px)
            ) {
                SpanText(
                    text = strings.heroCtaAgentic,
                    modifier = Modifier
                        .color(SitePalette.textPrimary(colorMode))
                        .fontWeight(FontWeight.Medium)
                        .fontSize(0.95.cssRem)
                )
            }
        }

        // Social Links
        SocialLinks(modifier = Modifier.padding(top = 0.25.cssRem))
    }
}
