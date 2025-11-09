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
import game.buildings.agriculture.Feather;
import game.buildings.resource.Stone;
import game.buildings.resource.WoodLogs;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;

public class Arrow extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("arrow.png");

    @Override
    public int getWidth() {
        return 2;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public int getDefaultDelay() {
        return 50;
    }

    @Override
    public String getBuildingName() {
        return "Pfeilbauer";
    }

    @Override
    public String getSingularResourceName() {
        return "Pfeil";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Pfeile" };
    }

    @Override
    public Color getColor() {
        return new Color(160, 80, 40);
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
        classes.add(Feather.class);
        classes.add(WoodLogs.class);
        classes.add(Stone.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(1d);
        amounts.add(1d);
        amounts.add(0.2);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 10;
    }

    @Override
    public double getBuildingIgnitability() {
        return 1.0;
    }
}
