package fr.ninesliced.shotcave.tool;

import java.util.Random;

public class AmountRange {
    private final GameMath math;
    private final double min;
    private final double max;

    public AmountRange(double min, double max) {
        this.min = min;
        this.max = max;
        this.math = new GameMath(new Random());
    }

    public int getRandomIntAmount() {
        double amount;
        if (this.max - this.min < 0.000001) {
            amount = this.max;
        } else {
            amount = this.math.randDouble(this.min, this.max);
        }

        int amountInt = (int) Math.floor(amount);
        if (this.math.randDoubleUnit() <= (amount % 1d)) {
            amountInt += 1;
        }

        return amountInt;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }
}
