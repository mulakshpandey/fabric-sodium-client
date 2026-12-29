package com.example.sodiumclient.ui.widget;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Smooth sliding pill toggle switch wired directly to a boolean config supplier and setter.
 */
public class AetherisToggle extends ClickableWidget {
    private final BooleanSupplier getter;
    private final Consumer<Boolean> setter;
    private float slideAnim;
    private float hoverAnim = 0f;
    private float alphaFactor = 1f;

    public AetherisToggle(int x, int y, int width, int height, String name,
                          BooleanSupplier getter, Consumer<Boolean> setter) {
        super(x, y, width, height, Text.literal(name));
        this.getter = getter;
        this.setter = setter;
        this.slideAnim = getter.getAsBoolean() ? 1f : 0f;
    }

    public void setAlphaFactor(float alphaFactor) {
        this.alphaFactor = AetherisRender.clamp(alphaFactor, 0f, 1f);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (!this.active || !this.visible) return;
        boolean next = !getter.getAsBoolean();
        setter.accept(next);
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        boolean on = getter.getAsBoolean();
        slideAnim = AetherisRender.smooth(slideAnim, on ? 1f : 0f, 24.0f, 0.005f);
        hoverAnim = AetherisRender.smooth(hoverAnim, this.isHovered() ? 1f : 0f, 24.0f, 0.005f);

        float x = this.getX();
        float y = this.getY();
        float w = this.getWidth();
        float h = this.getHeight();
        float r = h * 0.5f;

        AetherisRender.flush(ctx);

        int offTrack = AetherisTheme.OFF_TRACK;
        int onLeft = AetherisTheme.accentPrimary();
        int onRight = AetherisTheme.accentSecondary();

        if (slideAnim < 0.02f) {
            AetherisRender.fillRoundRect(ctx, x, y, w, h, r, AetherisTheme.withAlpha(offTrack, alphaFactor));
        } else {
            AetherisRender.fillRoundGradient(ctx, x, y, w, h, r,
                    AetherisTheme.withAlpha(AetherisRender.lerpColor(offTrack, onLeft, slideAnim), alphaFactor),
                    AetherisTheme.withAlpha(AetherisRender.lerpColor(offTrack, onRight, slideAnim), alphaFactor),
                    AetherisTheme.withAlpha(AetherisRender.lerpColor(offTrack, onRight, slideAnim), alphaFactor),
                    AetherisTheme.withAlpha(AetherisRender.lerpColor(offTrack, onLeft, slideAnim), alphaFactor));
        }

        // Border highlight on hover or enabled
        int border = on
                ? AetherisTheme.withAlpha(onLeft, (0.7f + hoverAnim * 0.3f) * alphaFactor)
                : AetherisTheme.withAlpha(AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, onLeft, hoverAnim * 0.55f), alphaFactor);
        AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.1f, border);

        // Sliding circular knob
        float knobR = Math.max(3f, h * 0.36f + hoverAnim * 0.4f);
        float minKx = x + h * 0.5f;
        float maxKx = x + w - h * 0.5f;
        float kx = minKx + (maxKx - minKx) * slideAnim;
        float ky = y + h * 0.5f;

        AetherisRender.fillCircle(ctx, kx, ky + 0.6f, knobR + 1.0f, 16,
                AetherisTheme.withAlpha(0x44000000, alphaFactor));
        AetherisRender.fillCircle(ctx, kx, ky, knobR, 18,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alphaFactor));
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }
}
