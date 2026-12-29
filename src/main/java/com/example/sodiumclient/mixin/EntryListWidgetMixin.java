package com.example.sodiumclient.mixin;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisScreenUtil;
import com.example.sodiumclient.ui.AetherisTheme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restyles EntryListWidget (servers, worlds, options lists, resource packs, ModMenu lists)
 * with translucent obsidian panels and cyan-to-violet gradient separators.
 */
@Mixin(EntryListWidget.class)
public abstract class EntryListWidgetMixin {
    @Inject(method = "drawMenuListBackground", at = @At("HEAD"), cancellable = true)
    private void aetheris$obsidianListBg(DrawContext ctx, CallbackInfo ci) {
        if (!AetherisScreenUtil.shouldThemeCurrentWidgets()) {
            return;
        }
        ci.cancel();
        EntryListWidget<?> self = (EntryListWidget<?>) (Object) this;
        AetherisRender.flush(ctx);
        AetherisRender.fillRoundRect(ctx, self.getX() + 2f, self.getY(), self.getWidth() - 4f, self.getHeight(),
                8f, AetherisTheme.withAlpha(AetherisTheme.GLASS_PANEL, 0.60f));
        AetherisRender.drawRoundBorder(ctx, self.getX() + 2f, self.getY(), self.getWidth() - 4f, self.getHeight(),
                8f, 1.1f, AetherisTheme.INNER_BORDER_SOFT);
    }

    @Inject(method = "drawHeaderAndFooterSeparators", at = @At("HEAD"), cancellable = true)
    private void aetheris$obsidianSeparators(DrawContext ctx, CallbackInfo ci) {
        if (!AetherisScreenUtil.shouldThemeCurrentWidgets()) {
            return;
        }
        ci.cancel();
        EntryListWidget<?> self = (EntryListWidget<?>) (Object) this;
        AetherisRender.flush(ctx);
        AetherisRender.drawAccentBar(ctx, self.getX() + 4f, self.getY(), Math.max(8f, self.getWidth() - 8f), 1.6f);
        AetherisRender.drawAccentBar(ctx, self.getX() + 4f, self.getBottom() - 1.6f, Math.max(8f, self.getWidth() - 8f), 1.6f);
    }

    @Inject(method = "drawSelectionHighlight", at = @At("HEAD"), cancellable = true)
    private void aetheris$obsidianSelection(DrawContext ctx, int y, int entryWidth, int entryHeight,
                                            int borderColor, int fillColor, CallbackInfo ci) {
        if (!AetherisScreenUtil.shouldThemeCurrentWidgets()) {
            return;
        }
        ci.cancel();
        EntryListWidget<?> self = (EntryListWidget<?>) (Object) this;
        int x = self.getRowLeft() - 2;
        int w = entryWidth + 4;
        AetherisRender.flush(ctx);
        AetherisRender.fillRoundRect(ctx, x, y - 1f, w, entryHeight + 4f, 6f,
                AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), 0.14f));
        AetherisRender.drawRoundGradientBorder(ctx, x, y - 1f, w, entryHeight + 4f, 6f, 1.2f,
                AetherisTheme.accentPrimary(), AetherisTheme.accentSecondary(),
                AetherisTheme.accentSecondary(), AetherisTheme.accentPrimary());
    }
}
