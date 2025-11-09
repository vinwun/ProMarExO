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
import game.buildings.resource.Concrete;
import game.buildings.resource.Dynamite;
import game.buildings.resource.IronSplinters;
import game.buildings.resource.Windows;
import managing.Drawer;

public class Grenade extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("grenade.png");

    @Override
    public int getWidth() {
        return 4;
    }

    @Override
    public int getHeight() {
        return 5;
    }

    @Override
    public int getDefaultDelay() {
        return 600;
    }

    @Override
    public String getBuildingName() {
        return "Granatenfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Granate";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Granaten" };
    }

    @Override
    public Color getColor() {
        return new Color(110, 120, 100);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Concrete.class);
        classes.add(Windows.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(25);
        amounts.add(5);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Dynamite.class);
        classes.add(IronSplinters.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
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
        return 5;
    }
}
