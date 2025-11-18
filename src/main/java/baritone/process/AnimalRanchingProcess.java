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
import baritone.api.process.IAnimalRanchingProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.utils.BaritoneProcessHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;
import java.util.stream.Collectors;

public final class AnimalRanchingProcess extends BaritoneProcessHelper implements IAnimalRanchingProcess {

    private boolean active = false;
    private Set<EntityType<?>> targetAnimalTypes = new HashSet<>();
    private BlockPos center;
    private int range = 32;

    private boolean breedingEnabled = true;
    private boolean shearingEnabled = true;
    private boolean milkingEnabled = true;
    private boolean beeKeepingEnabled = true;

    private RanchingMode mode = RanchingMode.FULL_AUTO;

    public AnimalRanchingProcess(Baritone baritone) {
        super(baritone);
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void ranch() {
        ranch(32, null, EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN);
    }

    @Override
    public void ranch(EntityType<?>... animalTypes) {
        ranch(32, null, animalTypes);
    }

    @Override
    public void ranch(int range, BlockPos center) {
        ranch(range, center, EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.CHICKEN);
    }

    @Override
    public void ranch(int range, BlockPos center, EntityType<?>... animalTypes) {
        this.range = range;
        this.center = center != null ? center : ctx.playerFeet();
        this.targetAnimalTypes = new HashSet<>(Arrays.asList(animalTypes));
        this.active = true;
        logDirect("Animal ranching activated");
    }

    @Override
    public void setBreedingEnabled(boolean enabled) {
        this.breedingEnabled = enabled;
    }

    @Override
    public void setShearingEnabled(boolean enabled) {
        this.shearingEnabled = enabled;
    }

    @Override
    public void setMilkingEnabled(boolean enabled) {
        this.milkingEnabled = enabled;
    }

    @Override
    public void setBeeKeepingEnabled(boolean enabled) {
        this.beeKeepingEnabled = enabled;
    }

    @Override
    public PathingCommand onTick(boolean calcFailed, boolean isSafeToCancel) {
        // Find nearby animals
        List<Animal> nearbyAnimals = ctx.entities().stream()
            .filter(e -> e instanceof Animal)
            .map(e -> (Animal) e)
            .filter(a -> targetAnimalTypes.isEmpty() || targetAnimalTypes.contains(a.getType()))
            .filter(a -> a.distanceToSqr(center.getX(), center.getY(), center.getZ()) <= range * range)
            .sorted(Comparator.comparingDouble(a -> a.distanceToSqr(ctx.player())))
            .collect(Collectors.toList());

        if (nearbyAnimals.isEmpty()) {
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
        }

        baritone.getInputOverrideHandler().clearAllKeys();

        // Try to shear sheep
        if (shearingEnabled) {
            for (Animal animal : nearbyAnimals) {
                if (animal instanceof Sheep) {
                    Sheep sheep = (Sheep) animal;
                    if (!sheep.isSheared() && animal.distanceTo(ctx.player()) < 4) {
                        if (selectShears()) {
                            Optional<Rotation> rot = RotationUtils.reachable(ctx, new BetterBlockPos(animal.blockPosition()));
                            if (rot.isPresent()) {
                                baritone.getLookBehavior().updateTarget(rot.get(), true);
                                baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                            }
                        }
                    }
                }
            }
        }

        // Try to milk cows
        if (milkingEnabled) {
            for (Animal animal : nearbyAnimals) {
                if (animal instanceof Cow && !(animal instanceof MushroomCow)) {
                    if (animal.distanceTo(ctx.player()) < 4) {
                        if (selectBucket()) {
                            Optional<Rotation> rot = RotationUtils.reachable(ctx, new BetterBlockPos(animal.blockPosition()));
                            if (rot.isPresent()) {
                                baritone.getLookBehavior().updateTarget(rot.get(), true);
                                baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                            }
                        }
                    }
                }
            }
        }

        // Try to breed animals
        if (breedingEnabled) {
            for (Animal animal : nearbyAnimals) {
                if (!animal.isInLove() && animal.getAge() == 0 && animal.distanceTo(ctx.player()) < 4) {
                    if (selectBreedingItem(animal)) {
                        Optional<Rotation> rot = RotationUtils.reachable(ctx, new BetterBlockPos(animal.blockPosition()));
                        if (rot.isPresent()) {
                            baritone.getLookBehavior().updateTarget(rot.get(), true);
                            baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                        }
                    }
                }
            }
        }

        // Path to nearest animal
        Animal nearest = nearbyAnimals.get(0);
        Goal goal = new GoalNear(new BetterBlockPos(nearest.blockPosition()), 2);
        return new PathingCommand(goal, PathingCommandType.SET_GOAL_AND_PATH);
    }

    private boolean selectShears() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = ctx.player().getInventory().getItem(i);
            if (stack.getItem() == Items.SHEARS) {
                ctx.player().getInventory().selected = i;
                return true;
            }
        }
        return false;
    }

    private boolean selectBucket() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = ctx.player().getInventory().getItem(i);
            if (stack.getItem() == Items.BUCKET) {
                ctx.player().getInventory().selected = i;
                return true;
            }
        }
        return false;
    }

    private boolean selectBreedingItem(Animal animal) {
        ItemStack breedItem = getBreedingItem(animal);
        if (breedItem.isEmpty()) {
            return false;
        }

        for (int i = 0; i < 9; i++) {
            ItemStack stack = ctx.player().getInventory().getItem(i);
            if (ItemStack.isSameItem(stack, breedItem)) {
                ctx.player().getInventory().selected = i;
                return true;
            }
        }
        return false;
    }

    private ItemStack getBreedingItem(Animal animal) {
        if (animal instanceof Cow || animal instanceof Sheep) {
            return new ItemStack(Items.WHEAT);
        } else if (animal instanceof Pig) {
            return new ItemStack(Items.CARROT);
        } else if (animal instanceof Chicken) {
            return new ItemStack(Items.WHEAT_SEEDS);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void onLostControl() {
        active = false;
        baritone.getInputOverrideHandler().clearAllKeys();
    }

    @Override
    public String displayName0() {
        return "Ranching Animals";
    }

    @Override
    public boolean isTemporary() {
        return false;
    }

    @Override
    public double priority() {
        return 2.0;
    }
}
