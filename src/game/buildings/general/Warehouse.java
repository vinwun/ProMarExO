/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.general;

import java.awt.Color;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import game.Field;
import game.buildings.Building;
import game.buildings.general.paths.Path;
import game.buildings.mystical.Runestone;
import game.buildings.resource.Stone;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;

public class Warehouse extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("warehouse.png");

    @Override
    public int getWidth() {
        return 5;
    }

    @Override
    public int getHeight() {
        return 5;
    }

    @Override
    public int getDefaultDelay() {
        return 0;
    }

    @Override
    public String getBuildingName() {
        return "Lagerhaus";
    }

    @Override
    public String getSingularResourceName() {
        return null;
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "!Lagerort für Waren" };
    }

    @Override
    public Color getColor() {
        return new Color(150, 150, 150);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        classes.add(Stone.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(50);
        amounts.add(10);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        return null;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        return null;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 0;
    }

    @Override
    public double getBuildingIgnitability() {
        return 0;
    }

    public void transportWarehouseResources() {
        List<Point> fields = getNeighbourFields();
        Map<Building, Integer> possibleBuildings = new HashMap<>();
        collectPossibleBuildings(fields, game.getBuildingArea(this).board, possibleBuildings);
        Building nearestBuilding = null;
        int inputIndex = -1;
        int transportationAmount = -1;
        int distance = Integer.MAX_VALUE;
        int buildingsWithSameDistance = 2;
        for (Building building : possibleBuildings.keySet()) {
            int buildingDistance = possibleBuildings.get(building) / 3;
            if (!(building instanceof Warehouse)) {
                for (int i = 0; i < building.getInputClasses().size(); i++) {
                    Class<? extends Building> inputClass = building.getInputClasses().get(i);
                    int maxTransportationAmount = Building.createOf(inputClass).getMaximumOutputAmount() / 5;
                    if (game.getBuildingArea(this).resources.get(inputClass) >= maxTransportationAmount
                            && building.getMaximumInputAmounts().get(i) - building.getInputAmounts().get(i) >= maxTransportationAmount
                            && (double) building.getInputAmounts().get(i) / building.getMaximumInputAmounts().get(i) < 0.4
                            && buildingDistance < 50) {
                        if (buildingDistance < distance || (buildingDistance == distance && Math.random() < 1.0 / buildingsWithSameDistance)) {
                            if (buildingDistance < distance) {
                                buildingsWithSameDistance = 2;
                            } else {
                                buildingsWithSameDistance++;
                            }
                            nearestBuilding = building;
                            inputIndex = i;
                            transportationAmount = maxTransportationAmount;
                            distance = buildingDistance;
                        }
                    }
                }
            }
        }
        if (nearestBuilding != null)
            transportTo(nearestBuilding, inputIndex, transportationAmount, distance);
    }

    // collects possible buildings for resource transportation into possibleBuildings
    private void collectPossibleBuildings(List<Point> fields, List<List<Field>> board, Map<Building, Integer> possibleBuildings) {
        int totalStreetsCrossed = 0;
        for (Point point : fields) {
            if (point.x >= 0 && point.x < board.size() && point.y >= 0 && point.y < board.get(point.x).size()
                    && board.get(point.x).get(point.y).getBuilding() instanceof Path) {
                totalStreetsCrossed += board.get(point.x).get(point.y).searchForGoals(board, new ArrayList<>(),
                        possibleBuildings, this, 0, totalStreetsCrossed, 149);
            }
        }
    }

    // transports resources to the building
    private void transportTo(Building building, int inputIndex, int transportationAmount, int distance) {
        Class<? extends Building> transportationClass = building.getInputClasses().get(inputIndex);
        game.getBuildingArea(this).resources.put(transportationClass,
                game.getBuildingArea(this).resources.get(transportationClass) - transportationAmount);
        transportationDelay = (int) (distance / getRuneTransportFasterDivisor());
        building.getInputAmounts().set(inputIndex,
                building.getInputAmounts().get(inputIndex) + transportationAmount);
        if (Runestone.class.isAssignableFrom(transportationClass)) {
            game.window.updateRuneUpgradeabilities();
        }
    }
}
