# Design Document - ForgiumClaims

## Project Overview
ForgiumClaims is a high-performance Minecraft Spigot plugin (v26.1.2) designed for land protection. It utilizes the modern Minecraft Dialog system for user interaction and focuses on extreme optimization.

## Key Features
- **Chunk-based Claiming:** Players can claim the chunk they are currently standing in.
- **Modern Dialog UI:** No more messy chat commands or legacy chest GUIs. Uses the native Minecraft Dialog system for information and management.
- **Ultra-Optimized:**
  - Fast chunk lookup using bit-packed coordinates.
  - Asynchronous SQLite storage.
  - Lightweight event listeners.
- **Permission System:** Fine-grained control over who can build, break, or interact within a claim.

## Technical Architecture

### 1. Data Model
- `Claim`: Stores `World UUID`, `ChunkX`, `ChunkZ`, `Owner UUID`, and a map of `Member UUID -> Permission Level`.

### 2. Storage
- **SQLite:** Local database for persistent storage.
- **Memory Cache:** `Map<WorldUUID, Map<Long, Claim>>` where the `Long` key is `(x << 32 | z)`.

### 3. Dialogs (Modern UI)
Using the Spigot 26.1.2 Dialog API:
- **Notice Dialog:** For entering/leaving claims.
- **Confirmation Dialog:** For unclaiming or important actions.
- **Notice/Input Dialog:** For adding members and setting permissions.

### 4. Optimization Strategies
- **Packet-level Dialogs:** Minimize server-side overhead.
- **Caffeine Cache (Optional):** If performance needs even more boost, but a standard Map with packed keys is already very fast for O(1) lookup.
- **Batch Updates:** Database writes are batched and async.

## Project Structure (Maven)
- `src/main/java/com/forgium/claims/`
  - `ForgiumClaims.java` (Main class)
  - `manager/` (ClaimManager, DatabaseManager, DialogManager)
  - `model/` (Claim, Permission)
  - `listener/` (BlockListener, PlayerListener)
  - `command/` (ClaimCommand)
  - `util/` (ChunkUtil)
- `src/main/resources/`
  - `plugin.yml`
  - `config.yml`

## Next Steps
1. Initialize Maven project.
2. Setup SQLite Database schema.
3. Implement `ChunkUtil` and `Claim` model.
4. Implement `ClaimManager` with async loading/saving.
5. Implement `BlockListener` for protection.
6. Create the Dialog-based interaction system.
