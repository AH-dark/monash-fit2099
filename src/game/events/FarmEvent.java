package game.events;

import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;

import java.util.*;

/**
 * Something that happens to the farm during the night, such as a crow raid or a
 * lightning strike.
 *
 * <p>Every event unfolds in the same order: it chooses the tiles it aims at, then
 * for each tile a ward covering it intercepts the event if one exists; otherwise
 * the event strikes the tile. Subclasses only supply the targets and the strike.
 */
public abstract class FarmEvent {
    /**
     * The source of randomness for choosing targets and outcomes.
     */
    protected final Random random;
    private final EventKind kind;
    private final WardSurvey wards;

    /**
     * Creates an event of the given kind.
     *
     * @param kind the kind of this event, which wards use to decide whether they counter it
     * @param wards finds the wards that protect a tile
     * @param random the source of randomness
     */
    protected FarmEvent(EventKind kind, WardSurvey wards, Random random) {
        this.kind = Objects.requireNonNull(kind);
        this.wards = Objects.requireNonNull(wards);
        this.random = Objects.requireNonNull(random);
    }

    /**
     * Returns the kind of this event.
     *
     * @return the event kind
     */
    public final EventKind kind() {
        return kind;
    }

    /**
     * Returns the warning given at dusk, before the event strikes.
     *
     * @return the forecast for this event
     */
    public abstract String forecast();

    /**
     * Lets the event play out on a map.
     *
     * @param map the map the event happens on
     * @return one message per targeted tile, or a single message if there was nothing to target
     */
    public final List<String> unfold(GameMap map) {
        List<String> report = new ArrayList<>();
        for (Location target : chooseTargets(map)) {
            Optional<GuardPost> guard = wards.guardFor(kind, target);
            report.add(guard.isPresent() ? guard.get().intercept(kind, target) : strike(target));
        }
        if (report.isEmpty()) {
            report.add(quietOutcome());
        }
        return report;
    }

    /**
     * Returns the ward finder shared with the things this event creates.
     *
     * @return the ward finder
     */
    protected final WardSurvey wards() {
        return wards;
    }

    /**
     * Chooses the tiles this event aims at.
     *
     * @param map the map the event happens on
     * @return the target tiles, possibly empty
     */
    protected abstract List<Location> chooseTargets(GameMap map);

    /**
     * Applies this event to a tile that no ward protects.
     *
     * @param target the tile to strike
     * @return a description of what happened
     */
    protected abstract String strike(Location target);

    /**
     * Describes the night when the event found nothing to aim at.
     *
     * @return a description of the uneventful night
     */
    protected abstract String quietOutcome();

    /**
     * Picks distinct tiles at random.
     *
     * @param pool the tiles to choose from
     * @param count the maximum number of tiles to pick
     * @return up to {@code count} distinct tiles from the pool, in the order they were picked
     */
    protected final List<Location> pickAtRandom(List<Location> pool, int count) {
        List<Location> remaining = new ArrayList<>(pool);
        List<Location> picked = new ArrayList<>();
        while (picked.size() < count && !remaining.isEmpty()) {
            picked.add(remaining.remove(random.nextInt(remaining.size())));
        }
        return picked;
    }
}
