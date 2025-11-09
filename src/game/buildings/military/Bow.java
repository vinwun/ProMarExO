/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;
import game.buildings.agriculture.Rope;
import game.buildings.resource.WoodLogs;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;

public class Bow extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("bow.png");

    @Override
    public int getWidth() {
        return 2;
    }

    @Override
    public int getHeight() {
        return 2;
    }

    @Override
    public int getDefaultDelay() {
        return 90;
    }

    @Override
    public String getBuildingName() {
        return "Bogenbauer";
    }

    @Override
    public String getSingularResourceName() {
        return "Bogen";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Bögen" };
    }

    @Override
    public Color getColor() {
        return new Color(120, 70, 40);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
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
        classes.add(Rope.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(2d);
        amounts.add(1d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 5;
    }

    @Override
    public double getBuildingIgnitability() {
        return 1.5;
    }
}
