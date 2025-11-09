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
import game.buildings.resource.IronIngot;
import game.buildings.resource.Lens;
import game.buildings.resource.Stone;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;

public class HuntingRifle extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("huntingRifle.png");

    @Override
    public int getWidth() {
        return 8;
    }

    @Override
    public int getHeight() {
        return 2;
    }

    @Override
    public int getDefaultDelay() {
        return 800;
    }

    @Override
    public String getBuildingName() {
        return "Jagdgewehrfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Jagdgewehr";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Jagd-", "gewehre" };
    }

    @Override
    public Color getColor() {
        return new Color(120, 60, 30);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Concrete.class);
        classes.add(Stone.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(15);
        amounts.add(5);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        classes.add(IronIngot.class);
        classes.add(Lens.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(5d);
        amounts.add(3d);
        amounts.add(1d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 5;
    }

    @Override
    public double getBuildingIgnitability() {
        return 0.5;
    }
}
