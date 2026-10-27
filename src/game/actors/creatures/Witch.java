package game.actors.creatures;

public class Witch extends HostileCreature{
    /**
     * Constructor for a Witch.
     *
     * @param name        the hostile creature's name
     * @param displayChar the character representing the hostile creature
     * @param hitPoints   the hostile creature's maximum health
     */
    protected Witch(String name, char displayChar, int hitPoints) {
        super(name, displayChar, hitPoints);
    }
}
