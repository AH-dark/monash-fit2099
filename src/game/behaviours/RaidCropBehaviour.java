package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.PeckCropAction;
import game.areas.MapCells;
import game.events.EventKind;
import game.events.WardSurvey;
import game.grounds.crops.Crop;

import java.util.Objects;

/**
 * Leads a raider to the nearest crop that no ward protects from crows, and eats it
 * once the raider is standing on it.
 */
public class RaidCropBehaviour implements Behaviour<Actor, Action> {
    private final WardSurvey wards;

    /**
     * Creates the behaviour.
     *
     * @param wards finds the wards that keep crows away
     */
    public RaidCropBehaviour(WardSurvey wards) {
        this.wards = Objects.requireNonNull(wards);
    }

    /**
     * Eats the crop underfoot if it is unprotected, otherwise takes one step that
     * brings the raider closer to the nearest unprotected crop.
     *
     * @param raider the actor raiding the crops
     * @param location the raider's current tile
     * @return the action to take, or null if there is no reachable unprotected crop
     */
    @Override
    public Action operate(Actor raider, Location location) {
        if (isUnguardedCrop(location)) {
            return new PeckCropAction(location);
        }
        Location prey = nearestUnguardedCrop(location);
        if (prey == null) {
            return null;
        }
        Exit bestStep = null;
        int bestDistance = distance(location, prey);
        for (Exit exit : location.getExits()) {
            Location step = exit.getDestination();
            int stepDistance = distance(step, prey);
            if (stepDistance < bestDistance && step.canActorEnter(raider)) {
                bestStep = exit;
                bestDistance = stepDistance;
            }
        }
        if (bestStep == null) {
            return null;
        }
        return bestStep.getDestination().getMoveAction(raider, bestStep.getName(), bestStep.getHotKey());
    }

    private boolean isUnguardedCrop(Location location) {
        return location.getGroundAs(Crop.class) != null && !wards.isGuarded(EventKind.CROWS, location);
    }

    private Location nearestUnguardedCrop(Location from) {
        Location nearest = null;
        int nearestDistance = Integer.MAX_VALUE;
        for (Location candidate : MapCells.of(from.map())) {
            int candidateDistance = distance(from, candidate);
            if (candidateDistance < nearestDistance && isUnguardedCrop(candidate)) {
                nearest = candidate;
                nearestDistance = candidateDistance;
            }
        }
        return nearest;
    }

    private static int distance(Location a, Location b) {
        return Math.max(Math.abs(a.x() - b.x()), Math.abs(a.y() - b.y()));
    }
}
