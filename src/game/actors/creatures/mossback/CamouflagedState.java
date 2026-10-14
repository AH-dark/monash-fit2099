package game.actors.creatures.mossback;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.CreatureSurroundings;
import game.statuses.Rotting;

/**
 * Holds position, retreating from an overwhelming threat or emerging for abundant food.
 * Entering camouflage releases toxic spores throughout the two-tile neighbourhood.
 */
final class CamouflagedState implements MossbackState {
    @Override
    public String name() {
        return "Camouflaged";
    }

    @Override
    public MossbackState next(CreatureSurroundings surroundings) {
        if (surroundings.canDisarmAndRetreat()) {
            return new RetreatingState();
        }
        if (surroundings.adjacentActors().isEmpty() && surroundings.safeExitCount() >= 2
                && surroundings.hasFoodPatches()) {
            return new ForagingState();
        }
        return this;
    }

    @Override
    public String enter(Actor creature, Location location) {
        int affected = 0;
        for (Location tile : new CreatureSurroundings(creature, location).neighbours()) {
            Actor target = tile.getActor();
            target.hurt(5);
            for (Rotting poison : target.statusesOf(Rotting.class)) {
                target.removeStatus(poison);
            }
            if (target.isConscious()) {
                target.addStatus(new Rotting(3));
            } else {
                target.unconscious(creature, location.map());
            }
            affected++;
        }
        return creature + " releases toxic spores over " + affected + " nearby actors.";
    }

    @Override
    public Action operate(Actor entity, Location location) {
        return new DoNothingAction();
    }
}
