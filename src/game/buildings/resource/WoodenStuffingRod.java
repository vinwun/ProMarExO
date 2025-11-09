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

public class WoodenStuffingRod extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("woodenStuffingRod.png");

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
        return 50;
    }

    @Override
    public String getBuildingName() {
        return "Holzstopferfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Holzstopfer";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Holzstopfer" };
    }

    @Override
    public Color getColor() {
        return new Color(190, 120, 80);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        classes.add(Concrete.class);
        classes.add(Windows.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(10);
        amounts.add(5);
        amounts.add(1);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodLogs.class);
        classes.add(StoneTools.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(2d);
        amounts.add(0.15);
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
