package de.auktion;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class AuktionMod implements ClientModInitializer {
    public static KeyMapping menuKey;
    private static KeyMapping hudKey;
    private static boolean hudVisible = true;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("auktion", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.auktion.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        hudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.auktion.hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Auction.tick();
            while (menuKey.consumeClick()) mc.setScreen(new AuctionScreen());
            while (hudKey.consumeClick()) hudVisible = !hudVisible;
        });

        // nur Servernachrichten, kein signierter Spielerchat
        ClientReceiveMessageEvents.GAME.register((message, overlay) ->
                Auction.onMessage(message.getString(), overlay));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("auktion", "panel"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!hudVisible || !Auction.exists() || mc.options.hideGui || mc.screen != null) return;
            int free = g.guiWidth() - Panel.WIDTH;
            int x = Config.position == 0 ? 6 : Config.position == 1 ? free / 2 : free - 6;
            Panel.draw(g, x, 6);
        });
    }
}
