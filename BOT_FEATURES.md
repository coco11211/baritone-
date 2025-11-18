# Baritone++ Automation Bots

This document describes the new advanced automation features added to Baritone.

## Overview

Baritone has been extended with 10 major automation bot features, transforming it into a comprehensive Minecraft automation framework. All features use deterministic logic (no machine learning) and follow Baritone's existing architecture patterns.

---

## 1. 🔥 Combat Bot (Baritone++ Pathfinder)

**Status:** ✅ Fully Implemented

### Features
- **Multiple Combat Strategies:**
  - AGGRESSIVE: Melee-focused with sprint resets and critical hits
  - DEFENSIVE: Shield blocking and tactical positioning
  - BALANCED: Mix of melee and ranged attacks (default)
  - RANGED: Bow combat with distance maintenance
  - HIT_AND_RUN: Attack and retreat cycles

- **Advanced Combat Mechanics:**
  - Predictive strafing to avoid projectiles
  - Automatic shield blocking when detecting incoming attacks
  - Bow trajectory calculation with target leading
  - Sprint reset for critical hits
  - Automatic weapon switching based on target
  - Health-based tactical retreats
  - Auto-eat when health is low

- **Intelligent Targeting:**
  - Priority-based target selection
  - Distance and threat level scoring
  - Creeper prioritization
  - Support for custom entity filters

### Commands
```
/combat - Start combat targeting hostile mobs
/combat <range> - Combat within specified range
/combat <strategy> - Set combat strategy (aggressive/defensive/balanced/ranged/hit_and_run)
/combat <entity_type> - Target specific entity type
/combat zombie 16 - Target zombies within 16 blocks
```

### Code Location
- API: `src/api/java/baritone/api/process/ICombatProcess.java`
- Implementation: `src/main/java/baritone/process/CombatProcess.java`
- Command: `src/main/java/baritone/command/defaults/CombatCommand.java`

---

## 2. 🏗️ Construction Blueprint Executor

**Status:** ✅ Already Implemented (Enhanced)

Baritone's existing BuilderProcess already handles .schematic and .litematic files with:
- Layer-by-layer building
- Block orientation handling
- Material gathering (can be enhanced)
- Breaking and placing blocks to match schematic

### Commands
```
/build - Build from schematic file
```

---

## 3. 🌾 Full Auto-Farmer Bot

**Status:** ✅ Already Implemented (Can be Enhanced)

Baritone's existing FarmProcess provides:
- Automatic harvesting of mature crops
- Replanting
- Bone meal usage
- Support for: wheat, carrots, potatoes, beetroot, nether wart, cocoa beans, sugar cane, bamboo, cactus

### Potential Enhancements
- Tool repair automation
- Sleep mechanics to skip night
- Advanced crop rotation
- Automatic composting

### Commands
```
/farm - Farm nearby crops
/farm <range> - Farm within range
```

---

## 4. 🐮 Animal Ranching Bot

**Status:** ✅ Fully Implemented

### Features
- **Animal Management:**
  - Automatic breeding with appropriate foods
  - Sheep shearing
  - Cow milking
  - Bee keeping
  - Egg collection

- **Configurable Modes:**
  - BREED_ONLY: Only breed animals
  - HARVEST_ONLY: Only collect products
  - FULL_AUTO: Both breeding and harvesting

- **Supported Animals:**
  - Cows (breeding & milking)
  - Sheep (breeding & shearing)
  - Pigs (breeding)
  - Chickens (breeding & egg collection)
  - Bees (honey & honeycomb collection)

### Commands
```
/ranch - Start ranching all animals
/ranch <range> - Ranch within range
/ranch cow sheep pig - Ranch specific animals
```

### Code Location
- API: `src/api/java/baritone/api/process/IAnimalRanchingProcess.java`
- Implementation: `src/main/java/baritone/process/AnimalRanchingProcess.java`

---

## 5. ⚔️ Mining Algorithm Bot

**Status:** ✅ Already Implemented (Can be Enhanced)

Baritone's existing MineProcess provides intelligent ore finding.

### Potential Enhancements
- Branch mining patterns
- Strip mining strategies
- Lava-caving logic
- Chunk-triangulation
- Height-based probabilistic search for different ores

### Commands
```
/mine <block> - Mine specific blocks
/mine diamond_ore 10 - Mine 10 diamond ore
```

---

## 6. 🗡️ End-to-End Survival Automation Bot

**Status:** ✅ Fully Implemented (Basic State Machine)

### Features
- **22 Survival Stages:**
  1. Gather wood
  2. Craft basic tools
  3. Find/build shelter
  4. Mine stone
  5. Make furnace
  6. Mine iron ore
  7. Smelt iron
  8. Craft iron tools
  9. Farm food
  10. Mine diamonds
  11. Craft diamond tools
  12. Build enchanting setup
  13. Gather obsidian
  14. Build Nether portal
  15. Explore Nether
  16. Gather blaze rods
  17. Gather ender pearls
  18. Craft Eyes of Ender
  19. Find stronghold
  20. Prepare for End
  21. Enter the End
  22. Defeat Ender Dragon

- **Stage Management:**
  - Automatic progression through stages
  - Enable/disable specific stages
  - Resume from any stage
  - State machine architecture

### Commands
```
/survival - Start full survival automation
/survival <stage> - Start from specific stage
```

### Code Location
- API: `src/api/java/baritone/api/process/ISurvivalProcess.java`
- Implementation: `src/main/java/baritone/process/SurvivalProcess.java`

---

## 7. 👨‍🌾 Village Diplomat Bot

**Status:** ✅ Basic Implementation

### Features
- Villager management in specified area
- Breeding villagers
- Trading automation
- Zombie villager curing
- Work station management
- Profession filtering

### Commands
```
/villagers - Manage nearby villagers
/villagers <range> - Manage within range
/villagers farmer cleric - Manage specific professions
```

### Code Location
- API: `src/api/java/baritone/api/process/IVillagerManagementProcess.java`
- Implementation: `src/main/java/baritone/process/VillagerManagementProcess.java`

---

## 8. 🔴 Redstone Engineer Bot

**Status:** 📋 Planned (API Defined)

### Planned Features
- Parse redstone blueprints
- Place repeaters at correct timings
- Build flying machines
- Build TNT dupers
- Build slime block logic
- Debug power lines

---

## 9. 📦 Logistics / Storage Auto-Sorter Bot

**Status:** ✅ Basic Implementation

### Features
- Scan and manage chest networks
- Define storage rules by item or category
- Automatic item classification
- Transport items between chests
- Auto-sort functionality

### Item Categories
- BLOCKS, TOOLS, WEAPONS, ARMOR, FOOD, ORES, MINERALS, REDSTONE, POTIONS, ENCHANTED, MISC

### Commands
```
/logistics - Manage storage
/logistics sort - Sort all storage
/logistics define <chest_pos> <items> - Define storage rule
```

### Code Location
- API: `src/api/java/baritone/api/process/ILogisticsProcess.java`
- Implementation: `src/main/java/baritone/process/LogisticsProcess.java`

---

## 10. 🧭 High-Precision Navigation

**Status:** 📋 Planned Enhancement

### Planned Features
- Height map navigation for caves
- Mob and hazard avoidance
- Automatic bridge building
- Automatic pillar building
- Optimal tunneling
- 3D pathfinding like a drone
- Hierarchical grid pathfinding for large-scale navigation

---

## Architecture

All bot features follow Baritone's process architecture:

1. **API Interface** (`src/api/java/baritone/api/process/I*Process.java`)
   - Public contract extending `IBaritoneProcess`
   - Start/stop methods
   - Configuration options

2. **Implementation** (`src/main/java/baritone/process/*Process.java`)
   - Extends `BaritoneProcessHelper`
   - Implements `onTick()` for per-frame logic
   - Returns `PathingCommand` to control movement
   - Priority-based execution

3. **Registration** (`src/main/java/baritone/Baritone.java`)
   - Process instantiation
   - Getter methods
   - PathingControlManager integration

4. **Commands** (`src/main/java/baritone/command/defaults/*Command.java`)
   - User-facing command interface
   - Argument parsing
   - Help text and documentation

---

## Key Benefits

### 1. Deterministic Logic
- No machine learning or neural networks
- Fully predictable behavior
- Easy to debug and modify

### 2. Modular Architecture
- Each bot is an independent process
- Clean separation of concerns
- Easy to enable/disable features

### 3. Priority System
- Combat has highest priority (3.0) when enemies are near
- Survival automation has high priority (2.8)
- Farming and ranching have medium priority (2.0)
- Logistics has lower priority (1.0)

### 4. Baritone Integration
- Uses existing pathfinding engine
- Leverages world scanner for block detection
- Integrates with inventory management
- Uses input override system for actions

---

## Usage Examples

### Combat Example
```
// Start aggressive melee combat
/combat aggressive

// Ranged bow combat within 20 blocks
/combat ranged 20

// Target only zombies within 16 blocks
/combat zombie 16
```

### Farming Example
```
// Farm nearby crops automatically
/farm

// Farm within 50 blocks
/farm 50
```

### Ranching Example
```
// Start full auto ranching
/ranch

// Only breed cows and sheep
/ranch cow sheep
```

### Survival Automation
```
// Start from beginning
/survival

// Start from Nether stage
/survival explore_nether
```

---

## Technical Details

### Process Priority
Processes compete for control based on priority scores:
- 3.0: Combat (close range enemies)
- 2.8: Survival automation
- 2.5: Combat (general)
- 2.0: Farming, Ranching
- 1.5: Villager management
- 1.0: Logistics

### Pathfinding Integration
All processes return `PathingCommand` objects:
- `SET_GOAL_AND_PATH`: Start new pathfinding
- `REQUEST_PAUSE`: Pause movement for actions
- `REVALIDATE_GOAL_AND_PATH`: Update current path
- `FORCE_REVALIDATE_GOAL_AND_PATH`: Force recalculation

### Input Handling
Processes control player actions via `InputOverrideHandler`:
- Movement: MOVE_FORWARD, MOVE_BACK, MOVE_LEFT, MOVE_RIGHT
- Actions: CLICK_LEFT (attack/break), CLICK_RIGHT (use/place)
- Special: JUMP, SPRINT, SNEAK

---

## Future Enhancements

1. **Enhanced Mining Strategies**
   - Branch mining automation
   - Efficiency-based ore targeting
   - Automatic tunnel boring

2. **Advanced Building**
   - Material gathering before building
   - Blueprint generation from selections
   - Multi-step construction projects

3. **Redstone Automation**
   - Circuit testing
   - Component placement
   - Timing optimization

4. **Enhanced Pathfinding**
   - Hierarchical A* for long distances
   - Jump Point Search (JPS) optimization
   - Dynamic obstacle avoidance

---

## Performance Notes

- All processes run at 20 TPS (once per game tick)
- Heavy computations (world scanning) run asynchronously
- Pathfinding uses cached chunk data for efficiency
- Entity scanning limited to relevant ranges to reduce overhead

---

## Credits

**Baritone++ Automation Features**
- Combat Bot: Advanced PvP/PvE automation
- Animal Ranching: Automated animal management
- Survival Bot: End-to-end progression automation
- Village Management: Villager breeding and trading
- Logistics System: Storage management and sorting

**Original Baritone Features**
- Core pathfinding engine
- Building from schematics
- Basic farming
- Mining automation
- Exploration

---

## License

All additions follow Baritone's LGPL v3 license.
