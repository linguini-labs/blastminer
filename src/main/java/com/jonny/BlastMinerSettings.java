package com.jonny;

public final class BlastMinerSettings {
    private static volatile float radiusI = 1.98f;
    private static volatile float radiusII = 2.27f;
    private static volatile float radiusIII = 2.80f;
    private static volatile int durabilityI = 6;
    private static volatile int durabilityII = 12;
    private static volatile int durabilityIII = 24;

    public static float getRadius(int level) {
        return switch (level) {
            case 1 -> radiusI;
            case 2 -> radiusII;
            case 3 -> radiusIII;
            default -> level;
        };
    }

    public static int getDurability(int level) {
        return switch (level) {
            case 1 -> durabilityI;
            case 2 -> durabilityII;
            case 3 -> durabilityIII;
            default -> level;
        };
    }
}
