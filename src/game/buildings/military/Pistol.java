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
import game.buildings.resource.Gunpowder;
import game.buildings.resource.IronIngot;
import game.buildings.resource.Stone;
import managing.Drawer;

public class Pistol extends Building {

    private static final BufferedImage IMAGE = Drawer.loadImage("pistol.png");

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
        return 240;
    }

    @Override
    public String getBuildingName() {
        return "Pistolenfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return "Pistole";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Pistolen" };
    }

    @Override
    public Color getColor() {
        return new Color(150, 150, 150);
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
        amounts.add(13);
        amounts.add(5);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(IronIngot.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(3d);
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

    @Override
    protected Class<? extends Building> getAdditionalTechnologyNeeded() {
        return Gunpowder.class;
    }
}
