/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game;

import game.buildings.Building;
import game.buildings.general.Warehouse;
import game.buildings.military.Unit;
import game.buildings.obstacles.Obstacle;
import game.buildings.resource.Ship;
import game.buildings.resource.WoodLogs;
import game.buildings.resource.WoodenPlanks;
import game.mechanics.Rune;
import game.mechanics.Task;

import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class City {

    public final Game game;
    public final List<Task> TASKS = new ArrayList<>();

    public Area industry, jungle, currentArea;
    public Map<Class<? extends Building>, Integer> resourcesCollected = new LinkedHashMap<>();
    public Map<Class<? extends Unit>, Integer> units = new LinkedHashMap<>();
    public Map<Class<? extends Ship>, Integer> ships = new LinkedHashMap<>();
    public List<Rune> runes = new ArrayList<>();
    public List<Obstacle> obstacles = new ArrayList<>();
    public List<List<JungleTerritory>> jungleTerritories;
    public double transportationProgress = 0;
    public int timePlayed, wave;

    public City(Game game, boolean createResourcesUnitsShips) {
        this.game = game;
        industry = new Area(game, this);
        jungle = new Area(game, this);
        currentArea = industry;
        if (createResourcesUnitsShips) {
            City ownCity = game.mainCity;
            for (Class<? extends Building> buildingClass : ownCity.resourcesCollected.keySet()) {
                industry.resources.put(buildingClass, 0);
                jungle.resources.put(buildingClass, 0);
                resourcesCollected.put(buildingClass, 0);
            }
            for (Class<? extends Unit> unitClass : ownCity.units.keySet()) {
                units.put(unitClass, 0);
            }
            for (Class<? extends Ship> shipClass : ownCity.ships.keySet()) {
                ships.put(shipClass, 0);
            }
        }
    }

    public void addStartBuildings(boolean addStartProductions, boolean addStartResources) {
        if (addStartResources) {
            industry.resources.put(WoodLogs.class, 10);
            resourcesCollected.put(WoodLogs.class, 10);// so woodenPlanks are in buildingBar for tutorial
        }
        if (addStartProductions) {
            industry.addBuilding(new WoodLogs(), 9, 4, true);
            industry.addBuilding(new WoodenPlanks(), 8, 0, true);
        }
        industry.addBuilding(new Warehouse(), 3, 0, true);
        industry.addStreets(new Point[] { new Point(11, 3), new Point(10, 3), new Point(9, 3), new Point(8, 3),
                new Point(8, 4), new Point(8, 5), new Point(8, 6), new Point(8, 7), new Point(8, 8), new Point(8, 9) });
        jungleTerritories.get(0).get(0).addObstacles();
        jungleTerritories.get(0).get(1).addObstacles();
        jungleTerritories.get(1).get(0).addObstacles();
        jungleTerritories.get(1).get(1).addObstacles();
    }

    public void createBoard(int boardSize) {
        industry.board = new ArrayList<>();
        for (int x = 0; x < boardSize; x++) {
            List<Field> fieldRow = new ArrayList<>();
            for (int y = 0; y < boardSize; y++) {
                fieldRow.add(new Field(game, x, y));
            }
            industry.board.add(fieldRow);
        }
        jungle.board = new ArrayList<>();
        jungleTerritories = new ArrayList<>();
        increaseJungleBoardSize();
        increaseJungleBoardSize();
        increaseJungleBoardSize();
    }

    public void increaseIndustryBoardSize() {
        for (int x = 0; x < industry.board.size(); x++) {
            industry.board.get(x).add(new Field(game, x, industry.board.size()));
        }
        List<Field> fieldRow = new ArrayList<>();
        for (int y = 0; y < industry.board.size() + 1; y++) {
            fieldRow.add(new Field(game, industry.board.size(), y));
        }
        industry.board.add(fieldRow);
    }

    public void increaseJungleBoardSize() {
        // add new territory column
        for (int x = 0; x < jungleTerritories.size(); x++) {
            jungleTerritories.get(x).add(new JungleTerritory(game, x, jungleTerritories.size()));
        }
        // add new territory row
        List<JungleTerritory> areaRow = new ArrayList<>();
        for (int y = 0; y <= jungleTerritories.size(); y++) {
            areaRow.add(new JungleTerritory(game, jungleTerritories.size(), y));
        }
        jungleTerritories.add(areaRow);
        // add new field columns
        for (int x = 0; x < jungle.board.size(); x++) {
            for (int y = 0; y < 5; y++) {
                jungle.board.get(x).add(new Field(game, x, jungle.board.size() + y));
            }
        }
        // add new field rows
        for (int x = 0; x < 5; x++) {
            List<Field> fieldRow = new ArrayList<>();
            for (int y = 0; y <= jungle.board.size() + 4 - x; y++) {
                fieldRow.add(new Field(game, jungle.board.size(), y));
            }
            jungle.board.add(fieldRow);
        }
    }

    public int getContinentAreasBought() {
        int bought = -4; // 4 unlocked at start -> 0 bought at start
        for (List<JungleTerritory> areaRow : jungleTerritories) {
            for (JungleTerritory area : areaRow) {
                if (area.isBought()) {
                    bought++;
                }
            }
        }
        return bought;
    }

    public void increaseResourcesCollected(Class<? extends Building> resourceClass, int amountCollected) {
        if (resourcesCollected.get(resourceClass) > 0) {
            resourcesCollected.put(resourceClass, resourcesCollected.get(resourceClass) + amountCollected);
        } else {
            resourcesCollected.put(resourceClass, amountCollected);
            game.window.buildingBar.chooseBuildableBuildings();
        }
    }

    public void setDefaultView() {
        setDefaultIndustryView();
        setDefaultJungleView();
    }

    private void setDefaultIndustryView() {
        industry.zoom = (double) game.window.getHeight() / (Game.DEFAULT_BOARD_SIZE + 2);
        industry.yIncrease = 1;
        industry.xIncrease = (game.window.getWidth() * 0.7 / industry.zoom - Game.DEFAULT_BOARD_SIZE) / 2;// middle
    }

    public void setDefaultJungleView() {
        jungle.zoom = (double) game.window.getHeight() / 23;
        jungle.yIncrease = 5;
        jungle.xIncrease = 68;
    }

    public boolean isJungleUnlocked() {
        return game.gameSaving.isAdminAccount() || wave >= 20;
    }

    public double getTotalShipTransport() {
        double shipTransport = 0;
        for (Class<? extends Ship> shipClass : ships.keySet()) {
            Ship ship;
            List<Building> shipBuildings = industry.buildings.stream()
                    .filter(b -> b instanceof Ship && b.getClass().equals(shipClass)).toList();
            if (!shipBuildings.isEmpty()) {
                ship = (Ship) shipBuildings.getFirst();
            } else {
                ship = (Ship) Building.createOf(shipClass);
            }
            shipTransport += ships.get(shipClass) * ship.getTransportAmount();
        }
        return shipTransport;
    }
}
