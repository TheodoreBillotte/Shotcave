package fr.ninesliced.shotcave.game.chemistry.effect;

import fr.ninesliced.shotcave.api.object.chemistry.IGameEffect;
import fr.ninesliced.shotcave.object.chemistry.GameEffect;
import fr.ninesliced.shotcave.tool.GameUtil;

//public class GameEffectInstance {
//    private final GameEffect effect;
//    private final int durationTicks;
//    private final double probability;
//    private final long startTime;
//    private int iterations = 0;
//
//    public GameEffectInstance(GameEffectParameters effectParams) {
//        if (effectParams.effect() == null)
//            throw new NullPointerException("effect is null");
//        this.effect = effectParams.effect();
//        this.durationTicks = effectParams.durationTicks();
//        this.probability = effectParams.probability();
//
//        this.startTime = System.currentTimeMillis();
//    }
//
//    public void addIteration() {
//        this.iterations += 1;
//    }
//
//    public int getIterations() {
//        return iterations;
//    }
//
//
//    public int getDurationTicks() {
//        return durationTicks;
//    }
//    public long getDurationMillis() {
//        return GameUtil.ticksToMillis(durationTicks);
//    }
//    public long getElapsedMillis() {
//        return System.currentTimeMillis() - this.getStartTime();
//    }
//    public int getElapsedTicks() {
//        return GameUtil.millisToTicks(this.getElapsedMillis());
//    }
//    public long getRemainingMillis() {
//        return this.getDurationMillis() - this.getElapsedMillis();
//    }
//    public int getRemainingTicks() {
//        return GameUtil.millisToTicks(this.getRemainingMillis());
//    }
//
//
//    public IGameEffect getEffect() {
//        return effect;
//    }
//
//    public double getProbability() {
//        return probability;
//    }
//
//    public long getStartTime() {
//        return startTime;
//    }
//}
