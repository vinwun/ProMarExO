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
import java.util.Arrays;
import java.util.List;

import game.buildings.Building;
import game.buildings.agriculture.Fence;
import game.buildings.agriculture.Rope;
import game.buildings.jungle.Cannabis;
import game.buildings.military.Fireplace;
import game.buildings.mystical.Runestone1;
import game.buildings.mystical.Runestone2;
import game.buildings.obstacles.*;
import game.buildings.resource.Coal;
import game.buildings.resource.GoldNugget;
import game.buildings.resource.Pebble;
import game.buildings.resource.Torch;
import managing.actionField.Leaderboards;

public class JungleTerritory {

    private static final List<List<List<Costs>>> COSTS = new ArrayList<>();

    private final Game game;
    private final int x, y;

    private boolean bought;

    public JungleTerritory(Game game, int x, int y) {
        this.game = game;
        this.x = x;
        this.y = y;
        bought = x < 2 && y < 2;
    }

    public void buy() {
        if (!bought) {
            for (Costs costs : COSTS.get(x).get(y)) {
                if (game.currentCity.jungle.resources.get(costs.buildingClass) < costs.amount) {
                    return;
                }
            }
            for (Costs costs : COSTS.get(x).get(y)) {
                game.currentCity.jungle.resources.put(costs.buildingClass,
                        game.currentCity.jungle.resources.get(costs.buildingClass) - costs.amount);
            }
            bought = true;
            if (Math.max(x, y) + 1 == game.currentCity.jungleTerritories.size()) {
                game.currentCity.increaseJungleBoardSize();
            }
            addObstacles();
            game.window.buildingBar.chooseBuildableBuildings();
            game.window.leaderboards.changeDefaultLeaderboard(Leaderboards.JUNGLE, game.currentCity.getContinentAreasBought());
        }
    }

    public void setBought(City city, boolean bought) {
        this.bought = bought;
        if (bought && Math.max(x, y) + 1 == city.jungleTerritories.size()) {
            city.increaseJungleBoardSize();
        }
    }

    public boolean isBought() {
        return bought;
    }

    public boolean canBeBought() {
        if (bought || getCosts() == null)
            return false;
        Point[] neighbours = { new Point(x - 1, y), new Point(x + 1, y), new Point(x, y - 1), new Point(x, y + 1) };
        for (Point p : neighbours) {
            if (p.x >= 0 && p.x < game.currentCity.jungleTerritories.getFirst().size() && p.y >= 0 && p.y < game.currentCity.jungleTerritories.size()
                    && game.currentCity.jungleTerritories.get(p.x).get(p.y).bought) {
                return true;
            }
        }
        return false;
    }

    public void addObstacles() {
        City city = game.currentCity;
        if (x == 1 && y == 0) {
            new Stone22(city, 8, 0);
            new Stone21(city, 7, 2);
            new Wood11(city, 9, 2);
            new Wood22(city, 8, 3);
            new Wood11(city, 7, 3);
            new Wood11(city, 6, 3);
            new Wood11(city, 7, 4);
            new Stone21(city, 5, 4);
        } else if (x == 1 && y == 1) {
            new Wood11(city, 7, 6);
            new Stone21(city, 6, 5);
            new Wood22(city, 8, 5);
            new Wood11(city, 7, 9);
            new Stone21(city, 8, 9);
            new Stone32(city, 7, 7);
            new Wood11(city, 5, 5);
            new Wood22(city, 5, 6);
            new Stone22(city, 5, 8);
        } else if (x == 0 && y == 1) {
            new Wood22(city, 0, 8);
            new Wood11(city, 1, 7);
            new Stone32(city, 2, 7);
            new Stone21(city, 2, 9);
            new Wood11(city, 4, 9);
            new Wood11(city, 4, 6);
        } else if (x == 2 && y == 0) {
            new Stone32(city, 12, 1);
            new Stone21(city, 13, 0);
            new Wood11(city, 12, 0);
            new Wood22(city, 10, 0);
            new Stone21(city, 10, 2);
            new Stone22(city, 10, 3);
            new Wood22(city, 13, 3);
            new Wood11(city, 12, 3);
            new Wood11(city, 12, 4);
        } else if (x == 2 && y == 1) {
            new Stone32(city, 10, 8);
            new Wood22(city, 13, 8);
            new Stone33(city, 12, 5);
            new Stone21(city, 10, 5);
            new Wood22(city, 10, 6);
        } else if (x == 2 && y == 2) {
            new Stone33(city, 10, 12);
            new Stone22(city, 13, 13);
            new Wood22(city, 13, 11);
            new Wood11(city, 14, 10);
            new Stone21(city, 12, 10);
            new Wood11(city, 12, 11);
            new Wood22(city, 10, 10);
        } else if (x == 1 && y == 2) {
            new Stone32(city, 7, 13);
            new Wood22(city, 5, 13);
            new Stone21(city, 5, 12);
            new Wood22(city, 5, 10);
            new Wood22(city, 8, 11);
            new Stone21(city, 7, 10);
            new Wood11(city, 7, 11);
            new Wood11(city, 7, 12);
            new Wood11(city, 9, 10);
        } else if (x == 0 && y == 2) {
            new Stone33(city, 0, 10);
            new Wood22(city, 0, 13);
            new Stone22(city, 2, 13);
            new Wood22(city, 3, 11);
            new Stone21(city, 3, 10);
            new Wood11(city, 4, 13);
            new Wood11(city, 4, 14);
        }
    }

    public List<Costs> getCosts() {
        if (x >= COSTS.size() || y >= COSTS.get(x).size()) {
            return null;
        }
        return COSTS.get(x).get(y);
    }

    public static void createContinentAreaCosts() {
        for (int x = 0; x < 3; x++) {
            COSTS.add(new ArrayList<>());
        }
        COSTS.getFirst().add(null);
        COSTS.getFirst().add(null);
        COSTS.getFirst().add(createCosts(new Costs(Fireplace.class, 10), new Costs(Coal.class, 20), new Costs(Torch.class, 4)));// 2024

        COSTS.get(1).add(null);
        COSTS.get(1).add(null);
        COSTS.get(1).add(createCosts(new Costs(Runestone2.class, 1), new Costs(Cannabis.class, 3)));// 4949

        COSTS.get(2).add(createCosts(new Costs(Cannabis.class, 7)));// 3794
        COSTS.get(2).add(createCosts(new Costs(Runestone1.class, 3), new Costs(Rope.class, 20)));// 1511
        COSTS.get(2).add(createCosts(new Costs(GoldNugget.class, 2), new Costs(Pebble.class, 15), new Costs(Fence.class, 10)));// 2646
    }

    private static List<Costs> createCosts(Costs... c) {
        if (c == null)
            return null;
        return Arrays.asList(c);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public record Costs(Class<? extends Building> buildingClass, int amount) {

    }
}
