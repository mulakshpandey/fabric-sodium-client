package com.example.sodiumclient.ui.widget;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Sleek inline cycling pill dropdown widget for theme presets, modes, and enum options.
 */
public class AetherisDropdown extends ClickableWidget {
    private final String[] options;
    private final Supplier<String> getter;
    private final Consumer<String> setter;
    private float hoverAnim = 0f;
    private float alphaFactor = 1f;

    public AetherisDropdown(int x, int y, int width, int height, String label,
                            String[] options, Supplier<String> getter, Consumer<String> setter) {
        super(x, y, width, height, Text.literal(label));
        this.options = options;
        this.getter = getter;
        this.setter = setter;
    }

    public void setAlphaFactor(float alphaFactor) {
        this.alphaFactor = AetherisRender.clamp(alphaFactor, 0f, 1f);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (!this.active || !this.visible || options.length == 0) return;
        String current = getter.get();
        int idx = 0;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(current)) {
                idx = i;
                break;
            }
        }
        int next = (idx + 1) % options.length;
        setter.accept(options[next]);
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        hoverAnim = AetherisRender.lerp(hoverAnim, this.isHovered() ? 1f : 0f, 14f);
        float x = this.getX();
        float y = this.getY();
        float w = this.getWidth();
        float h = this.getHeight();
        float r = Math.min(5f, h * 0.5f);

        AetherisRender.flush(ctx);
        int bg = AetherisRender.lerpColor(AetherisTheme.GLASS_INPUT, AetherisTheme.GLASS_BUTTON_HOV, hoverAnim);
        AetherisRender.fillRoundRect(ctx, x, y, w, h, r, AetherisTheme.withAlpha(bg, alphaFactor));
        int border = AetherisRender.lerpColor(AetherisTheme.INNER_BORDER, AetherisTheme.accentPrimary(), hoverAnim * 0.8f);
        AetherisRender.drawRoundBorder(ctx, x, y, w, h, r, 1.1f, AetherisTheme.withAlpha(border, alphaFactor));

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        String val = getter.get();
        String label = this.getMessage().getString();
        String full = label + ": " + val + " ▾";
        int maxW = Math.max(12, Math.round(w) - 10);
        if (tr.getWidth(full) > maxW) {
            full = tr.trimToWidth(val + " ▾", maxW);
        }
        int tx = Math.round(x + (w - tr.getWidth(full)) * 0.5f);
        int ty = Math.round(y + (h - 8f) * 0.5f);
        ctx.drawTextWithShadow(tr, full, tx, ty, AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alphaFactor));
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }
}
