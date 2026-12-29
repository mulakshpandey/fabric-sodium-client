package com.example.sodiumclient.mixin;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisScreenUtil;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restyles vanilla SliderWidget (Video, Sound, Controls, Mouse, FOV sliders)
 * into sleek rounded obsidian vector sliders with cyan-to-violet gradient fill.
 */
@Mixin(SliderWidget.class)
public abstract class SliderWidgetMixin extends ClickableWidget {
    @Shadow protected double value;
    @Unique
    private float aetheris$hover = 0f;

    protected SliderWidgetMixin(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderObsidianSlider(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!AetherisScreenUtil.shouldThemeCurrentWidgets()) {
            return;
        }
        ci.cancel();

        AetherisRender.beginFrame();
        float target = (this.active && this.isSelected()) ? 1f : 0f;
        aetheris$hover = AetherisRender.lerp(aetheris$hover, target, 14f);

        float x = this.getX();
        float y = this.getY();
        float w = this.getWidth();
        float h = this.getHeight();
        float r = Math.min(6f, h * 0.42f);
        float a = this.alpha;
        float pct = AetherisRender.clamp((float) this.value, 0f, 1f);

        AetherisRender.flush(ctx);
        AetherisRender.fillRoundRect(ctx, x, y, w, h, r, AetherisTheme.withAlpha(AetherisTheme.GLASS_INPUT, a));

        float fillW = Math.max(r * 2f, w * pct);
        if (pct > 0.01f) {
            AetherisRender.fillRoundGradient(ctx, x, y, Math.min(w, fillW), h, r,
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), (0.20f + aetheris$hover * 0.14f) * a),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), (0.24f + aetheris$hover * 0.14f) * a),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), (0.24f + aetheris$hover * 0.14f) * a),
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), (0.20f + aetheris$hover * 0.14f) * a));
        }

        int borderCol = this.active && aetheris$hover > 0.05f
                ? AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, AetherisTheme.accentPrimary(), aetheris$hover)
                : AetherisTheme.INNER_BORDER;
        AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.2f, AetherisTheme.withAlpha(borderCol, a));

        // Sleek handle pill
        float hx = x + 3f + (w - 12f) * pct;
        AetherisRender.fillRoundRect(ctx, hx, y + 2f, 6f, h - 4f, 3f,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, a));

        int textCol = this.active ? AetherisTheme.TEXT_PRIMARY : AetherisTheme.TEXT_DIM;
        int finalColor = (MathHelper.ceil(a * 255f) << 24) | (textCol & 0x00FFFFFF);
        this.drawScrollableText(ctx, MinecraftClient.getInstance().textRenderer, 2, finalColor);
    }
}
