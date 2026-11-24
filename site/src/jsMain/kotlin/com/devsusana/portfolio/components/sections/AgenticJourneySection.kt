package com.devsusana.portfolio.components.sections

import androidx.compose.runtime.Composable
import com.devsusana.portfolio.components.widgets.BadgeTone
import com.devsusana.portfolio.components.widgets.TechBadge
import com.devsusana.portfolio.i18n.AgentPipelineStage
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
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.navigation.UncoloredLinkVariant
import com.varabyte.kobweb.silk.components.navigation.UndecoratedLinkVariant
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Code
import org.jetbrains.compose.web.dom.H2
import org.jetbrains.compose.web.dom.H3
import org.jetbrains.compose.web.dom.P
import org.jetbrains.compose.web.dom.Pre
import org.jetbrains.compose.web.dom.Text

private const val PIPELINE_CODE_SNIPPET = """# agents_dev/orchestrator.py: Deterministic diff routing + HTTP 429 backoff
def run_audit_pipeline(git_diff: str, rules_path: str = "AGENTS.md") -> AuditReport:
    layers = classify_ast_layers(git_diff)  # domain/ (pure Kotlin), data/, presentation/
    results = []

    for agent in [
        ArchitectureAuditor(rules_path),
        SecurityScanner(owasp_mobile=True),
        TestScaffolder(framework="junit5"),
        KDocSpecialist(),
        RefactorAssistant(),
    ]:
        response = call_with_exponential_backoff(
            agent=agent,
            payload={"diff": git_diff, "layers": layers},
            retry_on=(429, 503),
            max_retries=4,
        )
        results.append(response)

    return AuditReport.gate_on_compiler_and_tests(results)"""

/**
 * Technical pipeline section detailing the 5-agent audit architecture,
 * deterministic AGENTS.md guardrails, and HTTP 429 resilience.
 */
@Composable
fun AgenticJourneySection(modifier: Modifier = Modifier) {
    val colorMode = ColorMode.current
    val strings = rememberStrings()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .id("agentic")
            .styleModifier { property("scroll-margin-top", "5rem") }
            .padding(topBottom = 3.5.cssRem)
            .borderBottom(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode)),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(1.75.cssRem)
    ) {
        // Section Header
        Column(verticalArrangement = Arrangement.spacedBy(0.5.cssRem)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.6.cssRem)
            ) {
                SpanText(
                    text = "02 /",
                    modifier = Modifier
                        .color(SitePalette.primaryAction(colorMode))
                        .fontMono()
                        .fontSize(0.9.cssRem)
                        .fontWeight(FontWeight.SemiBold)
                )
                SpanText(
                    text = strings.agenticEyebrow,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontMono()
                        .fontSize(0.85.cssRem)
                )
            }

            H2(attrs = { style { property("margin", "0") } }) {
                SpanText(
                    text = strings.agenticTitle,
                    modifier = Modifier
                        .color(SitePalette.textPrimary(colorMode))
                        .styleModifier { property("font-size", "clamp(1.35rem, 3.5vw, 1.85rem)") }
                        .fontWeight(FontWeight.Bold)
                )
            }

            P(attrs = { style { property("margin", "0") } }) {
                SpanText(
                    text = strings.agenticSubtitle,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontSize(1.cssRem)
                        .lineHeight(1.6.cssRem)
                )
            }
        }

        // 5-Agent Technical Pipeline
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .backgroundColor(SitePalette.surface(colorMode))
                .borderRadius(8.px)
                .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                .overflow(com.varabyte.kobweb.compose.css.Overflow.Hidden)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .backgroundColor(SitePalette.background(colorMode))
                    .padding(leftRight = 1.25.cssRem, topBottom = 0.85.cssRem)
                    .borderBottom(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
            ) {
                SpanText(
                    text = strings.agenticPipelineTitle,
                    modifier = Modifier
                        .color(SitePalette.textPrimary(colorMode))
                        .fontMono()
                        .fontSize(0.85.cssRem)
                        .fontWeight(FontWeight.SemiBold)
                )
            }

            strings.agenticStages.forEachIndexed { index, stage ->
                PipelineStageRow(
                    index = index + 1,
                    stage = stage,
                    isLast = index == strings.agenticStages.lastIndex,
                    colorMode = colorMode
                )
            }
        }

        // Real Orchestrator Snippet (Night Owl code block)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .backgroundColor(com.varabyte.kobweb.compose.ui.graphics.Color.rgb(0x01, 0x16, 0x27))
                .borderRadius(8.px)
                .border(1.px, LineStyle.Solid, com.varabyte.kobweb.compose.ui.graphics.Color.rgb(0x1D, 0x3B, 0x53))
                .overflow(com.varabyte.kobweb.compose.css.Overflow.Hidden)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .backgroundColor(com.varabyte.kobweb.compose.ui.graphics.Color.rgb(0x01, 0x11, 0x1D))
                    .padding(leftRight = 1.25.cssRem, topBottom = 0.7.cssRem)
                    .borderBottom(1.px, LineStyle.Solid, com.varabyte.kobweb.compose.ui.graphics.Color.rgb(0x1D, 0x3B, 0x53))
                    .styleModifier {
                        property("justify-content", "space-between")
                        property("align-items", "center")
                        property("flex-wrap", "wrap")
                        property("gap", "0.5rem")
                    }
            ) {
                SpanText(
                    text = strings.agenticSnippetTitle,
                    modifier = Modifier
                        .color(com.varabyte.kobweb.compose.ui.graphics.Color.rgb(0x7F, 0xDB, 0xCA))
                        .fontMono()
                        .fontSize(0.8.cssRem)
                )
                Box(
                    modifier = Modifier
                        .backgroundColor(com.varabyte.kobweb.compose.ui.graphics.Color.rgba(130, 170, 255, 0.12f))
                        .borderRadius(4.px)
                        .padding(leftRight = 0.55.cssRem, topBottom = 0.2.cssRem)
                        .border(1.px, LineStyle.Solid, com.varabyte.kobweb.compose.ui.graphics.Color.rgb(0x1D, 0x3B, 0x53))
                ) {
                    SpanText(
                        text = "HTTP 429 Backoff",
                        modifier = Modifier
                            .color(com.varabyte.kobweb.compose.ui.graphics.Color.rgb(0x82, 0xAA, 0xFF))
                            .fontMono()
                            .fontSize(0.76.cssRem)
                            .fontWeight(FontWeight.Medium)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(1.25.cssRem)
                    .styleModifier {
                        property("overflow-x", "auto")
                    }
            ) {
                Pre(attrs = {
                    style {
                        property("margin", "0")
                        property("font-family", SitePalette.FONT_MONO)
                        property("font-size", "0.82rem")
                        property("line-height", "1.55")
                        property("color", "#D6DEEB")
                    }
                }) {
                    Code {
                        Text(PIPELINE_CODE_SNIPPET)
                    }
                }
            }
        }

        // Core Philosophy Callout
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .backgroundColor(SitePalette.surface(colorMode))
                .borderRadius(6.px)
                .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
                .borderLeft(3.px, LineStyle.Solid, SitePalette.primaryAction(colorMode))
                .styleModifier {
                    property("padding", "clamp(1rem, 2.5vw, 1.5rem)")
                }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(0.75.cssRem)) {
                H3(attrs = { style { property("margin", "0") } }) {
                    SpanText(
                        text = strings.agenticPhilosophyTitle,
                        modifier = Modifier
                            .color(SitePalette.textPrimary(colorMode))
                            .fontSize(1.05.cssRem)
                            .fontWeight(FontWeight.SemiBold)
                    )
                }

                SpanText(
                    text = strings.agenticPhilosophyText,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontSize(0.95.cssRem)
                        .lineHeight(1.6.cssRem)
                )

                Row(
                    modifier = Modifier
                        .padding(top = 0.25.cssRem)
                        .styleModifier {
                            property("flex-wrap", "wrap")
                            property("gap", "0.5rem")
                        }
                ) {
                    TechBadge("AGENTS.md")
                    TechBadge("Gemini API")
                    TechBadge("Gradle Self-Healing")
                    TechBadge("Pre-Push Git Hooks")
                }

                Link(
                    path = "/posts/${strings.agenticBlogSlug}",
                    variant = UndecoratedLinkVariant.then(UncoloredLinkVariant),
                    modifier = Modifier.padding(top = 0.25.cssRem)
                ) {
                    SpanText(
                        text = strings.agenticBlogLink,
                        modifier = Modifier
                            .color(SitePalette.primaryAction(colorMode))
                            .fontMono()
                            .fontSize(0.85.cssRem)
                            .fontWeight(FontWeight.Medium)
                    )
                }
            }
        }
    }
}

@Composable
private fun PipelineStageRow(
    index: Int,
    stage: AgentPipelineStage,
    isLast: Boolean,
    colorMode: ColorMode
) {
    val rowModifier = Modifier
        .fillMaxWidth()
        .padding(leftRight = 1.25.cssRem, topBottom = 1.cssRem)
        .let { base ->
            if (!isLast) base.borderBottom(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
            else base
        }

    Column(
        modifier = rowModifier,
        verticalArrangement = Arrangement.spacedBy(0.45.cssRem)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .styleModifier {
                    property("flex-wrap", "wrap")
                    property("justify-content", "space-between")
                    property("align-items", "center")
                    property("gap", "0.5rem")
                }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.65.cssRem)
            ) {
                SpanText(
                    text = "0$index",
                    modifier = Modifier
                        .color(SitePalette.primaryAction(colorMode))
                        .fontMono()
                        .fontSize(0.82.cssRem)
                        .fontWeight(FontWeight.SemiBold)
                )
                SpanText(
                    text = stage.name,
                    modifier = Modifier
                        .color(SitePalette.textPrimary(colorMode))
                        .fontSize(1.cssRem)
                        .fontWeight(FontWeight.SemiBold)
                )
            }
            Box(
                modifier = Modifier
                    .backgroundColor(SitePalette.background(colorMode))
                    .borderRadius(4.px)
                    .padding(leftRight = 0.5.cssRem, topBottom = 0.15.cssRem)
                    .border(1.px, LineStyle.Solid, SitePalette.surfaceBorder(colorMode))
            ) {
                SpanText(
                    text = stage.input,
                    modifier = Modifier
                        .color(SitePalette.textSecondary(colorMode))
                        .fontMono()
                        .fontSize(0.76.cssRem)
                )
            }
        }

        SpanText(
            text = stage.validates,
            modifier = Modifier
                .color(SitePalette.textSecondary(colorMode))
                .fontSize(0.92.cssRem)
                .lineHeight(1.55.cssRem)
        )
    }
}
