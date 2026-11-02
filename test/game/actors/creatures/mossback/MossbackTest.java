package game.actors.creatures.mossback;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.actions.DoNothingAction;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.displays.Display;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.positions.Location;
import game.actors.Farmer;
import game.actors.animals.Cow;
import game.behaviours.CreatureSurroundings;
import game.grounds.Rock;
import game.items.Fire;
import game.items.produce.RawParsnip;
import game.items.tools.Hoe;
import game.statuses.Blinded;
import game.statuses.Rotting;
import game.support.TestMaps;
import game.weapons.Sword;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class MossbackTest {
    private GameMap map;
    private Mossback creature;
    private Location origin;

    static Stream<MossbackState> allStates() {
        return Stream.of(new CamouflagedState(), new ForagingState(),
                new GuardingState(), new RetreatingState());
    }

    static Stream<MossbackState> statesThatRetreat() {
        return Stream.of(new CamouflagedState(), new ForagingState(), new GuardingState());
    }

    static Stream<MossbackState> statesThatForage() {
        return Stream.of(new CamouflagedState(), new RetreatingState());
    }

    static Stream<MossbackState> statesThatHide() {
        return Stream.of(new GuardingState(), new RetreatingState());
    }

    @BeforeEach
    void setUp() throws Exception {
        map = TestMaps.dirtMap(9, 9);
        origin = map.at(3, 3);
        creature = new Mossback();
        map.addActor(creature, origin);
    }

    @ParameterizedTest
    @MethodSource("allStates")
    void everyStateCanRemainWithoutReentering(MossbackState state) {
        assertSame(state, state.next(new CreatureSurroundings(creature, origin)));
    }

    @ParameterizedTest
    @MethodSource("statesThatRetreat")
    void aWoundAndAnArmedNeighbourTriggerRetreat(MossbackState state) throws Exception {
        creature.hurt(40);
        map.addActor(new Farmer("Visitor"), map.at(4, 3));
        assertInstanceOf(RetreatingState.class, state.next(new CreatureSurroundings(creature, origin)));
    }

    @ParameterizedTest
    @MethodSource("statesThatRetreat")
    void aCrowdTriggersRetreatEvenAtFullHealth(MossbackState state) throws Exception {
        map.addActor(new Farmer("Visitor"), map.at(4, 3));
        map.addActor(new Cow(), map.at(5, 3));
        map.addActor(new Cow(), map.at(3, 5));
        assertInstanceOf(RetreatingState.class, state.next(new CreatureSurroundings(creature, origin)));
    }

    @ParameterizedTest
    @MethodSource("statesThatForage")
    void twoSafeFoodPatchesAllowForagingButOneDoesNot(MossbackState state) {
        map.at(2, 3).addItem(new RawParsnip());
        assertSame(state, state.next(new CreatureSurroundings(creature, origin)));
        map.at(4, 3).addItem(new RawParsnip());
        assertInstanceOf(ForagingState.class, state.next(new CreatureSurroundings(creature, origin)));
    }

    @ParameterizedTest
    @MethodSource("statesThatHide")
    void aSingleDistantObserverAllowsCamouflage(MossbackState state) throws Exception {
        map.addActor(new Cow(), map.at(5, 3));
        assertInstanceOf(CamouflagedState.class, state.next(new CreatureSurroundings(creature, origin)));
    }

    @Test
    void foragingGuardsAgainstAManageableGroupButCannotIgniteAnExistingFire() throws Exception {
        map.addActor(new Farmer("Visitor"), map.at(4, 3));
        map.addActor(new Cow(), map.at(5, 3));
        MossbackState state = new ForagingState();
        for (int attempt = 0; attempt < 20; attempt++) {
            assertInstanceOf(GuardingState.class, state.next(new CreatureSurroundings(creature, origin)));
        }
        map.at(4, 3).addItem(new Fire(2, 5, 3));
        assertSame(state, state.next(new CreatureSurroundings(creature, origin)));
        assertEquals(60, creature.getStatistic(ActorStatistics.HEALTH));
    }

    @Test
    void retreatTakesPriorityWhenBothFoodAndThreatConditionsHold() throws Exception {
        addFoodPatches();
        map.addActor(new Farmer("Visitor"), map.at(3, 4));
        map.addActor(new Cow(), map.at(5, 3));
        map.addActor(new Cow(), map.at(3, 5));
        assertInstanceOf(RetreatingState.class,
                new ForagingState().next(new CreatureSurroundings(creature, origin)));
    }

    @Test
    void enteringForagingCollectsFromActualSourcesBeforeSelectingConsumption() {
        RawParsnip first = new RawParsnip();
        RawParsnip second = new RawParsnip();
        map.at(2, 3).addItem(first);
        map.at(4, 3).addItem(second);
        creature.hurt(10);
        Action planned = planTurn();
        assertEquals("Camouflaged", creature.stateName());
        assertEquals(1, map.at(2, 3).getItems().size());
        String result = planned.execute(creature, map);
        assertEquals("Foraging", creature.stateName());
        assertTrue(result.contains("rakes 2"));
        assertTrue(result.contains("eats"));
        assertTrue(map.at(2, 3).getItems().isEmpty());
        assertTrue(map.at(4, 3).getItems().isEmpty());
        assertEquals(1, creature.getInventory().getItems().size());
        assertSame(second, creature.getInventory().getItems().get(0));
        assertEquals(51, creature.getStatistic(ActorStatistics.HEALTH));
        assertFalse(turn().contains("rakes"));
        assertTrue(creature.getInventory().getItems().isEmpty());
    }

    @Test
    void fullLifecycleAppliesEntryEffectsOnlyOnceAndSeparatesThemFromActions() throws Exception {
        addFoodPatches();
        turn();
        Farmer visitor = new Farmer("Visitor");
        Cow observer = new Cow();
        map.addActor(visitor, map.at(4, 3));
        map.addActor(observer, map.at(5, 3));
        String guarding = turn();
        assertEquals("Guarding", creature.stateName());
        assertTrue(guarding.contains("ignites 1"));
        assertEquals(90, visitor.getStatistic(ActorStatistics.HEALTH));
        assertEquals(1, fireCount(map.at(4, 3)));
        assertEquals(0, fireCount(origin));
        assertEquals(0, fireCount(map.at(2, 3)));

        map.removeActor(observer);
        assertFalse(turn().contains("ignites"));
        assertEquals(1, fireCount(map.at(4, 3)));
        map.moveActor(visitor, map.at(5, 3));
        visitor.addStatus(new Rotting(1));
        int before = visitor.getStatistic(ActorStatistics.HEALTH);
        String hiding = turn();
        assertEquals("Camouflaged", creature.stateName());
        assertTrue(hiding.contains("toxic spores"));
        assertEquals(before - 5, visitor.getStatistic(ActorStatistics.HEALTH));
        assertEquals(1, visitor.statusesOf(Rotting.class).size());
        assertEquals(3, visitor.statusesOf(Rotting.class).get(0).remainingTurns());
        assertFalse(turn().contains("toxic spores"));
        assertEquals(before - 5, visitor.getStatistic(ActorStatistics.HEALTH));

        map.moveActor(visitor, map.at(3, 4));
        creature.hurt(40);
        var carriedItems = List.copyOf(visitor.getInventory().getItems());
        Hoe fixed = new Hoe();
        fixed.makeNonPortable();
        visitor.getInventory().add(fixed);
        turn();
        assertEquals("Retreating", creature.stateName());
        assertEquals(List.of(fixed), visitor.getInventory().getItems());
        assertEquals(Set.copyOf(carriedItems), Set.copyOf(map.at(3, 4).getItems()));
        assertNotSame(origin, map.locationOf(creature));
        assertTrue(CreatureSurroundings.distance(map.locationOf(creature), map.at(3, 4)) > 1);

        map.removeActor(visitor);
        Location escaped = map.locationOf(creature);
        var clearTiles = escaped.getNearbyLocations(1).stream()
                .filter(tile -> CreatureSurroundings.canEnter(creature, tile)).limit(2).toList();
        clearTiles.forEach(tile -> tile.addItem(new RawParsnip()));
        assertTrue(turn().contains("Retreating -> Foraging"));
    }

    @Test
    void toxicEntryRemovesKilledTargetsAndStillPoisonsOtherNeighbours() throws Exception {
        creature.changeState(new GuardingState());
        Farmer weak = new Farmer("Weak");
        weak.hurt(95);
        Farmer healthy = new Farmer("Healthy");
        map.addActor(weak, map.at(5, 3));
        map.addActor(healthy, map.at(3, 5));
        turn();
        assertEquals("Camouflaged", creature.stateName());
        assertFalse(map.contains(weak));
        assertEquals(95, healthy.getStatistic(ActorStatistics.HEALTH));
        assertTrue(healthy.hasStatus(Rotting.class));
        for (int tick = 0; tick < 3; tick++) {
            healthy.tickStatuses(map.at(3, 5));
        }
        assertEquals(92, healthy.getStatistic(ActorStatistics.HEALTH));
        assertFalse(healthy.hasStatus(Rotting.class));
    }

    @Test
    void deadCreatureIsRemovedBeforeItCanTransitionOrCollectFood() {
        addFoodPatches();
        creature.hurt(60);
        turn();
        assertFalse(map.contains(creature));
        assertEquals(1, map.at(2, 3).getItems().size());
        assertEquals(1, map.at(4, 3).getItems().size());
    }

    @Test
    void swordCanTargetCreatureAndSeparateCreaturesDoNotShareState() throws Exception {
        Farmer farmer = new Farmer("Visitor");
        Sword sword = new Sword();
        farmer.getInventory().add(sword);
        map.addActor(farmer, map.at(4, 3));
        assertTrue(sword.allowableActions(farmer, map).size() > 0);
        map.removeActor(farmer);
        addFoodPatches();
        turn();
        Mossback other = new Mossback();
        map.addActor(other, map.at(8, 8));
        other.playTurn(new ActionList(), new DoNothingAction(), map, new Display()).execute(other, map);
        assertEquals("Foraging", creature.stateName());
        assertEquals("Camouflaged", other.stateName());
    }

    @Test
    void guardingWithNobodyToAttackKeepsGuardWithoutMovingOrReentering() {
        creature.changeState(new GuardingState());

        String result = turn();

        assertEquals("Guarding", creature.stateName());
        assertTrue(result.contains("[Guarding]"));
        assertFalse(result.contains("->"));
        assertFalse(result.contains("ignites"));
        assertSame(origin, map.locationOf(creature));
    }

    @Test
    void blindedGuardingMossbackDoesNotAttackAnAdjacentFarmer() throws Exception {
        creature.changeState(new GuardingState());
        Farmer farmer = new Farmer("Visitor");
        map.addActor(farmer, map.at(4, 3));
        Blinded.applyTo(creature, 3);
        int before = farmer.getStatistic(ActorStatistics.HEALTH);

        String result = turn();

        assertEquals("Guarding", creature.stateName());
        assertEquals(before, farmer.getStatistic(ActorStatistics.HEALTH));
        assertFalse(result.contains("whips"));
        assertNotSame(origin, map.locationOf(creature));
    }

    @Test
    void blindnessSuppressesCamouflageEvenWhenOnlyAFarmerIsNearby() throws Exception {
        creature.changeState(new CamouflagedState());
        map.addActor(new Farmer("Visitor"), map.at(4, 3));
        Blinded.applyTo(creature, 3);

        String result = turn();

        assertEquals("Camouflaged", creature.stateName());
        assertFalse(result.contains("->"));
        assertFalse(result.contains("ignites"));
        assertNotSame(origin, map.locationOf(creature));
    }

    @Test
    void blindedMossbackStaysPutWhenEveryNeighbourIsBlocked() {
        for (Location tile : origin.getNearbyLocations(1)) {
            tile.setGround(new Rock());
        }
        Blinded.applyTo(creature, 3);

        String result = turn();

        assertSame(origin, map.locationOf(creature));
        assertTrue(result.startsWith("[Camouflaged]"));
        assertFalse(result.contains("->"));
    }

    @Test
    void turnActionIsDescribedAsTheCreatureObserving() {
        assertTrue(planTurn().menuDescription(creature).contains("Mossback"));
    }

    @Test
    void foragingEntryOnlyRakesProduceFromTilesItCouldEnter() throws Exception {
        RawParsnip underCow = new RawParsnip();
        RawParsnip onRock = new RawParsnip();
        RawParsnip reachable = new RawParsnip();
        map.addActor(new Cow(), map.at(4, 3));
        map.at(4, 3).addItem(underCow);
        map.at(2, 3).setGround(new Rock());
        map.at(2, 3).addItem(onRock);
        map.at(3, 4).addItem(reachable);

        String result = new ForagingState().enter(creature, origin);

        assertTrue(result.contains("rakes 1"));
        assertEquals(1, creature.getInventory().getItems().size());
        assertSame(reachable, creature.getInventory().getItems().get(0));
        assertTrue(map.at(4, 3).getItems().contains(underCow));
        assertTrue(map.at(2, 3).getItems().contains(onRock));
    }

    private void addFoodPatches() {
        map.at(2, 3).addItem(new RawParsnip());
        map.at(4, 3).addItem(new RawParsnip());
    }

    private Action planTurn() {
        return creature.playTurn(new ActionList(), new DoNothingAction(), map, new Display());
    }

    private String turn() {
        return planTurn().execute(creature, map);
    }

    private long fireCount(Location location) {
        return location.getItems().stream().filter(item -> item instanceof Fire).count();
    }
}
