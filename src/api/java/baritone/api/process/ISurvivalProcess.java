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

/**
 * End-to-end survival automation process that progresses through
 * all stages of Minecraft survival from spawning to beating the Ender Dragon.
 *
 * @author Baritone++
 * @since 2025
 */
public interface ISurvivalProcess extends IBaritoneProcess {

    /**
     * Start full survival automation from current state.
     */
    void start();

    /**
     * Start from a specific stage.
     *
     * @param stage The stage to start from
     */
    void startFrom(SurvivalStage stage);

    /**
     * Get the current survival stage.
     *
     * @return The current stage
     */
    SurvivalStage getCurrentStage();

    /**
     * Enable or disable specific stage.
     *
     * @param stage The stage to enable/disable
     * @param enabled Whether the stage should be executed
     */
    void setStageEnabled(SurvivalStage stage, boolean enabled);

    /**
     * Stop survival automation.
     */
    default void stop() {
        onLostControl();
    }

    /**
     * Survival progression stages.
     */
    enum SurvivalStage {
        GATHER_WOOD("Gathering wood"),
        CRAFT_TOOLS("Crafting basic tools"),
        FIND_SHELTER("Finding/building shelter"),
        MINE_STONE("Mining stone"),
        MAKE_FURNACE("Creating furnace"),
        MINE_IRON("Mining iron ore"),
        SMELT_IRON("Smelting iron"),
        CRAFT_IRON_TOOLS("Crafting iron tools"),
        FARM_FOOD("Setting up food farm"),
        MINE_DIAMONDS("Mining diamonds"),
        CRAFT_DIAMOND_TOOLS("Crafting diamond tools"),
        BUILD_ENCHANT_SETUP("Building enchanting setup"),
        GATHER_OBSIDIAN("Gathering obsidian"),
        BUILD_NETHER_PORTAL("Building Nether portal"),
        EXPLORE_NETHER("Exploring Nether"),
        GATHER_BLAZE_RODS("Collecting blaze rods"),
        GATHER_ENDER_PEARLS("Collecting ender pearls"),
        CRAFT_EYES_OF_ENDER("Crafting Eyes of Ender"),
        FIND_STRONGHOLD("Finding stronghold"),
        PREPARE_FOR_END("Preparing for End"),
        ENTER_END("Entering the End"),
        DEFEAT_DRAGON("Defeating Ender Dragon");

        private final String description;

        SurvivalStage(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
