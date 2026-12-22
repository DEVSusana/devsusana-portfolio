package com.devsusana.portfolio.components.layouts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.devsusana.portfolio.styles.SitePalette
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.core.layout.Layout
import com.varabyte.kobweb.silk.components.icons.fa.FaArrowLeft
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.UncoloredLinkVariant
import com.varabyte.kobweb.silk.components.navigation.UndecoratedLinkVariant
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import kotlinx.browser.document
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.w3c.dom.HTMLLinkElement

/**
 * Layout specifically crafted for technical blog posts.
 * Inherits the global portfolio scaffold (PageLayout) with sticky navigation & footer,
 * provides a streamlined back arrow to the blog, and renders the article in an
 * ergonomically styled reading container with tight, polished vertical pacing.
 */
@Layout
@Composable
fun ArticleLayout(content: @Composable () -> Unit) {
    val colorMode = ColorMode.current

    DisposableEffect(Unit) {
        val onScroll: (dynamic) -> Unit = {
            try {
                val bar = document.getElementById("article-reading-progress")
                if (bar != null) {
                    val scrollY = js("window.scrollY || window.pageYOffset || 0") as Double
                    val maxScroll = js("Math.max(1, (document.documentElement.scrollHeight || document.body.scrollHeight || 1) - (window.innerHeight || 0))") as Double
                    val progress = (scrollY / maxScroll).coerceIn(0.0, 1.0)
                    bar.setAttribute("style", "transform: scaleX($progress);")
                }
            } catch (_: Throwable) {}
        }
        try {
            kotlinx.browser.window.addEventListener("scroll", onScroll)
            onScroll(null)
        } catch (_: Throwable) {}
        onDispose {
            try {
                kotlinx.browser.window.removeEventListener("scroll", onScroll)
            } catch (_: Throwable) {}
        }
    }

    // Razor-thin GPU-composited reading progress bar pinned to top of viewport
    Box(
        modifier = Modifier
            .id("article-reading-progress")
            .classNames("article-reading-progress")
    )

    PageLayout(title = "Blog | Susana Córdoba") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .maxWidth(960.px)
                .padding(top = 0.cssRem, bottom = 2.5.cssRem),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.5.cssRem)
        ) {
            // Subtle, minimalist back arrow
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(leftRight = 2.px),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Link(
                    path = "/#blog",
                    variant = UndecoratedLinkVariant.then(UncoloredLinkVariant),
                    modifier = Modifier.cursor(Cursor.Pointer)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.px)
                            .borderRadius(6.px)
                            .classNames("editorial-btn")
                            .backgroundColor(SitePalette.surface(colorMode))
                            .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                            .color(SitePalette.primaryAction(colorMode))
                            .fontSize(0.85.cssRem),
                        contentAlignment = Alignment.Center
                    ) {
                        FaArrowLeft()
                    }
                }
            }

            // Main Article Body Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .minWidth(0.px)
                    .borderRadius(16.px)
                    .styleModifier {
                        property("padding", "clamp(1rem, 3vw, 2rem)")
                    }
                    .classNames("article-wrapper", "article-content", if (colorMode.isDark) "theme-dark" else "theme-light")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minWidth(0.px)
                ) {
                    content()
                }
            }
        }
    }
}
