# ProMarExO
###### Production Market Expansion Optimization
A dynamic 2D strategy-economy game: Expand your production, process resources and produce equipment to defeat opponents in the campaign.

This is my second project, developed from October 2022 to July 2023 and published in November 2025.

## License
[![License: GPL-3.0-or-later](https://img.shields.io/badge/License-GPL--3.0--or--later-blue.svg)](LICENSE)
- Project license: `GPL-3.0-or-later` — see `LICENSE` for details
- Third‑party: All libraries in `libs/` are licensed under `Apache-2.0`
  
## Contents
- [Gameplay](#gameplay)
- [Strategy concept](#strategy-concept)
- [Features](#features)
- [Folder structure](#folder-structure)
- [Quick start](#quick-start)
- [Saving](#saving)

## Gameplay
- Goal: Expand your production, process resources and produce equipment to defeat opponents in the campaign
  ![Gameplay](rsc/readme_img/city_small.png)
- Controls: Interactions with mouse, menu with Esc, keyboard shortcuts for [features](#features) see in-game settings
- Progression: Account-based with increasing production area and production diversity

## Strategy concept
- Various production chains with multiple production steps
- Consideration of input/output ratios, production times, storage capacities, and transport routes
- City planning required for efficient space utilization within the available grid
- Expansion of the production area by defeating enemies in the campaign
  ![Strategy concept](rsc/readme_img/city_big.png)

## Features
- Construction menu for building production facilities
- Warehouse as a storage location for resources and products
- Campaign to expand the production area
- Runes to enhance building production
- Communication feature between players within the game
- Scenarios with special challenges for bonus rewards
- Marketplace for trading with other players
  ![Features](rsc/readme_img/trading.png)
- Online leaderboard
- Settings (audio, controls)

## Folder structure
- audio/: Audio files
- rsc/: Image files
- saves/: Local storage (savegames, highscores), created automatically
- screenshots/: Screenshots, created automatically
- libs/: Third‑party libraries (manually included)
- src/: Source code
    - Main.java: Entry point
    - game/: Game logic
    - managing/: Game management (UI, graphics, sounds)
    - saving/: Storing savegames and leaderboards

## Quick start
Variant 1: Clone the repository and import it into your IDE
1. Open the project folder (`ProMarExO`)
2. Set the project SDK to JDK 25+
3. Add libraries from `libs/` as project libraries (if not detected automatically)
4. Run/Debug configuration: run main class `src/Main.java`

Variant 2: Use the exported project
1. Download the prepared ZIP (release) from http://wunder-lich.de/promarexo/promarexo.html and extract it
2. Have JDK version 25+ available
3. On Windows, start with `ProMarExO.bat`

First steps in the game: Create an account (username, password) and complete the tutorial

## Saving
- Online saving (savegames, leaderboards) via FTP uses `ProMarExO_FTP.properties` in the project root
- This file is NOT in the repository (see `.gitignore`) and can be requested from the owner
- Without this file, the game runs in offline mode (local saving)
- On the next online login, the local state will be replaced by the server state
