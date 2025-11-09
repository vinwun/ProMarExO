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

public class Dynamite extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("dynamite.png");

    @Override
    public int getWidth() {
        return 5;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public int getDefaultDelay() {
        return 600;
    }

    @Override
    public String getBuildingName() {
        return "Dynamitfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Dynamit";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { getSingularResourceName() };
    }

    @Override
    public Color getColor() {
        return new Color(200, 0, 0);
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
        amounts.add(20);
        amounts.add(5);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Sand.class);
        classes.add(Gunpowder.class);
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
        return 6.0;
    }
}
