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
import net.minecraft.world.item.Item;

import java.util.Map;

/**
 * Process for automated storage management and item logistics,
 * including sorting, categorizing, and transporting items between storage.
 *
 * @author Baritone++
 * @since 2025
 */
public interface ILogisticsProcess extends IBaritoneProcess {

    /**
     * Start managing storage in the specified area.
     *
     * @param range The radius to scan for chests
     * @param center The center position (null for player position)
     */
    void manage(int range, BlockPos center);

    /**
     * Start managing storage near the player.
     */
    default void manage() {
        manage(32, null);
    }

    /**
     * Sort items in nearby chests according to defined categories.
     */
    void sortStorage();

    /**
     * Define a storage rule for item categorization.
     *
     * @param chestPos The chest position for this category
     * @param items The items that should be stored in this chest
     */
    void defineStorageRule(BlockPos chestPos, Item... items);

    /**
     * Define a storage rule by item category.
     *
     * @param chestPos The chest position
     * @param category The category (BLOCKS, TOOLS, FOOD, ORES, etc.)
     */
    void defineStorageRuleByCategory(BlockPos chestPos, ItemCategory category);

    /**
     * Transport items from one chest to another.
     *
     * @param from Source chest position
     * @param to Destination chest position
     * @param items Items to transport (null for all)
     */
    void transportItems(BlockPos from, BlockPos to, Item... items);

    /**
     * Enable or disable automatic sorting.
     *
     * @param enabled Whether to automatically sort items
     */
    void setAutoSortEnabled(boolean enabled);

    /**
     * Stop logistics management.
     */
    default void stop() {
        onLostControl();
    }

    /**
     * Item categories for automatic classification.
     */
    enum ItemCategory {
        BLOCKS,
        TOOLS,
        WEAPONS,
        ARMOR,
        FOOD,
        ORES,
        MINERALS,
        REDSTONE,
        POTIONS,
        ENCHANTED,
        MISC
    }
}
