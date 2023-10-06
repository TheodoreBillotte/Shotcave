package fr.theobosse.roguelike.tools;

import org.bukkit.util.EulerAngle;
import org.joml.Vector2i;

import java.util.Random;

public class GameMath {
    public static int randint(Vector2i vector) {
        return randint(vector.x, vector.y);
    }

    public static int randint(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("max must be greater than min");
        }

        Random r = new Random();
        return r.nextInt((max - min) + 1) + min;
    }

    public static float randFloat(float min, float max) {
        return ((float) randDouble(min, max));
    }

    public static double randDouble(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("max must be greater than min");
        }

        Random r = new Random();
        return r.nextDouble((max - min) + 1) + min;
    }

    /**
     * Returns a random double in the range [-1, 1[
     */
    public static double randomDouble() {
        return new Random().nextDouble() * 2 - 1;
    }

    public static int clamp(int val, int min, int max) {
        return Math.min(Math.max(val, min), max);
    }

    public static double clamp(double val, double min, double max) {
        if (Double.isNaN(val))
            return min;
        return Math.min(Math.max(val, min), max);
    }

    public static float clamp(float val, float min, float max) {
        return Math.min(Math.max(val, min), max);
    }


    /**
     * Returns a EulerAngle in radians from degree input.
     */
    public static EulerAngle degEulerAngles(float x, float y, float z) {
        return new EulerAngle(Math.toRadians(x), Math.toRadians(y), Math.toRadians(z));
    }
}
