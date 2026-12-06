# Kobweb & Silk UI Rules (`components/`, `pages/`, `styles/`)

## Semantic HTML & Accessibility
- Use `H1`, `H2`, `H3` for hierarchical headings. Every page MUST have exactly one `H1`.
- Use `P` or `SpanText` for text, `A` or `Link` for navigation, `Nav`, `Main`, `Footer`, `Article`, `Section` wrappers, and `Img` with a descriptive non-empty `alt` attribute.

## Responsive Design & Theme
- Use Silk `Breakpoint` (`ZERO`, `SM`, `MD`, `LG`, `XL`), `rememberBreakpoint()`, and responsive modifiers (`Modifier.fontSize(base = 1.cssRem, md = 1.25.cssRem)`).
- Avoid fixed pixel widths (prefer `maxWidth(800.px).fillMaxWidth()`).
- Wrap every `@Page` inside `PageLayout(title = ...)` and support `ColorMode.current` via `Theme.kt`.

## Card, List & Layout Guardrails (Mandatory)
- **Never use Kobweb `Box` as a CSS Grid container:** Kobweb's `Box` forces children onto `grid-column: 1; grid-row: 1`, causing overlap. Use `org.jetbrains.compose.web.dom.Div` for multi-column CSS Grids, and `Column` / `Row` for linear lists.
- **Contain horizontal scroll strips inside Flex cards:** Any `Row` with `flex-wrap: nowrap; overflow-x: auto;` inside a `Column` or card `Box` MUST have `min-width: 0` on the parent `Column`/`Box`, `overflow: hidden` on the outer card `Box`, and `max-width: 100%; min-width: 0` on the scrolling `Row`.
- **Home section order (`Index.kt`):** `HeroSection` -> `ProjectsSection` (`01 /`) -> `AgenticJourneySection` (`02 /`) -> `BlogSection` (`03 /`) -> `ExperienceSection` (`04 /`).
- **`ProjectsSection` (`01 /`):** Keep banner height capped (`max-height: 240px; object-fit: cover`) and screenshots in a compact horizontal scroll strip (`flex-wrap: nowrap; overflow-x: auto`).
- **`AgenticJourneySection` (`02 /`):** Render stages as a clean full-width vertical list with `borderBottom` dividers inside the pipeline container (not boxed grid cards).
- **`BlogSection` (`03 /`):** Render all articles as full-width horizontal cards in a vertical `Column`; highlight only the latest post with `borderTop(2.px, LineStyle.Solid, SitePalette.primaryAction(colorMode))`.
