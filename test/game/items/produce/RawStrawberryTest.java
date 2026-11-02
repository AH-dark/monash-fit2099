package game.items.produce;

import edu.monash.fit2099.engine.actors.ActorStatistics;
import game.actors.Farmer;
import game.capabilities.FoodAbility;
import game.capabilities.Revivable;
import game.statuses.Healing;
import game.statuses.Rotting;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ3: RawStrawberry's consume effects and its {@link Revivable} contract.
 */
class RawStrawberryTest {

    @Test
    @DisplayName("A rotten strawberry poisons the consumer with Rotting")
    void rottenStrawberryPoisonsTheConsumer() {
        Farmer farmer = new Farmer("Bob");
        new RawStrawberry(true).consume(farmer);

        assertEquals(1, farmer.statusesOf(Rotting.class).size());
        assertEquals(0, farmer.statusesOf(Healing.class).size());
    }

    @Test
    @DisplayName("A fresh strawberry heals the consumer")
    void freshStrawberryHealsTheConsumer() {
        Farmer farmer = new Farmer("Bob");
        new RawStrawberry(false).consume(farmer);

        assertEquals(1, farmer.statusesOf(Healing.class).size());
        assertEquals(0, farmer.statusesOf(Rotting.class).size());
    }

    @Test
    @DisplayName("Reviving a rotten strawberry produces a fresh, differently-named strawberry")
    void revivingProducesAFreshStrawberry() {
        RawStrawberry rotten = new RawStrawberry(true);

        var fresh = rotten.revive();

        assertInstanceOf(RawStrawberry.class, fresh);
        assertFalse(fresh.hasAbility(FoodAbility.IS_ROTTEN));
        assertEquals("Strawberry", fresh.toString());

        Farmer farmer = new Farmer("Bob");
        int before = farmer.getStatistic(ActorStatistics.HEALTH);
        ((RawStrawberry) fresh).consume(farmer);
        assertEquals(1, farmer.statusesOf(Healing.class).size());
        assertEquals(before, farmer.getStatistic(ActorStatistics.HEALTH));
    }
}
