package com.example.sodiumclient.mixin;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.gui.AetherisClickGui;
import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import com.example.sodiumclient.ui.widget.AetherisButton;
import com.example.sodiumclient.ui.widget.AetherisCard;
import com.example.sodiumclient.ui.widget.AetherisToggle;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.option.VideoOptionsScreen;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Custom frosted obsidian Pause Menu (GameMenuScreen):
 * Centered Pause panel + Left Live Quick Stats card + Right working Quick Toggles card.
 * Keeps live world softly visible behind #060913 @ 55% backdrop dim.
 */
@Mixin(GameMenuScreen.class)
public abstract class GameMenuScreenMixin extends Screen {
    @Shadow protected abstract void disconnect();

    @Unique
    private float aetheris$fade = 0f;
    @Unique
    private boolean aetheris$wide = true;
    @Unique
    private int aetheris$cx, aetheris$cy, aetheris$cw, aetheris$ch;
    @Unique
    private int aetheris$lx, aetheris$ly, aetheris$lw, aetheris$lh;
    @Unique
    private int aetheris$rx, aetheris$ry, aetheris$rw, aetheris$rh;

    protected GameMenuScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void aetheris$buildPauseMenu(CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customPauseMenu) {
            return;
        }
        this.clearChildren();
        aetheris$fade = 0f;
        AetherisRender.resetFrameTimer();

        aetheris$wide = this.width >= 490;

        int pad = 10;
        int btnH = Math.max(18, Math.min(20, (this.height - 96) / 7));
        int gap = 4;

        aetheris$cw = aetheris$wide ? 204 : Math.max(196, Math.min(240, this.width - 24));
        aetheris$ch = 28 + 6 * btnH + 5 * gap + 18 + pad;
        aetheris$cx = (this.width - aetheris$cw) / 2;
        aetheris$cy = Math.max(14, (this.height - aetheris$ch) / 2);

        if (aetheris$wide) {
            aetheris$lw = 132;
            aetheris$lh = 114;
            aetheris$lx = Math.max(10, aetheris$cx - aetheris$lw - 12);
            aetheris$ly = aetheris$cy + (aetheris$ch - aetheris$lh) / 2;

            aetheris$rw = 136;
            aetheris$rh = 128;
            aetheris$rx = Math.min(this.width - aetheris$rw - 10, aetheris$cx + aetheris$cw + 12);
            aetheris$ry = aetheris$cy + (aetheris$ch - aetheris$rh) / 2;
        } else {
            aetheris$lw = Math.min(aetheris$cw, this.width - 24);
            aetheris$lh = 24;
            aetheris$lx = aetheris$cx;
            aetheris$ly = 8;
            aetheris$cy = Math.max(38, (this.height - aetheris$ch) / 2 + 8);
            aetheris$rw = 0;
            aetheris$rh = 0;
        }

        int bx = aetheris$cx + pad;
        int bw = aetheris$cw - pad * 2;
        int y = aetheris$cy + 26;

        addDrawableChild(new AetherisButton(bx, y, bw, btnH, "Back to Game", AetherisButton.Icon.PLAY, AetherisButton.Style.PRIMARY, () -> {
            if (this.client != null) {
                this.client.setScreen(null);
                this.client.mouse.lockCursor();
            }
        }));
        y += btnH + gap;

        addDrawableChild(new AetherisButton(bx, y, bw, btnH, "Aetheris ClickGUI", AetherisButton.Icon.MODULES, AetherisButton.Style.PRIMARY, () -> {
            if (this.client != null) this.client.setScreen(new AetherisClickGui(this));
        }));
        y += btnH + gap;

        addDrawableChild(new AetherisButton(bx, y, bw, btnH, "Server List", AetherisButton.Icon.GLOBE, AetherisButton.Style.SECONDARY, () -> {
            if (this.client != null) this.client.setScreen(new MultiplayerScreen(this));
        }));
        y += btnH + gap;

        addDrawableChild(new AetherisButton(bx, y, bw, btnH, "Options", AetherisButton.Icon.GEAR, AetherisButton.Style.SECONDARY, () -> {
            if (this.client != null && this.client.options != null) {
                this.client.setScreen(new OptionsScreen(this, this.client.options));
            }
        }));
        y += btnH + gap;

        addDrawableChild(new AetherisButton(bx, y, bw, btnH, "Video Settings", AetherisButton.Icon.VIDEO, AetherisButton.Style.SECONDARY, () -> {
            if (this.client != null && this.client.options != null) {
                this.client.setScreen(new VideoOptionsScreen(this, this.client, this.client.options));
            }
        }));
        y += btnH + gap;

        String quitLabel = (this.client != null && this.client.isInSingleplayer()) ? "Save & Quit" : "Disconnect";
        addDrawableChild(new AetherisButton(bx, y, bw, btnH, quitLabel, AetherisButton.Icon.QUIT, AetherisButton.Style.DANGER, this::disconnect));

        // Right floating Quick Toggles card (wide layouts)
        if (aetheris$wide) {
            int tx = aetheris$rx + aetheris$rw - 36;
            int ty = aetheris$ry + 28;
            addQuickToggle(tx, ty, "Fullbright", "fullbright", () -> SodiumClientMod.lightmapDirtyFlag = true);
            addQuickToggle(tx, ty + 19, "Motion Blur", "motion_blur", com.example.sodiumclient.render.MotionBlurRenderer::resetErrorPause);
            addQuickToggle(tx, ty + 38, "Toggle Sprint", "toggle_sprint", null);
            addQuickToggle(tx, ty + 57, "Zoom", "zoom", null);
            addQuickToggle(tx, ty + 76, "Keystrokes", "hud_keystrokes", null);
        }
    }

    @Unique
    private void addQuickToggle(int x, int y, String label, String key, Runnable after) {
        addDrawableChild(new AetherisToggle(x, y, 28, 13, label,
                () -> SodiumClientMod.CONFIG.isEnabled(key),
                v -> {
                    SodiumClientMod.CONFIG.setEnabled(key, v);
                    if (after != null) after.run();
                }));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!SodiumClientMod.CONFIG.customPauseMenu) {
            super.renderBackground(ctx, mouseX, mouseY, delta);
            return;
        }
        if (SodiumClientMod.CONFIG.menuBackgroundBlur) {
            super.applyBlur(delta);
        }
        AetherisRender.drawAmbientBackdrop(ctx, this.width, this.height, true);
    }

    @Override
    protected void applyBlur(float delta) {
        if (!SodiumClientMod.CONFIG.customPauseMenu) {
            super.applyBlur(delta);
        }
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void aetheris$renderObsidianPause(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!SodiumClientMod.CONFIG.customPauseMenu) {
            return;
        }
        ci.cancel();

        AetherisRender.beginFrame();
        aetheris$fade = AetherisRender.smooth(aetheris$fade, 1.0f, 22.0f, 0.005f);
        float alpha = AetherisRender.easeOutCubic(aetheris$fade);

        // Background FIRST
        this.renderBackground(ctx, mouseX, mouseY, delta);

        int panelFill = AetherisTheme.glassPanel();

        // Center Pause Glass Card
        AetherisCard.draw(ctx, aetheris$cx, aetheris$cy, aetheris$cw, aetheris$ch,
                10f, false, true, panelFill, alpha);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                "§b§lAETHERIS §fPAUSED",
                aetheris$cx + aetheris$cw / 2, aetheris$cy + 10,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));

        // Footer version credit
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                "v5.1.1 • By " + SodiumClientMod.CONFIG.creditName,
                aetheris$cx + aetheris$cw / 2, aetheris$cy + aetheris$ch - 14,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_DIM, alpha));

        // Live Stats values
        int fps = (this.client != null) ? this.client.getCurrentFps() : 0;
        String pingStr = "Local";
        String xyzStr = "0, 0, 0";
        if (this.client != null && this.client.player != null) {
            xyzStr = String.format("%.0f, %.0f, %.0f",
                    this.client.player.getX(), this.client.player.getY(), this.client.player.getZ());
            if (!this.client.isInSingleplayer() && this.client.getNetworkHandler() != null) {
                PlayerListEntry entry = this.client.getNetworkHandler().getPlayerListEntry(this.client.player.getUuid());
                pingStr = (entry != null ? entry.getLatency() : 0) + " ms";
            }
        }
        String session = SodiumClientMod.getFormattedSessionTime();

        if (aetheris$wide) {
            AetherisCard.draw(ctx, aetheris$lx, aetheris$ly, aetheris$lw, aetheris$lh,
                    9f, false, true, panelFill, alpha);
            ctx.drawTextWithShadow(this.textRenderer, "§b§lQuick Stats", aetheris$lx + 10, aetheris$ly + 10,
                    AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
            drawStatRow(ctx, aetheris$lx, aetheris$ly + 28, aetheris$lw, "FPS", String.valueOf(fps), alpha);
            drawStatRow(ctx, aetheris$lx, aetheris$ly + 45, aetheris$lw, "Ping", pingStr, alpha);
            drawStatRow(ctx, aetheris$lx, aetheris$ly + 62, aetheris$lw, "XYZ", xyzStr, alpha);
            drawStatRow(ctx, aetheris$lx, aetheris$ly + 79, aetheris$lw, "Time", session, alpha);
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            drawStatRow(ctx, aetheris$lx, aetheris$ly + 96, aetheris$lw, "RAM", used + " MB", alpha);

            AetherisCard.draw(ctx, aetheris$rx, aetheris$ry, aetheris$rw, aetheris$rh,
                    9f, false, true, panelFill, alpha);
            ctx.drawTextWithShadow(this.textRenderer, "§d§lQuick Toggles", aetheris$rx + 10, aetheris$ry + 10,
                    AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
            String[] labels = {"Fullbright", "Motion Blur", "Toggle Sprint", "Zoom", "Keystrokes"};
            for (int i = 0; i < labels.length; i++) {
                ctx.drawTextWithShadow(this.textRenderer, labels[i], aetheris$rx + 10, aetheris$ry + 30 + i * 19,
                        AetherisTheme.withAlpha(AetherisTheme.TEXT_MUTED, alpha));
            }
        } else {
            String compactStats = "FPS " + fps + " • " + pingStr + " • " + session;
            AetherisCard.draw(ctx, aetheris$lx, aetheris$ly, aetheris$lw, aetheris$lh,
                    7f, false, true, panelFill, alpha);
            ctx.drawCenteredTextWithShadow(this.textRenderer, compactStats,
                    aetheris$lx + aetheris$lw / 2, aetheris$ly + 8,
                    AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
        }

        for (Drawable d : ((ScreenAccessor) this).aetheris$getDrawables()) {
            d.render(ctx, mouseX, mouseY, delta);
        }
    }

    @Unique
    private void drawStatRow(DrawContext ctx, int x, int y, int w, String label, String val, float alpha) {
        ctx.drawTextWithShadow(this.textRenderer, label, x + 10, y,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_MUTED, alpha));
        int vw = this.textRenderer.getWidth(val);
        ctx.drawTextWithShadow(this.textRenderer, val, x + w - 10 - vw, y,
                AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
    }
}
