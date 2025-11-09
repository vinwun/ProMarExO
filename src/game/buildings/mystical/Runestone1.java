/*
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright (C) 2025 vinwun
 *
 * This file is part of ProMarExO.
 * See the file 'LICENSE' in the project root for the full license text and warranty disclaimer.
 */

package game.buildings.mystical;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import game.buildings.Building;
import game.buildings.resource.IronIngot;
import game.buildings.resource.Stone;
import game.buildings.resource.WoodenPlanks;
import managing.Drawer;

public class Runestone1 extends Runestone {

    private static final BufferedImage IMAGE = Drawer.loadImage("runestone1.png");

    @Override
    public int getWidth() {
        return 2;
    }

    @Override
    public int getDefaultDelay() {
        return 300;
    }

    @Override
    public String getBuildingName() {
        return "Lvl. 1 Runensteinfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return " Lvl.1 Runenstein";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Lvl.1 ", " Runensteine" };
    }

    @Override
    public Color getColor() {
        return new Color(220, 220, 220);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(WoodenPlanks.class);
        classes.add(Stone.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(5);
        amounts.add(10);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Stone.class);
        classes.add(IronIngot.class);
        return classes;
    }

}
