package fr.theobosse.roguelike.tools;

import org.bukkit.util.EulerAngle;

import java.util.Random;

public class GameMath {
    public static int randint(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("max must be greater than min");
        }

        Random r = new Random();
        return r.nextInt((max - min) + 1) + min;
    }

    public static double randomDouble() {
        return Math.random() * 2 - 1;
    }

    public static int clamp(int val, int min, int max) {
        return Math.max(Math.min(val, max), min);
    }

    public static double clamp(double val, double min, double max) {
        return Math.max(Math.min(val, max), min);
    }

    public static EulerAngle degEulerAngles(float x, float y, float z) {
        return new EulerAngle(Math.toRadians(x), Math.toRadians(y), Math.toRadians(z));
    }
}
