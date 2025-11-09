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
import game.buildings.agriculture.Tire;
import game.buildings.resource.Concrete;
import game.buildings.resource.IronPipe;
import game.buildings.resource.Nail;
import game.buildings.resource.WoodenPlanks;
import game.buildings.resource.WoodenStuffingRod;
import managing.Drawer;

public class CannonCamp extends UnitBuilding {

    private static final BufferedImage IMAGE = Drawer.loadImage("cannon.png");

    @Override
    public int getWidth() {
        return 6;
    }

    @Override
    public int getHeight() {
        return 5;
    }

    @Override
    public String getBuildingName() {
        return "Kanonen-Camp";
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        classes.add(Concrete.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(20);
        amounts.add(15);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        classes.add(Nail.class);
        classes.add(Tire.class);
        classes.add(IronPipe.class);
        classes.add(WoodenStuffingRod.class);
        return classes;
    }

    @Override
    public List<Double> getDefaultNeededInputAmounts() {
        List<Double> amounts = new ArrayList<>();
        amounts.add(15d);
        amounts.add(5d);
        amounts.add(4d);
        amounts.add(1d);
        amounts.add(1d);
        return amounts;
    }

    @Override
    public Class<? extends Unit> getUnitClass() {
        return Cannon.class;
    }

    @Override
    public double getBuildingIgnitability() {
        return 3;
    }
}
