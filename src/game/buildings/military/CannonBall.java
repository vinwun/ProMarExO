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
import game.buildings.resource.Stone;
import game.buildings.resource.Windows;
import managing.Drawer;

public class CannonBall extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("cannonBall.png");

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getHeight() {
        return 3;
    }

    @Override
    public int getDefaultDelay() {
        return 400;
    }

    @Override
    public String getBuildingName() {
        return "Kanonenkugelfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Kanonenkugel";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Kanonen-", "kugeln" };
    }

    @Override
    public Color getColor() {
        return new Color(150, 140, 130);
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
        amounts.add(3);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Stone.class);
        classes.add(IronIngot.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(3d);
        amounts.add(2d);
        return amounts;
    }

    @Override
    public int getMaximumOutputAmount() {
        return 5;
    }

    @Override
    public double getBuildingIgnitability() {
        return 0.1;
    }
}
