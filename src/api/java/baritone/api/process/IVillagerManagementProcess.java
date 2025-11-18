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
import net.minecraft.world.entity.npc.VillagerProfession;

/**
 * Process for automated villager management including breeding,
 * curing, trading, and managing work stations.
 *
 * @author Baritone++
 * @since 2025
 */
public interface IVillagerManagementProcess extends IBaritoneProcess {

    /**
     * Start managing villagers in the specified area.
     *
     * @param range The radius to manage villagers
     * @param center The center position (null for player position)
     */
    void manage(int range, BlockPos center);

    /**
     * Start managing villagers near the player.
     */
    default void manage() {
        manage(32, null);
    }

    /**
     * Start managing villagers with specific professions.
     *
     * @param professions The professions to manage
     */
    void manage(VillagerProfession... professions);

    /**
     * Enable or disable villager breeding.
     *
     * @param enabled Whether to breed villagers
     */
    void setBreedingEnabled(boolean enabled);

    /**
     * Enable or disable automatic trading.
     *
     * @param enabled Whether to trade with villagers
     */
    void setTradingEnabled(boolean enabled);

    /**
     * Enable or disable curing zombie villagers.
     *
     * @param enabled Whether to cure zombie villagers
     */
    void setCuringEnabled(boolean enabled);

    /**
     * Enable or disable work station management.
     *
     * @param enabled Whether to place and manage work stations
     */
    void setWorkStationManagementEnabled(boolean enabled);

    /**
     * Stop managing villagers.
     */
    default void stop() {
        onLostControl();
    }
}
