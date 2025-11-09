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
import managing.Drawer;

public class Feather extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("feather.png");

    @Override
    public int getWidth() {
        return 2;
    }

    @Override
    public int getHeight() {
        return 4;
    }

    @Override
    public int getDefaultDelay() {
        return 50;
    }

    @Override
    public double getContinentDelayMultiplier() {
        return 1.5;
    }

    @Override
    public String getBuildingName() {
        return "Federrupferei";
    }

    @Override
    public String getSingularResourceName() {
        return "Feder";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Federn" };
    }

    @Override
    public Color getColor() {
        return new Color(80, 80, 80);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Fence.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(4);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        return null;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        return null;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 15;
    }

    @Override
    public double getBuildingIgnitability() {
        return 1.0;
    }
}
