# HIDEN_AND_KILL Plugin - Improvements Summary

## Changes Made

### 1. **Enhanced Scoreboard with Better Gradients** ✅
- Completely redesigned the scoreboard layout to match the requested example
- Added player name display at the top with sun emoji
- Added decorative separator lines (━━━)
- Improved game state display with emojis:
  - 🌋 for lava level
  - ⏱ for time left
  - ⚡ for lava speed
  - 📦 for next loot
  - ❤ for survivors
- Added role display with emojis (👑 for seeker, 🌿 for hider, 👻 for spectator)
- Added **Top 3 Players Leaderboard** with medals (🥇, 🥈, 🥉)
- Shows kills count with skull emoji (☠)
- Improved update interval from 20 ticks to 2 ticks for smoother updates
- Better gradient colors throughout

### 2. **Improved Lobby Protections** ✅
- **Block Break Protection**: No one can break blocks except OPs and players with `hk.admin` permission
- **Block Place Protection**: No one can place blocks except OPs and admins
- **Fall Damage Protection**: Disabled in WAITING, HIDING, and SEEKING states
- **Saturation/Food Protection**: Always full in WAITING and HIDING states
- **Void Damage Protection**: Disabled in WAITING state
- **Fire/Lava Damage Protection**: Disabled in WAITING and HIDING states
- **Drowning Protection**: Disabled in WAITING and HIDING states
- **Suffocation Protection**: Disabled in WAITING and HIDING states
- **PvP Protection**: Disabled in WAITING and HIDING states
- **Item Drop Protection**: Prevented in WAITING and HIDING states
- **Item Pickup Protection**: Prevented in WAITING and HIDING states
- **Item Swap Protection**: Prevented in WAITING and HIDING states
- **Entity Interaction Protection**: Limited in WAITING and HIDING states
- **Command Blocking**: Blocks `/gamemode`, `/give`, `/effect`, `/tp`, `/teleport`, `/summon` during game for non-admins

### 3. **Protections During Match Start** ✅
- All lobby protections remain active during the hiding phase
- Players cannot break/place blocks
- No fall damage
- Full food and saturation maintained
- No PvP during hiding phase

### 4. **Enhanced Starting Animation** ✅
- **BossBar**: Shows countdown with gradient colors (changes from green to yellow to red)
- **ActionBar**: Displays countdown timer for all players
- **Title Screen**: Shows countdown numbers with gradient effects
- **Sounds**: Plays countdown tick sounds globally for last 10 seconds
- **Particles**: Spawns flame particles in a circle around each player during countdown
- **Glow Particles**: Additional visual effects during starting animation
- **Explosion Particles**: When seekers are released

### 5. **Player Name Hiding System** ✅
- **Default Hide**: All player names are hidden by default (configurable via `/playername default <on|off|toggle>`)
- **Global Hide**: Toggle all nametags with `/playername global <on|off|toggle>`
- **Individual Hide**: Toggle your own nametag with `/playername hidden <on|off|toggle>`
- **Automatic Hiding**: Hider nametags are automatically hidden when game starts
- **Scoreboard Integration**: Player names are properly hidden in the scoreboard
- **Team-Based Hiding**: Uses scoreboard teams for efficient nametag hiding

### 6. **Additional Improvements**
- **Better Gradients**: Enhanced gradient colors throughout the plugin
- **Improved Messages**: More consistent and visually appealing messages
- **Optimized Updates**: Faster scoreboard updates (2 ticks instead of 20)
- **Better Error Handling**: More robust protection checks
- **Operator Support**: OPs and players with `hk.admin` permission can bypass protections

## New Commands

### `/playername hidden <on|off|toggle>`
- Toggle your own nametag visibility
- Example: `/playername hidden on` - Hides your nametag
- Example: `/playername hidden toggle` - Toggles your nametag

### `/playername global <on|off|toggle>`
- Toggle global nametag visibility for all players
- Example: `/playername global on` - Hides all nametags
- Example: `/playername global toggle` - Toggles global hiding

### `/playername default <on|off|toggle>`
- Toggle default nametag hiding setting
- When enabled, all player names are hidden by default on join
- Example: `/playername default on` - Enables default hiding

## Configuration Changes

Added to `config.yml`:
```yaml
# Nametag settings
nametag:
  default-hide: true  # Hide all player names by default
  hide-on-start: true  # Hide hider nametags when game starts

# Scoreboard
scoreboard:
  enabled: true
  title: "<b><gradient:#1CFFDA:#00FFD6>HIDEN_AND_KILL</gradient></b>"
  update-interval: 2  # Faster updates
```

## Files Modified

1. `ScoreboardManager.java` - Complete redesign with new layout
2. `NametagManager.java` - Enhanced with default hide and better team management
3. `PlayerProtectionListener.java` - Added comprehensive protections
4. `GameManager.java` - Added starting animation with particles and effects
5. `PlayerNameCommand.java` - Enhanced with new subcommands
6. `GameListener.java` - Improved player join handling
7. `PlayerManager.java` - Added getAllKills() method
8. `config.yml` - Added new configuration options
9. `plugin.yml` - Updated command descriptions

## Usage

### For Server Owners:
1. Install the plugin on your PaperMC server
2. Configure the lobby location with `/hk setlobby`
3. Add seekers with `/seeker add <player>`
4. Start the game with `/hk start`
5. Configure nametag visibility as needed

### For Players:
- All player names are hidden by default
- Use `/playername hidden toggle` to show/hide your own name (if you have permission)
- Enjoy the enhanced visuals and protections!

## Notes

- Requires PaperMC 1.21+ (due to API usage)
- Works with PlaceholderAPI for additional features
- All protections are active in lobby and during game
- Operators and players with `hk.admin` can bypass protections
- The starting animation includes particles, sounds, bossbar, and actionbar effects
