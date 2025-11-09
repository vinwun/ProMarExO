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
import game.buildings.resource.Dynamite;
import game.buildings.resource.IronTools;
import managing.Drawer;

@SuppressWarnings("unused")
public class Stone22 extends Obstacle {

    public Stone22(City city, int x, int y) {
        super(city, x, y);
    }

    private static final BufferedImage IMAGE = Drawer.loadImage("stone22.png");

    @Override
    public Class<? extends Building> getDestroyResource() {
        return IronTools.class;
    }

    @Override
    public int getWidth() {
        return 2;
    }

    @Override
    public int getHeight() {
        return 2;
    }

    @Override
    public String getBuildingName() {
        return "Stein";
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }
}
