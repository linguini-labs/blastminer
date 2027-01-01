package com.jonny.client;

import com.jonny.BlastMiner;
import com.jonny.BlastMinerSettings;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

public class BlastMinerSettingsScreen extends Screen {

    private RadiusSlider sliderI;
    private RadiusSlider sliderII;
    private RadiusSlider sliderIII;

    private int SLIDER_WIDTH = 200;
    private double INCREMENT = 0.01;
    private int BUTTON_SIZE = 20;
    private int BUTTON_SPACE = 5;

    public BlastMinerSettingsScreen() {
        super(Component.literal("Blast Miner Settings"));
    }

    private RadiusSlider addRadiusRow(
            int y,
            int level,
            double min,
            double max) {
        int center = super.width / 2;
        RadiusSlider slider = new RadiusSlider(center - SLIDER_WIDTH / 2, y, SLIDER_WIDTH, level, min, max);
        BlastMiner.LOGGER.debug("Expected X: " + (center - SLIDER_WIDTH / 2));
        BlastMiner.LOGGER.debug("Actual X: " + slider.getX());
        super.addRenderableWidget(slider);
        Button minus = Button.builder(Component.literal("-"), button -> slider.adjust(-INCREMENT))
                .bounds(center - (SLIDER_WIDTH / 2 + BUTTON_SPACE + BUTTON_SIZE), y, BUTTON_SIZE, BUTTON_SIZE)
                .build();
        super.addRenderableWidget(minus);

        Button plus = Button.builder(Component.literal("+"), button -> slider.adjust(INCREMENT))
                .bounds(center + SLIDER_WIDTH / 2 + BUTTON_SPACE, y, BUTTON_SIZE, BUTTON_SIZE)
                .build();
        super.addRenderableWidget(plus);

        return slider;
    }

    private static Component particleLabel(SimpleParticleType particle) {
        var id = BuiltInRegistries.PARTICLE_TYPE.getKey(particle);
        if (id == null)
            return Component.literal("Unknown");
        return Component.literal(id.getPath().replace('_', ' '));

    }

    @Override
    protected void init() {
        int center = super.width / 2;
        int top = super.height / 2 - 55;

        sliderI = addRadiusRow(top, 1, 1.0, 4.0);
        sliderII = addRadiusRow(top + 1 * (BUTTON_SIZE + BUTTON_SPACE), 2, 1.0, 4.0);
        sliderIII = addRadiusRow(top + 2 * (BUTTON_SIZE + BUTTON_SPACE), 3, 1.0, 4.0);

        Button reset = Button.builder(Component.literal("Reset"), button -> {
            BlastMinerSettings.reset();
            sliderI.refresh();
            sliderII.refresh();
            sliderIII.refresh();
        })
                .bounds(center - SLIDER_WIDTH / 2, top + 85, 95, 20)
                .build();

        super.addRenderableWidget(reset);

        Button done = Button.builder(Component.literal("Done"), button -> super.onClose())
                .bounds(center + 5, top + 85, 95, 20)
                .build();

        super.addRenderableWidget(done);

        CycleButton<SimpleParticleType> smallButton = CycleButton.<SimpleParticleType>builder(
                BlastMinerSettingsScreen::particleLabel,
                BlastMinerSettings.smallParticle)
                .withValues(BlastMinerSettings.PARTICLES)
                .create(super.width / 2, top + 110, SLIDER_WIDTH, BUTTON_SIZE,
                        Component.literal("Small"),
                        (button, value) -> {
                            BlastMinerSettings.smallParticle = value;
                        });
        super.addRenderableWidget(smallButton);

        CycleButton<SimpleParticleType> largeButton = CycleButton.<SimpleParticleType>builder(
                BlastMinerSettingsScreen::particleLabel,
                BlastMinerSettings.largeParticle)
                .withValues(BlastMinerSettings.PARTICLES)
                .create(super.width / 2, top + 135, SLIDER_WIDTH, BUTTON_SIZE,
                        Component.literal("Large"),
                        (button, value) -> {
                            BlastMinerSettings.largeParticle = value;
                        });
        super.addRenderableWidget(largeButton);

    }
}
