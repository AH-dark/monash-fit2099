package game.world;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Ground;
import edu.monash.fit2099.engine.positions.Location;
import game.actions.TeleportAction;
import game.actors.Farmer;
import game.actors.Merchant;
import game.actors.animals.Chicken;
import game.actors.animals.Cow;
import game.actors.creatures.Bat;
import game.actors.creatures.CaveGhost;
import game.actors.creatures.Slime;
import game.actors.creatures.mossback.Mossback;
import game.grounds.CopperNode;
import game.grounds.Dirt;
import game.grounds.Puddle;
import game.grounds.Rock;
import game.grounds.crops.CauliflowerCrop;
import game.grounds.crops.MelonCrop;
import game.grounds.crops.ParsnipCrop;
import game.grounds.crops.StrawberryCrop;
import game.grounds.crops.TomatoCrop;
import game.grounds.facilities.DryingRack;
import game.grounds.facilities.PreservesJar;
import game.grounds.travel.Ladder;
import game.grounds.travel.TeleportCircle;
import game.items.AlienDevice;
import game.items.minerals.Geode;
import game.items.produce.RawParsnip;
import game.support.TestFarmer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link StackQueueValleyWorld}, checking the starting layout of the farm and the mines.
 */
class StackQueueValleyWorldTest {

    /**
     * Exposes the maps and players the engine keeps in protected fields.
     */
    private static class InspectableWorld extends StackQueueValleyWorld {
        InspectableWorld() {
            super(new Display());
        }

        List<GameMap> maps() {
            return gameMaps;
        }

        List<Actor> playerList() {
            return players;
        }
    }

    private InspectableWorld world;
    private GameMap farm;
    private GameMap mines;

    @BeforeEach
    void setUp() throws Exception {
        world = new InspectableWorld();
        world.initialise();
        farm = world.maps().get(0);
        mines = world.maps().get(1);
    }

    /**
     * Lists the journeys offered by the travel ground underfoot at a location.
     */
    private List<TeleportAction> journeysFrom(Actor actor, Location location) {
        List<TeleportAction> journeys = new ArrayList<>();
        for (Action action : location.getGround().allowableActions(actor, location, "")) {
            journeys.add(assertInstanceOf(TeleportAction.class, action));
        }
        return journeys;
    }

    /**
     * Places a test traveller on a location and takes the only journey offered there.
     */
    private Location travelOnce(Actor traveller, GameMap from, Location origin) {
        List<TeleportAction> journeys = journeysFrom(traveller, origin);
        assertEquals(1, journeys.size(), "Each travel tile in the world offers exactly one journey");
        journeys.get(0).execute(traveller, from);
        for (GameMap map : world.maps()) {
            if (map.contains(traveller)) {
                return map.locationOf(traveller);
            }
        }
        throw new AssertionError("The traveller vanished from every map");
    }

    private void assertRoundTrip(Location farmEnd, Location minesEnd) throws Exception {
        TestFarmer traveller = new TestFarmer(20);
        farm.addActor(traveller, farmEnd);

        assertSame(minesEnd, travelOnce(traveller, farm, farmEnd),
                "Travelling from the farm end lands on the paired tile in the mines");
        assertSame(farmEnd, travelOnce(traveller, mines, minesEnd),
                "Travelling back from the mines returns to the original farm tile");
    }

    private long countItems(Location location, Class<? extends Item> type) {
        return location.getItems().stream().filter(type::isInstance).count();
    }

    @Test
    void worldHasTheFarmAndTheMinesWithTheMinesAtTheirDocumentedSize() {
        assertEquals(2, world.maps().size(), "The world consists of the farm and the mines");
        assertEquals(9, mines.getXRange().max(), "The mines are ten tiles wide");
        assertEquals(6, mines.getYRange().max(), "The mines are seven tiles tall");
        assertEquals(9, farm.getXRange().max(), "The farm is ten tiles wide");
        assertEquals(6, farm.getYRange().max(), "The farm is seven tiles tall");
    }

    @Test
    void playerFarmerBobStartsOnTheFarmBesideTheLadder() {
        assertEquals(1, world.playerList().size(), "There is exactly one player");
        Actor player = world.playerList().get(0);
        assertInstanceOf(Farmer.class, player);
        assertTrue(player.toString().contains("Bob"), "The player is called Bob");
        assertSame(farm.at(0, 1), farm.locationOf(player), "The player starts at (0,1) on the farm");
    }

    @Test
    void farmActorsStartOnTheirDocumentedTiles() {
        assertInstanceOf(Merchant.class, farm.at(8, 5).getActor());
        assertInstanceOf(Chicken.class, farm.at(4, 4).getActor());
        assertInstanceOf(Cow.class, farm.at(6, 2).getActor());
        assertInstanceOf(Mossback.class, farm.at(5, 0).getActor());
    }

    @Test
    void rawParsnipsAreLeftBesideAndAwayFromTheMossback() {
        for (Location tile : List.of(farm.at(4, 0), farm.at(6, 0), farm.at(8, 1))) {
            assertEquals(1, countItems(tile, RawParsnip.class),
                    "A raw parsnip lies at " + tile.x() + "," + tile.y());
        }
    }

    @Test
    void hostileCreaturesStartInTheMinesOnly() {
        assertInstanceOf(Bat.class, mines.at(8, 0).getActor());
        assertInstanceOf(Slime.class, mines.at(5, 5).getActor());
        assertInstanceOf(CaveGhost.class, mines.at(2, 1).getActor());
        for (int x : farm.getXRange()) {
            for (int y : farm.getYRange()) {
                Actor actor = farm.at(x, y).getActor();
                assertTrue(!(actor instanceof Bat || actor instanceof Slime || actor instanceof CaveGhost),
                        "No hostile creature starts on the farm");
            }
        }
    }

    @Test
    void everyCropSymbolOnTheFarmBecomesTheMatchingCrop() {
        assertInstanceOf(ParsnipCrop.class, farm.at(2, 0).getGround());
        assertInstanceOf(ParsnipCrop.class, farm.at(7, 2).getGround());
        assertInstanceOf(ParsnipCrop.class, farm.at(1, 5).getGround());
        assertInstanceOf(TomatoCrop.class, farm.at(7, 0).getGround());
        assertInstanceOf(TomatoCrop.class, farm.at(3, 3).getGround());
        assertInstanceOf(TomatoCrop.class, farm.at(7, 6).getGround());
        assertInstanceOf(CauliflowerCrop.class, farm.at(2, 1).getGround());
        assertInstanceOf(StrawberryCrop.class, farm.at(4, 1).getGround());
        assertInstanceOf(MelonCrop.class, farm.at(1, 2).getGround());
    }

    @Test
    void bothFacilitiesAreAdjacentToTheOperatingTile() {
        Location operatingTile = farm.at(1, 4);
        boolean jarAdjacent = false;
        boolean rackAdjacent = false;
        for (Exit exit : operatingTile.getExits()) {
            Ground ground = exit.getDestination().getGround();
            jarAdjacent |= ground instanceof PreservesJar;
            rackAdjacent |= ground instanceof DryingRack;
        }
        assertTrue(jarAdjacent, "The preserves jar is next to (1,4)");
        assertTrue(rackAdjacent, "The drying rack is next to (1,4)");
        assertInstanceOf(Dirt.class, operatingTile.getGround(), "The operating tile itself can be stood on");
    }

    @Test
    void ladderAtTheFarmOriginLeadsToTheMinesOriginAndBack() throws Exception {
        assertInstanceOf(Ladder.class, farm.at(0, 0).getGround());
        assertInstanceOf(Ladder.class, mines.at(0, 0).getGround());
        assertRoundTrip(farm.at(0, 0), mines.at(0, 0));
    }

    @Test
    void ladderAtTheFarCornerLeadsToTheFarCornerOfTheMinesAndBack() throws Exception {
        assertInstanceOf(Ladder.class, farm.at(9, 6).getGround());
        assertInstanceOf(Ladder.class, mines.at(9, 6).getGround());
        assertRoundTrip(farm.at(9, 6), mines.at(9, 6));
    }

    @Test
    void firstTeleportCirclePairLinksFarmToMinesCentre() throws Exception {
        assertInstanceOf(TeleportCircle.class, farm.at(1, 0).getGround());
        assertInstanceOf(TeleportCircle.class, mines.at(5, 3).getGround());
        assertRoundTrip(farm.at(1, 0), mines.at(5, 3));
    }

    @Test
    void secondTeleportCirclePairLinksFarmCornerToMinesCorner() throws Exception {
        assertInstanceOf(TeleportCircle.class, farm.at(9, 0).getGround());
        assertInstanceOf(TeleportCircle.class, mines.at(0, 6).getGround());
        assertRoundTrip(farm.at(9, 0), mines.at(0, 6));
    }

    @Test
    void rockWallSpansTheMinesAtColumnThreeLeavingGapsAboveAndBelow() {
        for (int y = 1; y <= 4; y++) {
            assertInstanceOf(Rock.class, mines.at(3, y).getGround(), "Rock wall at (3," + y + ")");
        }
        assertTrue(mines.at(3, 0).canActorEnter(new TestFarmer(20)), "The gap above the wall is passable");
        assertTrue(mines.at(3, 5).canActorEnter(new TestFarmer(20)), "The gap below the wall is passable");
        assertInstanceOf(Rock.class, mines.at(6, 1).getGround());
        assertInstanceOf(Rock.class, mines.at(7, 4).getGround());
    }

    @Test
    void everyCopperNodeInTheMinesHasAnAdjacentPuddle() {
        int nodes = 0;
        for (int x : mines.getXRange()) {
            for (int y : mines.getYRange()) {
                Location tile = mines.at(x, y);
                if (tile.getGround() instanceof CopperNode) {
                    nodes++;
                    boolean puddleBeside = false;
                    for (Exit exit : tile.getExits()) {
                        puddleBeside |= exit.getDestination().getGround() instanceof Puddle;
                    }
                    assertTrue(puddleBeside, "Copper node at (" + x + "," + y + ") has a puddle beside it");
                }
            }
        }
        assertEquals(3, nodes, "The mines hold three copper nodes");
    }

    @Test
    void geodesLieOnTheirDocumentedMineTiles() {
        for (Location tile : List.of(mines.at(1, 1), mines.at(4, 5), mines.at(8, 5))) {
            assertEquals(1, countItems(tile, Geode.class),
                    "A geode lies at " + tile.x() + "," + tile.y());
        }
    }

    @Test
    void alienDeviceOnTheFarmOffersBothDocumentedDestinations() {
        Location deviceTile = farm.at(1, 1);
        List<Item> devices = deviceTile.getItems().stream()
                .filter(item -> item instanceof AlienDevice).toList();
        assertEquals(1, devices.size(), "The alien device lies at (1,1) on the farm");

        TestFarmer holder = new TestFarmer(20);
        ActionList journeys = devices.get(0).allowableActions(holder, farm);
        assertEquals(2, journeys.size(), "The device offers two destinations");
        assertTrue(journeys.get(0).menuDescription(holder).contains("the middle of the farm"));
        assertTrue(journeys.get(1).menuDescription(holder).contains("the heart of the mines"));
    }
}
