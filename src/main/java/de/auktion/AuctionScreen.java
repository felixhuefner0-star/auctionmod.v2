package de.auktion;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AuctionScreen extends Screen {
    private static final int COLS = 9, ROWS = 4, W = 190, H = 220;
    // Eingaben bleiben beim nächsten Öffnen erhalten
    private static String search = "", amount = "1", worth = "", seconds = "60";
    private static Item selected = Items.NETHERITE_INGOT;

    private final List<Item> filtered = new ArrayList<>();
    private int scroll, left, top;
    private boolean setup;

    public AuctionScreen() { super(Component.literal("Auktionshaus")); }

    @Override
    protected void init() {
        setup = !Auction.exists();
        left = (width - W) / 2;
        top = Math.max(2, (height - H) / 2);

        Runnable settings = () -> minecraft.setScreen(new SettingsScreen());
        if (!setup) {
            int y = top + Panel.HEIGHT + 6;
            addRenderableWidget(new RedButton(left, y + 22, W, "Einstellungen", settings));
            if (Auction.running) {
                addRenderableWidget(new RedButton(left, y, 60, "+30s", () -> Auction.addTime(30)));
                addRenderableWidget(new RedButton(left + 65, y, 60, "Beenden", () -> { Auction.stop(); rebuildWidgets(); }));
                addRenderableWidget(new RedButton(left + 130, y, 60, "Abbrechen", () -> { Auction.cancel(); rebuildWidgets(); }));
            } else {
                addRenderableWidget(new RedButton(left, y, W, "Neue Auktion", () -> { Auction.cancel(); rebuildWidgets(); }));
            }
            return;
        }

        addRenderableWidget(new RedButton(left + 102, top + 3, 80, "Einstellungen", settings));
        EditBox box = field(left + 8, top + 22, 174, search, "Item suchen...");
        box.setResponder(s -> { search = s; scroll = 0; filter(); });
        field(left + 8, top + 140, 54, amount, "Anzahl").setResponder(s -> amount = s);
        field(left + 68, top + 140, 54, worth, "z.B. 5.5m").setResponder(s -> worth = s);
        field(left + 128, top + 140, 54, seconds, "Sek.").setResponder(s -> seconds = s);
        addRenderableWidget(new RedButton(left + 8, top + 195, 174, "Auktion starten", this::startAuction));
        filter();
        setInitialFocus(box);
    }

    private EditBox field(int x, int y, int w, String value, String hint) {
        EditBox box = new EditBox(font, x, y, w, 16, Component.literal(hint));
        box.setMaxLength(40);
        box.setValue(value);
        box.setHint(Component.literal(hint));
        return addRenderableWidget(box);
    }

    private void filter() {
        filtered.clear();
        String q = search.toLowerCase(Locale.ROOT).trim();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            String name = new ItemStack(item).getHoverName().getString().toLowerCase(Locale.ROOT);
            String id = BuiltInRegistries.ITEM.getKey(item).getPath();
            if (name.contains(q) || id.contains(q)) filtered.add(item);
        }
    }

    private void startAuction() {
        int count, time;
        try {
            count = Integer.parseInt(amount.trim());
            time = Integer.parseInt(seconds.trim());
        } catch (NumberFormatException e) {
            return;
        }
        if (count < 1 || time < 1 || time > 5999) return;
        Auction.start(new ItemStack(selected, Math.min(count, 9999)), worth.isBlank() ? "?" : worth.trim(), time);
        onClose();
    }

    @Override
    public void tick() {
        if (!setup && !Auction.running && children().size() > 2) rebuildWidgets();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (!setup) {
            Panel.draw(g, left, top);
            return;
        }
        Panel.frame(g, left, top, W, H);
        g.drawString(font, font.plainSubstrByWidth(Config.title, 90), left + 8, top + 8, 0xFFFFFFFF);
        g.drawString(font, "Anzahl", left + 8, top + 129, 0xFFCC9999);
        g.drawString(font, "Wert", left + 68, top + 129, 0xFFCC9999);
        g.drawString(font, "Sekunden", left + 128, top + 129, 0xFFCC9999);
        g.drawString(font, "Ausgewählt:", left + 8, top + 167, 0xFFCC9999);
        g.renderItem(new ItemStack(selected), left + 8, top + 176);
        String name = new ItemStack(selected).getHoverName().getString();
        g.drawString(font, font.plainSubstrByWidth(name, 150), left + 30, top + 180, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        if (!setup) return;
        Item hovered = null;
        for (int i = 0; i < COLS * ROWS; i++) {
            int x = left + 14 + (i % COLS) * 18;
            int y = top + 46 + (i / COLS) * 18;
            int index = scroll * COLS + i;
            g.fill(x, y, x + 17, y + 17, Panel.BOX);
            if (index >= filtered.size()) continue;
            Item item = filtered.get(index);
            if (item == selected) Panel.outline(g, x, y, 17, 17, 0xFFFF4050);
            g.renderItem(new ItemStack(item), x, y);
            if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) hovered = item;
        }
        if (hovered != null) g.setTooltipForNextFrame(font, new ItemStack(hovered).getHoverName(), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (setup) {
            double mouseX = event.x(), mouseY = event.y();
            int col = (int) Math.floor((mouseX - left - 14) / 18);
            int row = (int) Math.floor((mouseY - top - 46) / 18);
            int index = (scroll + row) * COLS + col;
            if (col >= 0 && col < COLS && row >= 0 && row < ROWS && index < filtered.size()) {
                selected = filtered.get(index);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
        int max = Math.max(0, (filtered.size() + COLS - 1) / COLS - ROWS);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(dy)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (AuktionMod.menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
