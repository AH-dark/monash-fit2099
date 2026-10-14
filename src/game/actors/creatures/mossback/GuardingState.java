package game.actors.creatures.mossback;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.AttackBehaviour;
import game.behaviours.CreatureSurroundings;
import game.items.Fire;

/**
 * Ignites adjacent intruders on entry and attacks an adjacent farmer on ordinary turns.
 * Withdrawn intruders permit camouflage; overwhelming threats trigger a retreat.
 */
final class GuardingState implements MossbackState {
    private final AttackBehaviour behaviour = new AttackBehaviour();

    @Override
    public String name() {
        return "Guarding";
    }

    @Override
    public MossbackState next(CreatureSurroundings surroundings) {
        if (surroundings.canDisarmAndRetreat()) {
            return new RetreatingState();
        }
        int nearby = surroundings.neighbours().size();
        if (nearby >= 1 && nearby <= 2 && surroundings.adjacentActors().isEmpty()
                && surroundings.safeExitCount() >= 2) {
            return new CamouflagedState();
        }
        return this;
    }

    @Override
    public String enter(Actor creature, Location location) {
        int ignited = 0;
        for (Location tile : new CreatureSurroundings(creature, location).ignitionTargets()) {
            tile.addItem(new Fire(2, 5, 3));
            ignited++;
        }
        return creature + " ignites " + ignited + " intruder tiles, leaving empty exits clear.";
    }

    @Override
    public Action operate(Actor entity, Location location) {
        return behaviour.operate(entity, location);
    }
}
