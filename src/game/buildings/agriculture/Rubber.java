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
import game.buildings.resource.StoneTools;
import game.buildings.resource.WoodenTools;
import managing.Drawer;

public class Rubber extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("rubber.png");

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
        return 30;
    }

    @Override
    public double getContinentDelayMultiplier() {
        return 1.5;
    }

    @Override
    public String getBuildingName() {
        return "Gummiplantage";
    }

    @Override
    public String getSingularResourceName() {
        return "Gummi";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { getSingularResourceName() };
    }

    @Override
    public Color getColor() {
        return new Color(0, 150, 0);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        return null;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        return null;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenTools.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(0.15);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 20;
    }

    @Override
    public double getBuildingIgnitability() {
        return 1.5;
    }

    @Override
    protected Class<? extends Building> getAdditionalTechnologyNeeded() {
        return StoneTools.class;
    }
}
