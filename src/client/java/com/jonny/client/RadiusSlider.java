package com.jonny.client;

import java.util.Locale;

import com.jonny.BlastMinerSettings;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;;

public class RadiusSlider extends AbstractSliderButton {
    private final int level;
    private final double min;
    private final double max;

    public RadiusSlider(
            int x,
            int y,
            int width,
            int level,
            double min,
            double max) {
        super(x, y, width, 20, Component.empty(), 0.0);
        this.level = level;
        this.min = min;
        this.max = max;

        refresh();
    }

    private float getRadius() {
        double radius = min + super.value * (max - min);
        return Math.round(radius * 100) / 100.f;
    }

    @Override
    protected void updateMessage() {
        String text = String.format(Locale.ROOT, "Blast Miner %d: %.2f", level, getRadius());
        setMessage(Component.literal(text));
    }

    @Override
    protected void applyValue() {
        BlastMinerSettings.setRadius(level, getRadius());
    }

    public void refresh() {
        double radius = BlastMinerSettings.getRadius(level);
        super.value = normalized(radius);
        updateMessage();

    }

    public void adjust(double amount) {
        double radius = getRadius() + amount;
        super.setValue(normalized(Math.clamp(radius, min, max)));
    }

    private double normalized(double radius) {
        return (radius - min) / (max - min);
    }
}
