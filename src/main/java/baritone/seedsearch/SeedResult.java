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

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the analysis result for a single seed.
 * Contains spawn information, nearby structures, and scoring data.
 */
public class SeedResult implements Comparable<SeedResult> {

    private final long seed;
    private final BlockPos spawnPos;
    private final ResourceKey<Biome> spawnBiome;
    private final List<StructureInfo> nearbyStructures;
    private double score;

    public SeedResult(long seed, BlockPos spawnPos, ResourceKey<Biome> spawnBiome) {
        this.seed = seed;
        this.spawnPos = spawnPos;
        this.spawnBiome = spawnBiome;
        this.nearbyStructures = new ArrayList<>();
        this.score = 0.0;
    }

    public void addStructure(String type, BlockPos position, double distance) {
        nearbyStructures.add(new StructureInfo(type, position, distance));
    }

    public void setScore(double score) {
        this.score = score;
    }

    public long getSeed() {
        return seed;
    }

    public BlockPos getSpawnPos() {
        return spawnPos;
    }

    public ResourceKey<Biome> getSpawnBiome() {
        return spawnBiome;
    }

    public List<StructureInfo> getNearbyStructures() {
        return nearbyStructures;
    }

    public double getScore() {
        return score;
    }

    public int getStructureCount(String type) {
        return (int) nearbyStructures.stream()
                .filter(s -> s.type.equals(type))
                .count();
    }

    @Override
    public int compareTo(SeedResult other) {
        // Higher scores first
        return Double.compare(other.score, this.score);
    }

    @Override
    public String toString() {
        return String.format("Seed: %d | Score: %.2f | Spawn: %s (%s) | Structures: %d",
                seed, score, spawnPos.toShortString(),
                spawnBiome.location().getPath(), nearbyStructures.size());
    }

    /**
     * Represents a structure found near spawn
     */
    public static class StructureInfo {
        public final String type;
        public final BlockPos position;
        public final double distance;

        public StructureInfo(String type, BlockPos position, double distance) {
            this.type = type;
            this.position = position;
            this.distance = distance;
        }

        @Override
        public String toString() {
            return String.format("%s at %s (%.0fm)", type, position.toShortString(), distance);
        }
    }
}
