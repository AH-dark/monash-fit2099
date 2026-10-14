package game.actors.creatures.mossback;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.DropAction;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.CreatureSurroundings;
import game.behaviours.RetreatBehaviour;

import java.util.List;

/**
 * Disarms adjacent actors on entry and chooses safer escape routes on ordinary turns.
 * One distant observer allows camouflage; isolation with abundant food allows foraging.
 */
final class RetreatingState implements MossbackState {
    private final RetreatBehaviour behaviour = new RetreatBehaviour();

    @Override
    public String name() {
        return "Retreating";
    }

    @Override
    public MossbackState next(CreatureSurroundings surroundings) {
        if (surroundings.neighbours().size() == 1 && surroundings.adjacentActors().isEmpty()
                && surroundings.safeExitCount() >= 2) {
            return new CamouflagedState();
        }
        if (surroundings.neighbours().isEmpty() && surroundings.safeExitCount() >= 2
                && surroundings.hasFoodPatches()) {
            return new ForagingState();
        }
        return this;
    }

    @Override
    public String enter(Actor creature, Location location) {
        int dropped = 0;
        for (Location tile : new CreatureSurroundings(creature, location).adjacentActors()) {
            Actor holder = tile.getActor();
            for (Item item : List.copyOf(holder.getInventory().getItems())) {
                DropAction drop = item.getDropAction(holder);
                if (drop != null) {
                    drop.execute(holder, location.map());
                    dropped++;
                }
            }
        }
        return creature + " lashes out with its vines, disarming " + dropped + " carried items.";
    }

    @Override
    public Action operate(Actor entity, Location location) {
        return behaviour.operate(entity, location);
    }
}
