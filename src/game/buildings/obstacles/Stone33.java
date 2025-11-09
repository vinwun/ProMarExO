/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.obstacles;

import java.awt.image.BufferedImage;

import game.City;
import game.buildings.Building;
import game.buildings.resource.DiamondTools;
import game.buildings.resource.Diamonds;
import managing.Drawer;

public class Stone33 extends Obstacle {

    public Stone33(City city, int x, int y) {
        super(city, x, y);
    }

    private static final BufferedImage IMAGE = Drawer.loadImage("stone33.png");

    @Override
    public Class<? extends Building> getDestroyResource() {
        return DiamondTools.class;
    }

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public String getBuildingName() {
        return "Riesiger Stein";
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }
}
