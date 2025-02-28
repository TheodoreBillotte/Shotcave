package fr.ninesliced.shotcave.tool;

import fr.ninesliced.shotcave.api.game.IGame;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;
import org.joml.Vector2i;

import java.util.Random;

public class GameMath {

    private final Random random;

    public GameMath() {
        this.random = null;
    }

    public GameMath(Random random) {
        this.random = random;
    }

    public GameMath(IGame game) {
        this.random = game.getRandom();
    }

    public int randInt(Vector2i vector) {
        return randInt(vector.x, vector.y);
    }

    public int randInt(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("max must be greater than min");
        }

        return random.nextInt((max - min) + 1) + min;
    }

    public float randFloat(float min, float max) {
        return ((float) randDouble(min, max));
    }

    /**
     * Returns a pseudorandomly chosen double value between min (inclusive) and max (exclusive).
     * @param min The lower range (inclusive)
     * @param max The upper range (exclusive)
     * @return
     */
    public double randDouble(double min, double max) {
        if (min > max) {
            throw new IllegalArgumentException("max must be greater than min");
        }

        return random.nextDouble((max - min)) + min;
    }

    /**
     * Returns a random double in the range [-1, 1[
     */
    public double randDoubleUnitPolar() {
        return random.nextDouble() * 2 - 1;
    }

    /**
     * Returns a random double in the range [0, 1[
     */
    public double randDoubleUnit() {
        return random.nextDouble();
    }

    public int clamp(int val, int min, int max) {
        return Math.min(Math.max(val, min), max);
    }

    public double clamp(double val, double min, double max) {
        if (Double.isNaN(val))
            return min;
        return Math.min(Math.max(val, min), max);
    }

    public float clamp(float val, float min, float max) {
        return Math.min(Math.max(val, min), max);
    }


    /**
     * Returns an EulerAngle in radians from degree input.
     */
    public EulerAngle degEulerAngles(float x, float y, float z) {
        return new EulerAngle(Math.toRadians(x), Math.toRadians(y), Math.toRadians(z));
    }

    /**
     * Returns a vector of x, y, z points following the gaussian distribution.
     */
    public Vector gaussianVector() {
        Vector vector = new Vector(randomGaussian(), randomGaussian(), randomGaussian());
        if (vector.length() == 0) {
            return gaussianVector();
        }
        return vector.normalize();
    }

    public double randomGaussian() {
        return random.nextGaussian();
    }

    public int getRandomIntAmount(double min, double max) {
        double amount;
        if (max - min < 0.000001) {
            amount = max;
        } else {
            amount = this.randDouble(min, max);
        }

        int amountInt = (int) Math.floor(amount);
        if (this.randDoubleUnit() <= (amount % 1d)) {
            amountInt += 1;
        }

        return amountInt;
    }
}
