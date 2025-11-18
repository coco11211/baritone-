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
import baritone.seedsearch.SeedAnalyzer;
import baritone.seedsearch.SeedResult;
import baritone.seedsearch.SeedScorer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/**
 * Command to search for optimal Minecraft seeds.
 * Analyzes thousands of seeds for spawn biome, nearby structures, and overall quality.
 */
public class SeedSearchCommand extends Command {

    private SeedAnalyzer analyzer;
    private volatile boolean isSearching = false;
    private volatile int progress = 0;
    private volatile int total = 0;

    public SeedSearchCommand(IBaritone baritone) {
        super(baritone, "seedsearch", "seeds");
    }

    @Override
    public void execute(String label, IArgConsumer args) throws CommandException {
        if (isSearching) {
            logDirect("Seed search already in progress! Use 'seedsearch stop' to cancel.");
            return;
        }

        // Parse command
        if (args.hasAny() && args.peekString().equalsIgnoreCase("stop")) {
            stopSearch();
            return;
        }

        // Get number of seeds to search (default: 1000)
        int count = 1000;
        if (args.hasAny()) {
            try {
                count = Integer.parseInt(args.getString());
                if (count < 1 || count > 100000) {
                    logDirect("Count must be between 1 and 100,000");
                    return;
                }
            } catch (NumberFormatException e) {
                logDirect("Invalid number: " + args.getString());
                return;
            }
        }

        // Get search radius (default: 2000 blocks)
        int radius = 2000;
        if (args.hasAny()) {
            try {
                radius = Integer.parseInt(args.getString());
                if (radius < 100 || radius > 10000) {
                    logDirect("Radius must be between 100 and 10,000 blocks");
                    return;
                }
            } catch (NumberFormatException e) {
                logDirect("Invalid radius: " + args.getString());
                return;
            }
        }

        // Get max results (default: 10)
        int maxResults = 10;
        if (args.hasAny()) {
            try {
                maxResults = Integer.parseInt(args.getString());
                if (maxResults < 1 || maxResults > 100) {
                    logDirect("Max results must be between 1 and 100");
                    return;
                }
            } catch (NumberFormatException e) {
                logDirect("Invalid max results: " + args.getString());
                return;
            }
        }

        // Start search
        startSearch(count, radius, maxResults);
    }

    private void startSearch(int count, int radius, int maxResults) {
        isSearching = true;
        progress = 0;
        total = count;

        logDirect(ChatFormatting.GOLD + "=== MINECRAFT SEED SEARCH ===");
        logDirect(String.format("Analyzing %,d seeds...", count));
        logDirect(String.format("Search radius: %,d blocks", radius));
        logDirect(String.format("Keeping top %d results", maxResults));
        logDirect("");

        // Create analyzer
        analyzer = new SeedAnalyzer(new SeedScorer(), radius, maxResults);

        // Run search in background thread
        Thread searchThread = new Thread(() -> {
            try {
                List<SeedResult> results = analyzer.analyzeSeedsRandom(count,
                    (current, total, found) -> {
                        progress = current;
                        if (current % 500 == 0) {
                            logDirect(String.format(ChatFormatting.GRAY +
                                "Progress: %,d/%,d seeds analyzed (%d%%) - %d good seeds found",
                                current, total, (current * 100 / total), found));
                        }
                    });

                // Display results
                displayResults(results);

            } catch (Exception e) {
                logDirect(ChatFormatting.RED + "Error during seed search: " + e.getMessage());
                e.printStackTrace();
            } finally {
                isSearching = false;
            }
        }, "SeedSearch");

        searchThread.setDaemon(true);
        searchThread.start();
    }

    private void displayResults(List<SeedResult> results) {
        logDirect("");
        logDirect(ChatFormatting.GOLD + "=== SEARCH COMPLETE ===");
        logDirect(String.format("Analyzed %,d seeds, found %d excellent candidates:", total, results.size()));
        logDirect("");

        if (results.isEmpty()) {
            logDirect(ChatFormatting.YELLOW + "No good seeds found. Try increasing the search count.");
            return;
        }

        // Display top results
        for (int i = 0; i < Math.min(results.size(), 10); i++) {
            SeedResult result = results.get(i);
            displaySeedResult(i + 1, result);
        }

        logDirect("");
        logDirect(ChatFormatting.GREEN + "Copy a seed value to use it in world creation!");
    }

    private void displaySeedResult(int rank, SeedResult result) {
        // Header with rank and score
        String quality = SeedScorer.getQualityRating(result.getScore());
        ChatFormatting qualityColor = getQualityColor(quality);

        MutableComponent header = Component.literal(String.format("%d. ", rank))
            .withStyle(ChatFormatting.WHITE);

        MutableComponent seedComponent = Component.literal(String.format("Seed: %d", result.getSeed()))
            .withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD,
                    String.valueOf(result.getSeed())))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    Component.literal("Click to copy seed"))));

        MutableComponent scoreComponent = Component.literal(
            String.format(" | Score: %.1f (%s)", result.getScore(), quality))
            .withStyle(qualityColor);

        logDirect(header.append(seedComponent).append(scoreComponent));

        // Spawn info
        logDirect(String.format("   Spawn: %s in %s",
            result.getSpawnPos().toShortString(),
            result.getSpawnBiome() != null ?
                result.getSpawnBiome().location().getPath() : "Unknown"));

        // Structures
        if (!result.getNearbyStructures().isEmpty()) {
            StringBuilder structures = new StringBuilder("   Structures: ");
            result.getNearbyStructures().stream()
                .limit(5)
                .forEach(s -> structures.append(String.format("%s(%.0fm) ", s.type, s.distance)));
            if (result.getNearbyStructures().size() > 5) {
                structures.append(String.format("+ %d more",
                    result.getNearbyStructures().size() - 5));
            }
            logDirect(structures.toString());
        }

        logDirect("");
    }

    private ChatFormatting getQualityColor(String quality) {
        switch (quality) {
            case "GODLY": return ChatFormatting.LIGHT_PURPLE;
            case "EXCELLENT": return ChatFormatting.GREEN;
            case "GREAT": return ChatFormatting.DARK_GREEN;
            case "GOOD": return ChatFormatting.YELLOW;
            case "DECENT": return ChatFormatting.GRAY;
            case "POOR": return ChatFormatting.RED;
            default: return ChatFormatting.DARK_RED;
        }
    }

    private void stopSearch() {
        if (!isSearching) {
            logDirect("No search in progress.");
            return;
        }
        isSearching = false;
        logDirect("Stopping seed search...");
    }

    @Override
    public Stream<String> tabComplete(String label, IArgConsumer args) {
        return Stream.of("1000", "5000", "10000", "stop");
    }

    @Override
    public String getShortDesc() {
        return "Search for optimal Minecraft seeds";
    }

    @Override
    public List<String> getLongDesc() {
        return Arrays.asList(
            "The seedsearch command analyzes thousands of random Minecraft seeds to find the best spawns.",
            "It checks spawn biomes, nearby structures (villages, temples, shipwrecks, etc.), and scores them.",
            "",
            "Features:",
            "- Generates and tests thousands of seeds using brute force",
            "- Checks spawn biome quality",
            "- Locates nearby villages, temples, shipwrecks, and other structures",
            "- Ranks seeds using a scoring system (no AI, just heuristics)",
            "- Displays top candidates with clickable seed values",
            "",
            "Usage:",
            "> seedsearch [count] [radius] [maxResults]",
            "  count      - Number of seeds to analyze (default: 1000, max: 100,000)",
            "  radius     - Search radius in blocks (default: 2000, max: 10,000)",
            "  maxResults - Number of top results to keep (default: 10, max: 100)",
            "",
            "> seedsearch stop - Stop current search",
            "",
            "Examples:",
            "> seedsearch              - Search 1000 seeds with default settings",
            "> seedsearch 5000         - Search 5000 seeds",
            "> seedsearch 10000 3000   - Search 10000 seeds within 3000 blocks",
            "> seedsearch 1000 2000 20 - Search 1000 seeds, keep top 20 results",
            "",
            "Note: Larger search counts take longer but find better seeds!"
        );
    }
}
