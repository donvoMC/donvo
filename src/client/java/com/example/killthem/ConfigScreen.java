package com.example.killthem;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private EditBox message, seconds, shake;

    public ConfigScreen() {
        super(Component.literal("Kill Them settings"));
    }

    @Override
    protected void init() {
        Config c = KillThem.config;
        int x = width / 2 - 100;
        message = box(x, 50, 100, c.message);
        seconds = box(x, 90, 8, String.valueOf(c.seconds));
        shake = box(x, 130, 8, String.valueOf(c.shake));

        addRenderableWidget(Button.builder(fontLabel(), button -> {
            c.fraktur = !c.fraktur;
            button.setMessage(fontLabel());
        }).bounds(x, 160, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Save and preview"), button -> {
            apply();
            KillThem.show("Steve");
            onClose();
        }).bounds(x, 185, 200, 20).build());
    }

    private EditBox box(int x, int y, int max, String value) {
        EditBox box = new EditBox(font, x, y, 200, 20, Component.empty());
        box.setMaxLength(max);
        box.setValue(value);
        return addRenderableWidget(box);
    }

    private Component fontLabel() {
        return Component.literal("Gothic font: " + (KillThem.config.fraktur ? "ON" : "OFF"));
    }

    private void apply() {
        Config c = KillThem.config;
        c.message = message.getValue();
        c.seconds = parse(seconds.getValue(), c.seconds, 30);
        c.shake = parse(shake.getValue(), c.shake, 10);
        c.save();
    }

    private static double parse(String s, double fallback, double max) {
        try {
            double d = Double.parseDouble(s.trim());
            return Double.isFinite(d) ? Math.max(0, Math.min(max, d)) : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void onClose() {
        apply();
        super.onClose();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int x = width / 2 - 100;
        graphics.centeredText(font, title, width / 2, 15, 0xFFFFFFFF);
        graphics.text(font, "Message ({player} = their name)", x, 39, 0xFFAAAAAA, true);
        graphics.text(font, "Seconds on screen", x, 79, 0xFFAAAAAA, true);
        graphics.text(font, "Shake strength (0 = still)", x, 119, 0xFFAAAAAA, true);
    }
}
