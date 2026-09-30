package game.capabilities;

import game.coatings.Coating;

/**
 * A contract for objects that can hold a coating.
 */
public interface Coatable {

    /**
     * Applies a coating to this object, replacing any existing coating.
     *
     * @param coating the new coating
     */
    void applyCoating(Coating coating);
}