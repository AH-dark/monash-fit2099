package game.actors;

import game.capabilities.ToolAbility;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Farmer}, covering the toolkit the farmer starts the game
 * with.
 */
class FarmerTest {

    @Test
    void farmerStartsWithPickaxe() {
        Farmer farmer = new Farmer("Bob");

        assertTrue(farmer.hasAbility(ToolAbility.CAN_BREAK),
                "The farmer starts carrying a pickaxe");
    }

    @Test
    void farmerKeepsAssignmentOneTools() {
        Farmer farmer = new Farmer("Bob");

        assertTrue(farmer.hasAbility(ToolAbility.CAN_TILL),
                "The farmer still starts carrying a hoe");
        assertTrue(farmer.hasAbility(ToolAbility.CAN_WATER),
                "The farmer still starts carrying a watering can");
    }
}
