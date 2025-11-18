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
import baritone.api.process.ILogisticsProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.utils.BaritoneProcessHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;

import java.util.*;

public final class LogisticsProcess extends BaritoneProcessHelper implements ILogisticsProcess {

    private boolean active = false;
    private BlockPos center;
    private int range = 32;
    private boolean autoSortEnabled = true;

    private Map<BlockPos, Set<Item>> storageRules = new HashMap<>();
    private Map<BlockPos, ItemCategory> categoryRules = new HashMap<>();

    public LogisticsProcess(Baritone baritone) {
        super(baritone);
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void manage(int range, BlockPos center) {
        this.range = range;
        this.center = center != null ? center : ctx.playerFeet();
        this.active = true;
        logDirect("Logistics management activated");
    }

    @Override
    public void sortStorage() {
        logDirect("Sorting storage...");
        // TODO: Implement storage sorting logic
    }

    @Override
    public void defineStorageRule(BlockPos chestPos, Item... items) {
        Set<Item> itemSet = new HashSet<>(Arrays.asList(items));
        storageRules.put(chestPos, itemSet);
        logDirect("Storage rule defined for " + chestPos);
    }

    @Override
    public void defineStorageRuleByCategory(BlockPos chestPos, ItemCategory category) {
        categoryRules.put(chestPos, category);
        logDirect("Storage rule by category defined for " + chestPos + ": " + category);
    }

    @Override
    public void transportItems(BlockPos from, BlockPos to, Item... items) {
        logDirect("Transporting items from " + from + " to " + to);
        // TODO: Implement item transportation logic
    }

    @Override
    public void setAutoSortEnabled(boolean enabled) {
        this.autoSortEnabled = enabled;
    }

    @Override
    public PathingCommand onTick(boolean calcFailed, boolean isSafeToCancel) {
        // Basic implementation - pause for now
        return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
    }

    @Override
    public void onLostControl() {
        active = false;
    }

    @Override
    public String displayName0() {
        return "Managing Logistics";
    }

    @Override
    public boolean isTemporary() {
        return false;
    }

    @Override
    public double priority() {
        return 1.0;
    }
}
