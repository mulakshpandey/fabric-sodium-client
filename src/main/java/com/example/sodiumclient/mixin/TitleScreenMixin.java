package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.gui.AetherisClickGui;
import com.example.sodiumclient.gui.CosmeticsScreen;
import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import com.example.sodiumclient.ui.widget.AetherisButton;
import com.example.sodiumclient.ui.widget.AetherisCard;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    @Unique
    private float aetheris$fade = 0f;
    @Unique
    private int aetheris$cardX, aetheris$cardY, aetheris$cardW, aetheris$cardH;
    @Unique
    private final List<AetherisButton> aetheris$buttons = new ArrayList<>();

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void aetheris$replaceTitleLayout(CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customTitleScreen) {
            return;
        }
        // Fully clear vanilla buttons so zero overlap occurs on PC or Zalith/mobile
        this.clearChildren();
        aetheris$buttons.clear();
        aetheris$fade = 0f;
        AetherisRender.resetFrameTimer();

        boolean compact = this.height < 260;
        int pad = 12;
        int gap = compact ? 6 : 5;
        int btnH = Math.max(17, Math.min(21, (this.height - 108) / (compact ? 5 : 8)));
        int headerH = compact ? 28 : 42;

        if (compact) {
            // Strictly disjoint 2-column layout (colW + 6px horizontal gap)
            aetheris$cardW = Math.max(240, Math.min(344, this.width - 24));
            int colW = (aetheris$cardW - pad * 2 - gap) / 2;
            int rows = 4; // 3 rows of 2 buttons + full-width Quit
            aetheris$cardH = headerH + rows * btnH + (rows - 1) * gap + pad;
            aetheris$cardX = (this.width - aetheris$cardW) / 2;
            aetheris$cardY = Math.max(28, (this.height - aetheris$cardH) / 2);

            int lx = aetheris$cardX + pad;
            int rx = lx + colW + gap;
            int y = aetheris$cardY + headerH;

            // Row 0
            addTitleBtn(lx, y, colW, btnH, "Singleplayer", AetherisButton.Icon.PLAY, AetherisButton.Style.PRIMARY,
                    () -> { if (this.client != null) this.client.setScreen(new SelectWorldScreen(this)); });
            addTitleBtn(rx, y, colW, btnH, "Multiplayer", AetherisButton.Icon.GLOBE, AetherisButton.Style.SECONDARY,
                    () -> { if (this.client != null) this.client.setScreen(new MultiplayerScreen(this)); });
            y += btnH + gap;

            // Row 1 (Row 2 visually): Left = Aetheris Modules, Right = Cosmetics (strictly separate screen!)
            addTitleBtn(lx, y, colW, btnH, "Aetheris Modules", AetherisButton.Icon.MODULES, AetherisButton.Style.PRIMARY,
                    () -> { if (this.client != null) this.client.setScreen(new AetherisClickGui(this)); });
            addTitleBtn(rx, y, colW, btnH, "Cosmetics", AetherisButton.Icon.COSMETICS, AetherisButton.Style.SECONDARY,
                    () -> { if (this.client != null) this.client.setScreen(new CosmeticsScreen(this)); });
            y += btnH + gap;

            // Row 2
            addTitleBtn(lx, y, colW, btnH, "Mods", AetherisButton.Icon.MODS, AetherisButton.Style.SECONDARY,
                    () -> SodiumClientMod.openModsScreen(this));
            addTitleBtn(rx, y, colW, btnH, "Options", AetherisButton.Icon.GEAR, AetherisButton.Style.SECONDARY,
                    () -> { if (this.client != null && this.client.options != null) this.client.setScreen(new OptionsScreen(this, this.client.options)); });
            y += btnH + gap;

            // Row 3
            addTitleBtn(lx, y, aetheris$cardW - pad * 2, btnH, "Quit", AetherisButton.Icon.QUIT, AetherisButton.Style.DANGER,
                    () -> { if (this.client != null) this.client.scheduleStop(); });
        } else {
            // Normal 1-column layout
            aetheris$cardW = Math.max(206, Math.min(268, this.width - 32));
            int bw = aetheris$cardW - pad * 2;
            int rows = 7;
            aetheris$cardH = headerH + rows * btnH + (rows - 1) * gap + pad + 2;
            aetheris$cardX = (this.width - aetheris$cardW) / 2;
            aetheris$cardY = Math.max(30, (this.height - aetheris$cardH) / 2 + 4);

            int bx = aetheris$cardX + pad;
            int y = aetheris$cardY + headerH;

            addTitleBtn(bx, y, bw, btnH, "Singleplayer", AetherisButton.Icon.PLAY, AetherisButton.Style.PRIMARY,
                    () -> { if (this.client != null) this.client.setScreen(new SelectWorldScreen(this)); });
            y += btnH + gap;
            addTitleBtn(bx, y, bw, btnH, "Multiplayer", AetherisButton.Icon.GLOBE, AetherisButton.Style.SECONDARY,
                    () -> { if (this.client != null) this.client.setScreen(new MultiplayerScreen(this)); });
            y += btnH + gap;
            addTitleBtn(bx, y, bw, btnH, "Aetheris Modules", AetherisButton.Icon.MODULES, AetherisButton.Style.PRIMARY,
                    () -> { if (this.client != null) this.client.setScreen(new AetherisClickGui(this)); });
            y += btnH + gap;
            addTitleBtn(bx, y, bw, btnH, "Cosmetics", AetherisButton.Icon.COSMETICS, AetherisButton.Style.SECONDARY,
                    () -> { if (this.client != null) this.client.setScreen(new CosmeticsScreen(this)); });
            y += btnH + gap;
            addTitleBtn(bx, y, bw, btnH, "Mods", AetherisButton.Icon.MODS, AetherisButton.Style.SECONDARY,
                    () -> SodiumClientMod.openModsScreen(this));
            y += btnH + gap;
            addTitleBtn(bx, y, bw, btnH, "Options", AetherisButton.Icon.GEAR, AetherisButton.Style.SECONDARY,
                    () -> { if (this.client != null && this.client.options != null) this.client.setScreen(new OptionsScreen(this, this.client.options)); });
            y += btnH + gap;
            addTitleBtn(bx, y, bw, btnH, "Quit", AetherisButton.Icon.QUIT, AetherisButton.Style.DANGER,
                    () -> { if (this.client != null) this.client.scheduleStop(); });
        }
    }

    @Unique
    private void addTitleBtn(int x, int y, int w, int h, String label, AetherisButton.Icon icon,
                             AetherisButton.Style style, Runnable action) {
        AetherisButton btn = new AetherisButton(x, y, w, h, label, icon, style, action).radius(6f);
        aetheris$buttons.add(btn);
        addDrawableChild(btn);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!SodiumClientMod.CONFIG.customTitleScreen) {
            super.renderBackground(ctx, mouseX, mouseY, delta);
            return;
        }
        try {
            this.renderPanoramaBackground(ctx, delta);
        } catch (Throwable ignored) {
            // Safe fallback if panorama isn't initialized yet
        }
        AetherisRender.flush(ctx);
        AetherisRender.drawAmbientBackdrop(ctx, this.width, this.height, true);
    }

    @Override
    protected void applyBlur(float delta) {
        if (!SodiumClientMod.CONFIG.customTitleScreen) {
            super.applyBlur(delta);
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderObsidianTitleScreen(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customTitleScreen) {
            return;
        }
        ci.cancel();

        AetherisRender.beginFrame();
        aetheris$fade = AetherisRender.lerp(aetheris$fade, 1.0f, 10f);
        float alpha = AetherisRender.easeOutCubic(aetheris$fade);

        // Background FIRST
        this.renderBackground(ctx, mouseX, mouseY, delta);

        // Top-left & Top-right safe pill badges (far from bottom-left launcher text)
        String leftBadge = "Aetheris Client v5.1.1 • 1.21.1";
        String rightBadge = SodiumClientMod.getDisplayPlayerName(this.client) + " • By " + SodiumClientMod.CONFIG.creditName;
        int leftW = AetherisCard.measurePillWidth(this.textRenderer, leftBadge, true);
        int rightW = AetherisCard.measurePillWidth(this.textRenderer, rightBadge, false);
        if (leftW + rightW + 24 > this.width) {
            leftBadge = "Aetheris v5.1.1";
            rightBadge = "By " + SodiumClientMod.CONFIG.creditName;
            leftW = AetherisCard.measurePillWidth(this.textRenderer, leftBadge, true);
            rightW = AetherisCard.measurePillWidth(this.textRenderer, rightBadge, false);
        }
        AetherisCard.drawPill(ctx, this.textRenderer, 8f, 7f, leftBadge, true, alpha);
        AetherisCard.drawPill(ctx, this.textRenderer, this.width - rightW - 8f, 7f, rightBadge, false, alpha);

        // Centered Obsidian Glass Card
        AetherisCard.draw(ctx, aetheris$cardX, aetheris$cardY, aetheris$cardW, aetheris$cardH,
                11f, false, true, AetherisTheme.glassPanel(), alpha);

        // Card Header with crisp mini crystal emblem
        boolean compact = this.height < 260;
        if (!compact) {
            AetherisRender.drawAetherisCrystal(ctx, this.width * 0.5f, aetheris$cardY + 18f, 9f, Util.getMeasuringTimeMs());
            ctx.drawCenteredTextWithShadow(this.textRenderer,
                    "§b§lAETHERIS §fCLIENT", this.width / 2, aetheris$cardY + 30,
                    AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
        } else {
            ctx.drawCenteredTextWithShadow(this.textRenderer,
                    "§b§lAETHERIS §fCLIENT v5.1.1", this.width / 2, aetheris$cardY + 11,
                    AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
        }

        for (AetherisButton b : aetheris$buttons) {
            b.setAlphaFactor(alpha);
        }
        for (Drawable d : ((ScreenAccessor) this).aetheris$getDrawables()) {
            d.render(ctx, mouseX, mouseY, delta);
        }
    }
}
