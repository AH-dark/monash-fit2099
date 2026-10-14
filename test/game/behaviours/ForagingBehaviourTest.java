package game.behaviours;

import edu.monash.fit2099.engine.actions.Action;
import edu.monash.fit2099.engine.actors.ActorStatistics;
import edu.monash.fit2099.engine.items.PickUpAction;
import edu.monash.fit2099.engine.positions.GameMap;
import game.actions.ConsumeAction;
import game.actors.animals.Cow;
import game.grounds.Puddle;
import game.grounds.Rock;
import game.items.Fire;
import game.items.processing.DriedProduct;
import game.items.produce.RawParsnip;
import game.items.produce.RawStrawberry;
import game.support.TestMaps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForagingBehaviourTest {
    private final ForagingBehaviour behaviour = new ForagingBehaviour();

    @Test
    void followsAShortestRouteAroundAWallThenPicksUpAndConsumesExactlyOnce() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 3);
        Cow creature = new Cow();
        map.addActor(creature, map.at(0, 1));
        creature.hurt(10);
        int health = creature.getStatistic(ActorStatistics.HEALTH);
        map.at(1, 0).setGround(new Rock());
        map.at(1, 1).setGround(new Rock());
        RawParsnip food = new RawParsnip();
        map.at(2, 1).addItem(food);

        Action first = behaviour.operate(creature, map.locationOf(creature));
        assertSame(map.at(0, 1), map.locationOf(creature));
        first.execute(creature, map);
        assertSame(map.at(1, 2), map.locationOf(creature));
        behaviour.operate(creature, map.locationOf(creature)).execute(creature, map);
        assertSame(map.at(2, 1), map.locationOf(creature));
        Action pickup = behaviour.operate(creature, map.locationOf(creature));
        assertInstanceOf(PickUpAction.class, pickup);
        pickup.execute(creature, map);
        assertFalse(map.at(2, 1).getItems().contains(food));
        assertEquals(1, creature.getInventory().getItems().size());
        Action eat = behaviour.operate(creature, map.locationOf(creature));
        assertInstanceOf(ConsumeAction.class, eat);
        eat.execute(creature, map);
        assertEquals(health + 1, creature.getStatistic(ActorStatistics.HEALTH));
        assertTrue(creature.getInventory().getItems().isEmpty());
        assertNull(behaviour.operate(creature, map.locationOf(creature)));
    }

    @Test
    void avoidsFireChargedGroundAndOccupiedShortcuts() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Cow creature = new Cow();
        map.addActor(creature, map.at(0, 2));
        map.at(1, 1).addItem(new Fire(2, 5, 3));
        Puddle charged = new Puddle();
        charged.applyCharge();
        map.at(1, 2).setGround(charged);
        map.addActor(new Cow(), map.at(1, 3));
        map.at(2, 2).addItem(new RawParsnip());

        int moves = 0;
        while (map.locationOf(creature) != map.at(2, 2) && moves < 10) {
            Action action = behaviour.operate(creature, map.locationOf(creature));
            assertNotNull(action);
            action.execute(creature, map);
            assertTrue(CreatureSurroundings.isSafe(map.locationOf(creature)));
            moves++;
        }
        assertEquals(4, moves);
        assertSame(map.at(2, 2), map.locationOf(creature));
    }

    @Test
    void ignoresUnsuitableOrUnreachableFoodWithoutMutatingIt() throws Exception {
        GameMap map = TestMaps.dirtMap(3, 1);
        Cow creature = new Cow();
        map.addActor(creature, map.at(0, 0));
        map.at(0, 0).addItem(new RawStrawberry(true));
        map.at(0, 0).addItem(new DriedProduct(new RawParsnip()));
        map.at(1, 0).setGround(new Rock());
        map.at(2, 0).addItem(new RawParsnip());
        assertNull(behaviour.operate(creature, map.at(0, 0)));
        assertEquals(2, map.at(0, 0).getItems().size());
        assertEquals(1, map.at(2, 0).getItems().size());
    }

    @Test
    void equalDistanceFoodAlwaysProducesTheSameMove() throws Exception {
        GameMap map = TestMaps.dirtMap(5, 5);
        Cow creature = new Cow();
        map.addActor(creature, map.at(2, 2));
        map.at(0, 0).addItem(new RawParsnip());
        map.at(4, 4).addItem(new RawParsnip());
        String first = behaviour.operate(creature, map.at(2, 2)).menuDescription(creature);
        for (int attempt = 0; attempt < 20; attempt++) {
            assertEquals(first, behaviour.operate(creature, map.at(2, 2)).menuDescription(creature));
        }
    }
}
