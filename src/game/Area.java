/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import game.buildings.Building;
import game.buildings.general.FireFighter;
import game.buildings.general.paths.WoodChipsPath;

import java.awt.*;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Area {

    public final Game game;
    public final City city;

    public List<List<Field>> board;
    public List<Building> buildings = new ArrayList<>();
    public Map<Class<? extends Building>, Integer> resources = new LinkedHashMap<>();
    public double zoom = -1/*dont change*/, xIncrease, yIncrease;

    public Area(Game game, City city) {
        this.game = game;
        this.city = city;
    }

    public Field getFieldAt(int x, int y, boolean correctCoords) {
        if (correctCoords) {
            if (x >= 0 && x < board.size() && y >= 0 && y < board.size()) {
                return board.get(x).get(y);
            }
        } else if (this == city.industry) {
            if (x >= 0 && x < board.size() && y >= 0 && y < board.size()) {
                return board.get(x).get(y);
            }
        } else if (this == city.jungle) {
            if (x < -50 && x >= -50 - board.size() && y >= 0 && y < board.size()) {
                return board.get(-51 - x).get(y);
            }
        }
        return null;
    }

    public Field getFieldAtMouseCoords() {
        return getFieldAt((int) Math.floor(game.window.mouseX / zoom - xIncrease),
                (int) Math.floor(game.window.mouseY / zoom - yIncrease), false);
    }

    public void collectResource(Class<? extends Building> buildingClass, int amount) {
        resources.put(buildingClass, resources.get(buildingClass) + amount);
    }

    public void addBuilding(Building building, int x, int y, boolean correctCoords) {
        if (building.place(game, getFieldAt(x, y, correctCoords), this, correctCoords)) {
            buildings.add(building);
        }
    }

    protected void addStreets(Point[] positions) {
        for (Point point : positions) {
            WoodChipsPath street = new WoodChipsPath();
            if (street.place(game, getFieldAt(point.x, point.y, true), this, true)) {
                buildings.add(street);
            }
        }
    }

    public void loadBuildings(JsonArray jsonBuildings) throws Exception {
        List<Building> buildings = new ArrayList<>();
        for (int i = 0; i < jsonBuildings.size(); i++) {
            buildings.add(Building.addToGameFromJSONObject(jsonBuildings.get(i).getAsJsonObject(), this));
        }
        for (int i = 0; i < buildings.size(); i++) {
            if (buildings.get(i) instanceof FireFighter && jsonBuildings.get(i).getAsJsonObject().has("extinguishingBuilding")) {
                JsonObject extinguishingJsonBuilding = jsonBuildings.get(i).getAsJsonObject() .getAsJsonObject("extinguishingBuilding");
                Building extinguishingBuilding = board.get(extinguishingJsonBuilding.get("x").getAsInt())
                        .get(extinguishingJsonBuilding.get("y").getAsInt()).getBuilding();
                ((FireFighter) buildings.get(i)).extinguishingBuilding = extinguishingBuilding;
                extinguishingBuilding.extinguisher = (FireFighter) buildings.get(i);
            }
        }
    }

    public void moveIntoArea() {
        if (game.isCurrentlyInIndustry()) {
            if (xIncrease > 30) {
                xIncrease = 30;
            } else if (xIncrease < -board.size()) {
                xIncrease = -board.size();
            }
            if (yIncrease > 30) {
                yIncrease = 30;
            } else if (yIncrease < -board.size()) {
                yIncrease = -board.size();
            }
        } else if (game.isCurrentlyInJungle()) {
            if (xIncrease < game.window.gameField.getWidth() / zoom + 20) {
                xIncrease = game.window.gameField.getWidth() / zoom + 20;
            } else if (xIncrease > game.window.gameField.getWidth() / zoom + 50 + board.size()) {
                xIncrease = game.window.gameField.getWidth() / zoom + 50 + board.size();
            }
            if (yIncrease > 30) {
                yIncrease = 30;
            } else if (yIncrease < -board.size()) {
                yIncrease = -board.size();
            }
        }
        game.setBuildingToPlaceLocation();
    }

    public void processMouseWheelEvent(MouseWheelEvent e, Point mousePos) {
        double zoomBefore = zoom;
        if (e.getWheelRotation() == 1) {
            if (zoom * 0.909 > (double) game.window.getHeight() / 100) {
                zoom *= 0.909;
                xIncrease += mousePos.getX() / zoomBefore * 0.1;
                yIncrease += mousePos.getY() / zoomBefore * 0.1;
            }
        } else {
            if (zoom * 1.1 < (double) game.window.getHeight() / 3) {
                zoom *= 1.1;
                xIncrease -= mousePos.getX() / zoomBefore * 0.0909;
                yIncrease -= mousePos.getY() / zoomBefore * 0.0909;
            }
        }
        moveIntoArea();
    }

    public void dragMouse(int x, int y) {
        xIncrease += x / zoom;
        yIncrease += y / zoom;
        moveIntoArea();
    }

    public JsonObject saveJSONView() {
        JsonObject view = new JsonObject();
        view.addProperty("zoom", zoom);
        view.addProperty("xIncrease", xIncrease);
        view.addProperty("yIncrease", yIncrease);
        return view;
    }

    public void loadJsonView(JsonObject view) {
        zoom = view.get("zoom").getAsDouble();
        xIncrease = view.get("xIncrease").getAsDouble();
        yIncrease = view.get("yIncrease").getAsDouble();
    }
}
