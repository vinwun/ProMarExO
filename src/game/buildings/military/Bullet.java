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
import game.buildings.resource.BrassIngot;
import game.buildings.resource.Concrete;
import game.buildings.resource.Gunpowder;
import game.buildings.resource.Sand;
import game.buildings.resource.Windows;
import managing.Drawer;

public class Bullet extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("bullet.png");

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
        return 360;
    }

    @Override
    public String getBuildingName() {
        return "Patronenhersteller";
    }

    @Override
    public String getSingularResourceName() {
        return "Patrone";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Patronen" };
    }

    @Override
    public Color getColor() {
        return new Color(140, 90, 50);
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
        amounts.add(15);
        amounts.add(2);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(BrassIngot.class);
        classes.add(Gunpowder.class);
        classes.add(Sand.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(0.5);
        amounts.add(0.5);
        amounts.add(1d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 10;
    }

    @Override
    public double getBuildingIgnitability() {
        return 4;
    }
}
