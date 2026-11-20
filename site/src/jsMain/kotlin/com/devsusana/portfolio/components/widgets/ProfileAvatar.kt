package com.devsusana.portfolio.components.widgets

import androidx.compose.runtime.*
import com.devsusana.portfolio.styles.SitePalette
import com.devsusana.portfolio.styles.fontMono
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Img

/**
 * Profile avatar displaying `/images/profile.jpg` with an automatic monogram fallback ("SC")
 * when the image asset is not yet present.
 */
@Composable
fun ProfileAvatar(
    sizePx: Int = 56,
    modifier: Modifier = Modifier
) {
    val colorMode = ColorMode.current
    var imageFailed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(sizePx.px)
            .borderRadius(8.px)
            .backgroundColor(SitePalette.surface(colorMode))
            .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
            .overflow(com.varabyte.kobweb.compose.css.Overflow.Hidden),
        contentAlignment = Alignment.Center
    ) {
        if (!imageFailed) {
            Img(
                src = "/images/profile.jpg",
                alt = "Susana Córdoba",
                attrs = {
                    style {
                        property("width", "100%")
                        property("height", "100%")
                        property("object-fit", "cover")
                        property("display", "block")
                    }
                    ref { img ->
                        img.onerror = { _, _, _, _, _ ->
                            imageFailed = true
                            null
                        }
                        onDispose {
                            img.onerror = null
                        }
                    }
                }
            )
        } else {
            SpanText(
                text = "SC",
                modifier = Modifier
                    .color(SitePalette.primaryAction(colorMode))
                    .fontMono()
                    .fontWeight(FontWeight.SemiBold)
                    .fontSize((sizePx * 0.34).px)
            )
        }
    }
}
