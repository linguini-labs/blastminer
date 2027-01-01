package com.jonny;

public final class BlastMinerSettings {
    public static volatile float radiusI = 1.90f;
    public static volatile float radiusII = 2.50f;
    public static volatile float radiusIII = 3.20f;

    public static float getRadius(int level) {
        return switch (level) {
            case 1 -> radiusI;
            case 2 -> radiusII;
            case 3 -> radiusIII;
            default -> level;
        };
    }

    public static void setRadius(int level, float radius) {
        switch (level) {
            case 1 -> radiusI = radius;
            case 2 -> radiusII = radius;
            case 3 -> radiusIII = radius;
        }
    }

    public static void reset() {
        radiusI = 1.90f;
        radiusII = 2.50f;
        radiusIII = 3.20f;
    }
}
