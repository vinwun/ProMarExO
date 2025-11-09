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
import game.buildings.resource.Concrete;
import game.buildings.resource.Glass;
import game.buildings.resource.Stone;
import game.buildings.resource.Windows;
import managing.Drawer;

public class GlassBottle extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("glassBottle.png");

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
        return 250;
    }

    @Override
    public String getBuildingName() {
        return "Glasflaschen-Fabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Glasflasche";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Glasflaschen" };
    }

    @Override
    public Color getColor() {
        return new Color(230, 240, 250);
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
        amounts.add(10);
        amounts.add(5);
        amounts.add(3);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Glass.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(5d);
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

    @Override
    protected int getExtensionsNeeded() {
        return 0;
    }
}
