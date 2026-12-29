package com.example.sodiumclient.ui;

/**
 * Color palette and live theme presets for Aetheris Client v5.0 ("Aetheris Obsidian").
 * All colors are ARGB 32-bit integers.
 */
public final class AetherisTheme {
    // Base obsidian surfaces
    public static final int BACKDROP_DIM      = 0x8C060913; // #060913 @ ~55% alpha (keeps world visible)
    public static final int BACKDROP_DEEP     = 0xB8060913; // #060913 @ ~72% alpha (menus without live world)
    public static final int BACKDROP_SPLASH_A = 0xFF04070F;
    public static final int BACKDROP_SPLASH_B = 0xFF100A24;

    public static final int GLASS_PANEL       = 0xD10B101D; // #0B101D @ ~82% alpha
    public static final int GLASS_CARD        = 0xC40F172A; // nested card surface
    public static final int GLASS_CARD_HOVER  = 0xDC162238;
    public static final int GLASS_BUTTON      = 0xCC11192C;
    public static final int GLASS_BUTTON_HOV  = 0xE01A2642;
    public static final int GLASS_INPUT       = 0xD90A0F1B;

    public static final int INNER_BORDER      = 0xFF1E2942; // #1E2942 soft inner border
    public static final int INNER_BORDER_SOFT = 0xAA1E2942;
    public static final int OFF_TRACK         = 0xFF222B3D; // #222B3D toggle off track
    public static final int SHADOW_COLOR      = 0x55000000;

    // Typography
    public static final int TEXT_PRIMARY      = 0xFFF8FAFC; // #F8FAFC
    public static final int TEXT_MUTED        = 0xFF94A3B8; // #94A3B8
    public static final int TEXT_DIM          = 0xFF64748B;
    public static final int DANGER            = 0xFFEF4444;
    public static final int DANGER_BG         = 0xCC2A1018;

    // Theme preset names
    public static final String[] PRESETS = {
            "Obsidian Cyan",
            "Aurora Violet",
            "Emerald Pulse"
    };

    private static int accentPrimary   = 0xFF00E5FF; // Cyan #00E5FF
    private static int accentSecondary = 0xFF8B5CF6; // Violet #8B5CF6

    private AetherisTheme() {}

    public static void applyPreset(String preset) {
        if ("Aurora Violet".equalsIgnoreCase(preset)) {
            accentPrimary   = 0xFFC084FC; // Bright Violet
            accentSecondary = 0xFF38BDF8; // Sky Cyan
        } else if ("Emerald Pulse".equalsIgnoreCase(preset)) {
            accentPrimary   = 0xFF10F5A0; // Emerald
            accentSecondary = 0xFF00B8FF; // Electric Blue
        } else {
            // Default: Aetheris Obsidian Cyan -> Violet
            accentPrimary   = 0xFF00E5FF;
            accentSecondary = 0xFF8B5CF6;
        }
    }

    public static int accentPrimary() {
        return accentPrimary;
    }

    public static int accentSecondary() {
        return accentSecondary;
    }

    public static int accentMid() {
        return AetherisRender.lerpColor(accentPrimary, accentSecondary, 0.5f);
    }

    public static int withAlpha(int argb, float alphaFactor) {
        int a = Math.round(((argb >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, alphaFactor)));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static int withAlphaByte(int rgb, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return (a << 24) | (rgb & 0x00FFFFFF);
    }
}
