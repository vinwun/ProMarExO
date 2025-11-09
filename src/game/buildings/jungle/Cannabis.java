/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.jungle;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;
import game.buildings.agriculture.Hemp;
import game.buildings.resource.Stone;
import game.buildings.resource.Windows;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;

public class Cannabis extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("cannabis.png");

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 6;
    }

    @Override
    public int getDefaultDelay() {
        return 300;
    }

    @Override
    public String getBuildingName() {
        return "Cannabis-Fabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Cannabis";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { getSingularResourceName() };
    }

    @Override
    public Color getColor() {
        return new Color(200, 240, 90);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        classes.add(Stone.class);
        classes.add(Windows.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(25);
        amounts.add(10);
        amounts.add(1);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Hemp.class);
        classes.add(GlassBottle.class);
        classes.add(Cork.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(10d);
        amounts.add(1d);
        amounts.add(1d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 5;
    }

    @Override
    public double getBuildingIgnitability() {
        return 0.5;
    }

    @Override
    protected int getExtensionsNeeded() {
        return 0;
    }
}
