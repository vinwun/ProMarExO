/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

import game.JungleTerritory;
import game.mechanics.Fight;
import saving.ConnectTask;
import saving.StartWindow;
import managing.Music;
import managing.actionField.Scenarios;

public class Main {

    public static void main(String[] args) {
        JungleTerritory.createContinentAreaCosts();
        Music.createMusicAndSounds();
        Fight.createWaves();
        Scenarios.createScenarios();
        StartWindow startWindow = new StartWindow();
        addShutdownHook(startWindow);
    }

    private static void addShutdownHook(StartWindow startWindow) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            Music.stopMusic();
            if (!startWindow.isVisible()) {
                ConnectTask.disconnect();
            }
        }));
    }
}
