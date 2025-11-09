/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import game.buildings.Building;
import game.buildings.general.FireFighter;
import game.buildings.general.Warehouse;
import game.buildings.general.paths.Path;
import game.buildings.military.UnitBuilding;
import game.buildings.resource.Ship;

public class Field {

    public final int x, y;
    private final Game game;

    private Building building;

    public Field(Game game, int x, int y) {
        this.game = game;
        this.x = x;
        this.y = y;
    }

    public void setBuilding(Building building) {
        if (this.building != null) {
            game.getCurrentArea().buildings.remove(this.building);
        }
        this.building = building;
    }

    public boolean hasBuilding() {
        return building != null;
    }

    public Building getBuilding() {
        return building;
    }

    /**
     * Searches for buildings that can be goals for the given searching building
     * by recursively looking through connected street fields.
     * <p>
     * This method doesn't always determine the shortest path.
     */
    public int searchForGoals(List<List<Field>> board, List<Field> crossedStreets, Map<Building, Integer> possibleBuildings,
                              Building searcher, int currentDelay, int alreadyCrossedStreets, int maxCooldown) {
        // stop searching when searched too long (too many streets crossed) or delay out of acceptable range
        if (alreadyCrossedStreets > 30000 || currentDelay > maxCooldown || !(building instanceof Path))
            return 1;
        // increase delay based on path type
        currentDelay += building.getDelay();
        // look for nearby fields (if within board bounds)
        List<Field> nearbyFields = new ArrayList<>();
        if (x - 1 >= 0)
            nearbyFields.add(board.get(x - 1).get(y));
        if (x + 1 < board.size())
            nearbyFields.add(board.get(x + 1).get(y));
        if (y - 1 >= 0)
            nearbyFields.add(board.get(x).get(y - 1));
        if (y + 1 < board.get(x).size())
            nearbyFields.add(board.get(x).get(y + 1));
        List<Field> nearbyStreets = new ArrayList<>();
        for (Field field : nearbyFields) {
            // add buildings that can be goals of the searcher
            if (field.canBeGoalOf(searcher) &&
                    (!possibleBuildings.containsKey(field.building) || currentDelay < possibleBuildings.get(field.building))) {
                possibleBuildings.put(field.building, currentDelay);
            }
            // look for nearby streets
            if (field.building instanceof Path && !crossedStreets.contains(field)
                    && !searcher.getNeighbourFields().contains(new Point(field.x, field.y))) {
                nearbyStreets.add(field);
            }
        }
        // recursion
        crossedStreets = new ArrayList<>(crossedStreets);
        crossedStreets.add(this);
        int newCrossedStreets = 1;
        for (Field nearbyStreet : nearbyStreets) {
            newCrossedStreets += nearbyStreet.searchForGoals(board, crossedStreets, possibleBuildings, searcher,
                    currentDelay, alreadyCrossedStreets + newCrossedStreets, maxCooldown);
        }
        return newCrossedStreets;
    }

    private boolean canBeGoalOf(Building searcher) {
        if (building == null || building instanceof UnitBuilding || building instanceof Ship)
            return false;
        if (!(searcher instanceof FireFighter) && building.isOnFire())
            return false;
        // firefighter searches
        if (searcher instanceof FireFighter) {
            return building.isOnFire() && building.extinguisher == null;
        // warehouse searches
        } else if (searcher instanceof Warehouse) {
            return building.isSupplied() && building.getInputClasses() != null;
        // production building searches
        } else if (!(building instanceof Warehouse)) {
            return building.isSupplied() && building.getInputClasses() != null
                    && building.getInputClasses().contains(searcher.getClass());
        }
        return true;
    }
}
