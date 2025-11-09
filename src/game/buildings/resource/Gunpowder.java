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

public class Gunpowder extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("gunpowder.png");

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
        return 200;
    }

    @Override
    public String getBuildingName() {
        return "Schwarzpulverfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Schwarzpulver";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Schwarz-", "pulver" };
    }

    @Override
    public Color getColor() {
        return new Color(90, 90, 90);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Stone.class);
        classes.add(Concrete.class);
        classes.add(Windows.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(15);
        amounts.add(10);
        amounts.add(3);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Coal.class);
        classes.add(Salpeter.class);
        classes.add(Sulfur.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(2d);
        amounts.add(5d);
        amounts.add(2d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 10;
    }

    @Override
    public double getBuildingIgnitability() {
        return 5.0;
    }
}
