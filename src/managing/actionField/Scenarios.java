/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing.actionField;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.JButton;
import javax.swing.JPanel;

import game.City;
import game.Game;
import game.buildings.Building;
import game.buildings.mystical.Runestone1;
import game.buildings.resource.Stone;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;
import managing.Helper;
import managing.Window;
import managing.actionField.Leaderboards.LeaderboardPosition;

public class Scenarios extends JPanel {

    public static final List<Scenario> SCENARIOS = new ArrayList<>();
    public static final List<Class<? extends Building>> REWARD_CLASSES = new ArrayList<>();

    private final Window window;
    private final Game game;
    private final List<JButton> showScenario = new ArrayList<>();
    private final JButton continueScenario, stopScenario, startScenario, goBack;

    public Scenario currentScenario, visibleScenario;
    private int scrollAmount;

    public Scenarios(Window window, Dimension size) {
        this.window = window;
        game = window.game;
        setSize(size);
        setLayout(null);
        setOpaque(false);
        addMouseWheelListener(e -> {
            if (visibleScenario != null) {
                int scrollsChange = e.getWheelRotation() * (window.controlPressed ? 10 : 1);
                int maxScrollAmount = window.leaderboards.getScenarioPlacements(SCENARIOS.indexOf(visibleScenario)).size() - 10;
                if (scrollAmount > 0 || scrollAmount < maxScrollAmount) {
                    scrollAmount = scrollAmount + scrollsChange;
                }
                if (scrollAmount > maxScrollAmount) {
                    scrollAmount = maxScrollAmount;
                }
                if (scrollAmount < 0) {
                    scrollAmount = 0;
                }
            }
        });
        continueScenario = createButton("Szenario fortsetzen", 0.15, _ -> continueScenario());
        stopScenario = createButton("Szenario abbrechen", 0.22, _ -> {
            if (Helper.isYesOptionSelected(window,
                    "Willst du das aktuelle Szenario wirklich abbrechen?\nDu bekommst dafür dann keine Belohnung.",
                    "Szenario abbrechen?", "Szenario abbrechen", "Nicht abbrechen")) {
                stopScenario();
            }
        });
        startScenario = createButton("Scenario starten", 0.15, _ -> startScenario());
        goBack = createButton("zurück", 0.22, _ -> goBack());
        for (int i = 0; i < SCENARIOS.size(); i++) {
            JButton button = new JButton();
            button.setBounds((int) (getWidth() * 0.05), (int) (getHeight() * (0.3 + i * 0.07)), (int) (getWidth() * 0.9),
                    (int) (getHeight() * 0.07));
            button.setContentAreaFilled(false);
            button.setFocusable(false);
            int i2 = i;
            button.addActionListener(_ -> {
                if (game.mainCity.wave >= SCENARIOS.get(i2).neededWave || game.gameSaving.isAdminAccount()) {
                    visibleScenario = SCENARIOS.get(i2);
                    setButtonStatus();
                }
            });
            showScenario.add(button);
            add(button);
        }
        if (game.gameSaving.currentScenario != null) {
            currentScenario = game.gameSaving.currentScenario;
        }
        setButtonStatus();
    }

    private JButton createButton(String text, double y, ActionListener actionListener) {
        JButton button = new JButton(text);
        button.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
        button.setBounds((int) (getWidth() * 0.15), (int) (getHeight() * y), (int) (getWidth() * 0.7),
                (int) (getHeight() * 0.065));
        button.setForeground(Color.BLACK);
        button.setBackground(Color.DARK_GRAY.brighter());
        button.setFocusable(false);
        button.addActionListener(actionListener);
        add(button);
        return button;
    }

    private void setButtonStatus() {
        for (JButton button : showScenario) {
            button.setVisible(visibleScenario == null);
        }
        continueScenario.setVisible(visibleScenario == null);
        continueScenario.setEnabled(game.scenarioCity != null && game.scenarioCity != game.currentCity);
        stopScenario.setVisible(visibleScenario == null);
        stopScenario.setEnabled(game.scenarioCity != null);
        startScenario.setVisible(visibleScenario != null);
        startScenario.setEnabled(game.scenarioCity == null);
        goBack.setVisible(visibleScenario != null);
    }

    private void startScenario() {
        startScenario.setEnabled(false);
        currentScenario = visibleScenario;
        game.scenarioCity = new City(game, true);
        game.scenarioCity.createBoard(Game.DEFAULT_BOARD_SIZE);
        game.scenarioCity.setDefaultView();
        game.scenarioCity.addStartBuildings(true, true);
        continueScenario();
        window.openCard(window.openBuildingBar);
        window.buildingBar.openBuildingType(BuildingBar.RESOURCE);
        goBack();
    }

    public void continueScenario() {
        game.currentCity = game.scenarioCity;
        window.loadCurrentCity();
        window.openOwnCity.setVisible(true);
        continueScenario.setEnabled(false);
    }

    private void stopScenario() {
        if (game.currentCity == game.scenarioCity) {
            window.openOwnCity();
        }
        game.scenarioCity = null;
        currentScenario = null;
        continueScenario.setEnabled(false);
        stopScenario.setEnabled(false);
    }

    private void goBack() {
        visibleScenario = null;
        setButtonStatus();
    }

    public void setContinueScenarioEnabled() {
        continueScenario.setEnabled(true);
    }

    public void checkIfFinished() {
        if (game.currentCity == game.scenarioCity && currentScenario != null && currentScenario.isFinished(game)) {
            if (!window.leaderboards.changeScenarioLeaderboard(SCENARIOS.indexOf(currentScenario),
                    game.scenarioCity.timePlayed)) {
                window.openOwnCity();
                Helper.showMessageDialog(window,
                        "Das Szenario konnte aufgrund von fehlender Internetverbindung nicht abgeschlossen werden.\n"
                                + "Versuche es später erneut.");
                return;
            }
            if (window.openedCard != this) {
                window.openCard(window.openScenarios);
            }
            visibleScenario = currentScenario;
            stopScenario();
            setButtonStatus();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.1)));
        Drawer.drawStringInMiddleOf(g, "Szenarien", getWidth() * 0.5, getHeight() * 0.13);
        if (visibleScenario != null) {
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.06)));
            Drawer.drawStringInMiddleOf(g, visibleScenario.task, getWidth() * 0.5, getHeight() * 0.33);
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
            Drawer.drawStringInMiddleOf(g, "Belohnung:", getWidth() * 0.5, getHeight() * 0.37);
            Drawer.drawStringInMiddleOf(g,
                    Building.createOf(visibleScenario.buildingClass).getBuildingName() + ": mehr Produkte", getWidth() * 0.5,
                    getHeight() * 0.4);
            List<LeaderboardPosition> placements = window.leaderboards
                    .getScenarioPlacements(SCENARIOS.indexOf(visibleScenario));
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
            Drawer.drawStringInMiddleOf(g, "Spieler", getWidth() * 0.25, getHeight() * 0.46);
            Drawer.drawStringInMiddleOf(g, "Zeit", getWidth() * 0.6, getHeight() * 0.46);
            Drawer.drawStringInMiddleOf(g, "Belohnung", getWidth() * 0.84, getHeight() * 0.46);
            for (int i = 0; i < Math.min(placements.size(), 10); i++) {
                int placement = i + scrollAmount;
                g.setColor(
                        placements.get(placement).player.equals(game.gameSaving.getPlayer()) ? new Color(200, 0, 0) : Color.BLACK);
                Drawer.drawStringInMiddleOf(g, (placement + 1) + ".", getWidth() * 0.15, getHeight() * (0.51 + i * 0.05));
                g.drawString(placements.get(placement).player, (int) (getWidth() * 0.2),
                        (int) (getHeight() * (0.51 + i * 0.05)));
                g.drawString(Helper.getTimeString(placements.get(placement).amount), (int) (getWidth() * 0.53),
                        (int) (getHeight() * (0.51 + i * 0.05)));
                if (getRewardPercentage(placement) > 0) {
                    g.drawString(getRewardPercentage(placement) + "%", (int) (getWidth() * 0.8),
                            (int) (getHeight() * (0.51 + i * 0.05)));
                }
            }
        } else {
            g.setFont(new Font("default", Font.BOLD, (int) (getWidth() * 0.05)));
            for (int i = 0; i < SCENARIOS.size(); i++) {
                if (SCENARIOS.get(i) == currentScenario) {
                    JButton button = showScenario.get(i);
                    g.setColor(new Color(0, 255, 0, 50));
                    g.fillRect(button.getX(), button.getY(), button.getWidth(), button.getHeight());
                    g.setColor(Color.BLACK);
                    Drawer.drawStringInMiddleOf(g,
                            SCENARIOS.get(i).getProgress(game) + " / " + SCENARIOS.get(i).getNeededProgress(), getWidth() * 0.5,
                            getHeight() * (0.36 + i * 0.07));
                } else if (game.mainCity.wave < SCENARIOS.get(i).neededWave && !game.gameSaving.isAdminAccount()) {
                    g.setColor(Color.DARK_GRAY);
                    Drawer.drawStringInMiddleOf(g, "Freigeschaltet ab Welle " + SCENARIOS.get(i).neededWave, getWidth() * 0.5,
                            getHeight() * (0.36 + i * 0.07));
                } else {
                    int placement = window.leaderboards.getScenarioPlacements(i).stream().map(lP -> lP.player)
                            .toList().indexOf(window.game.gameSaving.getPlayer());
                    if (placement == -1) {
                        Drawer.drawStringInMiddleOf(g, "Noch nicht gespielt", getWidth() * 0.5, getHeight() * (0.36 + i * 0.07));
                    } else {
                        Drawer.drawStringInMiddleOf(g, "Platz " + (placement + 1), getWidth() * 0.5,
                                getHeight() * (0.36 + i * 0.07));
                    }
                }
                Drawer.drawStringInMiddleOf(g, SCENARIOS.get(i).task.replace("\n", " "), getWidth() * 0.5,
                        getHeight() * (0.33 + i * 0.07));
            }
        }
    }

    public static int getRewardPercentage(int placement) {
        return switch (placement) {
            case 0 -> 5;
            case 1 -> 4;
            case 2 -> 3;
            case 3, 4 -> 2;
            case 5, 6, 7, 8, 9 -> 1;
            default -> 0;
        };
    }

    public static void createScenarios() {
        SCENARIOS.add(new Scenario(10, "Produziere einen Stein", c -> c.resourcesCollected.get(Stone.class), 1, Stone.class));
        SCENARIOS.add(new Scenario(10, "Erreiche Welle X", c -> c.wave, 5, WoodenPlanks.class));
        SCENARIOS.add(new Scenario(13, "Produziere einen Runenstein", c -> c.resourcesCollected.get(Runestone1.class), 1,
                Runestone1.class));
    }

    public static class Scenario {

        private final int neededWave, neededProgress;
        private final String task;
        private final Function<City, Integer> progressFunction;
        private final Class<? extends Building> buildingClass;

        private Scenario(int neededWave, String task, Function<City, Integer> progressFunction, int neededProgress,
                         Class<? extends Building> buildingClass) {
            this.neededWave = neededWave;
            this.task = task.replace("X", String.valueOf(neededProgress));
            this.progressFunction = progressFunction;
            this.neededProgress = neededProgress;
            this.buildingClass = buildingClass;
            REWARD_CLASSES.add(buildingClass);
        }

        private int getProgress(Game game) {
            return progressFunction.apply(game.scenarioCity);
        }

        private int getNeededProgress() {
            return neededProgress;
        }

        private boolean isFinished(Game game) {
            return getProgress(game) >= neededProgress;
        }
    }
}
