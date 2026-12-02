package com.yourname.cwebplacement;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ConfigScreen extends Screen {
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SPACING = 24;

    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Cweb Placement"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ModConfig cfg = ModConfig.get();
        int centerX = this.width / 2 - BUTTON_WIDTH / 2;
        int startY = this.height / 2 - 70;

        Button titleButton = Button.builder(this.title, b -> {})
                .bounds(centerX, startY - 30, BUTTON_WIDTH, BUTTON_HEIGHT).build();
        titleButton.active = false;
        this.addRenderableWidget(titleButton);

        int y = startY;
        addToggle(centerX, y, "Cobweb Placement", () -> cfg.cobwebPlacementEnabled, v -> cfg.cobwebPlacementEnabled = v);
        y += SPACING;
        addToggle(centerX, y, "No Switch Cooldown", () -> cfg.noItemSwitchCooldownEnabled, v -> cfg.noItemSwitchCooldownEnabled = v);
        y += SPACING;
        addToggle(centerX, y, "No Air Mining Penalty", () -> cfg.noAirMiningPenaltyEnabled, v -> cfg.noAirMiningPenaltyEnabled = v);
        y += SPACING;
        addToggle(centerX, y, "Sneak Water Placement", () -> cfg.waterPlacementEnabled, v -> cfg.waterPlacementEnabled = v);
        y += SPACING;
        addToggle(centerX, y, "No Cobweb Slow", () -> cfg.noCobwebSlowEnabled, v -> cfg.noCobwebSlowEnabled = v);
        y += SPACING + 6;

        this.addRenderableWidget(Button.builder(Component.literal("Close"), b -> this.onClose())
                .bounds(centerX, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
    }

    private void addToggle(int x, int y, String name, BooleanSupplier getter, Consumer<Boolean> setter) {
        this.addRenderableWidget(Button.builder(featureText(name, getter.getAsBoolean()), b -> {
            setter.accept(!getter.getAsBoolean());
            ModConfig.save();
            b.setMessage(featureText(name, getter.getAsBoolean()));
        }).bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
    }

    private static Component featureText(String name, boolean enabled) {
        Component state = enabled
                ? Component.literal("ON").withColor(0x55FF55)
                : Component.literal("OFF").withColor(0xFF5555);
        return Component.literal(name + ": ").append(state);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}
