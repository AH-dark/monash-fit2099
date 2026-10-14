package game.weapons;

import edu.monash.fit2099.engine.actors.Actor;
import edu.monash.fit2099.engine.items.Item;
import edu.monash.fit2099.engine.positions.Location;
import game.capabilities.Buyable;
import game.capabilities.TradeResult;
import edu.monash.fit2099.engine.actions.ActionList;
import edu.monash.fit2099.engine.positions.Exit;
import edu.monash.fit2099.engine.positions.GameMap;
import edu.monash.fit2099.engine.weapons.Weapon;
import game.actions.AttackAction;
import game.capabilities.ActorAbility;
import game.capabilities.Coatable;
import game.coatings.Coating;
import game.actions.CoatAction;
import game.capabilities.CoatingSource;
import edu.monash.fit2099.engine.positions.Ground;
import game.capabilities.Chargeable;
import game.coatings.ChargedGroundCoatingSource;
import game.statuses.Charged;

import java.util.Objects;
import java.util.Random;

/**
 * A sword that can be purchased from the Merchant and used to attack hostile creatures.
 *
 * <p>The sword deals 20 damage with an 85% hit rate and can hold one coating at a time.
 * Applying a new coating replaces the existing coating. The Merchant has a 50% chance
 * of giving the sword to the Farmer when it is purchased.
 */
public class Sword extends Item implements Buyable, Weapon, Coatable {
    private static final int COST = 3000;
    private static final int DAMAGE = 20;
    private static final int HIT_RATE = 85;

    private final Random random;
    private final Random combatRandom;
    private Coating coating;

    /**
     * Creates a portable sword with normal combat randomness.
     */
    public Sword() {
        this(new Random(), new Random());
    }

    /**
     * Constructor used for deterministic combat testing.
     *
     * @param combatRandom random generator used for combat hit rolls
     */
    Sword(Random combatRandom) {
        this(combatRandom, new Random());
    }

    /**
     * Constructor used for deterministic combat and trading testing.
     *
     * @param combatRandom random generator used for combat hit rolls
     * @param tradeRandom random generator deciding whether the Merchant hands the sword over
     */
    Sword(Random combatRandom, Random tradeRandom) {
        super("Sword", '/');
        this.combatRandom = Objects.requireNonNull(combatRandom);
        this.random = Objects.requireNonNull(tradeRandom);
        this.makePortable();
    }

    /**
     * Returns the cost of a Sword.
     *
     * @return the cost of a Sword
     */
    @Override
    public int getCost() {
        return COST;
    }

    /**
     * Performs the sword's behavior when bought.
     * There is a 50% chance that the Farmer receives the sword;
     * otherwise, the Merchant keeps the payment and gives nothing.
     *
     * @param actor the actor buying the sword
     * @param location the Merchant's location
     * @return a message describing the buying outcome
     */
    @Override
    public TradeResult buy(Actor actor, Location location) {
        if (random.nextBoolean()) {
            actor.getInventory().add(this);
            return new TradeResult(COST, "The Merchant sold the Farmer a Sword.");
        }
        return new TradeResult(COST, "The Merchant took the Farmer's coins but gave nothing.");
    }

    /**
     * Applies a new coating to the sword.
     * Any existing coating is replaced.
     *
     * @param coating the new coating
     */
    @Override
    public void applyCoating(Coating coating) {
        this.coating = Objects.requireNonNull(coating);
    }

    /**
     * Checks whether an actor is a valid sword target.
     *
     * @param actor the actor being checked
     * @return true if the actor is hostile
     */
    private boolean isValidTarget(Actor actor) {
        return actor != null && actor.hasAbility(ActorAbility.HOSTILE);
    }

    /**
     * Attacks a hostile actor with the sword.
     * The sword deals 20 damage with an 85% hit rate.
     * Any coating activates on every attack attempt, including misses.
     *
     * @param attacker the actor performing the attack
     * @param target the targeted actor
     * @param map the current game map
     * @return a description of the attack
     */
    @Override
    public String attack(Actor attacker, Actor target, GameMap map) {
        if (!isValidTarget(target)) {
            return attacker + " cannot attack " + target + " with Sword.";
        }

        StringBuilder result = new StringBuilder();

        if (this.combatRandom.nextInt(100) >= HIT_RATE) {
            result.append(attacker)
                    .append(" misses ")
                    .append(target)
                    .append(" with Sword.");
        } else {
            target.hurt(DAMAGE);

            result.append(attacker)
                    .append(" slashes ")
                    .append(target)
                    .append(" for ")
                    .append(DAMAGE)
                    .append(" damage.");
        }

        if (this.coating != null) {
            String coatingResult = this.coating.applyOnAttack(
                    attacker,
                    target,
                    map
            );

            if (coatingResult != null && !coatingResult.isBlank()) {
                result.append(System.lineSeparator())
                        .append(coatingResult);
            }
        }

        return result.toString();
    }

    /**
     * Returns the actions currently available through the carried sword.
     *
     * <p>This includes attacks against adjacent hostile actors and coating actions
     * from carried coating sources, adjacent item sources, and adjacent charged ground.
     *
     * @param owner the actor carrying the sword
     * @param map the current game map
     * @return available attack and coating actions
     */
    @Override
    public ActionList allowableActions(Actor owner, GameMap map) {
        ActionList actions = new ActionList();

        Location ownerLocation = map.locationOf(owner);

        if (ownerLocation == null) {
            return actions;
        }

        for (Exit exit : ownerLocation.getExits()) {
            Actor target = exit.getDestination().getActor();

            if (isValidTarget(target)) {
                actions.add(
                        new AttackAction(
                                target,
                                this,
                                exit.getName()
                        )
                );
            }
        }

        for (CoatingSource source :
                owner.getInventory().getItemsAs(CoatingSource.class)) {
            actions.add(new CoatAction(this, source));

        }

        for (Exit exit : ownerLocation.getExits()) {
            Location adjacentLocation = exit.getDestination();

            for (CoatingSource source :
                    adjacentLocation.getItemsAs(CoatingSource.class)) {
                actions.add(new CoatAction(this, source));
            }

            Ground adjacentGround = adjacentLocation.getGround();

            if (adjacentGround != null
                    && adjacentLocation.getGroundAs(Chargeable.class) != null
                    && adjacentGround.hasStatus(Charged.class)) {

                actions.add(
                        new CoatAction(
                                this,
                                new ChargedGroundCoatingSource()
                        )
                );
            }
        }

        return actions;
    }

}
