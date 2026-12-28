package de.auktion;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private static final int W = 260, H = 238;
    private static final String[] POSITIONS = {"Links", "Mitte", "Rechts"};
    private static String test = "";
    private int left, top;

    public SettingsScreen() { super(Component.literal("Einstellungen")); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = Math.max(2, (height - H) / 2);
        for (int i = 0; i < Config.messages.length; i++) {
            int index = i;
            field(top + 30 + i * 30, Config.messages[i], s -> Config.messages[index] = s);
        }
        EditBox testBox = field(top + 120, test, s -> test = s);
        addRenderableWidget(new RedButton(left + 172, top + 148, 80, "In Test", () -> testBox.setValue(Auction.lastMessage)));
        addRenderableWidget(new RedButton(left + 8, top + 174, 100, "Anzeige: " + POSITIONS[Config.position], () -> {
            Config.position = (Config.position + 1) % 3;
            rebuildWidgets();
        }));
        addRenderableWidget(new RedButton(left + 112, top + 174, 60, "Top: " + Config.top, () -> {
            Config.top = Config.top % 3 + 1;
            rebuildWidgets();
        }));
        addRenderableWidget(new RedButton(left + 176, top + 174, 76, "Wert: " + (Config.showWorth ? "An" : "Aus"), () -> {
            Config.showWorth = !Config.showWorth;
            rebuildWidgets();
        }));
        EditBox titleBox = new EditBox(font, left + 44, top + 196, 208, 16, Component.literal("Titel"));
        titleBox.setMaxLength(30);
        titleBox.setValue(Config.title);
        titleBox.setResponder(s -> Config.title = s);
        addRenderableWidget(titleBox);
        addRenderableWidget(new RedButton(left + 8, top + 216, 244, "Speichern & zurück",
                () -> minecraft.setScreen(new AuctionScreen())));
    }

    private EditBox field(int y, String value, java.util.function.Consumer<String> responder) {
        EditBox box = new EditBox(font, left + 8, y, 244, 16, Component.literal("Nachricht"));
        box.setMaxLength(150);
        box.setValue(value);
        box.setResponder(responder);
        return addRenderableWidget(box);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Panel.frame(g, left, top, W, H);
        g.drawString(font, "Einstellungen ({name} und {betrag})", left + 8, top + 8, 0xFFFFFFFF);
        for (int i = 0; i < 3; i++) {
            g.drawString(font, "Zahlungsnachricht " + (i + 1), left + 8, top + 20 + i * 30, 0xFFCC9999);
        }
        g.drawString(font, "Testnachricht", left + 8, top + 110, 0xFFCC9999);
        Config.Payment p = Config.parse(test);
        String result = test.isEmpty() ? "" : p == null ? "Nicht erkannt"
                : "Erkannt: " + p.name() + " = " + Auction.format(p.amount());
        g.drawString(font, result, left + 8, top + 139, p == null ? 0xFFFF5555 : 0xFF7CFF9B);
        g.drawString(font, "Letzte Servernachricht:", left + 8, top + 150, 0xFFCC9999);
        g.drawString(font, font.plainSubstrByWidth(Auction.lastMessage, 160), left + 8, top + 161, 0xFFFFFFFF);
        g.drawString(font, "Titel", left + 8, top + 200, 0xFFCC9999);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
