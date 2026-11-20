package com.devsusana.portfolio.components.sections

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.widgets.TechBadge
import com.devsusana.portfolio.i18n.rememberStrings
import com.devsusana.portfolio.styles.SitePalette
import com.devsusana.portfolio.styles.fontMono
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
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
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.P

/**
 * Section featuring engineering articles and technical notes.
 */
@Composable
fun BlogSection(modifier: Modifier = Modifier) {
    val colorMode = ColorMode.current
    val strings = rememberStrings()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .id("blog")
            .styleModifier { property("scroll-margin-top", "5rem") }
            .padding(topBottom = 3.5.cssRem),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(1.5.cssRem)
    ) {
        // Section Header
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
                    text = strings.blogEyebrow,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontMono()
                        .fontSize(0.85.cssRem)
                )
            }

            H2(attrs = { style { property("margin", "0") } }) {
                SpanText(
                    text = strings.blogTitle,
                    modifier = Modifier
                        .color(SitePalette.textPrimary(colorMode))
                        .styleModifier { property("font-size", "clamp(1.35rem, 3.5vw, 1.85rem)") }
                        .fontWeight(FontWeight.Bold)
                )
            }

            P(attrs = { style { property("margin", "0") } }) {
                SpanText(
                    text = strings.blogSubtitle,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontSize(1.cssRem)
                        .lineHeight(1.6.cssRem)
                )
            }
        }

        // Article List
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(0.85.cssRem)
        ) {
            strings.blogPosts.forEach { post ->
                Link(
                    path = "/posts/${post.slug}",
                    variant = UndecoratedLinkVariant.then(UncoloredLinkVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .backgroundColor(SitePalette.surface(colorMode))
                            .borderRadius(8.px)
                            .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                            .cursor(Cursor.Pointer)
                            .styleModifier {
                                property("padding", "clamp(1.1rem, 2.5vw, 1.4rem)")
                            }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(0.75.cssRem)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(0.45.cssRem)) {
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
                                    H3(
                                        attrs = {
                                            style {
                                                property("margin", "0")
                                                property("flex", "1 1 240px")
                                            }
                                        }
                                    ) {
                                        SpanText(
                                            text = post.title,
                                            modifier = Modifier
                                                .color(SitePalette.textPrimary(colorMode))
                                                .fontWeight(FontWeight.SemiBold)
                                                .fontSize(1.1.cssRem)
                                                .lineHeight(1.4.cssRem)
                                        )
                                    }
                                    SpanText(
                                        text = "${post.date} · ${post.readingTime}",
                                        modifier = Modifier
                                            .color(SitePalette.textSecondary(colorMode))
                                            .fontMono()
                                            .fontSize(0.78.cssRem)
                                            .styleModifier {
                                                property("flex-shrink", "0")
                                                property("white-space", "nowrap")
                                            }
                                    )
                                }

                                SpanText(
                                    text = post.description,
                                    modifier = Modifier
                                        .color(SitePalette.textSecondary(colorMode))
                                        .fontSize(0.92.cssRem)
                                        .lineHeight(1.55.cssRem)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .styleModifier {
                                        property("flex-wrap", "wrap")
                                        property("justify-content", "space-between")
                                        property("align-items", "center")
                                        property("gap", "0.75rem")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .styleModifier {
                                            property("flex-wrap", "wrap")
                                            property("gap", "0.45rem")
                                            property("flex", "1 1 auto")
                                        }
                                ) {
                                    post.tags.forEach { tag ->
                                        TechBadge(tag)
                                    }
                                }

                                SpanText(
                                    text = strings.blogReadArticle,
                                    modifier = Modifier
                                        .color(SitePalette.primaryAction(colorMode))
                                        .fontMono()
                                        .fontSize(0.82.cssRem)
                                        .fontWeight(FontWeight.Medium)
                                        .styleModifier {
                                            property("flex-shrink", "0")
                                            property("white-space", "nowrap")
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
