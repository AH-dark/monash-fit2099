package game.actors.creatures.mossback;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.CreatureSurroundings;
import game.behaviours.ForagingBehaviour;

import java.util.List;

/**
 * Rakes nearby produce into inventory on entry, then seeks and eats fresh produce.
 * A manageable group provokes guarding; an overwhelming threat provokes retreat.
 */
final class ForagingState implements MossbackState {
    private final ForagingBehaviour behaviour = new ForagingBehaviour();

    @Override
    public String name() {
        return "Foraging";
    }

    @Override
    public MossbackState next(CreatureSurroundings surroundings) {
        if (surroundings.canDisarmAndRetreat()) {
            return new RetreatingState();
        }
        if (!surroundings.isWounded() && surroundings.neighbours().size() >= 2
                && surroundings.safeExitCount() > 0 && !surroundings.ignitionTargets().isEmpty()) {
            return new GuardingState();
        }
        return this;
    }

    @Override
    public String enter(Actor creature, Location location) {
        int gathered = 0;
        for (Location tile : location.getNearbyLocations(1)) {
            if (!CreatureSurroundings.canEnter(creature, tile)) {
                continue;
            }
            for (Item item : List.copyOf(tile.getItems())) {
                if (CreatureSurroundings.isEdible(item)) {
                    tile.removeItem(item);
                    creature.getInventory().add(item);
                    gathered++;
                }
            }
        }
        return creature + " rakes " + gathered + " nearby produce into its food cache.";
    }

    @Override
    public Action operate(Actor entity, Location location) {
        return behaviour.operate(entity, location);
    }
}
