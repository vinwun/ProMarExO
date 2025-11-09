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
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;
import managing.Drawer;

public class WoodenPlanks extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("woodenPlanks.png");

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public int getDefaultDelay() {
        return 12;
    }

    @Override
    public String getBuildingName() {
        return "Sägewerk";
    }

    @Override
    public String getSingularResourceName() {
        return "Holzbrett";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Holzbretter" };
    }

    @Override
    public Color getColor() {
        return new Color(180, 110, 55);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodLogs.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(10);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodLogs.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(2d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 15;
    }

    @Override
    public double getBuildingIgnitability() {
        return 2.0;
    }
}
