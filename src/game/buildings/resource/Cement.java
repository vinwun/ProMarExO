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

public class Cement extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("cement.png");

    @Override
    public int getWidth() {
        return 6;
    }

    @Override
    public int getHeight() {
        return 4;
    }

    @Override
    public int getDefaultDelay() {
        return 120;
    }

    @Override
    public String getBuildingName() {
        return "Zementmine";
    }

    @Override
    public String getSingularResourceName() {
        return "Zement";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { getSingularResourceName() };
    }

    @Override
    public Color getColor() {
        return new Color(180, 180, 180);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        classes.add(Torch.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(30);
        amounts.add(5);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(IronTools.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(0.1);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 10;
    }

    @Override
    public double getBuildingIgnitability() {
        return 0.2;
    }
}
