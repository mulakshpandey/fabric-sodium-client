package com.example.sodiumclient.gui;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import com.example.sodiumclient.hud.HudOverlay;
import com.example.sodiumclient.render.AetherisCapeManager;
import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import com.example.sodiumclient.ui.widget.AetherisButton;
import com.example.sodiumclient.ui.widget.AetherisCard;
import com.example.sodiumclient.ui.widget.AetherisDropdown;
import com.example.sodiumclient.ui.widget.AetherisSlider;
import com.example.sodiumclient.ui.widget.AetherisToggle;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/**
 * Dedicated Aetheris Cosmetics & Visual Identity screen.
 * Properly overrides renderBackground()/applyBlur() so cards and text stay crisp,
 * and provides real live cape, UI theme, HUD badge, and custom crosshair previews.
 */
public class CosmeticsScreen extends Screen {
    private final Screen parent;
    private float fadeAnim = 0f;
    private int panelX, panelY, panelW, panelH;
    private int previewX, previewY, previewW, previewH;
    private int ctrlX, ctrlY, ctrlW, ctrlH;
    private boolean wide = true;

    public CosmeticsScreen(Screen parent) {
        super(Text.literal("Cosmetics"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearChildren();
        fadeAnim = 0f;
        AetherisRender.resetFrameTimer();

        ClientConfig c = SodiumClientMod.CONFIG;
        panelW = Math.max(250, Math.min(540, this.width - 24));
        panelH = Math.max(198, Math.min(310, this.height - 24));
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        wide = panelW >= 400;
        int pad = 12;
        int contentTop = panelY + 36;
        int contentBottom = panelY + panelH - 36;
        int contentH = Math.max(110, contentBottom - contentTop);

        if (wide) {
            previewW = Math.max(138, (panelW - pad * 3) * 38 / 100);
            previewX = panelX + pad;
            previewY = contentTop;
            previewH = contentH;

            ctrlX = previewX + previewW + pad;
            ctrlY = contentTop;
            ctrlW = panelW - pad * 3 - previewW;
            ctrlH = contentH;
        } else {
            previewW = 0;
            previewH = 0;
            ctrlX = panelX + pad;
            ctrlY = contentTop;
            ctrlW = panelW - pad * 2;
            ctrlH = contentH;
        }

        int y = ctrlY + 12;
        int rowGap = Math.max(20, Math.min(24, (ctrlH - 18) / 7));

        // 1. Aetheris Cape toggle
        addDrawableChild(new AetherisToggle(ctrlX + ctrlW - 40, y, 30, 14, "Aetheris Cape",
                () -> c.isEnabled("aetheris_cape"),
                v -> c.setEnabled("aetheris_cape", v)));
        y += rowGap;

        // 2. Cape Style dropdown
        addDrawableChild(new AetherisDropdown(ctrlX + 10, y, ctrlW - 20, 18, "Cape Style",
                AetherisTheme.PRESETS,
                () -> c.capeStyle,
                v -> {
                    c.capeStyle = v;
                    c.save();
                }));
        y += rowGap + 2;

        // 3. UI Theme Palette dropdown
        addDrawableChild(new AetherisDropdown(ctrlX + 10, y, ctrlW - 20, 18, "UI Theme",
                AetherisTheme.PRESETS,
                () -> c.themePreset,
                v -> {
                    c.themePreset = v;
                    AetherisTheme.applyPreset(v);
                    c.save();
                }));
        y += rowGap + 2;

        // 4. Watermark badge toggle
        addDrawableChild(new AetherisToggle(ctrlX + ctrlW - 40, y, 30, 14, "HUD Watermark",
                () -> c.isEnabled("hud_badge"),
                v -> c.setEnabled("hud_badge", v)));
        y += rowGap;

        // 5. Custom Crosshair toggle
        addDrawableChild(new AetherisToggle(ctrlX + ctrlW - 40, y, 30, 14, "Custom Crosshair",
                () -> c.isEnabled("custom_crosshair"),
                v -> c.setEnabled("custom_crosshair", v)));
        y += rowGap;

        // 6. Crosshair size & gap sliders
        int halfW = (ctrlW - 26) / 2;
        addDrawableChild(new AetherisSlider(ctrlX + 10, y, halfW, 20, "Size",
                2.0, 12.0, 1.0,
                () -> c.crosshairSize,
                v -> { c.crosshairSize = (float) v; c.save(); },
                v -> Math.round(v) + "px"));

        addDrawableChild(new AetherisSlider(ctrlX + 16 + halfW, y, halfW, 20, "Gap",
                0.0, 8.0, 1.0,
                () -> c.crosshairGap,
                v -> { c.crosshairGap = (float) v; c.save(); },
                v -> Math.round(v) + "px"));

        // Bottom Back button (clean text, zero overlapping glyph)
        addDrawableChild(new AetherisButton(
                (this.width - 120) / 2, panelY + panelH - 28, 120, 20,
                "Back", AetherisButton.Icon.NONE, AetherisButton.Style.PRIMARY,
                this::close
        ));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        boolean inWorld = (this.client != null && this.client.world != null);
        AetherisRender.drawAmbientBackdrop(ctx, this.width, this.height, inWorld);
    }

    @Override
    protected void applyBlur(float delta) {
        // Keep custom cards and text crisp (no vanilla post-process blur)
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        AetherisRender.beginFrame();
        fadeAnim = AetherisRender.smooth(fadeAnim, 1.0f, 22.0f, 0.005f);
        float alpha = AetherisRender.easeOutCubic(fadeAnim);

        // Step 1: Background FIRST
        this.renderBackground(ctx, mouseX, mouseY, delta);

        // Step 2: Main Obsidian glass panel + header
        AetherisCard.draw(ctx, panelX, panelY, panelW, panelH, 10f, false, true, AetherisTheme.glassPanel(), alpha);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                "§d§lCOSMETICS §8• §fAetheris v5.1.1",
                this.width / 2, panelY + 11, AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                "By " + SodiumClientMod.CONFIG.creditName,
                this.width / 2, panelY + 22, AetherisTheme.withAlpha(AetherisTheme.TEXT_MUTED, alpha));

        ClientConfig c = SodiumClientMod.CONFIG;

        // Step 3: Live Cape & Crosshair Preview card (wide screens)
        if (wide) {
            AetherisCard.draw(ctx, previewX, previewY, previewW, previewH, 8f, false, true, AetherisTheme.glassCard(), alpha);
            ctx.drawCenteredTextWithShadow(this.textRenderer, "Live Preview",
                    previewX + previewW / 2, previewY + 8, AetherisTheme.withAlpha(AetherisTheme.TEXT_MUTED, alpha));

            // Procedural Cape preview matching active capeStyle
            int[] acc = AetherisCapeManager.getStyleAccents(c.capeStyle);
            float capeW = Math.min(62f, previewW * 0.44f);
            float capeH = capeW * 1.5f;
            float capeX = previewX + (previewW - capeW) * 0.5f;
            float capeY = previewY + 24f;
            boolean capeOn = c.isEnabled("aetheris_cape");

            AetherisRender.flush(ctx);
            AetherisRender.fillRoundShadow(ctx, capeX, capeY, capeW, capeH, 4f, 6f,
                    AetherisTheme.withAlpha(capeOn ? acc[0] : AetherisTheme.SHADOW_COLOR, capeOn ? 0.30f : 0.35f));
            AetherisRender.fillRoundGradient(ctx, capeX, capeY, capeW, capeH, 3f,
                    AetherisTheme.withAlpha(0xFF090E1B, capeOn ? 1f : 0.4f),
                    AetherisTheme.withAlpha(0xFF090E1B, capeOn ? 1f : 0.4f),
                    AetherisTheme.withAlpha(0xFF141028, capeOn ? 1f : 0.4f),
                    AetherisTheme.withAlpha(0xFF141028, capeOn ? 1f : 0.4f));
            AetherisRender.drawRoundGradientBorder(ctx, capeX, capeY, capeW, capeH, 3f, 1.8f,
                    AetherisTheme.withAlpha(acc[0], capeOn ? 1f : 0.35f),
                    AetherisTheme.withAlpha(acc[1], capeOn ? 1f : 0.35f),
                    AetherisTheme.withAlpha(acc[1], capeOn ? 1f : 0.35f),
                    AetherisTheme.withAlpha(acc[0], capeOn ? 1f : 0.35f));
            AetherisRender.drawAetherisCrystal(ctx, capeX + capeW * 0.5f, capeY + capeH * 0.5f,
                    capeW * 0.24f, Util.getMeasuringTimeMs());

            ctx.drawCenteredTextWithShadow(this.textRenderer,
                    capeOn ? ("Cape: " + c.capeStyle) : "Cape: OFF",
                    previewX + previewW / 2, Math.round(capeY + capeH + 8f),
                    AetherisTheme.withAlpha(capeOn ? acc[0] : AetherisTheme.TEXT_DIM, alpha));

            // Mini Crosshair preview below cape if space permits
            float chY = capeY + capeH + 30f;
            if (chY + 14f < previewY + previewH) {
                AetherisRender.flush(ctx);
                HudOverlay.renderCustomCrosshair(ctx, (previewX + previewW / 2) * 2, Math.round(chY * 2));
            }
        }

        // Step 4: Controls Card & row labels
        AetherisCard.draw(ctx, ctrlX, ctrlY, ctrlW, ctrlH, 8f, false, false, AetherisTheme.glassCard(), alpha);
        int y = ctrlY + 12;
        int rowGap = Math.max(20, Math.min(24, (ctrlH - 18) / 7));

        int maxLblW = Math.max(40, ctrlW - 58);
        ctx.drawTextWithShadow(this.textRenderer, this.textRenderer.trimToWidth("Aetheris Cape (3rd Person)", maxLblW), ctrlX + 10, y + 3,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
        y += rowGap;
        // Skip Cape Style dropdown row
        y += rowGap + 2;
        // Skip UI Theme dropdown row
        y += rowGap + 2;
        ctx.drawTextWithShadow(this.textRenderer, this.textRenderer.trimToWidth("HUD Watermark Badge", maxLblW), ctrlX + 10, y + 3,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
        y += rowGap;
        ctx.drawTextWithShadow(this.textRenderer, this.textRenderer.trimToWidth("Custom Vector Crosshair", maxLblW), ctrlX + 10, y + 3,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));

        AetherisRender.flush(ctx);

        // Step 5: Render widgets LAST (no super.render() triggering applyBlur)
        for (Element el : this.children()) {
            if (el instanceof ClickableWidget cw) {
                cw.render(ctx, mouseX, mouseY, delta);
            }
        }
    }

    @Override
    public void close() {
        SodiumClientMod.CONFIG.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
