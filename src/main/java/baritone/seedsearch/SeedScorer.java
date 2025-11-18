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

package baritone.seedsearch;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import java.util.HashMap;
import java.util.Map;

/**
 * Scores seeds based on configurable criteria using heuristics.
 * No AI - just brute force analysis with weighted scoring.
 */
public class SeedScorer {

    // Biome scoring weights (desirable spawn biomes)
    private static final Map<ResourceKey<Biome>, Double> BIOME_SCORES = new HashMap<>();

    // Structure scoring weights
    private static final Map<String, Double> STRUCTURE_SCORES = new HashMap<>();

    // Distance penalty multipliers (closer is better)
    private static final double DISTANCE_PENALTY_FACTOR = 0.001;

    static {
        // Preferred spawn biomes (positive scores)
        BIOME_SCORES.put(Biomes.PLAINS, 10.0);
        BIOME_SCORES.put(Biomes.SUNFLOWER_PLAINS, 12.0);
        BIOME_SCORES.put(Biomes.FOREST, 8.0);
        BIOME_SCORES.put(Biomes.BIRCH_FOREST, 8.0);
        BIOME_SCORES.put(Biomes.FLOWER_FOREST, 10.0);
        BIOME_SCORES.put(Biomes.TAIGA, 7.0);
        BIOME_SCORES.put(Biomes.SAVANNA, 9.0);
        BIOME_SCORES.put(Biomes.MEADOW, 11.0);

        // Undesirable spawn biomes (negative scores)
        BIOME_SCORES.put(Biomes.OCEAN, -15.0);
        BIOME_SCORES.put(Biomes.DEEP_OCEAN, -20.0);
        BIOME_SCORES.put(Biomes.FROZEN_OCEAN, -20.0);
        BIOME_SCORES.put(Biomes.DESERT, -5.0);
        BIOME_SCORES.put(Biomes.SNOWY_PLAINS, -8.0);
        BIOME_SCORES.put(Biomes.ICE_SPIKES, -10.0);
        BIOME_SCORES.put(Biomes.SWAMP, -7.0);
        BIOME_SCORES.put(Biomes.MUSHROOM_FIELDS, -5.0); // Rare but isolated

        // Structure values (per structure found)
        STRUCTURE_SCORES.put("village", 25.0);
        STRUCTURE_SCORES.put("desert_pyramid", 15.0);
        STRUCTURE_SCORES.put("jungle_pyramid", 15.0);
        STRUCTURE_SCORES.put("shipwreck", 12.0);
        STRUCTURE_SCORES.put("ruined_portal", 18.0);
        STRUCTURE_SCORES.put("pillager_outpost", 8.0); // Useful but dangerous
        STRUCTURE_SCORES.put("ocean_ruin", 5.0);
        STRUCTURE_SCORES.put("buried_treasure", 10.0);
        STRUCTURE_SCORES.put("mineshaft", 6.0);
        STRUCTURE_SCORES.put("stronghold", 30.0); // Very valuable
        STRUCTURE_SCORES.put("mansion", 20.0);
        STRUCTURE_SCORES.put("monument", 15.0);
    }

    /**
     * Calculate the total score for a seed result.
     * Higher scores indicate more desirable seeds.
     *
     * Scoring formula:
     * - Base score from spawn biome
     * - Bonus points for each structure type found
     * - Distance penalty (closer structures = higher bonus)
     * - Diversity bonus for multiple structure types
     */
    public double calculateScore(SeedResult result) {
        double score = 0.0;

        // 1. Biome score
        score += getBiomeScore(result.getSpawnBiome());

        // 2. Structure scores with distance penalty
        Map<String, Integer> structureTypeCounts = new HashMap<>();
        for (SeedResult.StructureInfo structure : result.getNearbyStructures()) {
            double baseScore = STRUCTURE_SCORES.getOrDefault(structure.type, 5.0);
            double distancePenalty = structure.distance * DISTANCE_PENALTY_FACTOR;
            score += baseScore * Math.max(0.1, 1.0 - distancePenalty);

            // Track structure types for diversity bonus
            structureTypeCounts.put(structure.type,
                structureTypeCounts.getOrDefault(structure.type, 0) + 1);
        }

        // 3. Diversity bonus (more structure types = better)
        int uniqueStructureTypes = structureTypeCounts.size();
        if (uniqueStructureTypes >= 5) {
            score += 20.0; // Excellent diversity
        } else if (uniqueStructureTypes >= 3) {
            score += 10.0; // Good diversity
        }

        // 4. Village proximity super bonus (villages are king for speedruns)
        long villageCount = result.getNearbyStructures().stream()
            .filter(s -> s.type.equals("village") && s.distance < 500)
            .count();
        if (villageCount > 0) {
            score += 15.0 * villageCount;
        }

        return score;
    }

    /**
     * Get the score for a specific biome
     */
    private double getBiomeScore(ResourceKey<Biome> biome) {
        return BIOME_SCORES.getOrDefault(biome, 0.0);
    }

    /**
     * Get a human-readable quality rating
     */
    public static String getQualityRating(double score) {
        if (score >= 100) return "GODLY";
        if (score >= 75) return "EXCELLENT";
        if (score >= 50) return "GREAT";
        if (score >= 25) return "GOOD";
        if (score >= 0) return "DECENT";
        if (score >= -25) return "POOR";
        return "TERRIBLE";
    }

    /**
     * Customize biome score (for user preferences)
     */
    public void setBiomeScore(ResourceKey<Biome> biome, double score) {
        BIOME_SCORES.put(biome, score);
    }

    /**
     * Customize structure score (for user preferences)
     */
    public void setStructureScore(String structureType, double score) {
        STRUCTURE_SCORES.put(structureType, score);
    }
}
