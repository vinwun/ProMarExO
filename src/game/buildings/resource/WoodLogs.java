/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.resource;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;

import game.buildings.Building;
import managing.Drawer;

public class WoodLogs extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("woodLogs.png");

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 2;
    }

    @Override
    public int getDefaultDelay() {
        return 6;
    }

    @Override
    public double getContinentDelayMultiplier() {
        return 0.7;
    }

    @Override
    public String getBuildingName() {
        return "Holzfällerhütte";
    }

    @Override
    public String getSingularResourceName() {
        return "Holzstamm";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Holzstämme" };
    }

    @Override
    public Color getColor() {
        return new Color(128, 70, 30);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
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
        return 25;
    }

    @Override
    public double getBuildingIgnitability() {
        return 2.5;
    }
}
