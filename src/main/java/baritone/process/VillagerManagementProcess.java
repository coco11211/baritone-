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
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalNear;
import baritone.api.process.IVillagerManagementProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.utils.BaritoneProcessHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

import java.util.*;
import java.util.stream.Collectors;

public final class VillagerManagementProcess extends BaritoneProcessHelper implements IVillagerManagementProcess {

    private boolean active = false;
    private BlockPos center;
    private int range = 32;
    private Set<VillagerProfession> targetProfessions = new HashSet<>();

    private boolean breedingEnabled = true;
    private boolean tradingEnabled = false;
    private boolean curingEnabled = true;
    private boolean workStationManagementEnabled = true;

    public VillagerManagementProcess(Baritone baritone) {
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
        logDirect("Villager management activated");
    }

    @Override
    public void manage(VillagerProfession... professions) {
        this.targetProfessions = new HashSet<>(Arrays.asList(professions));
        manage(32, null);
    }

    @Override
    public void setBreedingEnabled(boolean enabled) {
        this.breedingEnabled = enabled;
    }

    @Override
    public void setTradingEnabled(boolean enabled) {
        this.tradingEnabled = enabled;
    }

    @Override
    public void setCuringEnabled(boolean enabled) {
        this.curingEnabled = enabled;
    }

    @Override
    public void setWorkStationManagementEnabled(boolean enabled) {
        this.workStationManagementEnabled = enabled;
    }

    @Override
    public PathingCommand onTick(boolean calcFailed, boolean isSafeToCancel) {
        // Find nearby villagers
        List<Villager> nearbyVillagers = ctx.entities().stream()
            .filter(e -> e instanceof Villager)
            .map(e -> (Villager) e)
            .filter(v -> v.distanceToSqr(center.getX(), center.getY(), center.getZ()) <= range * range)
            .filter(v -> targetProfessions.isEmpty() || targetProfessions.contains(v.getVillagerData().getProfession()))
            .sorted(Comparator.comparingDouble(v -> v.distanceToSqr(ctx.player())))
            .collect(Collectors.toList());

        if (nearbyVillagers.isEmpty()) {
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
        }

        // Basic implementation - path to nearest villager
        Villager nearest = nearbyVillagers.get(0);
        Goal goal = new GoalNear(new BetterBlockPos(nearest.blockPosition()), 2);
        return new PathingCommand(goal, PathingCommandType.SET_GOAL_AND_PATH);
    }

    @Override
    public void onLostControl() {
        active = false;
    }

    @Override
    public String displayName0() {
        return "Managing Villagers";
    }

    @Override
    public boolean isTemporary() {
        return false;
    }

    @Override
    public double priority() {
        return 1.5;
    }
}
