package ir.minestorm.knockback.util;

public final class MathUtil {

    private MathUtil() {}

    public static double clamp(double v, double min, double max) {
        return v < min ? min : (v > max ? max : v);
    }

    public static double round3(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
