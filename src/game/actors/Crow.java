package game.actors;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.FlyAwayAction;
import game.behaviours.RaidCropBehaviour;
import game.behaviours.WanderBehaviour;
import game.capabilities.ActorAbility;
import game.events.WardSurvey;

import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * A crow that lands on the farm during a crow raid.
 *
 * <p>It heads for the nearest unprotected crop and eats it. If it finds nothing to
 * eat it wanders, and it gives up and flies away after a few turns. The farmer can
 * shoo it away at any time.
 */
public class Crow extends Actor {
    /**
     * How many turns a crow stays on the farm before giving up.
     */
    public static final int DEFAULT_STAY = 8;
    private static final int HIT_POINTS = 5;

    private final Map<Integer, Behaviour<Actor, Action>> behaviours = new TreeMap<>();
    private int turnsLeft = DEFAULT_STAY;

    /**
     * Creates a crow.
     *
     * @param wards finds the wards that keep crows away from crops
     * @param random decides where the crow wanders
     */
    public Crow(WardSurvey wards, Random random) {
        super("Crow", '^', HIT_POINTS);
        this.behaviours.put(1, new RaidCropBehaviour(wards));
        this.behaviours.put(2, new WanderBehaviour(random));
    }

    /**
     * Flies away once its stay is over; otherwise raids crops, or wanders when there
     * are none to raid.
     *
     * @param actions the actions available to the crow
     * @param lastAction the crow's previous action
     * @param map the map the crow is on
     * @param display the display
     * @return the crow's action this turn
     */
    @Override
    public Action playTurn(ActionList actions, Action lastAction, GameMap map, Display display) {
        if (!this.isConscious()) {
            this.unconscious(map);
            return new DoNothingAction();
        }
        turnsLeft--;
        if (turnsLeft <= 0) {
            return new FlyAwayAction(this);
        }
        for (Behaviour<Actor, Action> behaviour : behaviours.values()) {
            Action action = behaviour.operate(this, map.locationOf(this));
            if (action != null) {
                return action;
            }
        }
        return new DoNothingAction();
    }

    /**
     * Lets the farmer shoo the crow away.
     *
     * @param otherActor the actor next to the crow
     * @param direction the direction of the crow from that actor
     * @param map the map both actors are on
     * @return a shoo action for the farmer, otherwise nothing
     */
    @Override
    public ActionList allowableActions(Actor otherActor, String direction, GameMap map) {
        ActionList actions = new ActionList();
        if (otherActor.hasAbility(ActorAbility.FARMER)) {
            actions.add(new FlyAwayAction(this));
        }
        return actions;
    }
}
