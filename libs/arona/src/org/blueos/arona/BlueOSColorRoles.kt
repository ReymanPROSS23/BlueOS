/*
 * SPDX-FileCopyrightText: 2026 GDmio (BlueOS)
 * SPDX-License-Identifier: Apache-2.0
 *
 * Part of BlueOS by m89wppy: https://github.com/m89wppy/BlueOS
 * Reusing this code (as it is, changed or renamed)? Keep this notice, copy NOTICE and say
 * "based on BlueOS by GDmio" with the link in your project's description. See LICENSE.
 */

package org.blueos.arona

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.DrawableWrapper
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import androidx.core.graphics.ColorUtils
import java.lang.ref.WeakReference
import java.util.WeakHashMap
import org.blueos.arona.BlueOSSettings as K

/**
 * BlueOS 0.8: the one place that decides colours (approved mockup mockups/blueos-0.8-colors.html, page «Цвета»).
 * An element has a role, not a colour. A role's colour comes from the Monet palette the system has just made from the
 * wallpaper — every time, so any wallpaper, light/dark theme and «Яркие цвета» work, and elements that share a role
 * share the colour (0.7 had ~15 places that each picked their own tone: that's why the design kept breaking).
 *
 * Lock screen (light text over the wallpaper): TEXT white · TINT near-white with the wallpaper's hue (big digits) ·
 * ACCENT one detail (halo, «Сэнсэй») · SECOND / THIRD the palette's other colours · CUSTOM the user's own, the only
 * one that doesn't follow the wallpaper. AOD: neutral grey at the chosen brightness. Home: Material roles of the theme.
 *
 * 0.8.1: on the lock screen what is picked is what is drawn, exactly. 0.8 moved the halo's, the minutes' and the details'
 * tone up until they reached 3:1 on the wallpaper, so they turned white or not depending on the wallpaper under them and
 * on «Сила защиты» (the user: «будто рандомно»). Readability is the dimming's job (BlueOSLockProtection counts these colours).
 */
object BlueOSColorRoles {
    const val TEXT = 0
    const val TINT = 1
    const val ACCENT = 2
    const val SECOND = 3
    const val THIRD = 4
    const val CUSTOM = 5

    const val PROTECT_AUTO = 0
    const val PROTECT_ALWAYS = 1
    const val PROTECT_OFF = 2

    const val AOD_NEUTRAL = 0
    const val AOD_HALO = 1
    const val AOD_LOCK = 2

    const val ARONA_OUTLINE = 0
    const val ARONA_SHADOW = 1                              // hiding her = «Арона на AOD» off (blueos_arona_aod)

    const val LABELS_WALLPAPER = 0
    const val LABELS_WHITE = 1
    const val LABELS_PILL = 2

    /** The system's dark theme (not a context's: SystemUI's stays stale after a switch — 0.7.2). */
    @JvmStatic
    fun isDark(): Boolean =
        (Resources.getSystem().configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private fun role(ctx: Context, key: String) = K.int(ctx.contentResolver, key)

    // ------------------------------------------------------------------ HCT: Monet's hue / chroma / tone

    private fun hct(color: Int) = FloatArray(3).also { ColorUtils.colorToM3HCT(color, it) }
    private fun hct(h: Float, c: Float, t: Float) = ColorUtils.M3HCTToColor(h, c, t)

    /** Hue and chroma of the accent palette (its tone 50 holds the real chroma; tone 90 is clipped by sRGB). */
    private fun accent(ctx: Context) = hct(ctx.getColor(android.R.color.system_accent1_500))

    @JvmStatic
    fun custom(ctx: Context): Int = role(ctx, K.COLOR_CUSTOM) or OPAQUE

    @JvmStatic
    fun luminance(color: Int): Float = ColorUtils.calculateLuminance(color or OPAQUE).toFloat()

    @JvmStatic
    fun contrast(lumA: Float, lumB: Float): Float = (maxOf(lumA, lumB) + .05f) / (minOf(lumA, lumB) + .05f)

    private fun dim(color: Int, f: Float) =
        Color.rgb((Color.red(color) * f).toInt(), (Color.green(color) * f).toInt(), (Color.blue(color) * f).toInt())

    private const val OPAQUE = 0xFF000000.toInt()

    // ------------------------------------------------------------------ lock screen

    /** A lock screen role: light, over the wallpaper. */
    @JvmStatic
    fun lockColor(ctx: Context, role: Int): Int = when (role) {
        TEXT -> Color.WHITE
        TINT -> accent(ctx).let { hct(it[0], minOf(it[1], 14f), 94f) }
        SECOND -> ctx.getColor(android.R.color.system_accent2_200)
        THIRD -> ctx.getColor(android.R.color.system_accent3_200)
        CUSTOM -> custom(ctx)
        else -> ctx.getColor(android.R.color.system_accent1_200)
    }

    /** The colour [role] gives the element [key]: «Свой цвет» is the element's own (the shared one until it has one). */
    @JvmStatic
    fun lockRoleColor(ctx: Context, key: String, role: Int): Int {
        if (role == CUSTOM) K.int(ctx.contentResolver, key + K.COLOR_OWN).let { if (it != 0) return it or OPAQUE }
        return lockColor(ctx, role)
    }

    private fun lockElement(ctx: Context, key: String) = lockRoleColor(ctx, key, role(ctx, key))

    @JvmStatic fun lockDigits(ctx: Context) = lockElement(ctx, K.COLOR_LOCK_DIGITS)
    @JvmStatic fun lockText(ctx: Context) = lockElement(ctx, K.COLOR_LOCK_TEXT)
    @JvmStatic fun lockHalo(ctx: Context) = lockElement(ctx, K.COLOR_LOCK_HALO)
    @JvmStatic fun lockSensei(ctx: Context) = lockElement(ctx, K.COLOR_LOCK_SENSEI)
    @JvmStatic fun lockWeather(ctx: Context) = lockElement(ctx, K.COLOR_LOCK_WEATHER)
    @JvmStatic fun lockGlow(ctx: Context) = lockElement(ctx, K.COLOR_GLOW)
    /** 0.8: the lock clock's minutes in their own role; null = «Как цифры часов», the hours' colour. */
    @JvmStatic fun lockMinutes(ctx: Context): Int? =
        if (role(ctx, K.COLOR_LOCK_MINUTES) == SAME_AS_HOURS) null else lockElement(ctx, K.COLOR_LOCK_MINUTES)
    const val SAME_AS_HOURS = -1
    const val WEATHER_DEFAULT = -1

    /** Returns ARGB tint for a live wallpaper weather effect, or 0 for natural default colors. */
    @JvmStatic
    fun wallWeatherTint(ctx: Context, key: String): Int {
        val r = role(ctx, key)
        if (r == WEATHER_DEFAULT) return 0
        return lockRoleColor(ctx, key, r)
    }

    /** Preview dot color for a weather effect color row in settings. */
    @JvmStatic
    fun wallWeatherDot(ctx: Context, key: String, role: Int, defaultColor: Int): Int =
        if (role == WEATHER_DEFAULT) defaultColor else lockRoleColor(ctx, key, role)

    // ------------------------------------------------------------------ AOD

    @JvmStatic fun aodBrightness(ctx: Context) = role(ctx, K.COLOR_AOD_BRIGHT).coerceIn(25, 100) / 100f
    @JvmStatic fun aodMode(ctx: Context) = role(ctx, K.COLOR_AOD)

    /** Digits and text on AOD: grey — or, «Как на блокировке», their lock colour — at the AOD brightness. */
    @JvmStatic
    fun aodColor(ctx: Context, lockColor: Int) =
        dim(if (aodMode(ctx) == AOD_LOCK) lockColor else Color.WHITE, aodBrightness(ctx))

    @JvmStatic fun aodDigits(ctx: Context) = aodColor(ctx, lockDigits(ctx))
    @JvmStatic fun aodText(ctx: Context) = aodColor(ctx, lockText(ctx))
    @JvmStatic fun aodSensei(ctx: Context) = aodColor(ctx, lockSensei(ctx))
    @JvmStatic fun aodWeather(ctx: Context) = aodColor(ctx, lockWeather(ctx))

    @JvmStatic
    fun aodHalo(ctx: Context): Int = when (aodMode(ctx)) {
        AOD_HALO -> dim(accent(ctx).let { hct(it[0], minOf(it[1], 32f), 75f) }, aodBrightness(ctx))
        else -> aodColor(ctx, lockHalo(ctx))
    }

    @JvmStatic fun aodArona(ctx: Context) = role(ctx, K.COLOR_AOD_ARONA)

    /** Arona on AOD: a thin outline (few lit pixels) or a faint fill, grey at the AOD brightness. */
    @JvmStatic
    fun aodAronaColor(ctx: Context): Int {
        val c = dim(Color.WHITE, aodBrightness(ctx)) and 0x00FFFFFF
        return c or if (aodArona(ctx) == ARONA_SHADOW) 0x30000000 else 0xD0000000.toInt()
    }

    // ------------------------------------------------------------------ readability under light lock text

    @JvmStatic fun protect(ctx: Context) = role(ctx, K.COLOR_PROTECT)

    /**
     * How much to dim a wallpaper whose bright spots have luminance [p90] so that [fg] on it reaches the contrast
     * [target] (4.5 small text, 3 big digits) — 0 on dark wallpapers, never more than [cap] — times «Сила защиты»
     * (100 % = exactly that; above 100 % the cap grows with it, at most 0.92).
     */
    @JvmStatic
    fun protectAlpha(ctx: Context, p90: Float, fg: Int, target: Float, cap: Float): Float {
        val mode = protect(ctx)
        if (mode == PROTECT_OFF) return 0f
        val lim = (luminance(fg) + .05f) / target - .05f
        val a = if (p90 <= lim) 0f else 1f - maxOf(lim, 0f) / p90
        val s = K.int(ctx.contentResolver, K.COLOR_PROTECT_STR).coerceIn(0, 150) / 100f
        val max = maxOf(cap, minOf(cap * s, .92f))
        return minOf(max, (if (mode == PROTECT_ALWAYS) maxOf(a, .3f) else a) * s)
    }

    /**
     * 0.8.1: [protectAlpha] for the darkest of [colors], the colours really drawn on that part of the screen. A very dark
     * colour the user picked can't be saved by dimming the wallpaper under it: it doesn't count.
     */
    @JvmStatic
    fun protectAlpha(ctx: Context, p90: Float, colors: List<Int>, target: Float, cap: Float): Float =
        colors.filter { luminance(it) >= PROTECT_MIN_LUMINANCE }.maxOfOrNull { protectAlpha(ctx, p90, it, target, cap) } ?: 0f

    private const val PROTECT_MIN_LUMINANCE = .25f

    /** The dimming's colour: the palette's own deep tone (navy on blue wallpapers, wine on pink ones, never grey). */
    @JvmStatic fun protectTint(ctx: Context) = accent(ctx).let { hct(it[0], minOf(it[1], 30f), 8f) }

    // ------------------------------------------------------------------ home screen (Material roles)

    const val WIDGET_BG_AUTO = 0
    const val WIDGET_BG_ACCENT = 1
    const val WIDGET_BG_DARK = 2
    const val WIDGET_BG_LIGHT = 3

    const val WIDGET_CLOCK_AUTO = -1
    const val WIDGET_CLOCK_SAME_HOURS = -2

    /** The one accent of a widget, with what goes on it and its container. */
    class Accent(@JvmField val color: Int, @JvmField val on: Int, @JvmField val container: Int, @JvmField val onContainer: Int)

    private fun sys(ctx: Context, dark: Boolean, light: Int, night: Int) = ctx.getColor(if (dark) night else light)

    private fun ownOrCustom(ctx: Context, key: String): Int =
        K.int(ctx.contentResolver, key + K.COLOR_OWN).let { if (it != 0) it or OPAQUE else custom(ctx) }

    private fun accentFromCustom(base: Int, dark: Boolean): Accent {
        val raw = base or OPAQUE
        val vals = hct(raw)
        val h = vals[0]
        val c = vals[1]
        val t = vals[2]
        val color = when {
            dark && t < 50f -> hct(h, c, 50f)
            !dark && t > 62f -> hct(h, c, 62f)
            else -> raw
        }
        val on = if (luminance(color) > 0.34f) Color.BLACK else Color.WHITE
        val container = hct(h, minOf(c, 48f), if (dark) 28f else 90f)
        val onContainer = hct(h, minOf(c, 48f), if (dark) 92f else 14f)
        return Accent(color, on, container, onContainer)
    }

    @JvmStatic
    fun homeAccentForRole(ctx: Context, roleValue: Int, dark: Boolean): Accent = when (roleValue) {
        SECOND -> Accent(
            sys(ctx, dark, android.R.color.system_secondary_light, android.R.color.system_secondary_dark),
            sys(ctx, dark, android.R.color.system_on_secondary_light, android.R.color.system_on_secondary_dark),
            sys(ctx, dark, android.R.color.system_secondary_container_light, android.R.color.system_secondary_container_dark),
            sys(ctx, dark, android.R.color.system_on_secondary_container_light, android.R.color.system_on_secondary_container_dark))
        THIRD -> Accent(
            sys(ctx, dark, android.R.color.system_tertiary_light, android.R.color.system_tertiary_dark),
            sys(ctx, dark, android.R.color.system_on_tertiary_light, android.R.color.system_on_tertiary_dark),
            sys(ctx, dark, android.R.color.system_tertiary_container_light, android.R.color.system_tertiary_container_dark),
            sys(ctx, dark, android.R.color.system_on_tertiary_container_light, android.R.color.system_on_tertiary_container_dark))
        CUSTOM -> accentFromCustom(ownOrCustom(ctx, K.COLOR_HOME_ACCENT), dark)
        else -> Accent(
            sys(ctx, dark, android.R.color.system_primary_light, android.R.color.system_primary_dark),
            sys(ctx, dark, android.R.color.system_on_primary_light, android.R.color.system_on_primary_dark),
            sys(ctx, dark, android.R.color.system_primary_container_light, android.R.color.system_primary_container_dark),
            sys(ctx, dark, android.R.color.system_on_primary_container_light, android.R.color.system_on_primary_container_dark))
    }

    @JvmStatic
    fun homeAccent(ctx: Context, dark: Boolean): Accent = homeAccentForRole(ctx, role(ctx, K.COLOR_HOME_ACCENT), dark)

    @JvmStatic
    fun widgetBgMode(ctx: Context): Int = role(ctx, K.COLOR_WIDGET_BG)

    @JvmStatic
    fun widgetSurfaceBaseForMode(ctx: Context, mode: Int, dark: Boolean): Int {
        val auto = sys(ctx, dark, android.R.color.system_surface_container_light, android.R.color.system_surface_container_dark)
        return when (mode) {
            WIDGET_BG_ACCENT -> BlueOSSurfaceMaterial.mix(homeAccent(ctx, dark).color, auto, 0.24f) or OPAQUE
            WIDGET_BG_DARK -> 0xFF14151A.toInt()
            WIDGET_BG_LIGHT -> 0xFFF4F5F8.toInt()
            CUSTOM -> ownOrCustom(ctx, K.COLOR_WIDGET_BG)
            else -> auto
        }
    }

    @JvmStatic
    fun widgetSurfaceBase(ctx: Context, dark: Boolean): Int =
        widgetSurfaceBaseForMode(ctx, widgetBgMode(ctx), dark)

    @JvmStatic
    fun widgetSurfaceIsDark(ctx: Context, dark: Boolean): Boolean {
        val mode = widgetBgMode(ctx)
        if (mode == WIDGET_BG_AUTO || mode == WIDGET_BG_ACCENT) return dark
        return luminance(widgetSurfaceBaseForMode(ctx, mode, dark)) < 0.36f
    }

    @JvmStatic
    fun widgetOnSurface(ctx: Context, dark: Boolean): Int {
        val mode = widgetBgMode(ctx)
        if (mode == WIDGET_BG_AUTO || mode == WIDGET_BG_ACCENT) {
            return sys(ctx, dark, android.R.color.system_on_surface_light, android.R.color.system_on_surface_dark)
        }
        return if (widgetSurfaceIsDark(ctx, dark)) 0xFFF2F4F8.toInt() else 0xFF1A1C1E.toInt()
    }

    @JvmStatic
    fun widgetOnSurfaceVariant(ctx: Context, dark: Boolean): Int {
        val mode = widgetBgMode(ctx)
        if (mode == WIDGET_BG_AUTO || mode == WIDGET_BG_ACCENT) {
            return sys(ctx, dark, android.R.color.system_on_surface_variant_light, android.R.color.system_on_surface_variant_dark)
        }
        return if (widgetSurfaceIsDark(ctx, dark)) 0xFFB8C0CC.toInt() else 0xFF4F545C.toInt()
    }

    /** Primary text/glyph color for widget-styled surfaces. */
    @JvmStatic fun homeOnSurface(ctx: Context): Int = widgetOnSurface(ctx, isDark())
    @JvmStatic fun homeAccent(ctx: Context): Int = homeAccent(ctx, isDark()).color
    @JvmStatic fun homeOnPrimary(ctx: Context): Int = homeAccent(ctx, isDark()).on

    @JvmStatic
    fun widgetClockRoleColor(ctx: Context, key: String, roleValue: Int, dark: Boolean): Int = when (roleValue) {
        TEXT -> Color.WHITE
        ACCENT -> homeAccent(ctx, dark).color
        SECOND -> sys(ctx, dark, android.R.color.system_secondary_light, android.R.color.system_secondary_dark)
        THIRD -> sys(ctx, dark, android.R.color.system_tertiary_light, android.R.color.system_tertiary_dark)
        CUSTOM -> ownOrCustom(ctx, key)
        else -> widgetOnSurface(ctx, dark)
    }

    @JvmStatic
    fun widgetClockHours(ctx: Context, dark: Boolean): Int {
        val r = role(ctx, K.COLOR_WIDGET_CLOCK_HOURS)
        return if (r == WIDGET_CLOCK_AUTO) widgetOnSurface(ctx, dark) else widgetClockRoleColor(ctx, K.COLOR_WIDGET_CLOCK_HOURS, r, dark)
    }

    @JvmStatic
    fun widgetClockMinutes(ctx: Context, dark: Boolean): Int = when (val r = role(ctx, K.COLOR_WIDGET_CLOCK_MINUTES)) {
        WIDGET_CLOCK_AUTO -> homeAccent(ctx, dark).color
        WIDGET_CLOCK_SAME_HOURS -> widgetClockHours(ctx, dark)
        else -> widgetClockRoleColor(ctx, K.COLOR_WIDGET_CLOCK_MINUTES, r, dark)
    }

    @JvmStatic
    fun widgetClockHalo(ctx: Context, dark: Boolean): Int {
        val r = role(ctx, K.COLOR_WIDGET_CLOCK_HALO)
        return if (r == WIDGET_CLOCK_AUTO) widgetClockMinutes(ctx, dark) else widgetClockRoleColor(ctx, K.COLOR_WIDGET_CLOCK_HALO, r, dark)
    }

    @JvmStatic
    fun iconGlyphForRole(ctx: Context, roleValue: Int, dark: Boolean): Int = when (roleValue) {
        TEXT -> widgetOnSurface(ctx, dark)
        SECOND -> sys(ctx, dark, android.R.color.system_secondary_light, android.R.color.system_secondary_dark)
        THIRD -> sys(ctx, dark, android.R.color.system_tertiary_light, android.R.color.system_tertiary_dark)
        CUSTOM -> ownOrCustom(ctx, K.COLOR_ICONS)
        else -> homeAccent(ctx, dark).color
    }

    @JvmStatic
    fun iconGlyph(ctx: Context, dark: Boolean): Int = iconGlyphForRole(ctx, role(ctx, K.COLOR_ICONS), dark)

    @JvmStatic fun labels(ctx: Context) = role(ctx, K.COLOR_LABELS)

    const val EQ_ACCENT = 0
    const val EQ_THIRD = 1
    const val EQ_TEXT = 2
    const val EQ_CUSTOM = CUSTOM

    /** «Эквалайзер» in «Цвета»: the bars in the widget accent, third palette colour, text or custom. */
    @JvmStatic fun eq(ctx: Context) = role(ctx, K.COLOR_EQ)

    @JvmStatic
    fun eqWidgetColorForRole(ctx: Context, roleValue: Int, dark: Boolean): Int = when (roleValue) {
        EQ_THIRD -> sys(ctx, dark, android.R.color.system_tertiary_light, android.R.color.system_tertiary_dark)
        EQ_TEXT -> widgetOnSurfaceVariant(ctx, dark)
        EQ_CUSTOM -> ownOrCustom(ctx, K.COLOR_EQ)
        else -> homeAccent(ctx, dark).color
    }

    @JvmStatic
    fun eqWidgetColor(ctx: Context, dark: Boolean = isDark()): Int = eqWidgetColorForRole(ctx, eq(ctx), dark)

    /**
     * 0.8: the same «Эквалайзер» role drawn right on the wallpaper — on the lock screen light like its text (the lock
     * roles), on the home screen the theme's own tones, like the widgets around it.
     */
    @JvmStatic
    fun eqOnWallpaper(ctx: Context, locked: Boolean): Int {
        val r = eq(ctx)
        if (r == EQ_CUSTOM) return ownOrCustom(ctx, K.COLOR_EQ)
        if (locked) return when (r) {
            EQ_THIRD -> lockColor(ctx, THIRD)
            EQ_TEXT -> Color.WHITE
            else -> if (role(ctx, K.COLOR_HOME_ACCENT) == ACCENT) lockColor(ctx, ACCENT) else homeAccent(ctx, true).color
        }
        return eqWidgetColorForRole(ctx, r, isDark())
    }
}

/**
 * BlueOS 1.0: single source of truth for widget-aligned surface materials (widgets, app icon plates,
 * dynamic island, side panel, floating window chrome, back-gesture fan).
 */
object BlueOSSurfaceMaterial {
    data class Spec(
        @JvmField val material: Int,
        @JvmField val fillColor: Int,
        @JvmField val strokeColor: Int,
        @JvmField val strokeWidthPx: Float,
        @JvmField val blurRadiusPx: Float,
    )

    @JvmStatic fun withAlpha(color: Int, a: Float): Int =
        (color and 0x00ffffff) or ((a.coerceIn(0f, 1f) * 255).toInt() shl 24)

    @JvmStatic fun mix(a: Int, b: Int, f: Float): Int = Color.rgb(
        (Color.red(a) * f + Color.red(b) * (1f - f)).toInt(),
        (Color.green(a) * f + Color.green(b) * (1f - f)).toInt(),
        (Color.blue(a) * f + Color.blue(b) * (1f - f)).toInt(),
    )

    @JvmStatic
    @JvmOverloads
    fun blurRadiusPx(ctx: Context, material: Int, blurOverride: Int? = null): Float {
        if (material == 2) return 0f
        val p = (blurOverride ?: K.int(ctx.contentResolver, K.WIDGET_BLUR)).coerceIn(0, 100)
        val raw = (if (material == 1) maxOf(p, 15) else p) / 100f * 30f * ctx.resources.displayMetrics.density
        return if (raw >= 1f) maxOf(raw, 11f) else 0f
    }

    @JvmStatic
    @JvmOverloads
    fun resolve(
        ctx: Context,
        materialOverride: Int? = null,
        transparencyOverride: Int? = null,
        blurOverride: Int? = null,
    ): Spec {
        val cr = ctx.contentResolver
        val dark = BlueOSColorRoles.isDark()
        val card = BlueOSColorRoles.widgetSurfaceBase(ctx, dark)
        val onS = BlueOSColorRoles.widgetOnSurface(ctx, dark)
        val accent = BlueOSColorRoles.homeAccent(ctx, dark).color
        val m = materialOverride ?: K.int(cr, K.WIDGET_MATERIAL)
        val o = 1f - (transparencyOverride ?: K.int(cr, K.WIDGET_TRANSPARENCY)).coerceIn(0, 100) / 100f
        val blurPx = blurRadiusPx(ctx, m, blurOverride)
        val dp = ctx.resources.displayMetrics.density
        return when (m) {
            1 -> Spec(m, withAlpha(card, 0.65f * o), withAlpha(onS, 0.30f), 1.25f * dp, blurPx)
            2 -> Spec(m, card, 0, 0f, 0f)
            3 -> Spec(m, withAlpha(card, 0.24f * o), withAlpha(onS, 0.65f), 1.85f * dp, blurPx)
            4 -> Spec(m, withAlpha(mix(accent, card, 0.26f), o), 0, 0f, blurPx)
            else -> Spec(m, withAlpha(card, o), 0, 0f, blurPx)
        }
    }

    @JvmStatic
    fun shapeDrawable(spec: Spec, cornerPx: Float): GradientDrawable = GradientDrawable().apply {
        cornerRadius = cornerPx
        setColor(spec.fillColor)
        if (spec.strokeColor != 0 && spec.strokeWidthPx > 0f) {
            setStroke(spec.strokeWidthPx.toInt().coerceAtLeast(1), spec.strokeColor)
        }
    }

    @JvmStatic
    @JvmOverloads
    fun background(
        root: View,
        cornerPx: Float,
        materialOverride: Int? = null,
        transparencyOverride: Int? = null,
        blurOverride: Int? = null,
    ): Drawable? {
        val spec = resolve(root.context, materialOverride, transparencyOverride, blurOverride)
        return backgroundForSpec(root, spec, cornerPx)
    }

    @JvmStatic
    fun backgroundForSpec(root: View, spec: Spec, cornerPx: Float): Drawable? {
        if (spec.material == 2 || spec.blurRadiusPx < 1f) {
            detachBlur(root)
            return shapeDrawable(spec, cornerPx)
        }
        detachBlur(root)
        return withBlur(root, shapeDrawable(spec, cornerPx), spec.blurRadiusPx, cornerPx)
    }

    @JvmStatic
    fun withBlur(root: View, content: Drawable?, radiusPx: Float, cornerPx: Float): Drawable? {
        if (radiusPx < 1f) return content ?: ColorDrawable(Color.TRANSPARENT)
        if (!root.isAttachedToWindow) return null
        val blur = blurDrawable(root, cornerPx, radiusPx)
            ?: return content ?: ColorDrawable(Color.TRANSPARENT)
        return if (content == null) blur else LayerDrawable(arrayOf(blur, content))
    }

    @JvmStatic
    fun blurDrawable(view: View, cornerPx: Float, radiusPx: Float): Drawable? =
        blurDrawable(view, cornerPx, cornerPx, cornerPx, cornerPx, radiusPx)

    @JvmStatic
    fun blurDrawable(
        view: View,
        tlPx: Float,
        trPx: Float,
        blPx: Float,
        brPx: Float,
        radiusPx: Float,
    ): Drawable? = try {
        val root = View::class.java.getMethod("getViewRootImpl").invoke(view) ?: return null
        val d = root.javaClass.getMethod("createBackgroundBlurDrawable").invoke(root) as Drawable
        d.javaClass.getMethod("setBlurRadius", Int::class.javaPrimitiveType).invoke(d, radiusPx.toInt())
        d.javaClass.getMethod(
            "setCornerRadius",
            Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType,
            Float::class.javaPrimitiveType,
        ).invoke(d, tlPx, trPx, blPx, brPx)
        d.javaClass.getMethod("setColor", Int::class.javaPrimitiveType).invoke(d, Color.TRANSPARENT)
        val blur = WallpaperBlurDrawable(d)
        track(view, blur)
        blur
    } catch (_: Throwable) {
        null
    }

    @JvmStatic
    fun detachBlur(view: View) {
        var removed = false
        val it = tracked.entries.iterator()
        while (it.hasNext()) {
            val entry = it.next()
            val v = entry.value.get()
            if (v == null || v === view) {
                val d = entry.key
                if (d is WallpaperBlurDrawable) d.clearBlur()
                d.alpha = 0
                d.setVisible(false, false)
                it.remove()
                if (v === view) removed = true
            }
        }
        if (removed) view.invalidate()
    }

    @JvmStatic
    fun isBlurActive(d: Drawable?): Boolean = d != null && tracked.containsKey(d)

    @JvmStatic
    fun detachSingleBlur(d: Drawable?) {
        if (d == null) return
        val v = tracked.remove(d)?.get()
        if (d is WallpaperBlurDrawable) d.clearBlur()
        d.alpha = 0
        d.setVisible(false, false)
        v?.invalidate()
    }

    @JvmStatic
    fun refreshBlur(view: View) {
        syncAlpha()
        refreshDrawableBlur(view.background)
        view.invalidate()
    }

    private fun refreshDrawableBlur(d: Drawable?) {
        when (d) {
            is WallpaperBlurDrawable -> d.syncBoundsNow()
            is LayerDrawable -> for (i in 0 until d.numberOfLayers) refreshDrawableBlur(d.getDrawable(i))
        }
    }

    @JvmStatic
    fun updateCornerRadius(drawable: Drawable?, cornerPx: Float) {
        when (drawable) {
            is GradientDrawable -> drawable.cornerRadius = cornerPx
            is WallpaperBlurDrawable -> drawable.setCornerRadiusPx(cornerPx)
            is LayerDrawable -> for (i in 0 until drawable.numberOfLayers) {
                updateCornerRadius(drawable.getDrawable(i), cornerPx)
            }
        }
    }

    /** Mutates fill and stroke on existing [GradientDrawable] layers in-place without recreating blur layers. */
    @JvmStatic
    fun updateSurfaceColors(
        drawable: Drawable?,
        fillColor: Int,
        strokeColor: Int,
        strokeWidthPx: Float,
    ): Boolean {
        return when (drawable) {
            is GradientDrawable -> {
                drawable.setColor(fillColor)
                if (strokeColor != 0 && strokeWidthPx > 0f) {
                    drawable.setStroke(strokeWidthPx.toInt().coerceAtLeast(1), strokeColor)
                } else {
                    drawable.setStroke(0, 0)
                }
                true
            }
            is LayerDrawable -> {
                var updated = false
                for (i in 0 until drawable.numberOfLayers) {
                    if (updateSurfaceColors(drawable.getDrawable(i), fillColor, strokeColor, strokeWidthPx)) {
                        updated = true
                    }
                }
                updated
            }
            else -> false
        }
    }

    private class WallpaperBlurDrawable(private val blur: Drawable) : DrawableWrapper(blur) {
        fun clearBlur() {
            try {
                blur.javaClass.getMethod("setBlurRadius", Int::class.javaPrimitiveType).invoke(blur, 0)
            } catch (_: Throwable) {
            }
        }

        fun setCornerRadiusPx(cornerPx: Float) {
            try {
                blur.javaClass.getMethod("setCornerRadius", Float::class.javaPrimitiveType).invoke(blur, cornerPx)
            } catch (_: Throwable) {
            }
        }

        fun syncBoundsNow() {
            val b = bounds
            if (!b.isEmpty) {
                blur.setBounds(b.left, b.top, b.right, b.bottom)
                invalidateSelf()
            }
        }

        override fun setAlpha(alpha: Int) {
            val wasTransparent = blur.alpha == 0
            super.setAlpha(alpha)
            if (wasTransparent && alpha != 0 && isVisible && !bounds.isEmpty) {
                blur.setBounds(bounds.left, bounds.top, bounds.right, bounds.bottom)
            }
        }

        override fun setVisible(visible: Boolean, restart: Boolean): Boolean {
            val changed = super.setVisible(visible, restart)
            if (changed && visible && blur.alpha != 0 && !bounds.isEmpty) {
                blur.setBounds(bounds.left, bounds.top, bounds.right, bounds.bottom)
            }
            return changed
        }
    }

    private val tracked = WeakHashMap<Drawable, WeakReference<View>>()
    private val hooked = WeakHashMap<View, Boolean>()
    private val attachHooked = WeakHashMap<View, Boolean>()

    private fun track(view: View, d: Drawable) {
        tracked[d] = WeakReference(view)
        if (attachHooked.put(view, true) == null) {
            view.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {
                    val rv = v.rootView
                    if (hooked.put(rv, true) == null) {
                        rv.viewTreeObserver.addOnPreDrawListener { syncAlpha(); true }
                    }
                    syncAlpha()
                }
                override fun onViewDetachedFromWindow(v: View) {
                    detachBlur(v)
                }
            })
        }
        val root = view.rootView
        if (hooked.put(root, true) == null) {
            root.viewTreeObserver.addOnPreDrawListener { syncAlpha(); true }
        }
        syncAlpha()
    }

    private fun syncAlpha() {
        if (tracked.isEmpty()) return
        val it = tracked.entries.iterator()
        while (it.hasNext()) {
            val (d, ref) = it.next()
            val v = ref.get()
            if (v == null) {
                it.remove()
                continue
            }
            val a = (shownAlpha(v) * 255).toInt()
            val previous = d.alpha
            if (previous != a) {
                d.alpha = a
                if (a == 0 || previous == 0 || a == 255) {
                    if (d is WallpaperBlurDrawable && a != 0) d.syncBoundsNow()
                    v.invalidate()
                }
            }
        }
    }

    private fun shownAlpha(v: View): Float {
        if (!v.isAttachedToWindow) return 0f
        var a = 1f
        var p: View? = v
        while (p != null) {
            if (p.visibility != View.VISIBLE) return 0f
            a *= p.alpha
            if (a < 0.004f) return 0f
            p = p.parent as? View
        }
        return a
    }
}
