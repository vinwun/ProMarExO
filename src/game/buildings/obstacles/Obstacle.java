/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.obstacles;

import java.awt.Color;
import java.util.List;

import com.google.gson.JsonObject;
import game.City;
import game.Field;
import game.buildings.Building;

public abstract class Obstacle extends Building {

    private final City city;

    public abstract Class<? extends Building> getDestroyResource();

    public Obstacle(City city, int x, int y) {
        this.city = city;
        List<List<Field>> board = city.jungle.board;
        for (int fieldX = 0; fieldX < getWidth(); fieldX++) {
            for (int fieldY = 0; fieldY < getHeight(); fieldY++) {
                fields[fieldX * getHeight() + fieldY] = board.get(x + fieldX).get(y + fieldY);
            }
        }
        this.x = x;
        this.y = y;
        this.game = city.game;
        for (Field field : fields) {
            field.setBuilding(this);
        }
        city.obstacles.add(this);
    }

    @Override
    public int getDefaultDelay() {
        return 0;
    }

    @Override
    public String getSingularResourceName() {
        return null;
    }

    @Override
    public String[] getResourceName() {
        return new String[]{"!"};
    }

    @Override
    public Color getColor() {
        return new Color(0, 0, 0, 0);
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        return null;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        return null;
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

    public void destroy() {
        if (city.jungle.resources.get(getDestroyResource()) > 0) {
            city.jungle.resources.put(getDestroyResource(), city.jungle.resources.get(getDestroyResource()) - 1);
            city.obstacles.remove(this);
            remove();
        }
    }

    public static void createObstacle(JsonObject obstacleJson, City city) throws Exception {
        String className = obstacleJson.get("Class").getAsString();
        Class<? extends Obstacle> obstacleClass = Class.forName(className).asSubclass(Obstacle.class);
        int x = obstacleJson.get("x").getAsInt();
        int y = obstacleJson.get("y").getAsInt();
        obstacleClass.getDeclaredConstructor(City.class, int.class, int.class).newInstance(city, x, y);
    }
}
