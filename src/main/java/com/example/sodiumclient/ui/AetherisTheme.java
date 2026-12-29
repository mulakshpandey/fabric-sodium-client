package com.example.sodiumclient.ui;

import com.example.sodiumclient.SodiumClientMod;

/**
 * Color palette and live theme presets for Aetheris Client v5.1.1 ("Aetheris Obsidian").
 * Uses clear translucent glass surfaces so the live Minecraft world stays clearly visible.
 */
public final class AetherisTheme {
    // Clear translucent backdrop (~12% alpha) keeping the Minecraft world clearly visible
    public static final int BACKDROP_DIM      = 0x1F050812;
    public static final int BACKDROP_DEEP     = 0x70060913;
    public static final int BACKDROP_SPLASH_A = 0xFF04070F;
    public static final int BACKDROP_SPLASH_B = 0xFF100A24;

    // Base glass colors (default ~42% panel / ~36% card)
    public static final int GLASS_PANEL_RGB   = 0x0B101D;
    public static final int GLASS_CARD_RGB    = 0x0F172A;
    public static final int GLASS_PANEL       = 0x6B0B101D; // #0B101D @ 42% alpha
    public static final int GLASS_CARD        = 0x5C0F172A; // #0F172A @ 36% alpha
    public static final int GLASS_CARD_HOVER  = 0x80162238;
    public static final int GLASS_BUTTON      = 0x7011192C;
    public static final int GLASS_BUTTON_HOV  = 0x991A2642;
    public static final int GLASS_INPUT       = 0x780A0F1B;

    public static final int INNER_BORDER      = 0xCC2A3A5C; // crisp translucent inner border
    public static final int INNER_BORDER_SOFT = 0x881E2942;
    public static final int OFF_TRACK         = 0xAA222B3D; // #222B3D toggle off track
    public static final int SHADOW_COLOR      = 0x3A000000;

    // Typography
    public static final int TEXT_PRIMARY      = 0xFFF8FAFC; // #F8FAFC
    public static final int TEXT_MUTED        = 0xFFCBD5E1; // brighter for clarity over translucent glass
    public static final int TEXT_DIM          = 0xFF94A3B8;
    public static final int DANGER            = 0xFFEF4444;
    public static final int DANGER_BG         = 0x992A1018;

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

    /**
     * Live main panel fill derived from ClientConfig.guiPanelOpacity (default 42%).
     */
    public static int glassPanel() {
        float opacity = (SodiumClientMod.CONFIG != null) ? SodiumClientMod.CONFIG.guiPanelOpacity : 0.42f;
        return withAlphaByte(GLASS_PANEL_RGB, Math.round(AetherisRender.clamp(opacity, 0.15f, 0.90f) * 255f));
    }

    /**
     * Live module card fill slightly lighter than main panel (~36% at default 42% panel opacity).
     */
    public static int glassCard() {
        float opacity = (SodiumClientMod.CONFIG != null) ? SodiumClientMod.CONFIG.guiPanelOpacity : 0.42f;
        float cardOp = AetherisRender.clamp(opacity - 0.06f, 0.12f, 0.85f);
        return withAlphaByte(GLASS_CARD_RGB, Math.round(cardOp * 255f));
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
