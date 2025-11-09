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
import game.buildings.resource.WoodenTools;
import managing.Drawer;

public class Wood11 extends Obstacle {

    public Wood11(City city, int x, int y) {
        super(city, x, y);
    }

    private static final BufferedImage IMAGE = Drawer.loadImage("wood11.png");

    @Override
    public Class<? extends Building> getDestroyResource() {
        return WoodenTools.class;
    }

    @Override
    public int getWidth() {
        return 1;
    }

    @Override
    public int getHeight() {
        return 1;
    }

    @Override
    public String getBuildingName() {
        return "Strauch";
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }
}
