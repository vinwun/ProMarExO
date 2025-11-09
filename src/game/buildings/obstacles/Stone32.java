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
import game.buildings.resource.Diamonds;
import game.buildings.resource.Dynamite;
import managing.Drawer;

public class Stone32 extends Obstacle {

    public Stone32(City city, int x, int y) {
        super(city, x, y);
    }

    private static final BufferedImage IMAGE = Drawer.loadImage("stone32.png");

    @Override
    public Class<? extends Building> getDestroyResource() {
        return Dynamite.class;
    }

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 2;
    }

    @Override
    public String getBuildingName() {
        return "Großer Stein";
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }
}
