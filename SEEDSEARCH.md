# Minecraft Seed Search Super-Tool

A powerful brute-force seed analysis tool for Baritone that helps you find the perfect Minecraft world seed.

## Features

🌍 **Mass Seed Generation** - Analyze thousands of random seeds in seconds

🏔️ **Spawn Biome Analysis** - Automatically checks spawn biome quality

🏘️ **Structure Detection** - Locates nearby villages, temples, shipwrecks, and more

📊 **Intelligent Scoring** - Ranks seeds using weighted heuristics (no AI, pure math)

📋 **Beautiful Visualization** - Displays results with clickable seed values and detailed statistics

## Quick Start

### Basic Usage

```
#seedsearch
```

This will analyze 1,000 random seeds and display the top 10 results.

### Advanced Usage

```
#seedsearch [count] [radius] [maxResults]
```

**Parameters:**
- `count` - Number of seeds to analyze (default: 1000, max: 100,000)
- `radius` - Search radius in blocks for structures (default: 2000, max: 10,000)
- `maxResults` - Number of top results to keep (default: 10, max: 100)

**Examples:**
```
#seedsearch 5000              Search 5,000 seeds
#seedsearch 10000 3000        Search 10,000 seeds within 3,000 blocks
#seedsearch 1000 2000 20      Search 1,000 seeds, show top 20 results
#seedsearch stop              Stop current search
```

## How It Works

### 1. Seed Generation
- Uses Java's ThreadLocalRandom to generate cryptographically random seeds
- Can test anywhere from 1 to 100,000 seeds per run
- Fully parallelizable for maximum performance

### 2. Spawn Analysis
- Determines world spawn point using Minecraft's spawn algorithm
- Analyzes spawn biome quality
- Checks terrain viability

### 3. Structure Finding
The tool searches for these structures near spawn:
- **Villages** - Critical for speedruns and early resources
- **Desert Pyramids** - TNT and loot
- **Jungle Pyramids** - Traps and treasures
- **Swamp Huts** - Witch farms
- **Shipwrecks** - Ocean loot and resources
- **Ocean Ruins** - Underwater treasures
- **Ruined Portals** - Early Nether access
- **Pillager Outposts** - Raids and totems
- **Buried Treasure** - Rare loot
- **Mineshafts** - Cave spiders and rails
- **Strongholds** - End portal access
- **Woodland Mansions** - Totems and exclusive blocks
- **Ocean Monuments** - Guardians and prismarine

### 4. Scoring System

Seeds are scored based on multiple factors:

#### Biome Scores
**Highly Desirable (+8 to +12 points):**
- Plains, Sunflower Plains
- Flower Forest, Meadow
- Forest, Birch Forest
- Savanna, Taiga

**Undesirable (-5 to -20 points):**
- Ocean, Deep Ocean (very bad for spawn)
- Frozen biomes
- Desert
- Swamp
- Mushroom Fields (isolated)

#### Structure Scores
- **Village** - 25 points (king of structures)
- **Stronghold** - 30 points (endgame access)
- **Ruined Portal** - 18 points (Nether access)
- **Temples** - 15 points each
- **Shipwrecks** - 12 points
- **Mansions** - 20 points
- Others - 5-15 points based on utility

#### Distance Penalties
- Closer structures receive higher bonuses
- Penalty factor: distance × 0.001
- Structures beyond 1000 blocks contribute minimal score

#### Diversity Bonus
- **5+ structure types** - +20 points (excellent diversity)
- **3-4 structure types** - +10 points (good diversity)

#### Village Proximity Super Bonus
- Villages within 500 blocks - +15 points per village
- Critical for speedrun-viable seeds

### 5. Result Visualization

Results are displayed with:
- **Rank** - Position in top results
- **Seed Value** - Click to copy to clipboard
- **Score** - Numerical score with quality rating
- **Spawn Info** - Coordinates and biome
- **Structure List** - Nearby structures with distances

**Quality Ratings:**
- **GODLY** (100+) - Exceptional seeds, perfect for speedruns
- **EXCELLENT** (75-99) - Outstanding spawn conditions
- **GREAT** (50-74) - Very good seeds
- **GOOD** (25-49) - Above average
- **DECENT** (0-24) - Acceptable
- **POOR** (-25-0) - Below average
- **TERRIBLE** (<-25) - Avoid these seeds

## Performance Tips

### For Quick Results (30 seconds)
```
#seedsearch 1000
```
Good for finding decent seeds quickly.

### For Great Seeds (2-3 minutes)
```
#seedsearch 5000
```
Recommended balance of time vs. quality.

### For Godly Seeds (5-10 minutes)
```
#seedsearch 20000 3000 20
```
Searches 20,000 seeds within 3,000 blocks, keeps top 20.

### For Speedrun-Perfect Seeds (30+ minutes)
```
#seedsearch 100000 5000 50
```
Maximum search - finds the absolute best seeds.

## Technical Architecture

### Components

**SeedResult** (`baritone/seedsearch/SeedResult.java`)
- Data structure for storing analysis results
- Contains seed, spawn position, biome, structures, and score
- Implements Comparable for automatic sorting

**SeedScorer** (`baritone/seedsearch/SeedScorer.java`)
- Weighted scoring system
- Configurable biome and structure preferences
- Distance penalty calculations
- Diversity bonus computation

**SeedAnalyzer** (`baritone/seedsearch/SeedAnalyzer.java`)
- Core analysis engine
- Random seed generation
- Minecraft world generation interaction
- Structure location algorithms
- Multi-threaded for performance

**SeedSearchCommand** (`baritone/command/defaults/SeedSearchCommand.java`)
- User interface command
- Progress reporting
- Result formatting and display
- Background thread management

### Design Philosophy

**No AI - Pure Brute Force**
- No machine learning or neural networks
- Simple weighted heuristics based on Minecraft mechanics
- Deterministic and explainable results

**Performance First**
- Lightweight analysis (no full chunk generation)
- Multi-threaded seed generation
- Efficient structure lookups using Minecraft APIs
- Progressive result updates

**User Friendly**
- Clear progress reporting every 500 seeds
- Clickable seed values
- Detailed structure information
- Quality ratings for easy interpretation

## Customization

The scoring system can be modified by editing `SeedScorer.java`:

```java
// Adjust biome preferences
BIOME_SCORES.put(Biomes.DESERT, 10.0);  // Make desert spawns valuable

// Adjust structure values
STRUCTURE_SCORES.put("village", 50.0);  // Double village importance

// Adjust distance penalty
DISTANCE_PENALTY_FACTOR = 0.002;  // Make distance more important
```

## Known Limitations

1. **Version Compatibility**: Optimized for Minecraft 1.18+ with modern world generation
2. **Server Access**: Requires singleplayer or integrated server for full analysis
3. **Structure Detection**: Some structure types may not be detected in all game versions
4. **Performance**: Large searches (>50,000 seeds) may take significant time

## Future Enhancements

Potential improvements for future versions:
- [ ] Biome variety analysis (multiple biomes near spawn)
- [ ] Terrain analysis (flatness, height variation)
- [ ] Resource density estimation
- [ ] Nether spawn analysis
- [ ] End island analysis
- [ ] Custom scoring profiles
- [ ] Seed database persistence
- [ ] Multi-dimensional analysis (Overworld + Nether + End)
- [ ] Parallel processing across multiple CPU cores
- [ ] GPU acceleration for massive searches

## Contributing

Found a bug or want to add a feature? Contributions welcome!

Key areas for improvement:
- Structure detection accuracy across Minecraft versions
- Additional scoring heuristics
- Performance optimizations
- Better visualization options

## License

This code is part of Baritone and follows the same LGPL-3.0 license.

---

**Built with brute force, not AI. 🔨**

*Finding perfect Minecraft seeds, one calculation at a time.*
