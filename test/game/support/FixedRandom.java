package game.support;

import java.io.Serial;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * A random source that returns a scripted sequence of values, so that tests can
 * drive both branches of a chance-based rule deterministically.
 *
 * <p>Values are consumed in the order they were supplied. Running out of scripted
 * values, or scripting a value outside the requested bound, fails loudly rather
 * than silently falling back to real randomness.
 */
public class FixedRandom extends Random {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Deque<Integer> scriptedValues = new ArrayDeque<>();

    /**
     * Creates a random source that yields the given values in order.
     *
     * @param values the values {@code nextInt} should return, in order
     */
    public FixedRandom(int... values) {
        for (int value : values) {
            scriptedValues.addLast(value);
        }
    }

    /**
     * Returns the next scripted value.
     *
     * @param bound the exclusive upper bound requested by the caller
     * @return the next scripted value
     * @throws IllegalStateException if the script is exhausted or the next value
     * does not fit the requested bound
     */
    @Override
    public int nextInt(int bound) {
        if (scriptedValues.isEmpty()) {
            throw new IllegalStateException(
                    "FixedRandom ran out of scripted values; the code under test drew more than expected");
        }
        int value = scriptedValues.removeFirst();
        if (value < 0 || value >= bound) {
            throw new IllegalStateException(
                    "Scripted value " + value + " is out of range for bound " + bound);
        }
        return value;
    }

    /**
     * Returns true when the next scripted value is zero.
     *
     * @return true if the next scripted value is zero
     */
    @Override
    public boolean nextBoolean() {
        return nextInt(2) == 0;
    }
}
