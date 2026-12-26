package com.taka4602.line_wnt.data

/**
 * How much of the Prismal glass pipeline runs.
 *
 * The library samples the content behind every glass surface, blurs and
 * refracts it through an AGSL shader, and — at the top levels — probes the
 * backdrop's luminance every frame.  That is a full-screen capture plus a
 * per-pixel shader per surface, which is the single heaviest thing the UI does.
 *
 * This dial steps that pipeline down without changing the app's structure.  The
 * default is [Standard], and each lighter level sheds one class of work while
 * keeping the same edge-lens refraction so every level reads as real glass.
 * The choice is persisted and can be flipped live from the settings tab.
 *
 * Naming follows quality/load rather than weight: [Standard] (最高) does the most,
 * [Eco] (低) does the least while still sampling, and [Lightest] (最低) stops
 * sampling entirely.
 */
enum class GlassLevel(
    val key: String,
    val label: String,
    val description: String,
) {
    /** Everything on — the look the app shipped with. */
    Standard(
        key = "standard",
        label = "最高",
        description = "背景サンプリング・ぼかし・屈折・色収差・明るさ追従をすべて有効にします。最も綺麗で、最も重い設定です。",
    ),

    /**
     * Drop the adaptive-luminance probe.  This is the one effect that reads the
     * backdrop back to the CPU every frame, so turning it off removes a full
     * GPU→CPU sync per surface while keeping the blur and refraction intact.
     */
    Slight(
        key = "slight",
        label = "高",
        description = "背景の明るさ追従を止めます。ぼかしや屈折は残るので見た目はほぼ同じですが、毎フレームの背景読み戻しが止まります。",
    ),

    /**
     * Additionally drop the specular highlight and the chromatic aberration, and
     * thin the blur.  The glass still refracts the backdrop — the edge lens is
     * unchanged — it just stops painting the extra light on top.
     */
    Light(
        key = "light",
        label = "中",
        description = "光沢と色収差を止め、ぼかしを薄めます。屈折によるガラスの質感は残りますが、縁のハイライトが消えます。",
    ),

    /**
     * The lightest mode that still reads as real glass.  The backdrop is still
     * captured and refracted through the same edge lens as every other level — so
     * the surface keeps an actual glass texture — but every optional pass is off
     * (no luminance probe, no specular) and the blur is at its thinnest.  That
     * makes it cheaper than [Light] while looking very close to it, and unlike
     * [Lightest] it never falls back to a flat translucent fill.
     */
    Eco(
        key = "eco",
        label = "低",
        description = "屈折によるガラスの質感を保ったまま、ぼかしを最小限にしてさらに軽くします。光沢・明るさ追従は停止。粗さのない本物のガラス風の見た目です。",
    ),

    /**
     * Stop sampling the backdrop entirely.  Each glass surface falls back to its
     * own flat translucent fill, and the costly full-screen capture layers are
     * never attached.  This is the lightest mode — effectively a plain
     * frosted-colour bar rather than true glass.
     */
    Lightest(
        key = "lightest",
        label = "最低",
        description = "背景のサンプリング自体を止め、半透明のプレーンな面で代用します。最も軽快ですがガラスの質感はありません。",
    ),
    ;

    /** Whether glass surfaces capture and sample the content behind them. */
    val samples: Boolean get() = this != Lightest

    /** Whether the per-frame adaptive-luminance probe runs (heaviest single pass). */
    val adaptive: Boolean get() = this == Standard

    /** Whether the specular (edge gloss) pass runs. */
    val specular: Boolean get() = this == Standard || this == Slight

    /**
     * Multiplier on the authored blur radius.  Kept deliberately shallow at every
     * level so the shared 20dp edge-lens refraction stays visible — a deep blur
     * washes the lens out, which is exactly what made the heavier levels look
     * flat and "not glass".  Load is instead differentiated by the per-level
     * passes (adaptive probe, specular).  0 disables the blur entirely.
     */
    val blurScale: Float
        get() = when (this) {
            Standard -> 1f
            Slight -> 0.8f
            Light -> 0.55f
            Eco -> 0.4f
            Lightest -> 0f
        }

    companion object {
        fun fromKey(key: String?) = entries.firstOrNull { it.key == key } ?: Standard
    }
}
