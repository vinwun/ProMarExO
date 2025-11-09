/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.military;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;
import game.buildings.resource.Stone;
import managing.Drawer;

public class SpearCamp extends UnitBuilding {

    private static final BufferedImage IMAGE = Drawer.loadImage("spearUnit.png");

    @Override
    public int getWidth() {
        return 4;
    }

    @Override
    public int getHeight() {
        return 5;
    }

    @Override
    public String getBuildingName() {
        return "Speerkämpfer-Camp";
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Fireplace.class);
        classes.add(Stone.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(1);
        amounts.add(5);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Spear.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(1d);
        return amounts;
    }

    @Override
    public Class<? extends Unit> getUnitClass() {
        return SpearUnit.class;
    }

    @Override
    public double getBuildingIgnitability() {
        return 0.1;
    }
}
