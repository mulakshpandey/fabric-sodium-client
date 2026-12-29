package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import com.example.sodiumclient.ui.widget.AetherisCard;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restyles the Connecting / Loading World screen with a rotating cyan/violet vector ring,
 * pulsing dots, and server address card over a translucent obsidian backdrop.
 */
@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin extends Screen {
    @Shadow private Text status;

    protected ConnectScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderConnectScreen(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.themeGlobalMenus) {
            return;
        }
        ci.cancel();

        AetherisRender.beginFrame();
        AetherisRender.drawAmbientBackdrop(ctx, this.width, this.height, false);

        int cardW = Math.max(220, Math.min(310, this.width - 28));
        int cardH = 128;
        int cardX = (this.width - cardW) / 2;
        int cardY = Math.max(18, (this.height - cardH) / 2 - 14);

        AetherisCard.draw(ctx, cardX, cardY, cardW, cardH, 10f, false, true);

        long now = Util.getMeasuringTimeMs();
        float cx = this.width * 0.5f;
        float ringY = cardY + 34f;
        float rot = (float) ((now * 0.0042) % (Math.PI * 2.0));

        // Base ring + animated rotating cyan-violet loading arc
        AetherisRender.flush(ctx);
        AetherisRender.drawRingArc(ctx, cx, ringY, 16f, 3.2f, 0f, (float) (Math.PI * 2.0), 32,
                AetherisTheme.OFF_TRACK, AetherisTheme.OFF_TRACK);
        AetherisRender.drawRingArc(ctx, cx, ringY, 16f, 3.4f, rot, (float) (Math.PI * 1.25), 28,
                AetherisTheme.accentPrimary(), AetherisTheme.accentSecondary());
        AetherisRender.fillCircle(ctx, cx, ringY, 4.5f, 16,
                AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), 0.4f + 0.3f * (float) Math.sin(now * 0.006)));

        // Status text + pulsing dots
        int dotCount = (int) ((now / 380L) % 4L);
        String dots = ".".repeat(dotCount);
        String statusMsg = (this.status != null ? this.status.getString() : "Connecting") + dots;
        ctx.drawCenteredTextWithShadow(this.textRenderer, statusMsg, Math.round(cx), cardY + 64, AetherisTheme.TEXT_PRIMARY);

        // Server address nested pill card
        String addr = SodiumClientMod.getDisplayServerAddress(this.client);
        int pillW = Math.min(cardW - 28, Math.max(120, this.textRenderer.getWidth(addr) + 22));
        float px = cx - pillW * 0.5f;
        float py = cardY + 84f;
        AetherisRender.flush(ctx);
        AetherisRender.fillRoundRect(ctx, px, py, pillW, 20f, 6f, AetherisTheme.GLASS_INPUT);
        AetherisRender.drawRoundBorder(ctx, px, py, pillW, 20f, 6f, 1.0f, AetherisTheme.INNER_BORDER);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.textRenderer.trimToWidth(addr, pillW - 10),
                Math.round(cx), Math.round(py + 6f), AetherisTheme.accentPrimary());

        // Render vanilla Cancel button (automatically restyled by PressableWidgetMixin)
        for (Drawable d : ((ScreenAccessor) this).aetheris$getDrawables()) {
            d.render(ctx, mouseX, mouseY, delta);
        }
    }
}
