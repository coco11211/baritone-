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
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalNear;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.process.ICombatProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.utils.BaritoneProcessHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Combat process for automated PvP and PvE combat with advanced positioning,
 * predictive strafing, shield timing, bow parabolas, and tactical decision-making.
 */
public final class CombatProcess extends BaritoneProcessHelper implements ICombatProcess {

    private boolean active = false;
    private Predicate<Entity> targetFilter;
    private Entity currentTarget;
    private CombatStrategy strategy = CombatStrategy.BALANCED;
    private double maxRange = 32.0;

    // Combat state tracking
    private long lastAttackTime = 0;
    private long lastShieldBlockTime = 0;
    private boolean isRetreating = false;
    private Vec3 strafeDirection = Vec3.ZERO;
    private int strafeTicks = 0;
    private int combatTicks = 0;

    // Configuration (can be moved to Settings later)
    private static final double MELEE_RANGE = 3.5;
    private static final double BOW_RANGE = 32.0;
    private static final double CRITICAL_HIT_HEIGHT = 0.5;
    private static final double RETREAT_HEALTH_THRESHOLD = 0.3; // 30% health
    private static final double SAFE_HEALTH_THRESHOLD = 0.6; // 60% health
    private static final int ATTACK_COOLDOWN_TICKS = 10;
    private static final int SHIELD_RAISE_DELAY_TICKS = 5;
    private static final int STRAFE_CHANGE_INTERVAL = 20; // Change strafe direction every 20 ticks

    // Entity type filters
    private static final Set<EntityType<?>> HOSTILE_MOBS = new HashSet<>(Arrays.asList(
        EntityType.ZOMBIE,
        EntityType.SKELETON,
        EntityType.CREEPER,
        EntityType.SPIDER,
        EntityType.CAVE_SPIDER,
        EntityType.ENDERMAN,
        EntityType.WITCH,
        EntityType.BLAZE,
        EntityType.GHAST,
        EntityType.SLIME,
        EntityType.MAGMA_CUBE,
        EntityType.PHANTOM,
        EntityType.DROWNED,
        EntityType.HUSK,
        EntityType.STRAY,
        EntityType.VEX,
        EntityType.VINDICATOR,
        EntityType.PILLAGER,
        EntityType.RAVAGER,
        EntityType.EVOKER,
        EntityType.WITHER_SKELETON,
        EntityType.ZOMBIFIED_PIGLIN,
        EntityType.PIGLIN,
        EntityType.HOGLIN,
        EntityType.ZOGLIN,
        EntityType.WARDEN
    ));

    public CombatProcess(Baritone baritone) {
        super(baritone);
    }

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void combat() {
        combat(entity -> entity instanceof Enemy || HOSTILE_MOBS.contains(entity.getType()));
    }

    @Override
    public void combat(Predicate<Entity> targetFilter) {
        this.targetFilter = targetFilter;
        this.active = true;
        this.currentTarget = null;
        this.isRetreating = false;
        logDirect("Combat mode activated");
    }

    @Override
    public void combat(EntityType<?>... entityTypes) {
        Set<EntityType<?>> types = new HashSet<>(Arrays.asList(entityTypes));
        combat(entity -> types.contains(entity.getType()));
    }

    @Override
    public void combatTarget(Entity target) {
        if (target == null) {
            logDirect("Invalid target");
            return;
        }
        combat(entity -> entity.equals(target));
        this.currentTarget = target;
    }

    @Override
    public void combat(double range) {
        this.maxRange = range;
        combat();
    }

    @Override
    public void combat(double range, EntityType<?>... entityTypes) {
        this.maxRange = range;
        combat(entityTypes);
    }

    @Override
    public void setCombatStrategy(CombatStrategy strategy) {
        this.strategy = strategy;
        logDirect("Combat strategy set to: " + strategy);
    }

    @Override
    public CombatStrategy getCombatStrategy() {
        return strategy;
    }

    @Override
    public Entity getCurrentTarget() {
        return currentTarget;
    }

    @Override
    public List<Entity> getPotentialTargets() {
        return ctx.entities().stream()
            .filter(this::isValidTarget)
            .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(ctx.player())))
            .collect(Collectors.toList());
    }

    @Override
    public PathingCommand onTick(boolean calcFailed, boolean isSafeToCancel) {
        combatTicks++;

        // Update target if current is invalid
        if (currentTarget == null || !currentTarget.isAlive() || !isValidTarget(currentTarget)) {
            currentTarget = findBestTarget();
        }

        // No valid targets, pause
        if (currentTarget == null) {
            if (combatTicks % 20 == 0) {
                logDirect("No valid targets in range");
            }
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
        }

        // Check player health and decide if we should retreat
        double healthPercentage = getHealthPercentage();
        if (healthPercentage < RETREAT_HEALTH_THRESHOLD && !isRetreating) {
            isRetreating = true;
            logDirect("Health critical, retreating!");
        } else if (healthPercentage > SAFE_HEALTH_THRESHOLD && isRetreating) {
            isRetreating = false;
            logDirect("Health restored, resuming combat");
        }

        // Handle eating if health is low and we have food
        if (healthPercentage < RETREAT_HEALTH_THRESHOLD) {
            if (tryEat()) {
                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
        }

        baritone.getInputOverrideHandler().clearAllKeys();

        // If retreating, move away from target
        if (isRetreating) {
            return handleRetreat();
        }

        // Handle combat based on strategy
        switch (strategy) {
            case AGGRESSIVE:
                return handleAggressiveCombat(isSafeToCancel);
            case DEFENSIVE:
                return handleDefensiveCombat(isSafeToCancel);
            case RANGED:
                return handleRangedCombat(isSafeToCancel);
            case HIT_AND_RUN:
                return handleHitAndRunCombat(isSafeToCancel);
            case BALANCED:
            default:
                return handleBalancedCombat(isSafeToCancel);
        }
    }

    /**
     * Aggressive melee combat with sprint resets and critical hits
     */
    private PathingCommand handleAggressiveCombat(boolean isSafeToCancel) {
        double distance = ctx.player().distanceTo(currentTarget);

        // Switch to best weapon
        switchToBestWeapon();

        if (distance <= MELEE_RANGE) {
            // We're in melee range, attack!
            Optional<Rotation> rotation = RotationUtils.reachable(ctx, new BetterBlockPos(currentTarget.blockPosition()));
            if (rotation.isPresent()) {
                baritone.getLookBehavior().updateTarget(
                    new Rotation(
                        (float) Math.toDegrees(Math.atan2(
                            currentTarget.getZ() - ctx.player().getZ(),
                            currentTarget.getX() - ctx.player().getX()
                        )) - 90,
                        (float) Math.toDegrees(Math.atan2(
                            currentTarget.getY() + currentTarget.getEyeHeight() / 2 - ctx.player().getEyeY(),
                            Math.sqrt(Math.pow(currentTarget.getX() - ctx.player().getX(), 2) +
                                    Math.pow(currentTarget.getZ() - ctx.player().getZ(), 2))
                        )) * -1
                    ),
                    true
                );

                // Attack with critical hits
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastAttackTime > ATTACK_COOLDOWN_TICKS * 50) {
                    // Jump for critical hit if we're on ground
                    if (ctx.player().onGround() && !ctx.player().isSprinting()) {
                        baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, true);
                    }

                    baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
                    lastAttackTime = currentTime;
                }

                // Sprint reset for maximum damage
                if (ctx.player().isSprinting()) {
                    baritone.getInputOverrideHandler().setInputForceState(Input.SPRINT, false);
                }
            }

            // Strafe around target
            performStrafing();

            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
        } else {
            // Path to target
            return new PathingCommand(
                new GoalNear(new BetterBlockPos(currentTarget.blockPosition()), 2),
                PathingCommandType.SET_GOAL_AND_PATH
            );
        }
    }

    /**
     * Defensive combat with shield blocking
     */
    private PathingCommand handleDefensiveCombat(boolean isSafeToCancel) {
        double distance = ctx.player().distanceTo(currentTarget);

        // Detect incoming projectiles
        boolean incomingProjectile = detectIncomingProjectile();

        if (incomingProjectile || distance < MELEE_RANGE) {
            // Switch to shield if we have one
            if (switchToShield()) {
                baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                lastShieldBlockTime = System.currentTimeMillis();
                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
        }

        // If safe, attack
        if (distance <= MELEE_RANGE && !incomingProjectile) {
            switchToBestWeapon();
            return performMeleeAttack();
        }

        // Maintain optimal distance
        if (distance < 2.0) {
            // Too close, back up
            return handleRetreat();
        } else if (distance > MELEE_RANGE) {
            return new PathingCommand(
                new GoalNear(new BetterBlockPos(currentTarget.blockPosition()), 3),
                PathingCommandType.SET_GOAL_AND_PATH
            );
        }

        return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
    }

    /**
     * Ranged combat with bow
     */
    private PathingCommand handleRangedCombat(boolean isSafeToCancel) {
        double distance = ctx.player().distanceTo(currentTarget);

        // Switch to bow
        if (!switchToBow()) {
            logDirect("No bow available, switching to balanced combat");
            return handleBalancedCombat(isSafeToCancel);
        }

        // Maintain optimal bow range (10-25 blocks)
        if (distance < 10.0) {
            // Too close, retreat
            return handleRetreat();
        } else if (distance > BOW_RANGE) {
            // Too far, move closer
            return new PathingCommand(
                new GoalNear(new BetterBlockPos(currentTarget.blockPosition()), 20),
                PathingCommandType.SET_GOAL_AND_PATH
            );
        }

        // Calculate bow trajectory and shoot
        Rotation bowAim = calculateBowTrajectory(currentTarget, distance);
        if (bowAim != null) {
            baritone.getLookBehavior().updateTarget(bowAim, true);

            // Draw and release bow
            baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);

            // Release after full draw (approximately 20 ticks = 1 second)
            if (combatTicks % 20 == 0) {
                baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, false);
            }
        }

        // Strafe to avoid being hit
        performStrafing();

        return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
    }

    /**
     * Hit and run combat with tactical positioning
     */
    private PathingCommand handleHitAndRunCombat(boolean isSafeToCancel) {
        double distance = ctx.player().distanceTo(currentTarget);

        // Cycle: approach -> attack -> retreat -> repeat
        int cycle = (combatTicks / 40) % 2; // 40 ticks = 2 seconds per phase

        if (cycle == 0) {
            // Attack phase
            if (distance <= MELEE_RANGE) {
                switchToBestWeapon();
                performMeleeAttack();
                performStrafing();
                return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            } else {
                return new PathingCommand(
                    new GoalNear(new BetterBlockPos(currentTarget.blockPosition()), 2),
                    PathingCommandType.SET_GOAL_AND_PATH
                );
            }
        } else {
            // Retreat phase
            return handleRetreat();
        }
    }

    /**
     * Balanced combat mixing melee and ranged
     */
    private PathingCommand handleBalancedCombat(boolean isSafeToCancel) {
        double distance = ctx.player().distanceTo(currentTarget);

        // Use bow for long range, melee for close range
        if (distance > MELEE_RANGE && distance < BOW_RANGE && hasBow()) {
            return handleRangedCombat(isSafeToCancel);
        } else if (distance <= MELEE_RANGE) {
            return handleAggressiveCombat(isSafeToCancel);
        } else {
            // Move to optimal range
            return new PathingCommand(
                new GoalNear(new BetterBlockPos(currentTarget.blockPosition()), 3),
                PathingCommandType.SET_GOAL_AND_PATH
            );
        }
    }

    /**
     * Perform melee attack
     */
    private PathingCommand performMeleeAttack() {
        Optional<Rotation> rotation = RotationUtils.reachable(ctx, new BetterBlockPos(currentTarget.blockPosition()));
        if (rotation.isPresent()) {
            // Aim at target center mass
            Rotation targetRotation = new Rotation(
                (float) Math.toDegrees(Math.atan2(
                    currentTarget.getZ() - ctx.player().getZ(),
                    currentTarget.getX() - ctx.player().getX()
                )) - 90,
                (float) Math.toDegrees(Math.atan2(
                    currentTarget.getY() + currentTarget.getEyeHeight() / 2 - ctx.player().getEyeY(),
                    Math.sqrt(Math.pow(currentTarget.getX() - ctx.player().getX(), 2) +
                            Math.pow(currentTarget.getZ() - ctx.player().getZ(), 2))
                )) * -1
            );

            baritone.getLookBehavior().updateTarget(targetRotation, true);

            long currentTime = System.currentTimeMillis();
            if (currentTime - lastAttackTime > ATTACK_COOLDOWN_TICKS * 50) {
                baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
                lastAttackTime = currentTime;
            }
        }

        return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
    }

    /**
     * Retreat from target
     */
    private PathingCommand handleRetreat() {
        Vec3 awayDirection = ctx.player().position().subtract(currentTarget.position()).normalize();
        BlockPos retreatPos = ctx.playerFeet().offset(
            (int) (awayDirection.x * 10),
            0,
            (int) (awayDirection.z * 10)
        );

        performStrafing();

        return new PathingCommand(
            new GoalNear(new BetterBlockPos(retreatPos), 1),
            PathingCommandType.SET_GOAL_AND_PATH
        );
    }

    /**
     * Predictive strafing to avoid attacks
     */
    private void performStrafing() {
        if (combatTicks % STRAFE_CHANGE_INTERVAL == 0) {
            // Change strafe direction randomly
            double angle = Math.random() * Math.PI * 2;
            strafeDirection = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            strafeTicks = 0;
        }

        // Apply strafe movement
        if (strafeDirection.x > 0.5) {
            baritone.getInputOverrideHandler().setInputForceState(Input.MOVE_RIGHT, true);
        } else if (strafeDirection.x < -0.5) {
            baritone.getInputOverrideHandler().setInputForceState(Input.MOVE_LEFT, true);
        }

        if (strafeDirection.z > 0.5) {
            baritone.getInputOverrideHandler().setInputForceState(Input.MOVE_FORWARD, true);
        } else if (strafeDirection.z < -0.5) {
            baritone.getInputOverrideHandler().setInputForceState(Input.MOVE_BACK, true);
        }

        strafeTicks++;
    }

    /**
     * Calculate bow trajectory for target
     */
    private Rotation calculateBowTrajectory(Entity target, double distance) {
        // Simplified bow trajectory calculation
        // For full power shot, arrow velocity is approximately 3.0 blocks/tick
        double arrowVelocity = 3.0;
        double gravity = 0.05; // Minecraft arrow gravity

        Vec3 targetPos = target.position().add(0, target.getEyeHeight() / 2, 0);
        Vec3 playerPos = ctx.player().getEyePosition();

        double deltaX = targetPos.x - playerPos.x;
        double deltaY = targetPos.y - playerPos.y;
        double deltaZ = targetPos.z - playerPos.z;
        double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);

        // Calculate pitch angle for trajectory
        double angle = Math.atan((arrowVelocity * arrowVelocity - Math.sqrt(
            Math.pow(arrowVelocity, 4) - gravity * (gravity * horizontalDistance * horizontalDistance +
            2 * deltaY * arrowVelocity * arrowVelocity)
        )) / (gravity * horizontalDistance));

        float yaw = (float) Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90;
        float pitch = (float) -Math.toDegrees(angle);

        // Lead target based on velocity
        Vec3 targetVelocity = target.getDeltaMovement();
        double timeToImpact = horizontalDistance / arrowVelocity;
        double leadX = targetVelocity.x * timeToImpact * 20; // Convert to blocks
        double leadZ = targetVelocity.z * timeToImpact * 20;

        yaw += (float) Math.toDegrees(Math.atan2(leadZ, leadX));

        return new Rotation(yaw, pitch);
    }

    /**
     * Detect incoming projectiles
     */
    private boolean detectIncomingProjectile() {
        for (Entity entity : ctx.entities()) {
            if (entity instanceof Projectile) {
                Projectile projectile = (Projectile) entity;
                // Check if projectile is heading towards us
                Vec3 projectileVelocity = projectile.getDeltaMovement();
                Vec3 toPlayer = ctx.player().position().subtract(projectile.position()).normalize();
                double dotProduct = projectileVelocity.normalize().dot(toPlayer);

                if (dotProduct > 0.8 && projectile.distanceTo(ctx.player()) < 10) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Try to eat food
     */
    private boolean tryEat() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = ctx.player().getInventory().getItem(i);
            if (stack.getItem() instanceof ItemNameBlockItem || stack.getItem().isEdible()) {
                ctx.player().getInventory().selected = i;
                baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                return true;
            }
        }
        return false;
    }

    /**
     * Switch to best weapon
     */
    private void switchToBestWeapon() {
        int bestSlot = -1;
        double bestDamage = 0;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = ctx.player().getInventory().getItem(i);
            if (stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem) {
                // Calculate damage (simplified)
                double damage = 1.0;
                if (stack.getItem() instanceof SwordItem) {
                    damage = 4.0 + ((TieredItem) stack.getItem()).getTier().getAttackDamageBonus();
                } else if (stack.getItem() instanceof AxeItem) {
                    damage = 3.0 + ((TieredItem) stack.getItem()).getTier().getAttackDamageBonus();
                }

                if (damage > bestDamage) {
                    bestDamage = damage;
                    bestSlot = i;
                }
            }
        }

        if (bestSlot != -1) {
            ctx.player().getInventory().selected = bestSlot;
        }
    }

    /**
     * Switch to shield
     */
    private boolean switchToShield() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = ctx.player().getInventory().getItem(i);
            if (stack.getItem() instanceof ShieldItem) {
                ctx.player().getInventory().selected = i;
                return true;
            }
        }
        // Check offhand
        return ctx.player().getOffhandItem().getItem() instanceof ShieldItem;
    }

    /**
     * Switch to bow
     */
    private boolean switchToBow() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = ctx.player().getInventory().getItem(i);
            if (stack.getItem() instanceof BowItem) {
                // Check if we have arrows
                if (hasArrows()) {
                    ctx.player().getInventory().selected = i;
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check if player has bow
     */
    private boolean hasBow() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = ctx.player().getInventory().getItem(i);
            if (stack.getItem() instanceof BowItem && hasArrows()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if player has arrows
     */
    private boolean hasArrows() {
        for (ItemStack stack : ctx.player().getInventory().items) {
            if (stack.getItem() instanceof ArrowItem) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get player health percentage
     */
    private double getHealthPercentage() {
        return ctx.player().getHealth() / ctx.player().getMaxHealth();
    }

    /**
     * Find best target based on distance, health, and threat level
     */
    private Entity findBestTarget() {
        List<Entity> potentialTargets = getPotentialTargets();
        if (potentialTargets.isEmpty()) {
            return null;
        }

        // Score each target based on multiple factors
        return potentialTargets.stream()
            .min((e1, e2) -> {
                double score1 = calculateTargetScore(e1);
                double score2 = calculateTargetScore(e2);
                return Double.compare(score1, score2);
            })
            .orElse(null);
    }

    /**
     * Calculate target priority score (lower is better)
     */
    private double calculateTargetScore(Entity entity) {
        double distance = entity.distanceTo(ctx.player());
        double threatMultiplier = 1.0;

        // Higher threat entities get priority
        if (entity instanceof Enemy) {
            threatMultiplier = 0.8;
        }
        if (entity.getType() == EntityType.CREEPER) {
            threatMultiplier = 0.6; // Prioritize creepers!
        }
        if (entity instanceof WitherBoss) {
            threatMultiplier = 0.5; // Highest priority for bosses
        }

        // Entities attacking us get higher priority
        if (entity instanceof Mob) {
            Mob mob = (Mob) entity;
            if (mob.getTarget() != null && mob.getTarget().equals(ctx.player())) {
                threatMultiplier *= 0.7;
            }
        }

        return distance * threatMultiplier;
    }

    /**
     * Check if entity is a valid target
     */
    private boolean isValidTarget(Entity entity) {
        if (entity == null || !entity.isAlive() || entity.equals(ctx.player())) {
            return false;
        }

        if (entity.distanceTo(ctx.player()) > maxRange) {
            return false;
        }

        // Apply custom filter if set
        if (targetFilter != null) {
            return targetFilter.test(entity);
        }

        return true;
    }

    @Override
    public void onLostControl() {
        active = false;
        currentTarget = null;
        isRetreating = false;
        baritone.getInputOverrideHandler().clearAllKeys();
        logDirect("Combat mode deactivated");
    }

    @Override
    public String displayName0() {
        return "Combat - " + strategy + (currentTarget != null ? " [" + currentTarget.getName().getString() + "]" : "");
    }

    @Override
    public boolean isTemporary() {
        return false;
    }

    @Override
    public double priority() {
        // High priority when health is low or target is close
        if (currentTarget != null && currentTarget.distanceTo(ctx.player()) < 5) {
            return 3.0; // Very high priority for close targets
        }
        return 2.5; // High priority in general
    }
}
