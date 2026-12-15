package com.devsusana.portfolio.components.sections

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.widgets.BadgeTone
import com.devsusana.portfolio.components.widgets.TechBadge
import com.devsusana.portfolio.data.ExperienceData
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
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3

/**
 * Career timeline and technical competencies section.
 */
@Composable
fun ExperienceSection(modifier: Modifier = Modifier) {
    val colorMode = ColorMode.current
    val strings = rememberStrings()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .id("experience")
            .classNames("editorial-reveal")
            .styleModifier { property("scroll-margin-top", "5rem") }
            .padding(topBottom = 3.5.cssRem),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.cssRem)
    ) {
        // Section Header (no redundant summary paragraph)
        Column(verticalArrangement = Arrangement.spacedBy(0.5.cssRem)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.6.cssRem)
            ) {
                SpanText(
                    text = "04 /",
                    modifier = Modifier
                        .color(SitePalette.primaryAction(colorMode))
                        .fontMono()
                        .fontSize(0.9.cssRem)
                        .fontWeight(FontWeight.SemiBold)
                )
                SpanText(
                    text = strings.expEyebrow,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontMono()
                        .fontSize(0.85.cssRem)
                )
            }

            H2(attrs = { style { property("margin", "0") } }) {
                SpanText(
                    text = strings.expTitle,
                    modifier = Modifier
                        .color(SitePalette.textPrimary(colorMode))
                        .styleModifier { property("font-size", "clamp(1.35rem, 3.5vw, 1.85rem)") }
                        .fontWeight(FontWeight.Bold)
                )
            }
        }

        // Core Technical Capabilities
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(0.75.cssRem)
        ) {
            H3(attrs = { style { property("margin", "0") } }) {
                SpanText(
                    text = strings.expCapabilitiesTitle,
                    modifier = Modifier
                        .color(SitePalette.textPrimary(colorMode))
                        .fontSize(1.05.cssRem)
                        .fontWeight(FontWeight.SemiBold)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .styleModifier {
                        property("flex-wrap", "wrap")
                        property("gap", "0.5rem")
                    },
                horizontalArrangement = Arrangement.Start
            ) {
                ExperienceData.skillsList.forEach { skill ->
                    TechBadge(skill)
                }
            }
        }

        // Career Milestones
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(1.cssRem)
        ) {
            strings.expMilestones.forEach { milestone ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .classNames("editorial-milestone")
                        .backgroundColor(SitePalette.surface(colorMode))
                        .borderRadius(8.px)
                        .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                        .styleModifier {
                            property("padding", "clamp(1.1rem, 2.5vw, 1.5rem)")
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.75.cssRem)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .styleModifier {
                                    property("flex-wrap", "wrap")
                                    property("justify-content", "space-between")
                                    property("align-items", "flex-start")
                                    property("gap", "0.5rem")
                                }
                        ) {
                            Column(
                                modifier = Modifier.styleModifier {
                                    property("flex", "1 1 220px")
                                },
                                verticalArrangement = Arrangement.spacedBy(0.2.cssRem)
                            ) {
                                SpanText(
                                    text = milestone.role,
                                    modifier = Modifier
                                        .color(SitePalette.textPrimary(colorMode))
                                        .fontWeight(FontWeight.SemiBold)
                                        .fontSize(1.1.cssRem)
                                )
                                SpanText(
                                    text = milestone.company,
                                    modifier = Modifier
                                        .color(SitePalette.primaryAction(colorMode))
                                        .fontSize(0.92.cssRem)
                                        .fontWeight(FontWeight.Medium)
                                )
                            }
                            SpanText(
                                text = milestone.period,
                                modifier = Modifier
                                    .color(SitePalette.textSecondary(colorMode))
                                    .fontMono()
                                    .fontSize(0.82.cssRem)
                                    .styleModifier {
                                        property("white-space", "nowrap")
                                    }
                            )
                        }

                        if (milestone.summary.isNotBlank()) {
                            SpanText(
                                text = milestone.summary,
                                modifier = Modifier
                                    .color(SitePalette.textSecondary(colorMode))
                                    .fontSize(0.95.cssRem)
                                    .lineHeight(1.55.cssRem)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(0.4.cssRem)) {
                            milestone.highlights.forEach { highlight ->
                                SpanText(
                                    text = "• $highlight",
                                    modifier = Modifier
                                        .color(SitePalette.textSecondary(colorMode))
                                        .fontSize(0.9.cssRem)
                                        .lineHeight(1.5.cssRem)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
