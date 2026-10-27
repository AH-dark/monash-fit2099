package game.actors.creatures;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.behaviours.CurseBehaviour;
import game.items.potions.MysteryPotion;
import game.items.potions.RevivingPotion;
import game.items.potions.SmokePotion;
import game.weapons.Curse;

import java.util.List;

/**
 * A hostile Witch who lives in the mines.
 * <p>
 * She curses the Farmer whenever he comes within two tiles, inflicting damage and
 * Rotting, and otherwise wanders. She carries one of each potion, and drops them all
 * where she falls when she is knocked out, so the Farmer can pick them up.
 */

public class Witch extends HostileCreature {
    /**
     * Constructor for a Witch.
     *
     * @param name the hostile creature's name
     * @param displayChar the character representing the hostile creature
     * @param hitPoints the hostile creature's maximum health
     */
    protected Witch(String name, char displayChar, int hitPoints) {
        super("Witch", 'W', 40);
        setIntrinsicWeapon(new Curse());
        addBehaviour(0, new CurseBehaviour());
        getInventory().add(new SmokePotion());
        getInventory().add(new RevivingPotion());
        getInventory().add(new MysteryPotion());
    }

    /**
     * Drops the Witch's potions, then lets her be removed as usual when she is
     * knocked out by another actor.
     *
     * @param otherActor the actor who knocked her out
     * @param map the map she was on
     * @return a description of what happened
     */
    @Override
    public String unconscious(Actor otherActor, GameMap map) {
        String dropped = dropPotions(map);
        return super.unconscious(otherActor, map) + dropped;
    }

    /**
     * Moves everything the Witch is carrying onto the tile where she stands.
     *
     * @param map the map she is on
     * @return a description of what was dropped, or an empty string if nothing was
     */
    private String dropPotions(GameMap map) {
        List<Item> carried = List.copyOf(getInventory().getItems());
        if (carried.isEmpty() || !map.contains(this)) {
            return "";
        }
        Location here = map.locationOf(this);
        for (Item item : carried) {
            getInventory().remove(item);
            here.addItem(item);
        }
        return ". The Witch drops " + carried + ".";
    }
}
