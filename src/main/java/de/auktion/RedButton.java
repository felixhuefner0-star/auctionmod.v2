package de.auktion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class RedButton extends AbstractWidget {
    private final Runnable action;

    public RedButton(int x, int y, int w, String label, Runnable action) {
        super(x, y, w, 18, Component.literal(label));
        this.action = action;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) { action.run(); }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(getX(), getY(), getX() + width, getY() + height, isHoveredOrFocused() ? 0xFFA3121F : 0xFF6E0B14);
        Panel.outline(g, getX(), getY(), width, height, Panel.BORDER);
        g.drawCenteredString(Minecraft.getInstance().font, getMessage(), getX() + width / 2, getY() + 5, 0xFFFFFFFF);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
