/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.agriculture;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;

public class Fence extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("fence.png");

    @Override
    public int getWidth() {
        return 4;
    }

    @Override
    public int getHeight() {
        return 2;
    }

    @Override
    public int getDefaultDelay() {
        return 60;
    }

    @Override
    public String getBuildingName() {
        return "Zaunbauer";
    }

    @Override
    public String getSingularResourceName() {
        return "Zaun";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Zäune" };
    }

    @Override
    public Color getColor() {
        return new Color(180, 110, 35);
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
        amounts.add(15);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(10d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 10;
    }

    @Override
    public double getBuildingIgnitability() {
        return 2.0;
    }
}
