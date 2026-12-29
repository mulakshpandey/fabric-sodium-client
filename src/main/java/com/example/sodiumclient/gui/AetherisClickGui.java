package com.example.sodiumclient.gui;

import com.example.sodiumclient.SodiumClientMod;
import com.example.sodiumclient.module.ModuleCategory;
import com.example.sodiumclient.module.ModuleDef;
import com.example.sodiumclient.module.ModuleRegistry;
import com.example.sodiumclient.render.MotionBlurRenderer;
import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import com.example.sodiumclient.ui.widget.AetherisButton;
import com.example.sodiumclient.ui.widget.AetherisCard;
import com.example.sodiumclient.ui.widget.AetherisDropdown;
import com.example.sodiumclient.ui.widget.AetherisKeybindButton;
import com.example.sodiumclient.ui.widget.AetherisSlider;
import com.example.sodiumclient.ui.widget.AetherisToggle;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Aetheris ClickGUI v5.1.1:
 * Clear translucent obsidian glass window, optional background blur, Ctrl+F live search,
 * dynamically sized pill tabs with fast wall-clock sliding underline, scissor-clipped masonry grid,
 * and live Motion Blur FBO status reporting.
 */
public class AetherisClickGui extends Screen {
    private static final class CardSlot {
        final ModuleDef def;
        final int x, y, w, h;
        final List<ClickableWidget> widgets = new ArrayList<>();

        CardSlot(ModuleDef def, int x, int y, int w, int h) {
            this.def = def;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }

    private final Screen parent;
    private ModuleCategory activeTab;
    private String searchQuery = "";
    private double scrollY = 0;
    private int maxScroll = 0;
    private float fadeAnim = 0f;
    private float tabLineX = -1f;
    private float tabLineW = 0f;

    private TextFieldWidget searchField;
    private final List<AetherisButton> tabButtons = new ArrayList<>();
    private final List<CardSlot> cards = new ArrayList<>();
    private final List<AetherisKeybindButton> keybindWidgets = new ArrayList<>();

    // Layout geometry
    private int panelX, panelY, panelW, panelH;
    private int gridTop, gridBottom;

    public AetherisClickGui() {
        this(null, ModuleCategory.COMBAT);
    }

    public AetherisClickGui(Screen parent) {
        this(parent, ModuleCategory.COMBAT);
    }

    public AetherisClickGui(Screen parent, ModuleCategory initialTab) {
        super(Text.literal("Aetheris ClickGUI"));
        this.parent = parent;
        this.activeTab = initialTab;
    }

    @Override
    protected void init() {
        AetherisRender.resetFrameTimer();
        tabLineX = -1f;
        tabLineW = 0f;
        fadeAnim = 0f;
        rebuildLayout(false);
    }

    private void rebuildLayout(boolean keepFocus) {
        String prevText = (searchField != null) ? searchField.getText() : searchQuery;
        boolean wasSearchFocused = keepFocus && searchField != null && searchField.isFocused();

        this.clearChildren();
        tabButtons.clear();
        cards.clear();
        keybindWidgets.clear();

        // Generous outer margins keep header clear of mobile launcher overlays (e.g. Zalith Tab button)
        panelW = Math.min(Math.max(220, this.width - 12), Math.max(260, Math.min(620, this.width - 36)));
        panelH = Math.min(Math.max(160, this.height - 12), Math.max(180, Math.min(360, this.height - 36)));
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        int pad = 12;
        String brandText = "§b§lAETHERIS §fCLICKGUI";
        String subText = "v5.1.1 • " + SodiumClientMod.CONFIG.creditName;
        int headerW = Math.max(this.textRenderer.getWidth(brandText), this.textRenderer.getWidth(subText)) + 26;
        int searchW = Math.max(88, Math.min(220, panelW - pad * 2 - headerW));
        int searchX = panelX + panelW - pad - searchW;
        int searchY = panelY + 12;

        searchField = new TextFieldWidget(this.textRenderer, searchX + 8, searchY + 5, Math.max(40, searchW - 16), 14, Text.literal("Search"));
        searchField.setDrawsBackground(false);
        searchField.setMaxLength(40);
        searchField.setPlaceholder(Text.literal(searchW >= 150 ? "Search modules (Ctrl+F)..." : "Search (Ctrl+F)..."));
        searchField.setText(prevText);
        searchField.setChangedListener(text -> {
            if (!text.equals(this.searchQuery)) {
                this.searchQuery = text;
                this.scrollY = 0;
                rebuildCards();
            }
        });
        addDrawableChild(searchField);
        if (wasSearchFocused) {
            this.setFocused(searchField);
            searchField.setFocused(true);
        }

        // Dynamic pill tab widths fitted to label text so no tab clips (e.g. FPS, Settings)
        ModuleCategory[] cats = ModuleCategory.values();
        int availW = panelW - pad * 2;
        int tabGap = 4;
        int[] tabWidths = new int[cats.length];
        int idealSum = 0;
        for (int i = 0; i < cats.length; i++) {
            tabWidths[i] = Math.max(26, this.textRenderer.getWidth(cats[i].label) + 14);
            idealSum += tabWidths[i];
        }
        int totalGap = tabGap * Math.max(0, cats.length - 1);
        if (idealSum + totalGap > availW) {
            tabGap = 2;
            totalGap = tabGap * Math.max(0, cats.length - 1);
            int targetSum = Math.max(cats.length * 18, availW - totalGap);
            float scale = (float) targetSum / Math.max(1, idealSum);
            int used = 0;
            for (int i = 0; i < cats.length; i++) {
                tabWidths[i] = (i == cats.length - 1)
                        ? Math.max(18, targetSum - used)
                        : Math.max(18, Math.round(tabWidths[i] * scale));
                used += tabWidths[i];
            }
        }

        int tabY = panelY + 38;
        int tx = panelX + pad;
        for (int i = 0; i < cats.length; i++) {
            ModuleCategory cat = cats[i];
            int tw = tabWidths[i];
            boolean selected = (cat == activeTab && searchQuery.isBlank());
            AetherisButton tb = new AetherisButton(
                    tx, tabY, tw, 18,
                    cat.label,
                    selected ? AetherisButton.Style.TAB_ACTIVE : AetherisButton.Style.TAB_IDLE,
                    () -> {
                        activeTab = cat;
                        searchQuery = "";
                        scrollY = 0;
                        if (searchField != null) searchField.setText("");
                        updateTabStyles();
                        rebuildCards();
                    }
            ).radius(9f);
            tabButtons.add(tb);
            addDrawableChild(tb);
            tx += tw + tabGap;
        }

        // Footer controls
        int footY = panelY + panelH - 27;
        int footBtnW = Math.min(126, (panelW - pad * 2 - 12) / 3);
        addDrawableChild(new AetherisButton(
                panelX + pad, footY, footBtnW, 19,
                "Edit HUD Layout", AetherisButton.Style.SECONDARY,
                () -> {
                    if (this.client != null) this.client.setScreen(new HudEditorScreen(this));
                }
        ).radius(6f));

        addDrawableChild(new AetherisButton(
                panelX + panelW - pad - footBtnW, footY, footBtnW, 19,
                "Done", AetherisButton.Style.PRIMARY,
                this::close
        ).radius(6f));

        gridTop = tabY + 24;
        gridBottom = footY - 10;

        rebuildCards();
    }

    private void updateTabStyles() {
        ModuleCategory[] cats = ModuleCategory.values();
        for (int i = 0; i < Math.min(cats.length, tabButtons.size()); i++) {
            boolean selected = (cats[i] == activeTab && searchQuery.isBlank());
            tabButtons.get(i).setStyle(selected ? AetherisButton.Style.TAB_ACTIVE : AetherisButton.Style.TAB_IDLE);
        }
    }

    private void rebuildCards() {
        // Remove previous card widgets cleanly
        for (CardSlot slot : cards) {
            for (ClickableWidget w : slot.widgets) {
                this.remove(w);
            }
        }
        cards.clear();
        keybindWidgets.clear();

        List<ModuleDef> all = ModuleRegistry.buildAll(this, () -> rebuildLayout(true));
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        List<ModuleDef> filtered = new ArrayList<>();
        for (ModuleDef md : all) {
            if (!q.isEmpty()) {
                if (md.name.toLowerCase(Locale.ROOT).contains(q)
                        || md.description.toLowerCase(Locale.ROOT).contains(q)
                        || md.category.label.toLowerCase(Locale.ROOT).contains(q)) {
                    filtered.add(md);
                }
            } else if (md.category == activeTab) {
                filtered.add(md);
            }
        }

        int pad = 12;
        int gap = 8;
        int innerW = panelW - pad * 2 - 6; // leave room for scrollbar
        int cols = innerW >= 520 ? 3 : (innerW >= 320 ? 2 : 1);
        int cardW = (innerW - gap * (cols - 1)) / cols;

        int[] colY = new int[cols];
        for (int i = 0; i < cols; i++) {
            colY[i] = gridTop;
        }

        for (ModuleDef md : filtered) {
            // Place card into shortest column for balanced masonry grid
            int bestCol = 0;
            for (int c = 1; c < cols; c++) {
                if (colY[c] < colY[bestCol]) bestCol = c;
            }
            int cx = panelX + pad + bestCol * (cardW + gap);
            int cy = colY[bestCol];
            int ch = md.desiredHeight();

            CardSlot slot = new CardSlot(md, cx, cy, cardW, ch);
            int wy = cy + 32;

            if (md.hasToggle) {
                AetherisToggle tgl = new AetherisToggle(
                        cx + cardW - 38, cy + 8, 30, 14,
                        md.name, md.toggleGetter, md.toggleSetter
                );
                slot.widgets.add(tgl);
                addDrawableChild(tgl);
            }
            if (md.slider != null) {
                ModuleDef.SliderSpec sp = md.slider;
                AetherisSlider sld = new AetherisSlider(
                        cx + 8, wy, cardW - 16, 20,
                        sp.label(), sp.min(), sp.max(), sp.step(),
                        sp.getter(), sp.setter(), sp.formatter()
                );
                slot.widgets.add(sld);
                addDrawableChild(sld);
                wy += 24;
            }
            if (md.dropdown != null) {
                ModuleDef.DropdownSpec dp = md.dropdown;
                AetherisDropdown dd = new AetherisDropdown(
                        cx + 8, wy, cardW - 16, 18,
                        dp.label(), dp.options(), dp.getter(), dp.setter()
                );
                slot.widgets.add(dd);
                addDrawableChild(dd);
                wy += 22;
            }
            if (md.keybind != null) {
                AetherisKeybindButton kb = new AetherisKeybindButton(
                        cx + 8, wy, cardW - 16, 18,
                        md.keybindLabel, md.keybind
                );
                slot.widgets.add(kb);
                keybindWidgets.add(kb);
                addDrawableChild(kb);
                wy += 22;
            }
            if (md.action != null) {
                AetherisButton act = new AetherisButton(
                        cx + 8, wy, cardW - 16, 18,
                        md.action.label(), AetherisButton.Style.PRIMARY,
                        md.action.callback()
                ).radius(5f);
                slot.widgets.add(act);
                addDrawableChild(act);
            }

            cards.add(slot);
            colY[bestCol] += ch + gap;
        }

        int maxColY = gridTop;
        for (int cy : colY) maxColY = Math.max(maxColY, cy);
        maxScroll = Math.max(0, maxColY - gridBottom);
        if (scrollY > maxScroll) scrollY = maxScroll;
        updateTabStyles();
        applyScrollOffsets();
    }

    private void applyScrollOffsets() {
        int s = (int) Math.round(scrollY);
        for (CardSlot slot : cards) {
            int dy = slot.y - s;
            int wy = dy + 32;
            boolean vis = (dy + slot.h > gridTop && dy < gridBottom);

            for (ClickableWidget w : slot.widgets) {
                if (w instanceof AetherisToggle) {
                    w.setPosition(slot.x + slot.w - 38, dy + 8);
                } else {
                    w.setPosition(slot.x + 8, wy);
                    wy += (w instanceof AetherisSlider) ? 24 : 22;
                }
                w.visible = vis;
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= panelX && mouseX <= panelX + panelW && mouseY >= gridTop && mouseY <= gridBottom) {
            scrollY = Math.max(0, Math.min(maxScroll, scrollY - verticalAmount * 28.0));
            applyScrollOffsets();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Cancel listening keybind if clicking outside cards
        for (AetherisKeybindButton kb : keybindWidgets) {
            if (kb.isListening() && !kb.isMouseOver(mouseX, mouseY)) {
                kb.cancelListening();
            }
        }
        // Prevent clicking scrolled-out card widgets outside scissor viewport
        if (mouseY >= panelY + 58 && mouseY < panelY + panelH - 27) {
            if (mouseY < gridTop || mouseY > gridBottom) {
                return false;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Active keybind capture gets first priority
        for (AetherisKeybindButton kb : keybindWidgets) {
            if (kb.isListening()) {
                return kb.handleKeyPress(keyCode, scanCode);
            }
        }
        if (keyCode == GLFW.GLFW_KEY_F && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && searchField != null) {
            this.setFocused(searchField);
            searchField.setFocused(true);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float alpha = AetherisRender.easeOutCubic(fadeAnim);
        boolean inWorld = (this.client != null && this.client.world != null);
        if (inWorld) {
            if (SodiumClientMod.CONFIG.menuBackgroundBlur) {
                super.applyBlur(delta);
            }
            int dim = AetherisTheme.withAlpha(AetherisTheme.BACKDROP_DIM, alpha);
            AetherisRender.fillRectGradient(ctx, 0, 0, this.width, this.height, dim, dim, dim, dim);
        } else {
            AetherisRender.drawAmbientBackdrop(ctx, this.width, this.height, false);
        }
    }

    @Override
    protected void applyBlur(float delta) {
        // Controlled once inside renderBackground() only when menuBackgroundBlur is enabled
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        AetherisRender.beginFrame();
        fadeAnim = AetherisRender.smooth(fadeAnim, 1.0f, 22.0f, 0.005f);
        float alpha = AetherisRender.easeOutCubic(fadeAnim);

        this.renderBackground(ctx, mouseX, mouseY, delta);

        // Main clear translucent glass window
        AetherisCard.draw(ctx, panelX, panelY, panelW, panelH, 11f, false, true, AetherisTheme.glassPanel(), alpha);

        // Header brand
        ctx.drawTextWithShadow(this.textRenderer,
                "§b§lAETHERIS §fCLICKGUI",
                panelX + 14, panelY + 12, AetherisTheme.withAlpha(AetherisTheme.TEXT_PRIMARY, alpha));
        ctx.drawTextWithShadow(this.textRenderer,
                "v5.1.1 • " + SodiumClientMod.CONFIG.creditName,
                panelX + 14, panelY + 23, AetherisTheme.withAlpha(AetherisTheme.TEXT_MUTED, alpha));

        // Search input glass box
        if (searchField != null) {
            int sx = searchField.getX() - 8;
            int sy = searchField.getY() - 5;
            int sw = searchField.getWidth() + 16;
            AetherisRender.flush(ctx);
            AetherisRender.fillRoundRect(ctx, sx, sy, sw, 19, 9.5f, AetherisTheme.withAlpha(AetherisTheme.GLASS_INPUT, alpha));
            int sb = searchField.isFocused() ? AetherisTheme.accentPrimary() : AetherisTheme.INNER_BORDER;
            AetherisRender.drawRoundBorder(ctx, sx, sy, sw, 19, 9.5f, 1.1f, AetherisTheme.withAlpha(sb, alpha));
        }

        // Snappy frame-rate-independent sliding underline below active pill tab
        ModuleCategory[] cats = ModuleCategory.values();
        int activeIdx = -1;
        for (int i = 0; i < cats.length; i++) {
            if (cats[i] == activeTab && searchQuery.isBlank()) {
                activeIdx = i;
                break;
            }
        }
        if (activeIdx >= 0 && activeIdx < tabButtons.size()) {
            AetherisButton ab = tabButtons.get(activeIdx);
            if (tabLineX < 0f) {
                tabLineX = ab.getX();
                tabLineW = ab.getWidth();
            } else {
                tabLineX = AetherisRender.smooth(tabLineX, ab.getX(), 22.0f, 0.5f);
                tabLineW = AetherisRender.smooth(tabLineW, ab.getWidth(), 22.0f, 0.5f);
            }
            AetherisRender.drawAccentBar(ctx, tabLineX + 5, ab.getY() + ab.getHeight() + 1.5f, Math.max(8f, tabLineW - 10), 2f);
        }

        // Draw module cards strictly clipped inside scissor viewport above footer bar
        int s = (int) Math.round(scrollY);
        AetherisRender.flush(ctx);
        ctx.enableScissor(panelX + 8, gridTop, panelX + panelW - 8, gridBottom);

        for (CardSlot slot : cards) {
            int dy = slot.y - s;
            if (dy + slot.h < gridTop || dy > gridBottom) continue;
            boolean hov = mouseX >= slot.x && mouseX <= slot.x + slot.w && mouseY >= Math.max(gridTop, dy) && mouseY <= Math.min(gridBottom, dy + slot.h);
            boolean on = slot.def.hasToggle && slot.def.toggleGetter.getAsBoolean();

            AetherisCard.draw(ctx, slot.x, dy, slot.w, slot.h, 7f, hov || on, on, AetherisTheme.glassCard(), alpha);

            int textMaxW = slot.def.hasToggle ? Math.max(30, slot.w - 50) : Math.max(30, slot.w - 16);
            String title = this.textRenderer.trimToWidth(slot.def.name, textMaxW);
            ctx.drawTextWithShadow(this.textRenderer, title, slot.x + 8, dy + 8,
                    AetherisTheme.withAlpha(on ? AetherisTheme.TEXT_PRIMARY : AetherisTheme.TEXT_MUTED, alpha));

            String rawDesc;
            if ("motion_blur".equals(slot.def.key)) {
                String fbo = MotionBlurRenderer.getFboStatus();
                String badge = fbo.contains("OK") ? ("§a" + fbo) : (fbo.contains("ERR") ? ("§c" + fbo) : ("§7" + fbo));
                rawDesc = badge + " §8• §7World blur before HUD";
            } else {
                rawDesc = slot.def.description;
            }
            String desc = this.textRenderer.trimToWidth(rawDesc, slot.w - 16);
            ctx.drawTextWithShadow(this.textRenderer, desc, slot.x + 8, dy + 19,
                    AetherisTheme.withAlpha(AetherisTheme.TEXT_MUTED, alpha));

            // Render card child widgets inside the same scissor region
            for (ClickableWidget w : slot.widgets) {
                w.render(ctx, mouseX, mouseY, delta);
            }
        }

        if (cards.isEmpty()) {
            ctx.drawCenteredTextWithShadow(this.textRenderer,
                    "No modules match \"" + searchQuery + "\"",
                    panelX + panelW / 2, (gridTop + gridBottom) / 2 - 4, AetherisTheme.TEXT_MUTED);
        }

        AetherisRender.flush(ctx);
        ctx.disableScissor();

        // Vector scrollbar indicator
        if (maxScroll > 0) {
            int trackH = Math.max(20, gridBottom - gridTop);
            float thumbH = Math.max(20f, trackH * ((float) trackH / (trackH + maxScroll)));
            float thumbY = gridTop + (trackH - thumbH) * (float) (scrollY / maxScroll);
            float trackX = panelX + panelW - 9f;
            AetherisRender.fillRoundRect(ctx, trackX, gridTop, 3f, trackH, 1.5f, AetherisTheme.withAlpha(AetherisTheme.OFF_TRACK, 0.7f * alpha));
            AetherisRender.fillRoundGradient(ctx, trackX, thumbY, 3f, thumbH, 1.5f,
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alpha),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), alpha),
                    AetherisTheme.withAlpha(AetherisTheme.accentSecondary(), alpha),
                    AetherisTheme.withAlpha(AetherisTheme.accentPrimary(), alpha));
        }

        // Render footer, tabs, and search field (skip card child widgets already rendered in scissor!)
        for (Element el : this.children()) {
            if (el instanceof ClickableWidget cw) {
                if (isCardWidget(cw)) continue;
                cw.render(ctx, mouseX, mouseY, delta);
            }
        }
    }

    private boolean isCardWidget(ClickableWidget cw) {
        for (CardSlot slot : cards) {
            if (slot.widgets.contains(cw)) return true;
        }
        return false;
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
