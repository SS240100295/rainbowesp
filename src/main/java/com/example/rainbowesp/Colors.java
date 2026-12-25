package com.example.rainbowesp;

import net.minecraft.util.Mth;

public final class Colors {
    private Colors() {}

    /** Opaque ARGB colour. The offset shifts along the rainbow. */
    public static int get(float offset) {
        Config c = Config.get();
        float h = c.hue;
        if (c.rainbow) {
            h = (float) ((System.currentTimeMillis() % 1_000_000L) / 1000.0 * c.speed) + offset;
        }
        h = h - (float) Math.floor(h);
        return 0xFF000000 | Mth.hsvToRgb(Math.min(h, 0.999f), c.saturation, 1.0f);
    }
}
