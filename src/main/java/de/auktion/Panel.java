package de.auktion;

import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Die dunkelrote Auktionsanzeige (im Spiel und im Menü). */
public final class Panel {
    public static final int WIDTH = 190;
    public static final int HEIGHT = 140;
    public static final int BG = 0xE6230406;
    public static final int BORDER = 0xFFB3121F;
    public static final int BOX = 0xFF120203;

    public static void frame(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, BG);
        outline(g, x - 1, y - 1, w + 2, h + 2, 0x66FF2A3A);
        outline(g, x, y, w, h, BORDER);
    }

    public static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    public static void draw(GuiGraphics g, int x, int y) {
        Font font = Minecraft.getInstance().font;
        frame(g, x, y, WIDTH, HEIGHT);
        g.drawString(font, Config.title, x + 8, y + 7, 0xFFFFFFFF);
        g.fill(x + 8, y + 19, x + WIDTH - 8, y + 20, BORDER);

        g.fill(x + 8, y + 25, x + 44, y + 61, BOX);
        outline(g, x + 8, y + 25, 36, 36, BORDER);
        g.pose().pushMatrix();
        g.pose().translate(x + 10, y + 27);
        g.pose().scale(2, 2);
        g.renderItem(Auction.item, 0, 0);
        g.pose().popMatrix();

        String name = Auction.item.getHoverName().getString() + " x" + Auction.item.getCount();
        g.drawString(font, font.plainSubstrByWidth(name, WIDTH - 58), x + 50, y + 28, 0xFFFFFFFF);
        g.drawString(font, Auction.running ? "● LIVE" : "● ENDE", x + 50, y + 40,
                Auction.running ? 0xFFFF5555 : 0xFFAAAAAA);
        if (Config.showWorth) g.drawString(font, "Wert " + Auction.worth, x + 50, y + 51, 0xFFFFAAAA);

        List<Map.Entry<String, Double>> top = Auction.ranking();
        long s = Auction.secondsLeft();
        g.drawString(font, "ZEIT", x + 8, y + 68, 0xFFCC9999);
        g.drawString(font, Auction.running ? "HÖCHSTGEBOT" : "VERKAUFT AN", x + 96, y + 68, 0xFFCC9999);
        big(g, font, String.format("%02d:%02d", s / 60, s % 60), x + 8, y + 79,
                s <= 10 ? 0xFFFF5555 : 0xFFFFFFFF);
        big(g, font, top.isEmpty() ? "-" : Auction.format(top.get(0).getValue()), x + 96, y + 79, 0xFF7CFF9B);
        String leader = top.isEmpty() ? "noch niemand" : top.get(0).getKey();
        g.drawString(font, font.plainSubstrByWidth(leader, WIDTH - 104), x + 96, y + 98, 0xFF7CE8FF);

        g.fill(x + 8, y + 109, x + WIDTH - 8, y + HEIGHT - 5, BOX);
        for (int i = 0; i < Math.min(Config.top, top.size()); i++) {
            String amount = Auction.format(top.get(i).getValue());
            int ly = y + 111 + i * 9;
            g.drawString(font, (i + 1) + ". " + top.get(i).getKey(), x + 11, ly, i == 0 ? 0xFFFFDD55 : 0xFFDDDDDD);
            g.drawString(font, amount, x + WIDTH - 11 - font.width(amount), ly, 0xFF7CFF9B);
        }
    }

    private static void big(GuiGraphics g, Font font, String text, int x, int y, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(2, 2);
        g.drawString(font, text, 0, 0, color);
        g.pose().popMatrix();
    }
}
