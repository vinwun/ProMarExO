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
import game.buildings.agriculture.Tire;
import game.buildings.general.paths.Path;
import game.buildings.resource.IronIngot;
import game.buildings.resource.Stone;
import managing.Drawer;

public class FireFighter extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("fireFighter.png");

    public Building extinguishingBuilding;

    @Override
    public int getWidth() {
        return 4;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public int getDefaultDelay() {// extinguishDelay
        return 30;
    }

    @Override
    public String getBuildingName() {
        return "Feuerwehrwache";
    }

    @Override
    public String getSingularResourceName() {
        return null;
    }


    @Override
    public String[] getResourceName() {
        return new String[] { "!Löscht Feuer" };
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
        classes.add(Stone.class);
        classes.add(Tire.class);
        classes.add(IronIngot.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(10);
        amounts.add(4);
        amounts.add(3);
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

    @Override
    public void remove() {
        super.remove();
        if (extinguishingBuilding != null) {
            extinguishingBuilding.extinguisher = null;
        }
    }

    public void extinguishNearestBuildingOnFire() {
        List<Point> fields = getNeighbourFields();
        Map<Building, Integer> possibleBuildings = new HashMap<>();
        List<List<Field>> board = game.getBuildingArea(this).board;
        int totalStreetsCrossed = 0;
        for (Point point : fields) {
            if (point.x >= 0 && point.x < board.size() && point.y >= 0 && point.y < board.get(point.x).size()
                    && board.get(point.x).get(point.y).getBuilding() instanceof Path) {
                totalStreetsCrossed += board.get(point.x).get(point.y).searchForGoals(board, new ArrayList<>(),
                        possibleBuildings, this, 0, totalStreetsCrossed, 299);
            }
        }
        Building nearestBuilding = null;
        int distance = Integer.MAX_VALUE;
        for (Building building : possibleBuildings.keySet()) {
            int buildingDistance = possibleBuildings.get(building) / 3;
            if (buildingDistance < 100 && buildingDistance < distance) {
                nearestBuilding = building;
                distance = buildingDistance;
            }
        }
        if (nearestBuilding != null) {
            transportationDelay = (int) (distance / getRuneTransportFasterDivisor());
            productionDelay = 0;
            extinguishingBuilding = nearestBuilding;
            nearestBuilding.extinguisher = this;
        }
    }
}
