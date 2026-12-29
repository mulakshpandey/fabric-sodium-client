package com.example.sodiumclient.gui;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.config.ClientConfig;
import com.example.sodiumclient.hud.HudOverlay;
import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import com.example.sodiumclient.ui.widget.AetherisButton;
import com.example.sodiumclient.ui.widget.AetherisCard;
import com.example.sodiumclient.ui.widget.AetherisSlider;
import com.example.sodiumclient.ui.widget.AetherisToggle;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Interactive translucent HUD Layout Editor: drag, 4px-snap, resize via corner handle,
 * tune HUD background alpha & border live, and reset.
 */
public class HudEditorScreen extends Screen {
    private enum BoxId { NONE, HUD, KEYSTROKES, ARMOR, POTION }

    private final Screen parent;
    private BoxId activeBox = BoxId.NONE;
    private boolean resizing = false;
    private int dragOffX = 0;
    private int dragOffY = 0;
    private float startScale = 1.0f;
    private double startMouseX = 0;
    private int styleBarX, styleBarY, styleBarW, styleBarH;
    private int borderLabelX, borderLabelY;

    public HudEditorScreen() {
        this(null);
    }

    public HudEditorScreen(Screen parent) {
        super(Text.literal("Aetheris HUD Layout Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        AetherisRender.resetFrameTimer();
        this.clearChildren();
        ClientConfig c = SodiumClientMod.CONFIG;

        int btnY = this.height - 28;
        int btnW = Math.min(116, (this.width - 36) / 2);

        // Compact live HUD background alpha & border bar above bottom buttons
        styleBarW = Math.min(256, this.width - 28);
        styleBarH = 26;
        styleBarX = (this.width - styleBarW) / 2;
        styleBarY = btnY - 32;

        int toggleW = 30;
        String borderLbl = "Border";
        int lblW = this.textRenderer.getWidth(borderLbl);
        int sliderW = Math.max(82, styleBarW - lblW - toggleW - 30);

        addDrawableChild(new AetherisSlider(
                styleBarX + 8, styleBarY + 3, sliderW, 20,
                "HUD Bg", 0.0, 0.90, 0.05,
                () -> c.hudBackgroundAlpha,
                v -> { c.hudBackgroundAlpha = (float) v; c.save(); },
                v -> Math.round(v * 100.0) + "%"
        ));

        borderLabelX = styleBarX + 14 + sliderW;
        borderLabelY = styleBarY + 9;
        addDrawableChild(new AetherisToggle(
                styleBarX + styleBarW - toggleW - 8, styleBarY + 6, toggleW, 14,
                "HUD Border",
                () -> c.hudBorder,
                v -> { c.hudBorder = v; c.save(); }
        ));

        addDrawableChild(new AetherisButton(
                this.width / 2 - btnW - 5, btnY, btnW, 20,
                "Reset Layout", AetherisButton.Style.SECONDARY,
                () -> SodiumClientMod.CONFIG.resetHudLayout()
        ));
        addDrawableChild(new AetherisButton(
                this.width / 2 + 5, btnY, btnW, 20,
                "Done", AetherisButton.Style.PRIMARY,
                this::close
        ));
    }

    private int[] getBoxRect(BoxId id, ClientConfig c) {
        return switch (id) {
            case HUD -> new int[]{c.hudX, c.hudY, Math.round(HudOverlay.getLastHudW() * c.hudScale), Math.round(HudOverlay.getLastHudH() * c.hudScale)};
            case KEYSTROKES -> new int[]{c.keystrokesX, c.keystrokesY, Math.round(64 * c.keystrokesScale), Math.round(74 * c.keystrokesScale)};
            case ARMOR -> new int[]{HudOverlay.resolveArmorX(c, this.width), HudOverlay.resolveArmorY(c, this.height), Math.round(54 * c.armorScale), Math.round(74 * c.armorScale)};
            case POTION -> new int[]{HudOverlay.resolvePotionX(c, this.width), HudOverlay.resolvePotionY(c, this.height), Math.round(104 * c.potionScale), Math.round(44 * c.potionScale)};
            default -> new int[]{0, 0, 0, 0};
        };
    }

    private float getScale(BoxId id, ClientConfig c) {
        return switch (id) {
            case HUD -> c.hudScale;
            case KEYSTROKES -> c.keystrokesScale;
            case ARMOR -> c.armorScale;
            case POTION -> c.potionScale;
            default -> 1f;
        };
    }

    private void setScale(BoxId id, ClientConfig c, float scale) {
        float clamped = AetherisRender.clamp(scale, 0.7f, 1.6f);
        switch (id) {
            case HUD -> c.hudScale = clamped;
            case KEYSTROKES -> c.keystrokesScale = clamped;
            case ARMOR -> c.armorScale = clamped;
            case POTION -> c.potionScale = clamped;
            default -> {}
        }
    }

    private void setPos(BoxId id, ClientConfig c, int x, int y, int bw, int bh) {
        int sx = Math.max(0, Math.min(Math.max(0, this.width - bw), (x / 4) * 4));
        int sy = Math.max(0, Math.min(Math.max(0, this.height - bh), (y / 4) * 4));
        switch (id) {
            case HUD -> { c.hudX = sx; c.hudY = sy; }
            case KEYSTROKES -> { c.keystrokesX = sx; c.keystrokesY = sy; }
            case ARMOR -> { c.armorX = sx; c.armorY = sy; }
            case POTION -> { c.potionX = sx; c.potionY = sy; }
            default -> {}
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button == 0) {
            ClientConfig c = SodiumClientMod.CONFIG;
            BoxId[] order = {BoxId.POTION, BoxId.ARMOR, BoxId.KEYSTROKES, BoxId.HUD};
            for (BoxId id : order) {
                int[] r = getBoxRect(id, c);
                int hx = r[0] + r[2];
                int hy = r[1] + r[3];
                if (mouseX >= hx - 10 && mouseX <= hx + 4 && mouseY >= hy - 10 && mouseY <= hy + 4) {
                    activeBox = id;
                    resizing = true;
                    startMouseX = mouseX;
                    startScale = getScale(id, c);
                    return true;
                }
                if (mouseX >= r[0] && mouseX <= r[0] + r[2] && mouseY >= r[1] && mouseY <= r[1] + r[3]) {
                    activeBox = id;
                    resizing = false;
                    dragOffX = (int) mouseX - r[0];
                    dragOffY = (int) mouseY - r[1];
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (activeBox != BoxId.NONE) {
            ClientConfig c = SodiumClientMod.CONFIG;
            if (resizing) {
                float deltaScale = (float) ((mouseX - startMouseX) / 90.0);
                setScale(activeBox, c, startScale + deltaScale);
            } else {
                int[] r = getBoxRect(activeBox, c);
                setPos(activeBox, c, (int) mouseX - dragOffX, (int) mouseY - dragOffY, r[2], r[3]);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (activeBox != BoxId.NONE) {
            activeBox = BoxId.NONE;
            resizing = false;
            SodiumClientMod.CONFIG.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Keep game world clearly visible behind translucent editor
        int dim = AetherisTheme.BACKDROP_DIM;
        AetherisRender.fillRectGradient(ctx, 0, 0, this.width, this.height, dim, dim, dim, dim);
    }

    @Override
    protected void applyBlur(float delta) {
        // Prevent vanilla blur from blurring draggable HUD boxes
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        AetherisRender.beginFrame();
        this.renderBackground(ctx, mouseX, mouseY, delta);

        // Top instructional pill
        String hint = "Drag HUD cards (4px snap) • Corner dot to resize";
        int pw = AetherisCard.measurePillWidth(this.textRenderer, hint, true);
        AetherisCard.drawPill(ctx, this.textRenderer, (this.width - pw) * 0.5f, 10f, hint, true, 0.96f);

        ClientConfig c = SodiumClientMod.CONFIG;
        drawEditorBox(ctx, BoxId.HUD, c, "Main HUD", "FPS • Ping • XYZ", mouseX, mouseY);
        drawEditorBox(ctx, BoxId.KEYSTROKES, c, "Keystrokes", "WASD • LMB/RMB", mouseX, mouseY);
        drawEditorBox(ctx, BoxId.ARMOR, c, "Armor HUD", "Durability", mouseX, mouseY);
        drawEditorBox(ctx, BoxId.POTION, c, "Potion HUD", "Active Effects", mouseX, mouseY);

        // Style bar glass container
        AetherisCard.draw(ctx, styleBarX, styleBarY, styleBarW, styleBarH, 8f, false, false, AetherisTheme.glassPanel(), 1.0f);
        ctx.drawTextWithShadow(this.textRenderer, "Border", borderLabelX, borderLabelY, AetherisTheme.TEXT_MUTED);

        for (net.minecraft.client.gui.Element el : this.children()) {
            if (el instanceof net.minecraft.client.gui.widget.ClickableWidget cw) {
                cw.render(ctx, mouseX, mouseY, delta);
            }
        }
    }

    private void drawEditorBox(DrawContext ctx, BoxId id, ClientConfig c, String title, String sub, int mx, int my) {
        int[] r = getBoxRect(id, c);
        boolean active = (activeBox == id);
        boolean hovered = mx >= r[0] && mx <= r[0] + r[2] && my >= r[1] && my <= r[1] + r[3];

        // Keep at least faint glass visible in editor even when HUD background alpha is 0%
        float previewAlpha = Math.max(0.16f, AetherisRender.clamp(c.hudBackgroundAlpha, 0f, 0.90f));
        int fillCol = AetherisTheme.withAlphaByte(AetherisTheme.GLASS_PANEL_RGB, Math.round(previewAlpha * 255f));
        AetherisRender.flush(ctx);
        AetherisRender.fillRoundRect(ctx, r[0], r[1], r[2], r[3], 6f, fillCol);
        if (active || hovered) {
            AetherisRender.drawRoundGradientBorder(ctx, r[0], r[1], r[2], r[3], 6f, 1.4f,
                    AetherisTheme.accentPrimary(), AetherisTheme.accentSecondary(),
                    AetherisTheme.accentSecondary(), AetherisTheme.accentPrimary());
        } else {
            int bCol = c.hudBorder ? AetherisTheme.INNER_BORDER : AetherisTheme.INNER_BORDER_SOFT;
            AetherisRender.drawRoundBorder(ctx, r[0], r[1], r[2], r[3], 6f, 1.15f, bCol);
        }

        String sc = String.format("%.2fx", getScale(id, c));
        ctx.drawTextWithShadow(this.textRenderer, title, r[0] + 5, r[1] + 6, AetherisTheme.TEXT_PRIMARY);
        if (r[3] >= 36) {
            ctx.drawTextWithShadow(this.textRenderer, this.textRenderer.trimToWidth(sub, Math.max(12, r[2] - 10)),
                    r[0] + 5, r[1] + 18, AetherisTheme.TEXT_MUTED);
        }
        ctx.drawTextWithShadow(this.textRenderer, sc, r[0] + 5, r[1] + r[3] - 12, AetherisTheme.accentPrimary());

        // Bottom-right resize grip dot
        AetherisRender.flush(ctx);
        AetherisRender.fillCircle(ctx, r[0] + r[2] - 4, r[1] + r[3] - 4, 3.6f, 12,
                active && resizing ? AetherisTheme.TEXT_PRIMARY : AetherisTheme.accentSecondary());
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
