/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package managing;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;
import javax.swing.CellRendererPane;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;

import game.Area;
import game.JungleTerritory;
import game.JungleTerritory.Costs;
import game.Game;
import game.buildings.Building;
import game.buildings.general.FireFighter;
import game.buildings.general.Warehouse;
import game.buildings.military.MineLauncher;
import game.buildings.military.Unit;
import game.buildings.military.UnitBuilding;
import game.buildings.obstacles.Obstacle;
import game.buildings.resource.IronIngot;
import game.buildings.resource.Ship;
import game.mechanics.Fight;
import managing.actionField.BuildingBar;

public class Drawer extends JLabel {

    public static final Image CITY = loadImage("city.png"), JUNGLE = loadImage("jungle.png"),
            JUNGLE_LOCKED = loadImage("jungleLocked.png");

    private final CellRendererPane coloredStringPainter = new CellRendererPane();
    private final Window window;

    private Game game;

    public Drawer(Window window) {
        this.window = window;
        add(coloredStringPainter);
    }

    public void refreshGame() {
        game = window.game;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (game.isCurrentlyInIndustry()) {
            g.setColor(Color.LIGHT_GRAY);
        } else if (game.isCurrentlyInJungle()) {
            g.setColor(new Color(0, 110, 0));
        }
        g.fillRect(0, 0, window.getWidth(), window.getHeight());
        if (game != null) {
            int gameFieldWidth = window.gameField.getWidth();
            drawBoard(g);
            if (!Tutorial.isActive()) {
                drawCopyAndDestroyBuildingCursorIfSelected(g, window);
            }
            g.setColor(Color.BLACK);
            g.setFont(new Font("default", Font.BOLD, (int) (window.getWidth() * 0.02)));
            g.setColor(Color.GRAY);
            g.fillRect(gameFieldWidth, 0, window.getWidth() - gameFieldWidth, window.getHeight());
            JPanel actionField = window.actionField;
            if (window.buildingBar.isVisible()) {
                drawBuildingBar(g, actionField, gameFieldWidth);
            } else if (window.resources.isVisible()) {
                drawResourceBar(g, actionField, gameFieldWidth);
            } else if (window.runes.isVisible()) {
                drawRunes(g, actionField, gameFieldWidth);
            } else if (window.campaign.isVisible()) {
                drawCampaign(g, actionField, gameFieldWidth);
            } else if (window.trading.isVisible()) {
                drawTrading(g, actionField, gameFieldWidth);
            } else if (window.buildingInfoBar.isVisible()) {
                drawBuildingInfoBar(g, actionField, gameFieldWidth);
            }
            if (window.openMessaging.isVisible() && window.messaging.getUnreadMessages() > 0) {
                g.setColor(Color.RED);
                g.setFont(new Font("default", Font.BOLD, (int) (window.getWidth() * 0.015)));
                g.drawString(String.valueOf(window.messaging.getUnreadMessages()),
                        window.openMessaging.getX() + (int) (getWidth() * 0.035), (int) (getHeight() * 0.035));
            }
        }
        g.setColor(Color.RED);
        g.setFont(new Font("default", Font.BOLD, (int) (window.getWidth() * 0.02)));
        if (game.currentCity == game.scenarioCity) {
            drawStringInMiddleOf(g, Helper.getTimeString(game.currentCity.timePlayed), getWidth() * 0.35, getHeight() * 0.05);
        }
    }

    private void drawBoard(Graphics g) {
        double zoom = game.getCurrentArea().zoom;
        double xIncrease = game.getCurrentArea().xIncrease;
        double yIncrease = game.getCurrentArea().yIncrease;
        Area currentArea = game.getCurrentArea();
        g.setColor(Color.BLACK);
        if (game.isCurrentlyInJungle()) {
            for (int x = 0; x < game.currentCity.jungleTerritories.size(); x++) {
                for (int y = 0; y < game.currentCity.jungleTerritories.get(x).size(); y++) {
                    JungleTerritory area = game.currentCity.jungleTerritories.get(x).get(y);
                    if (area.isBought()) {
                        g.setColor(Color.BLACK);
                        for (int i = 0; i < 6; i++) {
                            drawZoomedLine(g, zoom, xIncrease - 50 - x * 5 - i, yIncrease + y * 5, xIncrease - 50 - x * 5 - i,
                                    yIncrease + y * 5 + 5);
                            drawZoomedLine(g, zoom, xIncrease - 50 - x * 5, yIncrease + y * 5 + i, xIncrease - 55 - x * 5,
                                    yIncrease + y * 5 + i);
                        }
                    } else if (area.canBeBought()) {
                        g.setColor(new Color(100, 100, 100, 100));
                        fillZoomedRect(g, zoom, xIncrease - 55 - x * 5, yIncrease + y * 5, 5, 5);
                        g.setColor(Color.GRAY);
                        drawZoomedLine(g, zoom, xIncrease - 50 - x * 5, yIncrease + y * 5, xIncrease - 50 - x * 5,
                                yIncrease + y * 5 + 5);
                        drawZoomedLine(g, zoom, xIncrease - 55 - x * 5, yIncrease + y * 5, xIncrease - 55 - x * 5,
                                yIncrease + y * 5 + 5);
                        drawZoomedLine(g, zoom, xIncrease - 50 - x * 5, yIncrease + y * 5, xIncrease - 55 - x * 5,
                                yIncrease + y * 5);
                        drawZoomedLine(g, zoom, xIncrease - 50 - x * 5, yIncrease + y * 5 + 5, xIncrease - 55 - x * 5,
                                yIncrease + y * 5 + 5);
                        drawContinentAreaCosts(g, area, zoom, xIncrease - 55 - x * 5, yIncrease + y * 5, 5, 5);
                    }
                }
            }
            drawZoomedImage(g, CITY, zoom, xIncrease - 49, yIncrease + 0.5, 10, 5);
            for (Building building : new ArrayList<>(currentArea.buildings)) {
                building.draw(g, zoom, xIncrease, yIncrease);
            }
            for (Building building : new ArrayList<Building>(currentArea.city.obstacles)) {
                building.draw(g, zoom, xIncrease, yIncrease);
            }
        } else {
            for (int x = 0; x < currentArea.board.size() + 1; x++) {
                drawZoomedLine(g, zoom, xIncrease + x, yIncrease, xIncrease + x, yIncrease + currentArea.board.getFirst().size());
            }
            for (int y = 0; y < currentArea.board.getFirst().size() + 1; y++) {
                drawZoomedLine(g, zoom, xIncrease, yIncrease + y, xIncrease + currentArea.board.size(), yIncrease + y);
            }
            for (Building building : new ArrayList<>(currentArea.buildings)) {
                building.draw(g, zoom, xIncrease, yIncrease);
            }
            if (game.currentCity.isJungleUnlocked()) {
                drawZoomedImage(g, JUNGLE, zoom, xIncrease - 10, yIncrease + 0.5, 9, 6);
            } else {
                drawZoomedImage(g, JUNGLE_LOCKED, zoom, xIncrease - 10, yIncrease + 0.5, 9, 6);
                if (window.drawJungleUnlockMessageTime > 0) {
                    int alpha = 255 - Math.max(0, Math.abs(window.drawJungleUnlockMessageTime - 50) - 36) * 18;
                    g.setColor(new Color(0, 0, 0, alpha));
                    g.setFont(new Font("default", Font.BOLD, (int) (zoom / 1.7)));
                    if (game.currentCity.wave < 25) {
                        drawStringInMiddleOf(g, "Freigeschaltet ab Welle 20", zoom * (xIncrease - 5.5), zoom * (yIncrease + 3.5));
                    } else {
                        drawStringInMiddleOf(g, "Bald verfügbar", zoom * (xIncrease - 5.5), zoom * (yIncrease + 3.5));
                    }
                }
            }
        }
    }

    private void drawContinentAreaCosts(Graphics g, JungleTerritory area, double zoom, double x, double y, int width, int height) {
        g.setFont(new Font("default", Font.BOLD, (int) (zoom * 0.85)));
        for (int i = 0; i < area.getCosts().size(); i++) {
            Costs costs = area.getCosts().get(i);
            double yIncrease = 0.19 * (i - area.getCosts().size() / 2.0);
            g.setColor(
                    game.getCurrentArea().resources.get(costs.buildingClass()) >= costs.amount() ? Color.BLACK : Color.RED);
            drawStringRight(g, String.valueOf(costs.amount()), zoom * (x + width * 0.5),
                    zoom * (y + height * (0.66 + yIncrease)));
            drawProportionalBuilding(g, Building.createOf(costs.buildingClass()), zoom * (x + width * 0.5),
                    zoom * (y + height * (0.5 + yIncrease)), zoom * width * 0.35, zoom * height * 0.19);
        }
    }

    private void drawBuildingBar(Graphics g, JPanel actionField, int gameFieldWidth) {
        drawCardName(g, "Bau-Menü", window.openBuildingBar, actionField, gameFieldWidth);
        List<Class<? extends Building>> buildableBuildings = window.buildingBar.getBuildableBuildings();
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.035)));
        drawActionFieldStringInMiddleOf(g, "Baukosten", actionField, gameFieldWidth, 0.2825, 0.165);
        drawActionFieldStringInMiddleOf(g,
                window.buildingBar.isBuildingType(BuildingBar.GENERAL) ? "Funktion" : "Produktion", actionField, gameFieldWidth,
                0.6575, 0.165);
        for (int i = 0; i < buildableBuildings.size(); i++) {
            if (i >= window.buildingBarScrollAmount && i <= window.buildingBarScrollAmount + 7) {
                drawBuildingBarButton(g, buildableBuildings, i, actionField, gameFieldWidth);
            } else if (i > window.buildingBarScrollAmount + 7) {
                g.setColor(Color.BLACK);
                g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.1)));
                drawActionFieldStringInMiddleOf(g, "...", actionField, gameFieldWidth, 0.5, 0.988);
            }
        }
    }

    private void drawBuildingBarButton(Graphics g, List<Class<? extends Building>> buildableBuildings, int i,
                                       JPanel actionField, int gameFieldWidth) {
        Building building = Building.createOf(buildableBuildings.get(i), game);
        double yDecrease = window.buildingBarScrollAmount * 0.1;
        // type
        drawProportionalActionFieldBuilding(g, building, actionField, gameFieldWidth, 0.05, 0.17 + i * 0.1 - yDecrease,
                0.15, 0.07);
        // size
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.05)));
        drawActionFieldStringInMiddleOf(g, building.getWidth() + " * " + building.getHeight(), actionField, gameFieldWidth,
                0.125, 0.264 + i * 0.1 - yDecrease);
        g.drawLine((int) (gameFieldWidth + actionField.getWidth() * 0.2),
                (int) (actionField.getHeight() * (0.17 + i * 0.1 - yDecrease)),
                (int) (gameFieldWidth + actionField.getWidth() * 0.2),
                (int) (actionField.getHeight() * (0.27 + i * 0.1 - yDecrease)));
        // building resources
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.0375)));
        List<Class<? extends Building>> buildingClasses = building.getBuildingClasses();
        List<Integer> buildingAmounts = building.getBuildingAmounts();
        if (buildingClasses == null) {
            drawActionFieldStringInMiddleOf(g, "----------", actionField, gameFieldWidth, 0.2825, 0.228 + i * 0.1 - yDecrease);
        } else {
            double y = 0.223 - buildingClasses.size() * 0.015;
            for (int buildingClass = 0; buildingClass < buildingClasses.size(); buildingClass++) {
                g.setColor(game.getCurrentArea().resources.get(buildingClasses.get(buildingClass)) >= buildingAmounts
                        .get(buildingClass).doubleValue() ? Color.BLACK : Color.RED);
                drawResourceCost(g, buildingClasses.get(buildingClass), buildingAmounts.get(buildingClass).doubleValue(),
                        actionField, gameFieldWidth, 0.2, y + i * 0.1 + buildingClass * 0.03 - yDecrease, 0.165, 0.025);
            }
        }
        g.setColor(Color.BLACK);
        g.drawLine((int) (gameFieldWidth + actionField.getWidth() * 0.365),
                (int) (actionField.getHeight() * (0.17 + i * 0.1 - yDecrease)),
                (int) (gameFieldWidth + actionField.getWidth() * 0.365),
                (int) (actionField.getHeight() * (0.27 + i * 0.1 - yDecrease)));
        if (building.getResourceName()[0].startsWith("!")) {
            drawActionFieldStringInMiddleOf(g, building.getResourceName()[0].substring(1), actionField, gameFieldWidth, 0.64,
                    0.228 + i * 0.1 - yDecrease);
        } else {
            // input resources
            List<Class<? extends Building>> inputClasses = building.getInputClasses();
            List<Double> inputAmounts = building.getNeededInputAmounts();
            if (building instanceof UnitBuilding) {
                inputAmounts = inputAmounts.stream()
                        .map((d) -> 1d * (int) (d * ((UnitBuilding) building).getResourceMultiplier())).toList();
            }
            if (inputClasses == null) {
                drawActionFieldStringInMiddleOf(g, "-------", actionField, gameFieldWidth, 0.4375, 0.228 + i * 0.1);
            } else if (inputClasses.size() < 4) {
                double y = 0.223 - inputClasses.size() * 0.015;
                for (int buildingClass = 0; buildingClass < inputClasses.size(); buildingClass++) {
                    drawResourceCost(g, inputClasses.get(buildingClass), inputAmounts.get(buildingClass), actionField,
                            gameFieldWidth, 0.365, y + i * 0.1 + buildingClass * 0.03 - yDecrease, 0.145, 0.025);
                }
            } else if (inputClasses.size() == 4) {
                for (int buildingClass = 0; buildingClass < inputClasses.size(); buildingClass++) {
                    drawResourceCost(g, inputClasses.get(buildingClass), inputAmounts.get(buildingClass), actionField,
                            gameFieldWidth, 0.365, 0.17 + i * 0.1 + buildingClass * 0.025 - yDecrease, 0.145, 0.025);
                }
            } else if (inputClasses.size() == 5) {
                for (int buildingClass = 0; buildingClass < inputClasses.size(); buildingClass++) {
                    drawResourceCost(g, inputClasses.get(buildingClass), inputAmounts.get(buildingClass), actionField,
                            gameFieldWidth, 0.365, 0.17 + i * 0.1 + buildingClass * 0.02 - yDecrease, 0.145, 0.02);
                }
            }
            if (building instanceof UnitBuilding) {
                List<Building> unitBuildings = game.getCurrentArea().buildings.stream()
                        .filter(b -> b instanceof UnitBuilding && b.getClass().equals(building.getClass()))
                        .toList();
                Building unitBuilding = unitBuildings.isEmpty() ? null : unitBuildings.getFirst();
                Unit unit = Unit.createOf(((UnitBuilding) building).getUnitClass(), (UnitBuilding) unitBuilding);
                g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.03)));
                drawActionFieldStringInMiddleOf(g, Helper.toRoundedString(unit.getHealth(), 2) + " Leben", actionField,
                        gameFieldWidth, 0.62, 0.198 + i * 0.1 - yDecrease);
                List<Double> areaAttackLayout = unit.getAreaAttackLayout();
                String damageString;
                if (areaAttackLayout == null) {
                    damageString = Helper.toRoundedString(unit.getAttack(), 2);
                } else if (new HashSet<>(areaAttackLayout).size() == 1) {
                    damageString = areaAttackLayout.size() + " * "
                            + Helper.toRoundedString(areaAttackLayout.getFirst() * unit.getAttack(), 2);
                } else {
                    g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.025)));
                    damageString = areaAttackLayout.stream().map(d -> Helper.toRoundedString(d * unit.getAttack(), 2))
                            .collect(Collectors.joining("~"));
                }
                drawActionFieldStringInMiddleOf(g, damageString + " Angriff", actionField, gameFieldWidth, 0.62,
                        0.228 + i * 0.1 - yDecrease);
                g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.03)));
                drawActionFieldStringInMiddleOf(g, Helper.toRoundedString(unit.getDefence(), 2) + " Verteidigung", actionField,
                        gameFieldWidth, 0.62, 0.258 + i * 0.1 - yDecrease);
                String position = "Position: " + Helper.toIntIfInt(unit.getPosition());
                drawActionFieldStringInMiddleOf(g, position, actionField, gameFieldWidth, 0.84, 0.228 + i * 0.1 - yDecrease);
                if (unit instanceof MineLauncher) {
                    g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.025)));
                    String range = MineLauncher.MIN_RANGE + "-" + Helper.toRoundedString(unit.getRange(), 2) + " Reichweite";
                    drawActionFieldStringInMiddleOf(g, range, actionField, gameFieldWidth, 0.83, 0.258 + i * 0.1 - yDecrease);
                    g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.03)));
                } else {
                    String range = Helper.toRoundedString(unit.getRange(), 2) + " Reichweite";
                    drawActionFieldStringInMiddleOf(g, range, actionField, gameFieldWidth, 0.84, 0.258 + i * 0.1 - yDecrease);
                }
                drawActionFieldStringInMiddleOf(g, "Cooldown: " + unit.getMaxCooldown(), actionField, gameFieldWidth, 0.84,
                        0.198 + i * 0.1 - yDecrease);
            } else if (building instanceof Ship ship) {
                List<Building> ships = game.getCurrentArea().buildings.stream()
                        .filter(b -> b instanceof Ship && b.getClass().equals(building.getClass())).toList();
                if (!ships.isEmpty()) {
                    ship = (Ship) ships.getFirst();
                }
                g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.04)));
                drawActionFieldStringInWholeArea(g, "Warentransport:", actionField, gameFieldWidth, 0.51,
                        0.213 + i * 0.1 - yDecrease, 0.44, (int) (actionField.getWidth() * 0.04), true);
                drawActionFieldStringInWholeArea(g, Helper.toRoundedString(ship.getTransportAmount(), 1) + " Güter / min",
                        actionField, gameFieldWidth, 0.51, 0.243 + i * 0.1 - yDecrease, 0.44, (int) (actionField.getWidth() * 0.04),
                        true);
            } else {
                // duration
                drawActionFieldStringInMiddleOf(g, "---" + building.getDelay() + "s--->", actionField, gameFieldWidth, 0.61,
                        0.228 + i * 0.1 - yDecrease);
                drawAreaDelayMultiplier(g, building, actionField, gameFieldWidth, 0.495, 0.248 + i * 0.1 - yDecrease, 0.2);
                // output
                if (building.getResourceName().length == 1) {
                    drawActionFieldStringInMiddleOf(g, building.getResourceName()[0], actionField, gameFieldWidth, 0.83,
                            0.228 + i * 0.1 - yDecrease);
                } else if (building.getResourceName().length == 2) {
                    drawActionFieldStringInMiddleOf(g, building.getResourceName()[0], actionField, gameFieldWidth, 0.83,
                            0.218 + i * 0.1 - yDecrease);
                    drawActionFieldStringInMiddleOf(g, building.getResourceName()[1], actionField, gameFieldWidth, 0.83,
                            0.238 + i * 0.1 - yDecrease);
                }
            }
        }
    }

    private void drawAreaDelayMultiplier(Graphics g, Building building, JPanel actionField, int gameFieldWidth, double x,
                                         double y, double width) {
        double multiplier = 1;
        if (game.isCurrentlyInJungle()) {
            multiplier = building.getContinentDelayMultiplier();
        }
        if (multiplier > 1) {
            g.setColor(Color.RED);
            drawActionFieldStringInMiddleOf(g, "+" + Math.round((multiplier - 1) * 100) + "%", actionField, gameFieldWidth,
                    x + width * 0.5, y);
        } else if (multiplier < 1) {
            g.setColor(Color.GREEN);
            drawActionFieldStringInMiddleOf(g, "-" + Math.round((1 - multiplier) * 100) + "%", actionField, gameFieldWidth,
                    x + width * 0.5, y);
        }
        g.setColor(Color.BLACK);
    }

    private void drawResourceCost(Graphics g, Class<? extends Building> buildingClass, Double amount, JPanel actionField,
                                  int gameFieldWidth, double x, double y, double width, double height) {
        Building building = Building.createOf(buildingClass);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * height * 1.5)));
        drawProportionalActionFieldBuilding(g, building, actionField, gameFieldWidth, x + width / 2, y, width / 2, height);
        drawActionFieldStringInMiddleOf(g, getInputValueString(amount), actionField, gameFieldWidth, x + width / 4,
                y + height * 0.8);
    }

    private void drawResourceBar(Graphics g, JPanel actionField, int gameFieldWidth) {
        drawCardName(g, "Lagerhaus", window.openResourceBar, actionField, gameFieldWidth);
    }

    private String getInputValueString(Double amount) {
        if (amount % 1 == 0) {
            return String.valueOf(amount.intValue());
        }
        if (amount < 1) {
            return (int) (100 * amount) + "%";
        }
        return String.valueOf(Helper.round(amount, 2));
    }

    private void drawRunes(Graphics g, JPanel actionField, int gameFieldWidth) {
        drawCardName(g, "Runen", window.openRunes, actionField, gameFieldWidth);
    }

    private void drawCampaign(Graphics g, JPanel actionField, int gameFieldWidth) {
        drawCardName(g, "Kampagne", window.openCampaign, actionField, gameFieldWidth);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.06)));
        drawActionFieldStringInMiddleOf(g, "Welle " + (game.currentCity.wave + 1), actionField, gameFieldWidth, 0.5, 0.14);
        if (!window.campaign.sliders.isEmpty()) {
            drawActionFieldStringInMiddleOf(g, "eigene Einheiten:", actionField, gameFieldWidth, 0.5, 0.39);
        }
        Map<Class<? extends Unit>, Integer> wave = Fight.WAVES.get(game.currentCity.wave);
        int i = 0;
        double YDecrease = wave.size() < 7 ? 0 : 0.02;
        double heightIncrease = wave.size() < 8 ? 0.03 : 0.027;
        double fontSize = wave.size() < 8 ? 0.05 : 0.045;
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * fontSize)));
        for (Class<? extends Unit> unitClass : wave.keySet()) {
            drawActionFieldStringInMiddleOf(g, wave.get(unitClass) + " " + Unit.createOf(unitClass).getName(), actionField,
                    gameFieldWidth, 0.5, 0.19 - YDecrease + i++ * heightIncrease);
        }
        i = -window.campaignScrollAmount;
        Map<Class<?>, JSlider> sliders = window.campaign.sliders;
        for (Class<?> unitOrBuildingClass : sliders.keySet()) {
            if (i < 8) {
                if (i >= 0) {
                    if (Unit.class.isAssignableFrom(unitOrBuildingClass)) {
                        drawActionFieldStringInMiddleOf(g,
                                sliders.get(unitOrBuildingClass).getValue() + "/" + game.currentCity.units.get(unitOrBuildingClass)
                                        + " " + Unit.createOf(unitOrBuildingClass.asSubclass(Unit.class)).getName(),
                                actionField, gameFieldWidth, 0.5, 0.442 + i * 0.06);
                    } else {
                        drawActionFieldStringInMiddleOf(g,
                                sliders.get(unitOrBuildingClass).getValue() + "/"
                                        + game.getCurrentArea().resources.get(unitOrBuildingClass) + " "
                                        + Building.createOf(unitOrBuildingClass.asSubclass(Building.class)).getFullResourceName(),
                                actionField, gameFieldWidth, 0.5, 0.442 + i * 0.06);
                    }
                }
                i++;
            } else {
                g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.1)));
                drawActionFieldStringInMiddleOf(g, "...", actionField, gameFieldWidth, 0.5, 0.895);
                break;
            }
        }
    }

    private void drawTrading(Graphics g, JPanel actionField, int gameFieldWidth) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.1)));
        drawStringInMiddleOf(g, "Handel", gameFieldWidth + actionField.getWidth() * 0.5, getHeight() * 0.2);
    }

    private void drawBuildingInfoBar(Graphics g, JPanel actionField, int gameFieldWidth) {
        // building info bar
        Building building = window.openedBuilding;
        g.setColor(Color.BLACK);
        float scale = (float) actionField.getWidth() / g.getFontMetrics(g.getFont()).stringWidth(building.getBuildingName());
        int textSize = scale > 1.8 ? (int) (actionField.getWidth() * 0.1) : Math.round(g.getFont().getSize2D() * scale * 0.9f);
        g.setFont(new Font("default", Font.BOLD, textSize));
        drawActionFieldStringInMiddleOf(g, building.getBuildingName(), actionField, gameFieldWidth, 0.5, 0.07);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.05)));
        if (building.getTotalIgnitability() != 0 && game.currentCity.resourcesCollected.get(IronIngot.class) != 0) {
            String changedColor = building.getAreaIgnitability() == 1 ? "#000000"
                    : building.getAreaIgnitability() > 1 ? "#ff0000" : "#00ff00";
            drawColoredString(g, "<html>Brennbarkeit: <font color=\"" + changedColor + "\">"
                            + Helper.toRoundedString(building.getTotalIgnitability(), 2) + "</font></html>",
                    Color.BLACK, (int) (actionField.getWidth() * 0.05), (int) (gameFieldWidth + actionField.getWidth() * 0.31),
                    (int) (actionField.getHeight() * 0.1));
        }
        if (building instanceof UnitBuilding || building instanceof Ship) {
            double resourceMultiplier;
            int alreadyProduced;
            if (building instanceof UnitBuilding unitBuilding) {
                resourceMultiplier = unitBuilding.getResourceMultiplier();
                alreadyProduced = game.currentCity.units.get(unitBuilding.getUnitClass());
            } else {
                Ship ship = (Ship) building;
                resourceMultiplier = ship.getResourceMultiplier();
                alreadyProduced = game.currentCity.ships.get(ship.getClass());
            }
            List<Class<? extends Building>> inputClasses = building.getInputClasses();
            g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.05)));
            double inputSize = inputClasses == null || inputClasses.size() < 4 ? 0.025
                    : inputClasses.size() == 4 ? 0.024 : 0.019;
            for (int i = 0; inputClasses != null && i < inputClasses.size(); i++) {
                double heightIncrease = 2 * i * inputSize - inputClasses.size() * inputSize;
                drawActionFieldStringRight(g,
                        game.getCurrentArea().resources.get(building.getInputClasses().get(i)) + "  ➔  "
                                + (int) (building.getNeededInputAmounts().get(i) * resourceMultiplier),
                        actionField, gameFieldWidth, 0.54, 0.225 + heightIncrease + 1.5 * inputSize);
                drawProportionalActionFieldBuilding(g, Building.createOf(inputClasses.get(i)), actionField, gameFieldWidth,
                        0.58, 0.225 + heightIncrease, 0.1, inputSize * 2);
            }
            g.setColor(Color.DARK_GRAY);
            g.fillRect((int) (gameFieldWidth + actionField.getWidth() * 0.4), (int) (actionField.getHeight() * 0.32),
                    (int) (actionField.getWidth() * 0.2 - 1), (int) (actionField.getHeight() * 0.1 - 1));
            g.setColor(Color.BLACK);
            g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.2)));
            drawActionFieldStringInMiddleOf(g, "↓", actionField, gameFieldWidth, 0.5, 0.32, 0.1);
            g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.13)));
            drawActionFieldStringRight(g, String.valueOf(alreadyProduced), actionField, gameFieldWidth, 0.43, 0.59);
            drawProportionalActionFieldBuilding(g, building, actionField, gameFieldWidth, 0.43, 0.45, 0.4, 0.2);
            if (building instanceof UnitBuilding) {
                Class<? extends Building> shootCost = Unit.createOf(((UnitBuilding) building).getUnitClass()).getShootCost();
                if (shootCost != null) {
                    g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.06)));
                    drawActionFieldStringInMiddleOf(g, "Schusskosten: " + Building.createOf(shootCost).getFullResourceName(),
                            actionField, gameFieldWidth, 0.5, 0.72);
                }
            } else {
                Ship ship = (Ship) building;
                g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.06)));
                drawActionFieldStringInWholeArea(g,
                        "Warentransport: " + Helper.toRoundedString(ship.getTransportAmount(), 1) + " Güter / min", actionField,
                        gameFieldWidth, 0, 0.68, 1, (int) (actionField.getWidth() * 0.06), true);
                drawActionFieldStringInWholeArea(g, "Insgesamt: "
                                + Helper.toRoundedString(ship.getTransportAmount() * game.currentCity.ships.get(ship.getClass()), 1) + " Güter / min",
                        actionField, gameFieldWidth, 0, 0.72, 1, (int) (actionField.getWidth() * 0.06), true);
            }
        } else if (!building.getResourceName()[0].startsWith("!")) {
            drawBuildingInfo(g, building, actionField, gameFieldWidth);
        } else if (building instanceof Warehouse) {
            g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.06)));
            String transportationString = "Warentransport verfügbar";
            if (building.getTransportationDelay() > 0) {
                transportationString = "Warentransport: " + building.getTransportationDelay() + "s";
            }
            drawActionFieldStringInMiddleOf(g, transportationString, actionField, gameFieldWidth, 0.5, 0.5);
        } else if (building instanceof FireFighter fireFighter) {
            g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.08)));
            if (fireFighter.extinguishingBuilding != null) {
                if (fireFighter.getTransportationDelay() > 0) {
                    drawActionFieldStringInMiddleOf(g, "Auf dem Weg: " + fireFighter.getTransportationDelay(), actionField,
                            gameFieldWidth, 0.5, 0.4);
                } else {
                    drawActionFieldStringInMiddleOf(g,
                            "Beim Löschen: " + (fireFighter.getDelay() - fireFighter.getProductionDelay()), actionField,
                            gameFieldWidth, 0.5, 0.4);
                }
            } else {
                drawActionFieldStringInMiddleOf(g, "Feuerwehr verfügbar", actionField, gameFieldWidth, 0.5, 0.4);
            }
        } else if (building instanceof Obstacle) {
            drawProportionalActionFieldBuilding(g, building, actionField, gameFieldWidth, 0.2, 0.1, 0.6, 0.3);
            g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.07)));
            drawActionFieldStringInMiddleOf(g, "Entfernen mit", actionField, gameFieldWidth, 0.35, 0.5, 0.15);
            Building destroyResource = Building.createOf(((Obstacle) building).getDestroyResource());
            drawProportionalActionFieldBuilding(g, destroyResource, actionField, gameFieldWidth, 0.6, 0.5, 0.3, 0.15);
        }
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.06)));
        if (building.getStability() < 100) {
            drawActionFieldStringInMiddleOf(g, "Stabilität: " + Helper.round(building.getStability(), 1) + "%", actionField,
                    gameFieldWidth, 0.5, 0.77);
        }
        if (building.isOnFire()) {
            drawActionFieldStringInMiddleOf(g, "Gebäude brennt", actionField, gameFieldWidth, 0.5, 0.81);
            if (building.extinguisher != null) {
                if (building.extinguisher.getTransportationDelay() > 0) {
                    drawActionFieldStringInMiddleOf(g,
                            "Feuerwehr auf dem Weg: " + building.extinguisher.getTransportationDelay() + "s", actionField,
                            gameFieldWidth, 0.5, 0.85);
                } else {
                    drawActionFieldStringInMiddleOf(g,
                            "Gebäude wird gelöscht: "
                                    + (building.extinguisher.getDelay() - building.extinguisher.getProductionDelay()) + "s",
                            actionField, gameFieldWidth, 0.5, 0.85);
                }
            }
        }
    }

    private void drawBuildingInfo(Graphics g, Building building, JPanel actionField, int gameFieldWidth) {
        List<Class<? extends Building>> inputClasses = building.getInputClasses();
        if (inputClasses != null) {
            g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.07)));
            drawActionFieldStringInMiddleOf(g, "Lager", actionField, gameFieldWidth, 0.5, 0.175);
            drawActionFieldStringInMiddleOf(g, "Kosten", actionField, gameFieldWidth, 0.5, 0.265);
            g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.05)));
            for (int i = 0; i < inputClasses.size(); i++) {
                double widthIncrease = i * 0.28 - inputClasses.size() * 0.14;
                drawProportionalActionFieldBuilding(g, Building.createOf(inputClasses.get(i)), actionField, gameFieldWidth,
                        0.65 + widthIncrease, 0.18, 0.1, 0.05);
                drawActionFieldStringInMiddleOf(g,
                        building.getInputAmounts().get(i) + " / " + building.getMaximumInputAmounts().get(i), actionField,
                        gameFieldWidth, 0.575 + widthIncrease, 0.215);
                drawProportionalActionFieldBuilding(g, Building.createOf(inputClasses.get(i)), actionField, gameFieldWidth,
                        0.65 + widthIncrease, 0.27, 0.1, 0.05);
                drawActionFieldStringInMiddleOf(g, getInputValueString(building.getNeededInputAmounts().get(i)), actionField,
                        gameFieldWidth, 0.575 + widthIncrease, 0.305);
            }
        }
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.2)));
        drawActionFieldStringInMiddleOf(g, "↓", actionField, gameFieldWidth, 0.5, 0.315, 0.1);
        double areaDelayMultiplier = building.getAreaDelayMultiplier();
        String changedColor = areaDelayMultiplier == 1 ? "#000000" : areaDelayMultiplier > 1 ? "#ff0000" : "#00ff00";
        double delayXDecrease = building.getDelay() >= 1000 ? 0.07 : 0;
        drawColoredString(g,
                "<html>" + building.getProductionDelay() + "s / <font color=\"" + changedColor + "\">" + building.getDelay()
                        + "s</font></html>",
                Color.BLACK, (int) (actionField.getWidth() * 0.07),
                (int) (gameFieldWidth + actionField.getWidth() * (0.62 - delayXDecrease)), (int) (actionField.getHeight() * 0.34));
        drawProportionalActionFieldBuilding(g, building, actionField, gameFieldWidth, 0.4, 0.43, 0.2, 0.1);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.1)));
        drawActionFieldStringInMiddleOf(g, building.getOutputAmount() + " / " + building.getMaximumOutputAmount(),
                actionField, gameFieldWidth, 0.5, 0.58);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.06)));
        String transportationString = "Warentransport verfügbar";
        if (building.getTransportationDelay() > 0) {
            transportationString = "Warentransport: " + building.getTransportationDelay() + "s";
        } else if ((double) building.getOutputAmount() / building.getMaximumOutputAmount() > 0.2
                && Tutorial.activeTutorial != Tutorial.start[5]) {// Tutorial.start[5] can start with more than 20% resources
            transportationString = "Warentransport nicht möglich";
        }
        if (!Tutorial.isTransportationPaused()) {
            drawActionFieldStringInMiddleOf(g, transportationString, actionField, gameFieldWidth, 0.5, 0.67);
        }
    }

    public static void drawCopyAndDestroyBuildingCursorIfSelected(Graphics g, Window window) {
        int gameFieldWidth = window.gameField.getWidth();
        if (window.destroyBuilding.isSelected()) {
            Point mousePos = MouseInfo.getPointerInfo().getLocation();
            g.drawImage(((ImageIcon) window.destroyBuilding.getIcon()).getImage(),
                    (int) (mousePos.x - gameFieldWidth * 0.0088), (int) (mousePos.y - gameFieldWidth * 0.029),
                    (int) (gameFieldWidth * 0.07), (int) (gameFieldWidth * 0.07), null);
        }
        if (window.copyBuilding.isSelected()) {
            Point mousePos = MouseInfo.getPointerInfo().getLocation();
            g.drawImage(((ImageIcon) window.copyBuilding.getIcon()).getImage(), (int) (mousePos.x - gameFieldWidth * 0.007),
                    (int) (mousePos.y - gameFieldWidth * 0.062), (int) (gameFieldWidth * 0.07), (int) (gameFieldWidth * 0.07),
                    null);
        }
    }

    public static void drawCardName(Graphics g, String name, JButton panelOpener, JPanel actionField,
                                    int gameFieldWidth) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("default", Font.BOLD, (int) (actionField.getWidth() * 0.08)));
        drawStringInMiddleOf(g, name, gameFieldWidth + panelOpener.getX() + panelOpener.getWidth() * 0.5,
                panelOpener.getY() + panelOpener.getHeight());
    }

    public void drawColoredString(Graphics g, String s, Color mainForeground, int fontSize, int x, int y) {
        JLabel coloredStringLabel = new JLabel(s);
        coloredStringLabel.setForeground(mainForeground);
        coloredStringLabel.setFont(new Font("default", Font.BOLD, fontSize));
        Dimension dimension = coloredStringLabel.getPreferredSize();
        // sometimes preferredWith is too small for html strings
        coloredStringPainter.paintComponent(g, coloredStringLabel, this, x, y, dimension.width * 2, dimension.height);
    }

    public static void drawZoomedLine(Graphics g, double zoom, double x1, double y1, double x2, double y2) {
        g.drawLine((int) (zoom * x1), (int) (zoom * y1), (int) (zoom * x2), (int) (zoom * y2));
    }

    public static void fillZoomedRect(Graphics g, double zoom, double x, double y, double width, double height) {
        g.fillRect((int) (zoom * x), (int) (zoom * y), (int) (zoom * width + 1), (int) (zoom * height + 1));
    }

    public static void drawZoomedImage(Graphics g, Image image, double zoom, double x, double y, double width,
                                       double height) {
        g.drawImage(image, (int) (zoom * x), (int) (zoom * y), (int) (zoom * width + 1), (int) (zoom * height + 1), null);
    }

    public static void drawStringInMiddleOf(Graphics g, String str, double x, double y) {
        g.drawString(str, (int) (x - g.getFontMetrics().stringWidth(str) / 2.0), (int) y);
    }

    private static void drawActionFieldStringInMiddleOf(Graphics g, String str, JPanel actionField, int gameFieldWidth,
                                                        double x, double y) {
        drawStringInMiddleOf(g, str, gameFieldWidth + actionField.getWidth() * x, actionField.getHeight() * y);
    }

    private static void drawActionFieldStringInMiddleOf(Graphics g, String str, JPanel actionField, int gameFieldWidth,
                                                        double x, double y, double height) {
        drawActionFieldStringInMiddleOf(g, str, actionField, gameFieldWidth, x,
                y + 0.5 * height + 0.38 * (double) g.getFont().getSize() / actionField.getHeight());
    }

    public static void drawStringRight(Graphics g, String str, double relativeRightX, double relativeY) {
        g.drawString(str, (int) (relativeRightX - g.getFontMetrics().stringWidth(str)),
                (int) (relativeY));
    }

    private static void drawActionFieldStringRight(Graphics g, String str, JPanel actionField, int gameFieldWidth,
                                                   double x, double y) {
        drawStringRight(g, str, gameFieldWidth + actionField.getWidth() * x, actionField.getHeight() * y);
    }

    public static void drawProportionalBuilding(Graphics g, Building building, double x, double y, double width,
                                                double height) {
        double widthMultiplier = getWidthProportionMultiplier(building, width, height);
        double heightMultiplier = getHeightProportionMultiplier(building, width, height);
        g.drawImage(building.getImage(), (int) (x + width * (1 - widthMultiplier) / 2),
                (int) (y + height * (1 - heightMultiplier) / 2), (int) (width * widthMultiplier),
                (int) (height * heightMultiplier), null);
    }

    public static void drawProportionalActionFieldBuilding(Graphics g, Building building, JPanel actionField,
                                                           int gameFieldWidth, double x, double y, double width, double height) {
        drawProportionalBuilding(g, building, gameFieldWidth + actionField.getWidth() * x, actionField.getHeight() * y,
                actionField.getWidth() * width, actionField.getHeight() * height);
    }

    public static void drawStringInWholeArea(Graphics g, String str, int x, int y, int width, int maxFontSize,
                                             boolean centered) {
        while (g.getFontMetrics(new Font("default", Font.BOLD, maxFontSize)).stringWidth(str) > width) {
            maxFontSize--;
        }
        g.setFont(new Font("default", Font.BOLD, maxFontSize));
        if (centered) {
            drawStringInMiddleOf(g, str, x + width * 0.5, y);
        } else {
            g.drawString(str, x, y);
        }
    }

    public static void drawActionFieldStringInWholeArea(Graphics g, String str, JPanel actionField, int gameFieldWidth,
                                                        double x, double y, double width, int maxFontSize, boolean centered) {
        drawStringInWholeArea(g, str, (int) (gameFieldWidth + actionField.getWidth() * x),
                (int) (actionField.getHeight() * y), (int) (actionField.getWidth() * width), maxFontSize, centered);
    }

    public static double getWidthProportionMultiplier(Building building, double drawSpaceWidth, double drawSpaceHeight) {
        double buildingProportion = (double) building.getWidth() / building.getHeight();
        double drawSpaceProportion = drawSpaceWidth / drawSpaceHeight;
        return buildingProportion >= drawSpaceProportion ? 1 : buildingProportion / drawSpaceProportion;
    }

    public static double getHeightProportionMultiplier(Building building, double drawSpaceWidth, double drawSpaceHeight) {
        double buildingProportion = (double) building.getWidth() / building.getHeight();
        double drawSpaceProportion = drawSpaceWidth / drawSpaceHeight;
        return buildingProportion >= drawSpaceProportion ? drawSpaceProportion / buildingProportion : 1;
    }

    public static BufferedImage loadImage(String fileName) {
        try {
            return ImageIO.read(new File("rsc/" + fileName));
        } catch (Exception e) {
            Helper.logError(Drawer.class, e);
            return new BufferedImage(64,64,BufferedImage.TYPE_INT_RGB);
        }
    }

    /**
     * use when {@link #loadImage(String)} returns an image with wrong colors
     **/

    public static Image loadImage2(String fileName) {
        try {
            return Toolkit.getDefaultToolkit().getImage("rsc/" + fileName);
        } catch (Exception e) {
            Helper.logError(Drawer.class, e);
            return new BufferedImage(64,64,BufferedImage.TYPE_INT_RGB);
        }
    }
}
