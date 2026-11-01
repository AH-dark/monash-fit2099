package game.support;

import java.util.Random;

/**
 * A stub {@link Random} that returns a fixed sequence of values, so random outcomes
 * become deterministic in tests. Each call to {@code nextInt(bound)} returns the next
 * value (wrapped into the bound); once the sequence runs out, the last value repeats.
 */
public class LoopingRandom extends Random {

    private final int[] values;
    private int next;

    /**
     * Creates a stub that returns the given values in order.
     *
     * @param values the values to return
     */
    public LoopingRandom(int... values) {
        this.values = values.clone();
    }

    @Override
    public int nextInt(int bound) {
        int value = values[Math.min(next, values.length - 1)];
        next++;
        return Math.floorMod(value, bound);
    }

    @Override
    public boolean nextBoolean() {
        return nextInt(2) == 1;
    }
}
