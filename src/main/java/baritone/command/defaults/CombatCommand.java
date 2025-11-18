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

package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.process.ICombatProcess;
import net.minecraft.world.entity.EntityType;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class CombatCommand extends Command {

    public CombatCommand(IBaritone baritone) {
        super(baritone, "combat", "pvp", "fight");
    }

    @Override
    public void execute(String label, IArgConsumer args) throws CommandException {
        args.requireMax(2);

        if (args.hasExactly(0)) {
            // No arguments, start default combat mode (hostile mobs)
            baritone.getCombatProcess().combat();
            logDirect("Combat mode activated - targeting hostile mobs");
            return;
        }

        // Check if first argument is a strategy
        String firstArg = args.peekString();
        try {
            ICombatProcess.CombatStrategy strategy = ICombatProcess.CombatStrategy.valueOf(firstArg.toUpperCase());
            args.get(); // consume the argument
            baritone.getCombatProcess().setCombatStrategy(strategy);
            logDirect("Combat strategy set to: " + strategy);

            // If there's a second argument, it's the range
            if (args.hasAny()) {
                double range = args.getAs(Double.class);
                baritone.getCombatProcess().combat(range);
                logDirect("Combat mode activated with range: " + range);
            } else {
                baritone.getCombatProcess().combat();
                logDirect("Combat mode activated");
            }
            return;
        } catch (IllegalArgumentException e) {
            // Not a strategy, might be entity type or range
        }

        // Try to parse as range
        try {
            double range = Double.parseDouble(firstArg);
            args.get(); // consume the argument
            baritone.getCombatProcess().combat(range);
            logDirect("Combat mode activated with range: " + range + " blocks");
            return;
        } catch (NumberFormatException e) {
            // Not a number, might be entity type
        }

        // Try to parse as entity type
        String entityTypeName = args.getString().toUpperCase();
        try {
            EntityType<?> entityType = EntityType.byString(entityTypeName.toLowerCase())
                .orElseThrow(() -> new CommandInvalidTypeException(args.consumed(), "an entity type"));

            // Check for range as second argument
            double range = 32.0;
            if (args.hasAny()) {
                range = args.getAs(Double.class);
            }

            baritone.getCombatProcess().combat(range, entityType);
            logDirect("Combat mode activated - targeting " + entityTypeName + " within " + range + " blocks");
        } catch (CommandException ex) {
            throw new CommandInvalidTypeException(args.consumed(), "a valid strategy (AGGRESSIVE, DEFENSIVE, BALANCED, RANGED, HIT_AND_RUN), entity type, or range");
        }
    }

    @Override
    public Stream<String> tabComplete(String label, IArgConsumer args) {
        if (args.hasExactlyOne()) {
            return Stream.concat(
                Arrays.stream(ICombatProcess.CombatStrategy.values()).map(Enum::name),
                Stream.of("zombie", "skeleton", "creeper", "spider", "player", "32", "16", "64")
            );
        }
        return Stream.empty();
    }

    @Override
    public String getShortDesc() {
        return "Enter combat mode";
    }

    @Override
    public List<String> getLongDesc() {
        return Arrays.asList(
                "The combat command activates automated combat with advanced tactics.",
                "",
                "Features:",
                "- Predictive strafing to avoid attacks",
                "- Shield blocking for projectiles",
                "- Bow combat with trajectory calculation",
                "- Sprint resets for critical hits",
                "- Automatic weapon switching",
                "- Health-based tactical retreats",
                "",
                "Usage:",
                "> combat - Start combat targeting hostile mobs",
                "> combat <range> - Combat within specified range (e.g., 'combat 32')",
                "> combat <strategy> - Set combat strategy and start",
                "> combat <strategy> <range> - Set strategy and range",
                "> combat <entity_type> - Target specific entity type",
                "> combat <entity_type> <range> - Target entity type within range",
                "",
                "Strategies:",
                "- AGGRESSIVE: Melee-focused with critical hits",
                "- DEFENSIVE: Shield blocking and tactical positioning",
                "- BALANCED: Mix of melee and ranged (default)",
                "- RANGED: Bow combat, maintain distance",
                "- HIT_AND_RUN: Attack and retreat cycles",
                "",
                "Examples:",
                "> combat aggressive",
                "> combat ranged 20",
                "> combat zombie 16",
                "> combat player 32"
        );
    }
}
