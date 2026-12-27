package com.example.killthem;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.sdl.SDLScancode;

import java.util.Random;

public class KillThem implements ClientModInitializer {
    public static Config config;
    private static String text = "";
    private static long showUntil = 0;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyMapping openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.killthem.config", InputConstants.Type.KEYBOARD,
                SDLScancode.SDL_SCANCODE_K, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) {
                client.gui.setScreen(new ConfigScreen());
            }
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.OVERLAY_MESSAGE,
                Identifier.fromNamespaceAndPath("killthem", "warning"), KillThem::draw);
    }

    public static void onTotemPop(ClientboundEntityEventPacket packet) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;

        Entity entity = packet.getEntity(client.level);
        if (!(entity instanceof Player) || entity == client.player) return;

        int dx = Math.abs((entity.getBlockX() >> 4) - (client.player.getBlockX() >> 4));
        int dz = Math.abs((entity.getBlockZ() >> 4) - (client.player.getBlockZ() >> 4));
        if (dx > config.chunkRadius || dz > config.chunkRadius) return;

        show(entity.getName().getString());
    }

    public static void show(String playerName) {
        String raw = config.message.replace("{player}", playerName);
        text = config.fraktur ? toFraktur(raw) : raw;
        showUntil = System.currentTimeMillis() + (long) (config.seconds * 1000);
    }

    private static void draw(GuiGraphicsExtractor graphics) {
        long now = System.currentTimeMillis();
        Minecraft client = Minecraft.getInstance();
        if (now >= showUntil || client.gui.hud.isHidden()) return;

        int[] letters = text.codePoints().toArray();
        int width = 0;
        for (int cp : letters) width += client.font.width(Character.toString(cp));

        float x = (graphics.guiWidth() - width) / 2f;
        float y = graphics.guiHeight() - 72;
        Random random = new Random(now / 40); // new jitter 25 times a second

        for (int cp : letters) {
            String letter = Character.toString(cp);
            float offX = (float) ((random.nextFloat() * 2 - 1) * config.shake);
            float offY = (float) ((random.nextFloat() * 2 - 1) * config.shake);
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + offX, y + offY);
            graphics.text(client.font, Component.literal(letter), 0, 0, 0xFFFF2020, true);
            graphics.pose().popMatrix();
            x += client.font.width(letter);
        }
    }

    static String toFraktur(String input) {
        StringBuilder out = new StringBuilder();
        for (char c : input.toCharArray()) {
            int cp = c;
            if (c == 'C') cp = 0x212D;
            else if (c == 'H') cp = 0x210C;
            else if (c == 'I') cp = 0x2111;
            else if (c == 'R') cp = 0x211C;
            else if (c == 'Z') cp = 0x2128;
            else if (c >= 'A' && c <= 'Z') cp = 0x1D504 + (c - 'A');
            else if (c >= 'a' && c <= 'z') cp = 0x1D51E + (c - 'a');
            // surrogate halves (emoji, pasted fraktur) pass through unchanged
            if (cp == c) out.append(c);
            else out.appendCodePoint(cp);
        }
        return out.toString();
    }
}
