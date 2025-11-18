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

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;

/**
 * Process for automated animal ranching including breeding, shearing,
 * milking, and managing animal pens.
 *
 * @author Baritone++
 * @since 2025
 */
public interface IAnimalRanchingProcess extends IBaritoneProcess {

    /**
     * Start ranching mode, automatically managing all nearby animals.
     */
    void ranch();

    /**
     * Start ranching specific animal types.
     *
     * @param animalTypes The types of animals to manage (COW, SHEEP, PIG, CHICKEN, etc.)
     */
    void ranch(EntityType<?>... animalTypes);

    /**
     * Start ranching within a specific range from a position.
     *
     * @param range The radius to search for animals
     * @param center The center position (null for player position)
     */
    void ranch(int range, BlockPos center);

    /**
     * Start ranching specific animal types within a range.
     *
     * @param range The radius to search for animals
     * @param center The center position (null for player position)
     * @param animalTypes The types of animals to manage
     */
    void ranch(int range, BlockPos center, EntityType<?>... animalTypes);

    /**
     * Enable or disable breeding.
     *
     * @param enabled Whether to breed animals
     */
    void setBreedingEnabled(boolean enabled);

    /**
     * Enable or disable shearing sheep.
     *
     * @param enabled Whether to shear sheep
     */
    void setShearingEnabled(boolean enabled);

    /**
     * Enable or disable milking cows.
     *
     * @param enabled Whether to milk cows
     */
    void setMilkingEnabled(boolean enabled);

    /**
     * Enable or disable collecting bee products.
     *
     * @param enabled Whether to collect from beehives
     */
    void setBeeKeepingEnabled(boolean enabled);

    /**
     * Stop ranching mode.
     */
    default void stop() {
        onLostControl();
    }

    /**
     * Ranching modes that determine behavior.
     */
    enum RanchingMode {
        /**
         * Only breed animals
         */
        BREED_ONLY,

        /**
         * Only harvest products (shear, milk, collect eggs)
         */
        HARVEST_ONLY,

        /**
         * Both breed and harvest
         */
        FULL_AUTO
    }
}
