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
import game.buildings.resource.Stone;
import game.buildings.resource.WoodLogs;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;

public class Spear extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("spear.png");

    @Override
    public int getWidth() {
        return 1;
    }

    @Override
    public int getHeight() {
        return 5;
    }

    @Override
    public int getDefaultDelay() {
        return 90;
    }

    @Override
    public String getBuildingName() {
        return "Speerbauer";
    }

    @Override
    public String getSingularResourceName() {
        return "Speer";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Speere" };
    }

    @Override
    public Color getColor() {
        return new Color(190, 160, 140);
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
        classes.add(Stone.class);
        classes.add(Rope.class);
        classes.add(WoodLogs.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(1d);
        amounts.add(1d);
        amounts.add(3d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 5;
    }

    @Override
    public double getBuildingIgnitability() {
        return 1.0;
    }
}
