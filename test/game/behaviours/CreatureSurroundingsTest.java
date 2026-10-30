package game.behaviours;

import edu.monash.fit2099.engine.positions.GameMap;
import game.actors.Farmer;
import game.actors.animals.Cow;
import game.grounds.Puddle;
import game.items.Fire;
import game.items.processing.DriedProduct;
import game.items.processing.PreservedProduct;
import game.items.produce.RawParsnip;
import game.items.produce.RawStrawberry;
import game.items.tools.Hoe;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreatureSurroundingsTest {
    @Test
    void edibleSelectionExcludesRottenProcessedAndNonPortableItems() {
        assertTrue(CreatureSurroundings.isEdible(new RawParsnip()));
        assertTrue(CreatureSurroundings.isEdible(new RawStrawberry(false)));
        assertFalse(CreatureSurroundings.isEdible(new RawStrawberry(true)));
        assertFalse(CreatureSurroundings.isEdible(new DriedProduct(new RawParsnip())));
        assertFalse(CreatureSurroundings.isEdible(new PreservedProduct(new RawStrawberry(true))));
        assertFalse(CreatureSurroundings.isEdible(new Hoe()));
        RawParsnip fixed = new RawParsnip();
        fixed.makeNonPortable();
        assertFalse(CreatureSurroundings.isEdible(fixed));
    }

    @Test
    void sensesOnlyLivingActorsWithinTwoTilesAndCountsDistinctFoodPatches() throws Exception {
        GameMap map = TestMaps.dirtMap(7, 7);
        Cow creature = new Cow();
        map.addActor(creature, map.at(3, 3));
        map.addActor(new Cow(), map.at(5, 5));
        map.addActor(new Cow(), map.at(6, 3));
        Cow dead = new Cow();
        dead.hurt(1000);
        map.addActor(dead, map.at(4, 3));
        CreatureSurroundings surroundings = new CreatureSurroundings(creature, map.at(3, 3));
        assertEquals(1, surroundings.neighbours().size());
        assertTrue(surroundings.adjacentActors().isEmpty());
        map.at(2, 3).addItem(new RawParsnip());
        map.at(2, 3).addItem(new RawParsnip());
        assertFalse(surroundings.hasFoodPatches());
        map.at(3, 2).addItem(new RawParsnip());
        assertTrue(surroundings.hasFoodPatches());
        map.at(3, 2).addItem(new Fire(2, 5, 3));
        assertFalse(surroundings.hasFoodPatches());
    }

    @Test
    void safeEntryRejectsOccupantsFireAndChargedGround() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Cow creature = new Cow();
        map.addActor(creature, map.at(1, 1));
        assertFalse(CreatureSurroundings.canEnter(creature, map.at(1, 1)));
        assertTrue(CreatureSurroundings.canEnter(creature, map.at(0, 0)));
        Puddle puddle = new Puddle();
        map.at(0, 0).setGround(puddle);
        puddle.applyCharge();
        assertFalse(CreatureSurroundings.canEnter(creature, map.at(0, 0)));
        map.at(0, 1).addItem(new Fire(2, 5, 3));
        assertFalse(CreatureSurroundings.canEnter(creature, map.at(0, 1)));
    }

    @Test
    void safetyIgnoresSpentFiresButNotAnotherActiveFireOnTheSameTile() throws Exception {
        GameMap map = TestMaps.dirtMap(1, 1);
        var tile = map.at(0, 0);
        tile.addItem(new Hoe());
        tile.addItem(new Fire(0, 5, 3));
        assertTrue(CreatureSurroundings.isSafe(tile));

        Fire active = new Fire(1, 5, 3);
        tile.addItem(active);
        assertFalse(CreatureSurroundings.isSafe(tile));

        active.tick(tile);

        assertTrue(CreatureSurroundings.isSafe(tile));
    }

    @Test
    void retreatRequiresThreatDroppableInventoryAndAnExit() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 3);
        Farmer creature = new Farmer("Observer");
        Farmer neighbour = new Farmer("Neighbour");
        map.addActor(creature, map.at(1, 1));
        map.addActor(neighbour, map.at(1, 2));
        CreatureSurroundings surroundings = new CreatureSurroundings(creature, map.at(1, 1));
        assertFalse(surroundings.canDisarmAndRetreat());
        creature.hurt(67);
        assertTrue(surroundings.canDisarmAndRetreat());
        for (var item : neighbour.getInventory().getItems()) {
            item.makeNonPortable();
        }
        assertFalse(surroundings.canDisarmAndRetreat());
        neighbour.getInventory().add(new Hoe());
        for (var tile : map.at(1, 1).getNearbyLocations(1)) {
            tile.addItem(new Fire(2, 5, 3));
        }
        assertFalse(surroundings.canDisarmAndRetreat());
    }
}
