package game.items.tools;

import game.capabilities.ToolAbility;
import game.support.TestFarmer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Pickaxe}, covering the breaking ability it confers on its
 * carrier and its portability.
 */
class PickaxeTest {

    @Test
    void pickaxeGrantsBreakAbilityWhenCarried() {
        TestFarmer farmer = new TestFarmer(20);
        farmer.getInventory().add(new Pickaxe());

        assertTrue(farmer.hasAbility(ToolAbility.CAN_BREAK),
                "Carrying a pickaxe grants the breaking ability");
    }

    @Test
    void pickaxeIsPortable() {
        TestFarmer farmer = new TestFarmer(20);

        assertNotNull(new Pickaxe().getPickUpAction(farmer),
                "A pickaxe lying on the ground can be picked up");
    }
}
