package com.example.sodiumclient.ui.widget;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Interactive KeyBinding selector widget that actually rebinds Minecraft KeyBindings and saves options.txt.
 */
public class AetherisKeybindButton extends ClickableWidget {
    private final KeyBinding binding;
    private boolean listening = false;
    private float hoverAnim = 0f;
    private float alphaFactor = 1f;

    public AetherisKeybindButton(int x, int y, int width, int height, String label, KeyBinding binding) {
        super(x, y, width, height, Text.literal(label));
        this.binding = binding;
    }

    public void setAlphaFactor(float alphaFactor) {
        this.alphaFactor = AetherisRender.clamp(alphaFactor, 0f, 1f);
    }

    public boolean isListening() {
        return listening;
    }

    public void cancelListening() {
        this.listening = false;
    }

    public boolean handleKeyPress(int keyCode, int scanCode) {
        if (!listening) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            listening = false;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
            binding.setBoundKey(InputUtil.UNKNOWN_KEY);
        } else {
            binding.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
        }
        KeyBinding.updateKeysByCode();
        if (mc.options != null) {
            mc.options.write();
        }
        listening = false;
        return true;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (this.active && this.visible) {
            this.listening = !this.listening;
        }
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hoverAnim = AetherisRender.lerp(hoverAnim, (this.isHovered() || listening) ? 1f : 0f, 14f);
        float x = this.getX();
        float y = this.getY();
        float w = this.getWidth();
        float h = this.getHeight();
        float r = Math.min(5f, h * 0.5f);

        AetherisRender.flush(ctx);
        int bg = listening
                ? AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), 0.28f * alphaFactor)
                : AetherisTheme.withAlpha(AetherisRender.lerpColor(AetherisTheme.GLASS_INPUT, AetherisTheme.GLASS_BUTTON_HOV, hoverAnim), alphaFactor);
        AetherisRender.fillRoundRect(ctx, x, y, w, h, r, bg);

        int border = listening
                ? AetherisTheme.accentSecondary()
                : AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, AetherisTheme.accentPrimary(), hoverAnim * 0.8f);
        AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.2f, AetherisTheme.withAlpha(border, alphaFactor));

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        String keyText = listening ? "Press key..." : binding.getBoundKeyLocalizedText().getString();
        String label = this.getMessage().getString() + ": " + keyText;
        int maxW = Math.max(12, Math.round(w) - 10);
        if (tr.getWidth(label) > maxW) {
            label = tr.trimToWidth(keyText, maxW);
        }
        int tx = Math.round(x + (w - tr.getWidth(label)) * 0.5f);
        int ty = Math.round(y + (h - 8f) * 0.5f);
        int col = listening ? AetherisTheme.accentPrimary() : AetherisTheme.TEXT_PRIMARY;
        ctx.drawTextWithShadow(tr, label, tx, ty, AetherisTheme.withAlpha(col, alphaFactor));
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }
}
