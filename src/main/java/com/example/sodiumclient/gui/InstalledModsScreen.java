package com.example.sodiumclient.gui;

import com.example.sodiumclient.ui.AetherisRender;
import com.example.sodiumclient.ui.AetherisTheme;
import com.example.sodiumclient.ui.widget.AetherisButton;
import com.example.sodiumclient.ui.widget.AetherisCard;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Sleek Obsidian Installed Mods browser used when ModMenu is not installed.
 */
public class InstalledModsScreen extends Screen {
    private final Screen parent;
    private final List<ModMetadata> allMods = new ArrayList<>();
    private String query = "";
    private double scrollY = 0;
    private TextFieldWidget searchField;

    public InstalledModsScreen(Screen parent) {
        super(Text.literal("Installed Mods"));
        this.parent = parent;
        for (ModContainer mc : FabricLoader.getInstance().getAllMods()) {
            allMods.add(mc.getMetadata());
        }
        allMods.sort(Comparator.comparing(m -> m.getName().toLowerCase(Locale.ROOT)));
    }

    @Override
    protected void init() {
        this.clearChildren();
        int panelW = Math.min(480, this.width - 24);
        int panelX = (this.width - panelW) / 2;
        int panelY = 18;
        int panelH = this.height - 36;

        searchField = new TextFieldWidget(this.textRenderer, panelX + 18, panelY + 34, panelW - 36, 16, Text.literal("Search mods"));
        searchField.setDrawsBackground(false);
        searchField.setPlaceholder(Text.literal("Search " + allMods.size() + " installed mods..."));
        searchField.setText(query);
        searchField.setChangedListener(t -> {
            query = t;
            scrollY = 0;
        });
        addDrawableChild(searchField);

        addDrawableChild(new AetherisButton(
                (this.width - 120) / 2, panelY + panelH - 28, 120, 20,
                "Back", AetherisButton.Style.PRIMARY,
                this::close
        ));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollY = Math.max(0, scrollY - verticalAmount * 26.0);
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        AetherisRender.beginFrame();
        boolean inWorld = (this.client != null && this.client.world != null);
        AetherisRender.drawAmbientBackdrop(ctx, this.width, this.height, inWorld);

        int panelW = Math.min(480, this.width - 24);
        int panelX = (this.width - panelW) / 2;
        int panelY = 18;
        int panelH = this.height - 36;

        AetherisCard.draw(ctx, panelX, panelY, panelW, panelH, 10f, false, true);
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                "§b§lINSTALLED MODS §8• §7" + allMods.size() + " Loaded",
                this.width / 2, panelY + 12, AetherisTheme.TEXT_PRIMARY);

        // Rounded search input container
        AetherisRender.flush(ctx);
        AetherisRender.fillRoundRect(ctx, panelX + 12, panelY + 29, panelW - 24, 22, 6f, AetherisTheme.GLASS_INPUT);
        AetherisRender.drawRoundBorder(ctx, panelX + 12, panelY + 29, panelW - 24, 22, 6f, 1.1f,
                searchField != null && searchField.isFocused() ? AetherisTheme.accentPrimary() : AetherisTheme.INNER_BORDER);

        String q = query.trim().toLowerCase(Locale.ROOT);
        List<ModMetadata> filtered = new ArrayList<>();
        for (ModMetadata m : allMods) {
            if (q.isEmpty()
                    || m.getName().toLowerCase(Locale.ROOT).contains(q)
                    || m.getId().toLowerCase(Locale.ROOT).contains(q)) {
                filtered.add(m);
            }
        }

        int listTop = panelY + 58;
        int listBottom = panelY + panelH - 36;
        int rowH = 34;
        int maxScroll = Math.max(0, filtered.size() * (rowH + 4) - (listBottom - listTop));
        if (scrollY > maxScroll) scrollY = maxScroll;

        AetherisRender.flush(ctx);
        ctx.enableScissor(panelX + 10, listTop, panelX + panelW - 10, listBottom);

        int y = listTop - (int) Math.round(scrollY);
        for (ModMetadata m : filtered) {
            if (y + rowH >= listTop && y <= listBottom) {
                AetherisCard.draw(ctx, panelX + 12, y, panelW - 24, rowH, 6f, false, false, AetherisTheme.GLASS_CARD, 0.92f);
                String name = this.textRenderer.trimToWidth(m.getName(), panelW - 120);
                String ver = "v" + m.getVersion().getFriendlyString();
                ctx.drawTextWithShadow(this.textRenderer, name, panelX + 20, y + 6, AetherisTheme.TEXT_PRIMARY);
                ctx.drawTextWithShadow(this.textRenderer, ver, panelX + panelW - 20 - this.textRenderer.getWidth(ver), y + 6, AetherisTheme.accentPrimary());
                String desc = m.getDescription() == null || m.getDescription().isBlank() ? m.getId() : m.getDescription().replace('\n', ' ');
                desc = this.textRenderer.trimToWidth(desc, panelW - 44);
                ctx.drawTextWithShadow(this.textRenderer, desc, panelX + 20, y + 19, AetherisTheme.TEXT_MUTED);
            }
            y += rowH + 4;
        }

        AetherisRender.flush(ctx);
        ctx.disableScissor();

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
