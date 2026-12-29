package com.example.sodiumclient.mixin;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisScreenUtil;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restyles vanilla ButtonWidget / CyclingButtonWidget / ModMenu buttons globally
 * on themed screens into sleek rounded Aetheris Obsidian vector buttons.
 */
@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin extends ClickableWidget {
    @Unique
    private float aetheris$hover = 0f;

    protected PressableWidgetMixin(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
    }

    @Shadow
    protected abstract void drawMessage(DrawContext context, TextRenderer textRenderer, int color);

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderObsidianButton(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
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

        AetherisRender.flush(ctx);
        int bgBase = this.active ? AetherisTheme.GLASS_BUTTON : AetherisTheme.withAlpha(0xFF0A0F1A, 0.55f);
        int bg = this.active
                ? AetherisRender.lerpColor(bgBase, AetherisTheme.GLASS_BUTTON_HOV, aetheris$hover)
                : bgBase;
        AetherisRender.fillRoundRect(ctx, x, y, w, h, r, AetherisTheme.withAlpha(bg, a));

        if (this.active && aetheris$hover > 0.05f) {
            int c1 = AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, AetherisTheme.accentPrimary(), aetheris$hover);
            int c2 = AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, AetherisTheme.accentSecondary(), aetheris$hover);
            AetherisRender.drawRoundGradientBorder(ctx, x, y, w, h, r, 1.3f,
                    AetherisTheme.withAlpha(c1, a), AetherisTheme.withAlpha(c2, a),
                    AetherisTheme.withAlpha(c2, a), AetherisTheme.withAlpha(c1, a));
        } else {
            AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.1f,
                    AetherisTheme.withAlpha(this.active ? AetherisTheme.INNER_BORDER : AetherisTheme.INNER_BORDER_SOFT, a));
        }

        int baseText = this.active ? AetherisTheme.TEXT_PRIMARY : AetherisTheme.TEXT_DIM;
        int alphaByte = MathHelper.ceil(a * 255.0f);
        int finalColor = (alphaByte << 24) | (baseText & 0x00FFFFFF);
        this.drawMessage(ctx, MinecraftClient.getInstance().textRenderer, finalColor);
    }
}
