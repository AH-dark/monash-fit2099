package game.support;

import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.DefaultGroundCreator;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.World;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Soil;

import java.util.Arrays;
import java.util.List;

/**
 * Shared helpers for building a small farm map in unit tests.
 */
public final class TestMaps {
    private TestMaps() {
    }

    /**
     * Builds a rectangular all-dirt map of the given size.
     *
     * @param width the map width
     * @param height the map height
     * @return a ready-to-use game map backed entirely by dirt
     * @throws Exception when the engine fails to build the map
     */
    public static GameMap dirtMap(int width, int height) throws Exception {
        GameMap map = buildDirtMap("Test", width, height);
        // Adding the map to a World wires its actorLocations, exactly as production does.
        World world = new World(new Display()) {
        };
        world.addGameMap(map);
        return map;
    }

    /**
     * Builds two all-dirt maps that share one world.
     *
     * <p>Sharing the world matters: the engine tracks every actor's location in a
     * single collection owned by the world, and only maps registered with the same
     * world can pass actors between them. Two maps built by separate calls to
     * {@link #dirtMap(int, int)} could never exchange an actor.
     *
     * @param width the width of both maps
     * @param height the height of both maps
     * @return the two maps, in the order they were registered
     * @throws Exception when the engine fails to build a map
     */
    public static List<GameMap> linkedDirtMaps(int width, int height) throws Exception {
        GameMap first = buildDirtMap("Test Above", width, height);
        GameMap second = buildDirtMap("Test Below", width, height);
        World world = new World(new Display()) {
        };
        world.addGameMap(first);
        world.addGameMap(second);
        return Arrays.asList(first, second);
    }

    /**
     * Builds an all-dirt map without registering it with a world.
     *
     * @param name the map name
     * @param width the map width
     * @param height the map height
     * @return the unregistered map
     * @throws Exception when the engine fails to build the map
     */
    private static GameMap buildDirtMap(String name, int width, int height) throws Exception {
        DefaultGroundCreator groundCreator = new DefaultGroundCreator();
        groundCreator.registerGround('.', Dirt::new);
        groundCreator.registerGround(',', Soil::new);
        groundCreator.registerGround('~', Puddle::new);

        StringBuilder row = new StringBuilder();
        for (int x = 0; x < width; x++) {
            row.append('.');
        }
        List<String> lines = new java.util.ArrayList<>();
        for (int y = 0; y < height; y++) {
            lines.add(row.toString());
        }
        return new GameMap(name, groundCreator, lines);
    }
}
