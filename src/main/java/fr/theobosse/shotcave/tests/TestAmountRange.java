package fr.theobosse.shotcave.tests;

import fr.theobosse.shotcave.tool.AmountRange;
import fr.theobosse.shotcave.tool.GameMath;
import fr.theobosse.shotcave.tool.LoggerUtil;

import java.util.Random;

public class TestAmountRange {

    public static void testRand() {
//        LoggerUtil.broadcast("=== TEST RAND. ");
        double moy = 0;
        int iterations = 100000;
        GameMath math = new GameMath(new Random());

        for (int i = 0; i < iterations; i++) {
            double n = math.randDouble(2, 5);
            assert 2 <= n && n <= 5: "2 <= n <= 5: got " + n;
            moy += n;
        }
        LoggerUtil.info("1. Avg randfloat = " + (moy / ((double) iterations)));


        moy = 0;
        boolean got5 = false;
        for (int i = 0; i < iterations; i++) {
            int n = math.randInt(-23, 5);
            assert -23 <= n && n <= 5: "-23 <= n <= 5: got " + n;
            moy += n;
            if (n == 5)
                got5 = true;
        }
        assert got5: "not 5 gotten";
        LoggerUtil.info("2. Avg randint = " + (moy / ((double) iterations)));

    }

    public static void testRange() {
//        LoggerUtil.broadcast("=== TEST RANGE. ");
//        LoggerUtil.broadcast("=== 1. ");
//        AmountRange range = new AmountRange(1, 2);
//        double moy = 0;
//        int iterations = 100000;
//        int nb1 = 0;
//        int nb2 = 0;
//        int invalid = -1;
//        for (int i = 0; i < iterations; i++) {
//            int n = range.getRandomIntAmount();
//            if (n == 1)
//                nb1++;
//            else if (n == 2)
//                nb2++;
//            else
//                invalid = n;
//            moy += n;
//        }
//        assert invalid ==-1 :("1. INVALID NUMBER " + invalid);
//        LoggerUtil.info("1. TEST RANGE : " + nb1 + ", " + nb2 + ", moy=" + (moy / ((double) iterations)));
//
//        LoggerUtil.broadcast("=== 2. ");
//        range = new AmountRange(0, 2.1);
//        int nb0 = 0;
//        nb1 = 0;
//        nb2 = 0;
//        int nb3 = 0;
//        moy = 0;
//        invalid = -1;
//        for (int i = 0; i < iterations; i++) {
//            int n = range.getRandomIntAmount(iterations - i < 20);
//            if (n == 0)
//                nb0++;
//            else if (n == 1)
//                nb1++;
//            else if (n == 2)
//                nb2++;
//            else if (n == 3)
//                nb3++;
//            else
//                invalid = n;
//            moy += n;
//        }
//        assert invalid == -1: ("2. INVALID NUMBER " + invalid);
//        LoggerUtil.info("2. TEST RANGE : " + nb0 + ", " + nb1 + ", " + nb2 + ", " + nb3 + ", moy=" + (moy / ((double) iterations)));
//
//
//        LoggerUtil.broadcast("=== 3. ");
//        range = new AmountRange(1, 1.5);
//        nb1 = 0;
//        nb2 = 0;
//        moy = 0;
//        invalid = -1;
//        for (int i = 0; i < iterations; i++) {
//            int n = range.getRandomIntAmount();
//            if (n == 1)
//                nb1++;
//            else if (n == 2)
//                nb2++;
//            else
//                invalid = n;
//            moy += n;
//        }
//        assert invalid == -1: ("3. INVALID NUMBER " + invalid);
//        LoggerUtil.info("3. TEST RANGE : " + nb1 + ", " + nb2 + ", moy=" + (moy / ((double) iterations)));
    }

}
