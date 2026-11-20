package com.devsusana.portfolio.components.widgets

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.styles.SitePalette
import com.devsusana.portfolio.styles.fontMono
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

/**
 * Semantic tone for technical tags (kept restrained to preserve editorial neutrality).
 */
enum class BadgeTone {
    NEUTRAL,
    ANDROID,
    PRIMARY,
    CORAL,
    AMBER
}

/**
 * A crisp monospace tag displaying a technology or label.
 */
@Composable
fun TechBadge(
    text: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    tone: BadgeTone = if (highlight) BadgeTone.PRIMARY else BadgeTone.NEUTRAL
) {
    val colorMode = ColorMode.current
    val isAccent = tone == BadgeTone.PRIMARY || tone == BadgeTone.ANDROID

    val bgColor = if (isAccent) SitePalette.primaryActionBg(colorMode) else SitePalette.surface(colorMode)
    val textColor = if (isAccent) SitePalette.primaryAction(colorMode) else SitePalette.textSecondary(colorMode)
    val borderColor = SitePalette.surfaceBorder(colorMode)

    Box(
        modifier = modifier
            .backgroundColor(bgColor)
            .borderRadius(4.px)
            .padding(leftRight = 0.55.cssRem, topBottom = 0.2.cssRem)
            .border(1.px, LineStyle.Solid, borderColor)
    ) {
        SpanText(
            text = text,
            modifier = Modifier
                .color(textColor)
                .fontMono()
                .fontSize(0.76.cssRem)
                .fontWeight(FontWeight.Medium)
        )
    }
}
