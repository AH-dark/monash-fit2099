package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.behaviours.Behaviour;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A behaviour that moves an actor to a random enterable adjacent location.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public class WanderBehaviour implements Behaviour<Actor, Action> {
    private final Random random;

    /**
     * Constructor using a new random number generator.
     */
    public WanderBehaviour() {
        this(new Random());
    }

    /**
     * Constructor using an injectable random number generator.
     *
     * @param random the random number generator used to select a move
     */
    public WanderBehaviour(Random random) {
        this.random = random;
    }

    /**
     * Selects a random valid move from the actor's current location.
     *
     * @param entity the actor that will move
     * @param location the actor's current location
     * @return a move action, or null when no adjacent location is enterable
     */
    @Override
    public Action operate(Actor entity, Location location) {
        List<Action> moves = new ArrayList<>();
        for (Exit exit : location.getExits()) {
            if (exit.getDestination().canActorEnter(entity)) {
                Action move = exit.getDestination()
                        .getMoveAction(entity, exit.getName(), exit.getHotKey());
                if (move != null) {
                    moves.add(move);
                }
            }
        }
        if (moves.isEmpty()) {
            return null;
        }
        return moves.get(random.nextInt(moves.size()));
    }
}
