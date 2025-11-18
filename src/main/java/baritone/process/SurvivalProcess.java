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

package baritone.process;

import baritone.Baritone;
import baritone.api.process.ISurvivalProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.utils.BaritoneProcessHelper;

import java.util.*;

public final class SurvivalProcess extends BaritoneProcessHelper implements ISurvivalProcess {

    private boolean active = false;
    private SurvivalStage currentStage = SurvivalStage.GATHER_WOOD;
    private Set<SurvivalStage> enabledStages = new HashSet<>(Arrays.asList(SurvivalStage.values()));

    public SurvivalProcess(Baritone baritone) {
        super(baritone);
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void start() {
        this.active = true;
        this.currentStage = determineCurrentStage();
        logDirect("Survival automation started from stage: " + currentStage.getDescription());
    }

    @Override
    public void startFrom(SurvivalStage stage) {
        this.active = true;
        this.currentStage = stage;
        logDirect("Survival automation started from stage: " + stage.getDescription());
    }

    @Override
    public SurvivalStage getCurrentStage() {
        return currentStage;
    }

    @Override
    public void setStageEnabled(SurvivalStage stage, boolean enabled) {
        if (enabled) {
            enabledStages.add(stage);
        } else {
            enabledStages.remove(stage);
        }
    }

    private SurvivalStage determineCurrentStage() {
        // Determine stage based on player inventory and progress
        // For now, start from the beginning
        return SurvivalStage.GATHER_WOOD;
    }

    private void advanceToNextStage() {
        SurvivalStage[] stages = SurvivalStage.values();
        int currentIndex = Arrays.asList(stages).indexOf(currentStage);

        // Find next enabled stage
        for (int i = currentIndex + 1; i < stages.length; i++) {
            if (enabledStages.contains(stages[i])) {
                currentStage = stages[i];
                logDirect("Advanced to stage: " + currentStage.getDescription());
                return;
            }
        }

        // All stages complete
        logDirect("All survival stages completed!");
        onLostControl();
    }

    @Override
    public PathingCommand onTick(boolean calcFailed, boolean isSafeToCancel) {
        if (!enabledStages.contains(currentStage)) {
            advanceToNextStage();
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
        }

        // Execute current stage
        PathingCommand command = executeStage(currentStage);

        return command != null ? command : new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
    }

    private PathingCommand executeStage(SurvivalStage stage) {
        switch (stage) {
            case GATHER_WOOD:
                // Use mine process to gather wood
                baritone.getMineProcess().mineByName(16, "log", "oak_log", "birch_log", "spruce_log");
                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);

            case MINE_STONE:
                baritone.getMineProcess().mineByName(32, "stone");
                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);

            case MINE_IRON:
                baritone.getMineProcess().mineByName(16, "iron_ore", "deepslate_iron_ore");
                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);

            case MINE_DIAMONDS:
                baritone.getMineProcess().mineByName(3, "diamond_ore", "deepslate_diamond_ore");
                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);

            // Add more stage implementations
            default:
                logDirect("Stage not yet implemented: " + stage.getDescription());
                advanceToNextStage();
                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
        }
    }

    @Override
    public void onLostControl() {
        active = false;
    }

    @Override
    public String displayName0() {
        return "Survival Automation - " + currentStage.getDescription();
    }

    @Override
    public boolean isTemporary() {
        return false;
    }

    @Override
    public double priority() {
        return 2.8; // High priority for survival automation
    }
}
