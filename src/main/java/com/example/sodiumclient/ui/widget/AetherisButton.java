package com.example.sodiumclient.ui.widget;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

/**
 * Custom rounded glass button with ease-out hover scale/glow animation, gradient border,
 * exact scaled hit-testing, and uniform crisp vector mini-icons (zero uneven Unicode glyphs).
 * Extends ClickableWidget directly so global PressableWidgetMixin does not override its look.
 */
public class AetherisButton extends ClickableWidget {
    public enum Style {
        PRIMARY,
        SECONDARY,
        DANGER,
        TAB_ACTIVE,
        TAB_IDLE
    }

    public enum Icon {
        NONE(0),
        PLAY(1),
        GLOBE(2),
        MODULES(3),
        COSMETICS(4),
        MODS(5),
        GEAR(6),
        VIDEO(7),
        QUIT(8);

        final int id;
        Icon(int id) { this.id = id; }
    }

    private final Runnable onPress;
    private final Icon icon;
    private Style style;
    private float hoverAnim = 0f;
    private float radius = 6f;
    private float alphaFactor = 1f;

    public AetherisButton(int x, int y, int width, int height, String label, Icon icon,
                          Style style, Runnable onPress) {
        super(x, y, width, height, Text.literal(label));
        this.icon = (icon != null) ? icon : Icon.NONE;
        this.style = style;
        this.onPress = onPress;
    }

    public AetherisButton(int x, int y, int width, int height, String label, Style style, Runnable onPress) {
        this(x, y, width, height, label, Icon.NONE, style, onPress);
    }

    public AetherisButton radius(float radius) {
        this.radius = radius;
        return this;
    }

    public void setStyle(Style style) {
        this.style = style;
    }

    public void setAlphaFactor(float alphaFactor) {
        this.alphaFactor = AetherisRender.clamp(alphaFactor, 0f, 1f);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return this.active && this.visible
                && mouseX >= this.getX() && mouseX <= this.getX() + this.getWidth()
                && mouseY >= this.getY() && mouseY <= this.getY() + this.getHeight();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.isMouseOver(mouseX, mouseY)) {
            this.playDownSound(MinecraftClient.getInstance().getSoundManager());
            this.onClick(mouseX, mouseY);
            return true;
        }
        return false;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.active && this.visible && this.onPress != null) {
            this.onPress.run();
        }
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float target = (this.active && this.isHovered()) ? 1f : 0f;
        hoverAnim = AetherisRender.smooth(hoverAnim, target, 24.0f, 0.005f);

        float scale = 1.0f + hoverAnim * 0.016f;
        float w = this.getWidth() * scale;
        float h = this.getHeight() * scale;
        float x = this.getX() - (w - this.getWidth()) * 0.5f;
        float y = this.getY() - (h - this.getHeight()) * 0.5f;
        float r = Math.min(this.radius, h * 0.5f);

        AetherisRender.flush(ctx);

        int c1 = AetherisTheme.accentPrimary();
        int c2 = AetherisTheme.accentSecondary();

        switch (style) {
            case PRIMARY -> {
                int left = AetherisRender.lerpColor(AetherisTheme.withAlpha(c1, 0.24f), AetherisTheme.withAlpha(c1, 0.42f), hoverAnim);
                int right = AetherisRender.lerpColor(AetherisTheme.withAlpha(c2, 0.26f), AetherisTheme.withAlpha(c2, 0.46f), hoverAnim);
                AetherisRender.fillRoundShadow(ctx, x, y, w, h, r, 4f + hoverAnim * 2.5f,
                        AetherisTheme.withAlpha(c1, (0.18f + hoverAnim * 0.20f) * alphaFactor));
                AetherisRender.fillRoundGradient(ctx, x, y, w, h, r,
                        AetherisTheme.withAlpha(left, alphaFactor),
                        AetherisTheme.withAlpha(right, alphaFactor),
                        AetherisTheme.withAlpha(right, alphaFactor),
                        AetherisTheme.withAlpha(left, alphaFactor));
                AetherisRender.drawRoundGradientBorder(ctx, x, y, w, h, r, 1.4f,
                        AetherisTheme.withAlpha(c1, (0.78f + hoverAnim * 0.22f) * alphaFactor),
                        AetherisTheme.withAlpha(c2, (0.78f + hoverAnim * 0.22f) * alphaFactor),
                        AetherisTheme.withAlpha(c2, (0.78f + hoverAnim * 0.22f) * alphaFactor),
                        AetherisTheme.withAlpha(c1, (0.78f + hoverAnim * 0.22f) * alphaFactor));
            }
            case DANGER -> {
                int bg = AetherisRender.lerpColor(AetherisTheme.DANGER_BG, 0xE6421521, hoverAnim);
                AetherisRender.fillRoundRect(ctx, x, y, w, h, r, AetherisTheme.withAlpha(bg, alphaFactor));
                int border = AetherisRender.lerpColor(0x99EF4444, 0xFFFF5A5A, hoverAnim);
                AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.3f, AetherisTheme.withAlpha(border, alphaFactor));
            }
            case TAB_ACTIVE -> {
                AetherisRender.fillRoundGradient(ctx, x, y, w, h, r,
                        AetherisTheme.withAlpha(c1, 0.22f * alphaFactor),
                        AetherisTheme.withAlpha(c2, 0.22f * alphaFactor),
                        AetherisTheme.withAlpha(c2, 0.16f * alphaFactor),
                        AetherisTheme.withAlpha(c1, 0.16f * alphaFactor));
                AetherisRender.drawRoundGradientBorder(ctx, x, y, w, h, r, 1.3f,
                        AetherisTheme.withAlpha(c1, 0.9f * alphaFactor),
                        AetherisTheme.withAlpha(c2, 0.9f * alphaFactor),
                        AetherisTheme.withAlpha(c2, 0.9f * alphaFactor),
                        AetherisTheme.withAlpha(c1, 0.9f * alphaFactor));
            }
            case TAB_IDLE -> {
                int bg = AetherisRender.lerpColor(0x880B101D, 0xC8141E32, hoverAnim);
                AetherisRender.fillRoundRect(ctx, x, y, w, h, r, AetherisTheme.withAlpha(bg, alphaFactor));
                int border = AetherisRender.lerpColor(AetherisTheme.INNER_BORDER_SOFT, AetherisTheme.withAlpha(c1, 0.55f), hoverAnim);
                AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.1f, AetherisTheme.withAlpha(border, alphaFactor));
            }
            default -> {
                int bg = AetherisRender.lerpColor(AetherisTheme.GLASS_BUTTON, AetherisTheme.GLASS_BUTTON_HOV, hoverAnim);
                AetherisRender.fillRoundRect(ctx, x, y, w, h, r, AetherisTheme.withAlpha(bg, alphaFactor));
                if (hoverAnim > 0.05f) {
                    AetherisRender.drawRoundGradientBorder(ctx, x, y, w, h, r, 1.3f,
                            AetherisTheme.withAlpha(AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, c1, hoverAnim), alphaFactor),
                            AetherisTheme.withAlpha(AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, c2, hoverAnim), alphaFactor),
                            AetherisTheme.withAlpha(AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, c2, hoverAnim), alphaFactor),
                            AetherisTheme.withAlpha(AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, c1, hoverAnim), alphaFactor));
                } else {
                    AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.2f,
                            AetherisTheme.withAlpha(AetherisTheme.INNER_BORDER, alphaFactor));
                }
            }
        }

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        String label = this.getMessage().getString();
        int textColor = switch (style) {
            case TAB_IDLE -> AetherisRender.lerpColor(AetherisTheme.TEXT_MUTED, AetherisTheme.TEXT_PRIMARY, hoverAnim);
            case DANGER -> AetherisRender.lerpColor(0xFFFCA5A5, AetherisTheme.TEXT_PRIMARY, hoverAnim);
            default -> this.active ? AetherisTheme.TEXT_PRIMARY : AetherisTheme.TEXT_DIM;
        };

        boolean hasIcon = (this.icon != Icon.NONE);
        float iconSize = 8f;
        float iconGap = 6f;
        int maxTextW = Math.max(10, Math.round(w) - (hasIcon ? 26 : 10));
        if (tr.getWidth(label) > maxTextW) {
            label = tr.trimToWidth(label, maxTextW);
        }

        int labelW = tr.getWidth(label);
        float totalW = hasIcon ? (iconSize + iconGap + labelW) : labelW;
        float startX = x + (w - totalW) * 0.5f;

        if (hasIcon) {
            int iconColor = switch (style) {
                case PRIMARY -> AetherisRender.lerpColor(c1, AetherisTheme.TEXT_PRIMARY, hoverAnim * 0.6f);
                case DANGER -> AetherisRender.lerpColor(0xFFF87171, AetherisTheme.TEXT_PRIMARY, hoverAnim * 0.5f);
                default -> AetherisRender.lerpColor(AetherisTheme.TEXT_MUTED, c1, hoverAnim);
            };
            AetherisRender.drawMiniIcon(ctx, this.icon.id, startX, y + (h - iconSize) * 0.5f, iconSize,
                    AetherisTheme.withAlpha(iconColor, alphaFactor));
        }

        int tx = Math.round(hasIcon ? (startX + iconSize + iconGap) : startX);
        int ty = Math.round(y + (h - 8f) * 0.5f);
        ctx.drawTextWithShadow(tr, label, tx, ty, AetherisTheme.withAlpha(textColor, alphaFactor));
        AetherisRender.flush(ctx);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }
}
