/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import managing.actionField.BuildingBar;

public class KeyHandler implements KeyListener {

    private long lastHotkeyPress = 0;
    private int lastHotkey = -1;

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        Window window = ((Window) e.getComponent());
        if (Tutorial.isActive() && (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER)) {
            Tutorial.continueTutorialIfButtonShown();
        }
        boolean inPauseMenu = window.isInPauseMenu();
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            if (inPauseMenu) {
                window.changePauseMenuVisibility();
            } else if (window.game.getBuildingToPlace() != null && !Tutorial.isActive()) {
                window.game.setBuildingToPlace(null);
            } else if (window.destroyBuilding.isSelected()) {
                window.destroyBuilding.setSelected(false);
                if (Tutorial.isActive()) {
                    window.resetCursor();
                }
            } else if (window.copyBuilding.isSelected()) {
                window.copyBuilding.setSelected(false);
                if (Tutorial.isActive()) {
                    window.resetCursor();
                }
            } else if (window.buildingInfoBar.isVisible() && (!Tutorial.isActive() || Tutorial.activeTutorial.needsEsc())) {
                window.closeBuilding();
            } else if (window.runes.isShowing() && window.openedBuilding != null) {
                window.openBuilding();
            } else {
                window.changePauseMenuVisibility();
            }
        } else if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
            window.shiftPressed = true;
        } else if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
            window.controlPressed = true;
        } else if (window.messaging.isShowing() && window.messaging.isWriting() && !inPauseMenu) {
            window.messaging.write(e);
        } else if (!Tutorial.isActive()
                && (System.currentTimeMillis() - lastHotkeyPress > 250 || lastHotkey != e.getKeyCode())) {
            lastHotkeyPress = System.currentTimeMillis();
            lastHotkey = e.getKeyCode();
            char keyChar = e.getKeyChar();
            if (!inPauseMenu) {
                if (window.controls.isKey(Controls.BUILDING, keyChar) && window.game.visitingCity != window.game.currentCity) {
                    BuildingBar buildingBar = window.buildingBar;
                    if (buildingBar.canLastBuildingBePlaced()) {
                        buildingBar.placeBuilding(buildingBar.getLastBuilding());
                        window.destroyBuilding.setSelected(false);
                        window.copyBuilding.setSelected(false);
                    }
                } else if (window.controls.isKey(Controls.STREET, keyChar) && window.game.visitingCity != window.game.currentCity) {
                    window.buildingBar.placeLastStreet();
                    window.destroyBuilding.setSelected(false);
                    window.copyBuilding.setSelected(false);
                } else if (window.controls.isKey(Controls.DELETE, keyChar)) {
                    window.destroyBuilding.doClick();
                } else if (window.controls.isKey(Controls.COPY, keyChar)) {
                    window.copyBuilding.doClick();
                } else if (window.controls.isKey(Controls.BUILDING_BAR, keyChar)) {
                    window.openBuildingBar.doClick();
                } else if (window.controls.isKey(Controls.RESOURCE_BAR, keyChar)) {
                    window.openResourceBar.doClick();
                } else if (window.controls.isKey(Controls.RUNES, keyChar)) {
                    window.openRunes.doClick();
                } else if (window.controls.isKey(Controls.CAMPAIGN, keyChar)) {
                    window.openCampaign.doClick();
                } else if (window.controls.isKey(Controls.MESSAGING, keyChar) && window.openMessaging.isVisible()) {
                    window.openMessaging.doClick();
                } else if (window.controls.isKey(Controls.TRADING, keyChar) && window.openTrading.isVisible()) {
                    window.openTrading.doClick();
                } else if (window.controls.isKey(Controls.LEADERBOARD, keyChar) && window.openLeaderboards.isVisible()) {
                    window.openLeaderboards.doClick();
                } else if (window.controls.isKey(Controls.SCENARIOS, keyChar)) {
                    if (window.game.scenarioCity == null && window.openScenarios.isVisible()) {
                        window.openScenarios.doClick();
                    } else if (window.game.currentCity == window.game.mainCity && window.game.scenarioCity != null) {
                        window.scenarios.continueScenario();
                    } else if (window.game.currentCity == window.game.scenarioCity) {
                        window.openOwnCity();
                    }
                } else if (window.controls.isKey(Controls.SHIP_TRANSPORT, keyChar) && window.openShipTransport.isVisible()) {
                    window.openShipTransport.doClick();
                }
            }
        }
        if (e.getKeyCode() == KeyEvent.VK_F2) {
            Helper.takeScreenshot(window.game.gameSaving.getPlayer(), window);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        Window window = ((Window) e.getComponent());
        if (e.getKeyCode() == KeyEvent.VK_SHIFT) {
            window.shiftPressed = false;
        } else if (e.getKeyCode() == KeyEvent.VK_CONTROL) {
            window.controlPressed = false;
        }
    }
}
