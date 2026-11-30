package com.ajit.dynamicisland.ui.hig

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.compose.ui.graphics.toArgb
import com.aethra.design.AethraColors
import com.aethra.design.AethraViewTheme
import com.ajit.dynamicisland.ui.L10n
import com.app.nosatmosphereeffect.R
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.slider.Slider

/**
 * View toolkit of the island screens, skinned with the Aethra Design System: light display titles, grouped surfaces
 * with a hairline border, accent-wash icon chips, one filled button per screen. The API predates Aethra and is kept
 * so the screens built on it did not need to change. Text sizes are in sp (they follow the system font size), every
 * touch target is at least 48 dp, and every control gets a TalkBack description.
 *
 * @param colors palette to use; the Compose shell passes its own so both always match, other activities resolve it
 * from the saved Aethra appearance settings.
 */
class Hig(val ctx: Context, private val colors: AethraColors = AethraViewTheme.colors(ctx)) {

    /** When true the host already shows the page title (the Aethra shell), so [page] omits it. */
    var embedded = false

    // ---- palette (Aethra tokens) ----
    fun color(res: Int) = ContextCompat.getColor(ctx, res)
    val bg = colors.background.toArgb()
    val card = colors.surface.toArgb()
    val raised = colors.surfaceRaised.toArgb()
    val label = colors.textPrimary.toArgb()
    val secondary = colors.textSecondary.toArgb()
    val tertiary = colors.textTertiary.toArgb()
    val separator = colors.outline.toArgb()
    val accent = colors.accent.toArgb()
    val accent2 = colors.accentSecondary.toArgb()
    val onAccent = colors.onAccent.toArgb()
    /** Legacy names for the accent. */
    val blue get() = accent
    val blueFill get() = accent
    val green = colors.success.toArgb()
    val red = colors.danger.toArgb()
    val orange = colors.warning.toArgb()

    /**
     * Icon chips used to be iOS system colours. Aethra uses one accent wash for every chip; only destructive
     * chips (RED) keep a distinct tone. Callers still pass these constants, which keeps their code unchanged.
     */
    object Tile {
        const val BLUE = 0xFF007AFF.toInt(); const val GREEN = 0xFF34C759.toInt(); const val ORANGE = 0xFFFF9500.toInt()
        const val RED = 0xFFFF3B30.toInt(); const val PURPLE = 0xFFAF52DE.toInt(); const val PINK = 0xFFFF2D55.toInt()
        const val INDIGO = 0xFF5856D6.toInt(); const val TEAL = 0xFF30B0C7.toInt(); const val GRAY = 0xFF8E8E93.toInt()
        const val YELLOW = 0xFFFFCC00.toInt(); const val BLACK = 0xFF1C1C1E.toInt()
    }

    fun dp(v: Int) = (v * ctx.resources.displayMetrics.density + 0.5f).toInt()
    fun dp(v: Float) = (v * ctx.resources.displayMetrics.density + 0.5f).toInt()

    // ---- type scale (HIG text styles, Android sp) ----
    enum class Style(val sp: Float, val bold: Boolean) {
        LARGE_TITLE(30f, false), TITLE2(22f, true), TITLE3(18f, true), HEADLINE(16f, true), BODY(15f, false),
        CALLOUT(15f, false), SUBHEAD(14f, false), FOOTNOTE(12f, false), CAPTION(12f, false), CAPTION_BOLD(12f, true),
        LABEL(11f, true)
    }

    fun text(t: CharSequence?, style: Style = Style.BODY, color: Int = label, lines: Int = Int.MAX_VALUE) = TextView(ctx).apply {
        text = L10n.tr(ctx, t); setTextColor(color); setTextSize(TypedValue.COMPLEX_UNIT_SP, style.sp)
        if (style.bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        if (style == Style.LARGE_TITLE) { typeface = Typeface.create("sans-serif-light", Typeface.NORMAL); letterSpacing = -0.02f }
        if (style == Style.LABEL) letterSpacing = 0.12f
        maxLines = lines; if (lines != Int.MAX_VALUE) ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = true
    }

    fun rounded(color: Int, radiusDp: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radiusDp).toFloat() }

    /** Aethra surface: card colour with a hairline border. */
    fun surface(radiusDp: Int, fill: Int = card) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(radiusDp).toFloat(); setStroke(maxOf(1, dp(1f)), separator)
    }

    private fun ripple(content: Drawable?, radiusDp: Int = 0): Drawable {
        val mask = GradientDrawable().apply { setColor(0xFFFFFFFF.toInt()); cornerRadius = dp(radiusDp).toFloat() }
        return RippleDrawable(ColorStateList.valueOf(colors.accent.copy(alpha = 0.16f).toArgb()), content, mask)
    }

    fun mp() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    // ---- page ----

    /** A scrolling page: optional large title, then sections. [column] is where content goes. */
    class Page(val root: View, val column: LinearLayout, val scroll: ScrollView)

    fun page(title: String?, subtitle: String? = null, topPad: Int = 12, bottomPad: Int = 32): Page {
        val scroll = ScrollView(ctx).apply { setBackgroundColor(bg); isFillViewport = true; clipToPadding = false }
        val col = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(topPad), dp(20), dp(bottomPad)) }
        scroll.addView(col)
        if (title != null && embedded) {
            subtitle?.let { col.addView(text(it, Style.SUBHEAD, secondary).apply { setPadding(dp(4), dp(4), dp(4), dp(4)) }) }
        } else if (title != null) {
            col.addView(text(title, Style.LARGE_TITLE).apply {
                setPadding(dp(4), dp(10), 0, dp(if (subtitle == null) 10 else 4))
                isAccessibilityHeading = true
            })
            subtitle?.let { col.addView(text(it, Style.SUBHEAD, secondary).apply { setPadding(dp(4), 0, dp(4), dp(8)) }) }
        }
        return Page(scroll, col, scroll)
    }

    // ---- inset grouped section ----

    /** A rounded card of rows with an optional header above it and footer below it. */
    inner class Section(val container: LinearLayout, val body: LinearLayout) {
        private var rows = 0
        fun add(v: View): View {
            if (rows++ > 0) body.addView(View(ctx).apply { setBackgroundColor(separator) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxOf(1, dp(0.5f))).apply { marginStart = dp(if (v.getTag(R.id.hig_indent) == true) 66 else 16) })
            body.addView(v, mp()); return v
        }
        fun clear() { body.removeAllViews(); rows = 0 }
    }

    fun section(parent: LinearLayout, header: String? = null, footer: CharSequence? = null, action: Pair<String, () -> Unit>? = null): Section {
        val wrap = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(22), 0, 0) }
        if (header != null || action != null) {
            val h = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.BOTTOM; setPadding(dp(16), 0, dp(12), dp(6)) }
            h.addView(text(L10n.tr(ctx, header)?.toString()?.uppercase(), Style.LABEL, tertiary).apply { isAccessibilityHeading = true },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            action?.let { (t, f) -> h.addView(link(L10n.tr(ctx, t).toString(), Style.FOOTNOTE) { f() }) }
            wrap.addView(h)
        }
        val body = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; background = surface(22); clipToOutline = true }
        wrap.addView(body, mp())
        footer?.let { wrap.addView(text(it, Style.FOOTNOTE, secondary).apply { setPadding(dp(16), dp(6), dp(16), 0) }) }
        parent.addView(wrap, mp())
        return Section(wrap, body)
    }

    /** Footer-style text that isn't inside a section. */
    fun note(parent: LinearLayout, t: CharSequence) = parent.addView(text(t, Style.FOOTNOTE, secondary).apply { setPadding(dp(16), dp(10), dp(16), 0) })

    // ---- rows ----

    fun tile(iconRes: Int, tileColor: Int, sizeDp: Int = 36): View = FrameLayout(ctx).apply {
        val tone = if (tileColor == Tile.RED) red else accent
        background = rounded((tone and 0x00FFFFFF) or (0x24 shl 24), (sizeDp * 0.34f).toInt().coerceAtLeast(8))
        addView(ImageView(ctx).apply { setImageResource(iconRes); setColorFilter(tone); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO },
            FrameLayout.LayoutParams(dp(sizeDp * 0.56f), dp(sizeDp * 0.56f), Gravity.CENTER))
        layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
    }

    fun iconView(d: Drawable?, sizeDp: Int = 30): View = ImageView(ctx).apply {
        setImageDrawable(d); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
    }

    /** The common row: [leading] icon, title (+ subtitle), trailing value/view, optional chevron. Min height 48 dp. */
    fun row(
        title: CharSequence, subtitle: CharSequence? = null, leading: View? = null, value: CharSequence? = null,
        valueColor: Int = secondary, trailing: View? = null, chevron: Boolean = false, titleColor: Int = label,
        onClick: (() -> Unit)? = null, onLongClick: (() -> Unit)? = null,
    ): LinearLayout {
        val r = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52); setPadding(dp(16), dp(11), dp(14), dp(11))
            if (onClick != null) { background = ripple(null); setOnClickListener { onClick() }; isClickable = true }
            onLongClick?.let { l -> setOnLongClickListener { l(); true } }
        }
        leading?.let { r.addView(it); (it.layoutParams as LinearLayout.LayoutParams).marginEnd = dp(14); r.setTag(R.id.hig_indent, true) }
        val texts = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        texts.addView(text(title, Style.BODY, titleColor))
        subtitle?.let { texts.addView(text(it, Style.FOOTNOTE, secondary).apply { setPadding(0, dp(2), 0, 0) }) }
        r.addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        value?.let { r.addView(text(it, Style.BODY, valueColor, lines = 1).apply { setPadding(dp(8), 0, 0, 0); maxWidth = dp(150) }) }
        trailing?.let { r.addView(it) }
        if (chevron) r.addView(ImageView(ctx).apply { setImageResource(R.drawable.ic_chevron); setColorFilter(tertiary); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO },
            LinearLayout.LayoutParams(dp(14), dp(14)).apply { marginStart = dp(6) })
        r.contentDescription = listOfNotNull(title, subtitle, value).joinToString(", ") { L10n.tr(ctx, it).toString() }
        return r
    }

    fun nav(title: CharSequence, iconRes: Int? = null, tileColor: Int = Tile.BLUE, value: CharSequence? = null, subtitle: CharSequence? = null, onClick: () -> Unit) =
        row(title, subtitle, iconRes?.let { tile(it, tileColor) }, value, chevron = true, onClick = onClick)

    fun toggle(title: CharSequence, checked: Boolean, subtitle: CharSequence? = null, iconRes: Int? = null, tileColor: Int = Tile.GREEN, onChange: (Boolean) -> Unit): LinearLayout {
        val sw = MaterialSwitch(ctx).apply {
            isChecked = checked; contentDescription = L10n.tr(ctx, title)
            val on = intArrayOf(android.R.attr.state_checked); val off = intArrayOf()
            trackTintList = ColorStateList(arrayOf(on, off), intArrayOf(accent, raised))
            thumbTintList = ColorStateList(arrayOf(on, off), intArrayOf(onAccent, secondary))
            trackDecorationTintList = ColorStateList.valueOf(separator)
            setOnCheckedChangeListener { _, c -> onChange(c) }
        }
        return row(title, subtitle, iconRes?.let { tile(it, tileColor) }, trailing = sw, onClick = { sw.toggle() }).apply {
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
    }

    /** A blue (or red, for destructive) text button row. */
    fun action(title: CharSequence, destructive: Boolean = false, onClick: () -> Unit) =
        row(title, titleColor = if (destructive) red else blue, onClick = onClick)

    fun slider(title: String, from: Float, to: Float, value: Float, step: Float = 1f, format: (Float) -> String = { it.toInt().toString() }, onChange: (Float) -> Unit): LinearLayout {
        val box = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(10), dp(16), dp(4)) }
        val head = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        head.addView(text(title, Style.BODY), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val v = text(format(value), Style.BODY, secondary)
        head.addView(v)
        box.addView(head)
        box.addView(Slider(ctx).apply {
            valueFrom = from; valueTo = to; stepSize = step; this.value = value.coerceIn(from, to)
            contentDescription = L10n.tr(ctx, title); isTickVisible = false; trackStopIndicatorSize = 0
            trackActiveTintList = ColorStateList.valueOf(accent); trackInactiveTintList = ColorStateList.valueOf(raised)
            thumbTintList = ColorStateList.valueOf(accent); haloTintList = ColorStateList.valueOf((accent and 0x00FFFFFF) or (0x33 shl 24))
            addOnChangeListener { _, x, _ -> v.text = format(x); onChange(x) }
        }, mp())
        return box
    }

    // ---- buttons ----

    /** The one filled button of a screen. */
    fun primary(t: String, onClick: () -> Unit) = TextView(ctx).apply {
        text = L10n.tr(ctx, t); setTextColor(onAccent); setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); gravity = Gravity.CENTER
        minHeight = dp(50); setPadding(dp(18), dp(12), dp(18), dp(12))
        background = ripple(rounded(accent, 16), 16)
        setOnClickListener { onClick() }; isClickable = true
    }

    fun link(t: String, style: Style = Style.BODY, onClick: () -> Unit) = TextView(ctx).apply {
        text = L10n.tr(ctx, t); setTextColor(blue); setTextSize(TypedValue.COMPLEX_UNIT_SP, style.sp)
        gravity = Gravity.CENTER; minHeight = dp(48); minWidth = dp(48); setPadding(dp(8), 0, dp(8), 0)
        background = ripple(null, 8); setOnClickListener { onClick() }; isClickable = true
    }

    /** A capsule button (shortcuts, Try it). Filled tint for the first/primary one. */
    fun pill(t: String, iconRes: Int? = null, filled: Boolean = false, onClick: () -> Unit): View {
        val bgCol = if (filled) accent else raised
        val fg = if (filled) onAccent else accent
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(40); setPadding(dp(14), 0, dp(14), 0)
            background = ripple(rounded(bgCol, 20), 20)
            if (!filled) background = ripple(surface(20, raised), 20)
            iconRes?.let { addView(ImageView(ctx).apply { setImageResource(it); setColorFilter(fg); importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO },
                LinearLayout.LayoutParams(dp(16), dp(16)).apply { marginEnd = dp(6) }) }
            addView(text(t, Style.SUBHEAD, fg, lines = 1).apply { typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL) })
            setOnClickListener { onClick() }; isClickable = true; contentDescription = L10n.tr(ctx, t)
        }
    }

    /** A row of pills that scrolls sideways (keeps 48 dp targets with vertical padding). */
    fun pills(views: List<View>): View = HorizontalScrollView(ctx).apply {
        isHorizontalScrollBarEnabled = false; clipToPadding = false
        val row = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(16), dp(8), dp(16), dp(8)) }
        views.forEach { row.addView(it, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(8) }) }
        addView(row)
    }

    /** A wrapping grid of pills (no sideways scrolling, nothing hidden). */
    fun flow(views: List<View>): View = com.google.android.material.chip.ChipGroup(ctx).apply {
        setPadding(dp(16), dp(10), dp(16), dp(10)); chipSpacingHorizontal = dp(8); chipSpacingVertical = dp(8)
        views.forEach { addView(it) }
    }

    /** Status line with icon + word + colour (never colour alone). */
    fun status(ok: Boolean, okText: String = "On", badText: String = "Set up"): TextView =
        text(if (ok) "✓ $okText" else "$badText ›", Style.BODY, if (ok) green else orange, lines = 1)
}
