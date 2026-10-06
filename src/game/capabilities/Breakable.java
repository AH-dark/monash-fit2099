package game.capabilities;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.positions.Location;

/**
 * A capability for anything that can be broken apart by a suitable tool.
 *
 * <p>Both grounds and items may be breakable, so this contract deliberately says
 * nothing about where the breakable thing lives. The caller supplies the location
 * the consequences should be centred on, which lets an item be broken either where
 * it lies or at the location of the actor carrying it.
 * Created by:
 *
 * @author Haoran Qin
 * Modified by:
 */
public interface Breakable {
    /**
     * Breaks this thing apart and applies whatever consequences follow.
     *
     * @param actor the actor doing the breaking
     * @param epicentre the location the consequences are centred on
     * @return a description of what happened
     */
    String breakApart(Actor actor, Location epicentre);
}
