package com.example.sodiumclient.ui.widget;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/**
 * Reusable obsidian frosted glass card renderer with soft shadow, inner border, and optional gradient top bar.
 */
public final class AetherisCard {
    private AetherisCard() {}

    public static void draw(DrawContext ctx, float x, float y, float w, float h, float radius,
                            boolean hovered, boolean accentTop) {
        draw(ctx, x, y, w, h, radius, hovered, accentTop, AetherisTheme.GLASS_PANEL, 1.0f);
    }

    public static void draw(DrawContext ctx, float x, float y, float w, float h, float radius,
                            boolean hovered, boolean accentTop, int fillColor, float alphaFactor) {
        if (alphaFactor <= 0.01f) return;

        // Soft outer shadow ring
        AetherisRender.fillRoundShadow(ctx, x, y, w, h, radius, 8f,
                AetherisTheme.withAlpha(AetherisTheme.SHADOW_COLOR, alphaFactor));

        // Main frosted glass body
        int bg = hovered
                ? AetherisRender.lerpColor(fillColor, AetherisTheme.GLASS_CARD_HOVER, 0.45f)
                : fillColor;
        AetherisRender.fillRoundRect(ctx, x, y, w, h, radius, AetherisTheme.withAlpha(bg, alphaFactor));

        // Soft inner border (#1E2942) or accented hover gradient border
        if (hovered) {
            int c1 = AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), 0.72f * alphaFactor);
            int c2 = AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), 0.72f * alphaFactor);
            AetherisRender.drawRoundGradientBorder(ctx, x, y, w, h, radius, 1.4f, c1, c2, c2, c1);
        } else {
            AetherisRender.drawRoundBorder(ctx, x, y, w, h, radius, 1.2f,
                    AetherisTheme.withAlpha(AetherisTheme.INNER_BORDER, alphaFactor));
        }

        // Optional crisp cyan-violet top accent strip
        if (accentTop) {
            float barW = Math.max(24f, w - radius * 2f - 4f);
            float barX = x + (w - barW) * 0.5f;
            AetherisRender.fillRoundGradient(ctx, barX, y + 1.0f, barW, 2.0f, 1.0f,
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alphaFactor),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), alphaFactor),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), alphaFactor),
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alphaFactor));
        }
    }

    public static void drawPill(DrawContext ctx, TextRenderer tr, float x, float y, String text,
                                boolean dotAccent, float alphaFactor) {
        int textW = tr.getWidth(text);
        float padX = 9f;
        float dotSpace = dotAccent ? 9f : 0f;
        float w = textW + padX * 2f + dotSpace;
        float h = 18f;
        float r = h * 0.5f;

        AetherisRender.fillRoundShadow(ctx, x, y, w, h, r, 5f,
                AetherisTheme.withAlpha(AetherisTheme.SHADOW_COLOR, alphaFactor * 0.8f));
        AetherisRender.fillRoundRect(ctx, x, y, w, h, r,
                AetherisTheme.withAlpha(AetherisTheme.GLASS_PANEL, alphaFactor));
        AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.2f,
                AetherisTheme.withAlpha(AetherisTheme.INNER_BORDER, alphaFactor));

        float tx = x + padX;
        if (dotAccent) {
            AetherisRender.fillCircle(ctx, x + padX + 2.5f, y + h * 0.5f, 2.5f, 12,
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alphaFactor));
            tx += dotSpace;
        }
        ctx.drawTextWithShadow(tr, text, Math.round(tx), Math.round(y + (h - 8f) * 0.5f),
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alphaFactor));
    }

    public static int measurePillWidth(TextRenderer tr, String text, boolean dotAccent) {
        return tr.getWidth(text) + 18 + (dotAccent ? 9 : 0);
    }
}
