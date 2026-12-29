package com.example.sodiumclient.ui.widget;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;

/**
 * Smooth vector drag slider with gradient fill track, glowing thumb, and live formatted value.
 */
public class AetherisSlider extends ClickableWidget {
    private final double min;
    private final double max;
    private final double step;
    private final DoubleSupplier getter;
    private final DoubleConsumer setter;
    private final DoubleFunction<String> formatter;

    private boolean dragging = false;
    private float hoverAnim = 0f;
    private float alphaFactor = 1f;

    public AetherisSlider(int x, int y, int width, int height, String label,
                          double min, double max, double step,
                          DoubleSupplier getter, DoubleConsumer setter,
                          DoubleFunction<String> formatter) {
        super(x, y, width, height, Text.literal(label));
        this.min = min;
        this.max = max;
        this.step = step;
        this.getter = getter;
        this.setter = setter;
        this.formatter = formatter;
    }

    public void setAlphaFactor(float alphaFactor) {
        this.alphaFactor = AetherisRender.clamp(alphaFactor, 0f, 1f);
    }

    private void updateFromMouse(double mouseX) {
        double pad = 5.0;
        double trackW = Math.max(1.0, this.getWidth() - pad * 2.0);
        double pct = AetherisRender.clamp((float) ((mouseX - (this.getX() + pad)) / trackW), 0f, 1f);
        double raw = min + (max - min) * pct;
        if (step > 0.0) {
            raw = Math.round(raw / step) * step;
        }
        double clamped = Math.max(min, Math.min(max, raw));
        setter.accept(clamped);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (!this.active || !this.visible) return;
        this.dragging = true;
        updateFromMouse(mouseX);
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (this.dragging && this.active && this.visible) {
            updateFromMouse(mouseX);
        }
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        this.dragging = false;
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hoverAnim = AetherisRender.smooth(hoverAnim, (this.isHovered() || this.dragging) ? 1f : 0f, 24.0f, 0.005f);

        float x = this.getX();
        float y = this.getY();
        float w = this.getWidth();
        float h = this.getHeight();
        float pad = 5f;

        double val = Math.max(min, Math.min(max, getter.getAsDouble()));
        float pct = (float) ((val - min) / Math.max(0.0001, max - min));

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        String labelText = this.getMessage().getString();
        String valText = formatter.apply(val);

        // Label top-left, value top-right (if tall enough), otherwise compact centered
        if (h >= 18f) {
            ctx.drawTextWithShadow(tr, labelText, Math.round(x), Math.round(y),
                    AetherisTheme.withAlpha(AetherisTheme.TEXT_MUTED, alphaFactor));
            int vw = tr.getWidth(valText);
            ctx.drawTextWithShadow(tr, valText, Math.round(x + w - vw), Math.round(y),
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alphaFactor));
        }

        AetherisRender.flush(ctx);

        float trackH = 4.5f;
        float trackY = (h >= 18f) ? y + h - 6f : y + (h - trackH) * 0.5f;
        float trackX = x + pad;
        float trackW = Math.max(10f, w - pad * 2f);
        float fillW = Math.max(trackH, trackW * pct);

        // Track background
        AetherisRender.fillRoundRect(ctx, trackX, trackY, trackW, trackH, trackH * 0.5f,
                AetherisTheme.withAlpha(AetherisTheme.OFF_TRACK, alphaFactor));

        // Active gradient fill
        if (pct > 0.005f) {
            AetherisRender.fillRoundGradient(ctx, trackX, trackY, Math.min(trackW, fillW), trackH, trackH * 0.5f,
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alphaFactor),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), alphaFactor),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), alphaFactor),
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alphaFactor));
        }

        // Glowing circular thumb
        float kx = trackX + trackW * pct;
        float ky = trackY + trackH * 0.5f;
        float kr = 4.2f + hoverAnim * 1.1f;

        if (hoverAnim > 0.05f) {
            AetherisRender.fillCircle(ctx, kx, ky, kr + 2.5f, 16,
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), 0.25f * hoverAnim * alphaFactor));
        }
        AetherisRender.fillCircle(ctx, kx, ky, kr, 18,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alphaFactor));
        AetherisRender.fillCircle(ctx, kx, ky, kr * 0.45f, 12,
                AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alphaFactor));
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }
}
