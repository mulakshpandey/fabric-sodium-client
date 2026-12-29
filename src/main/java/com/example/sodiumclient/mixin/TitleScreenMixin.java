package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.gui.ClientScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void sodiumclient$addCustomMenuButton(CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customTitleScreen) {
            return;
        }
        addDrawableChild(ButtonWidget.builder(
                Text.literal("§b§lAetheris Client"),
                btn -> {
                    if (this.client != null) {
                        this.client.setScreen(new ClientScreen());
                    }
                }
        ).dimensions(this.width / 2 - 100, this.height / 4 + 132, 200, 20).build());
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void sodiumclient$renderCustomBranding(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customTitleScreen) {
            return;
        }
        // Subtle top branding banner
        context.fill(0, 0, this.width, 22, 0xCC0D1117);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("§b§lAetheris Client v3.0 §8| §fFabric 1.21.1"),
                this.width / 2,
                7,
                0xFFFFFF
        );

        // Credit badge in bottom-left
        String credit = "§7Created by §b" + SodiumClientMod.CONFIG.creditName;
        int w = this.textRenderer.getWidth(credit);
        context.fill(4, this.height - 20, w + 12, this.height - 4, 0xAA0D1117);
        context.drawTextWithShadow(this.textRenderer, Text.literal(credit), 8, this.height - 16, 0xFFFFFF);
    }
}
