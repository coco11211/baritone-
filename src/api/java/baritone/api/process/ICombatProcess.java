/*
 * This file is part of Baritone.
 *
 * Baritone is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Baritone is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Baritone.  If not, see <https://www.gnu.org/licenses/>.
 */

package baritone.api.process;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.List;
import java.util.function.Predicate;

/**
 * Combat process for automated PvP and PvE combat with advanced positioning,
 * predictive strafing, shield timing, and bow parabola calculations.
 *
 * @author Baritone++
 * @since 2025
 */
public interface ICombatProcess extends IBaritoneProcess {

    /**
     * Begin combat mode, automatically targeting and attacking nearby hostile entities.
     */
    void combat();

    /**
     * Begin combat mode with a specific target filter.
     *
     * @param targetFilter Predicate to filter which entities to target
     */
    void combat(Predicate<Entity> targetFilter);

    /**
     * Begin combat mode targeting specific entity types.
     *
     * @param entityTypes The entity types to target (e.g., ZOMBIE, SKELETON, PLAYER)
     */
    void combat(EntityType<?>... entityTypes);

    /**
     * Begin combat mode with a specific entity as target.
     *
     * @param target The entity to target
     */
    void combatTarget(Entity target);

    /**
     * Begin combat mode with a specific range.
     *
     * @param range The maximum range to search for and engage targets
     */
    void combat(double range);

    /**
     * Begin combat mode with specific entity types and range.
     *
     * @param range       The maximum range to search for and engage targets
     * @param entityTypes The entity types to target
     */
    void combat(double range, EntityType<?>... entityTypes);

    /**
     * Set the combat strategy.
     *
     * @param strategy The strategy to use (AGGRESSIVE, DEFENSIVE, BALANCED, RANGED)
     */
    void setCombatStrategy(CombatStrategy strategy);

    /**
     * Get the current combat strategy.
     *
     * @return The current combat strategy
     */
    CombatStrategy getCombatStrategy();

    /**
     * Get the current target entity.
     *
     * @return The current target, or null if none
     */
    Entity getCurrentTarget();

    /**
     * Get all potential targets in range.
     *
     * @return List of targetable entities
     */
    List<Entity> getPotentialTargets();

    /**
     * Stop combat mode.
     */
    default void stop() {
        onLostControl();
    }

    /**
     * Combat strategies that determine behavior patterns.
     */
    enum CombatStrategy {
        /**
         * Aggressive melee-focused combat with sprint resets and critical hits
         */
        AGGRESSIVE,

        /**
         * Defensive combat with shield blocking and tactical retreats
         */
        DEFENSIVE,

        /**
         * Balanced combat mixing melee and ranged attacks
         */
        BALANCED,

        /**
         * Ranged combat with bow, maintaining distance from target
         */
        RANGED,

        /**
         * Hit-and-run tactics with strafing and positioning
         */
        HIT_AND_RUN
    }

    /**
     * Combat configuration for fine-tuning behavior.
     */
    interface CombatConfig {
        /**
         * Enable predictive strafing to avoid projectiles
         */
        boolean enablePredictiveStrafing();

        /**
         * Enable automatic shield blocking
         */
        boolean enableShieldBlock();

        /**
         * Enable bow usage for ranged combat
         */
        boolean enableBowCombat();

        /**
         * Enable sprint reset for critical hits
         */
        boolean enableSprintReset();

        /**
         * Enable automatic weapon switching based on target
         */
        boolean enableWeaponSwitching();

        /**
         * Minimum health threshold for tactical retreat (0.0 - 1.0)
         */
        double retreatHealthThreshold();

        /**
         * Maximum engagement range in blocks
         */
        double maxEngagementRange();

        /**
         * Enable automatic eating when health is low
         */
        boolean enableAutoEat();
    }
}
