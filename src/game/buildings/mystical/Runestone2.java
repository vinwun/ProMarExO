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
import game.buildings.resource.GoldNugget;
import game.buildings.resource.Stone;
import game.buildings.resource.Windows;
import managing.Drawer;

public class Runestone2 extends Runestone {

    private static final BufferedImage IMAGE = Drawer.loadImage("runestone2.png");

    @Override
    public int getWidth() {
        return 3;
    }

    @Override
    public int getDefaultDelay() {
        return 1000;
    }

    @Override
    public String getBuildingName() {
        return "Lvl. 2 Runensteinfabrik";
    }

    @Override
    public String getSingularResourceName() {
        return " Lvl.2 Runenstein";
    }

    @Override
    public String[] getResourceName() {
        return new String[] { "Lvl.2 ", " Runensteine" };
    }

    @Override
    public Color getColor() {
        return new Color(220, 210, 45);
    }

    @Override
    public BufferedImage getImage() {
        return IMAGE;
    }

    @Override
    public List<Class<? extends Building>> getBuildingClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Stone.class);
        classes.add(Windows.class);
        return classes;
    }

    @Override
    public List<Integer> getBuildingAmounts() {
        List<Integer> amounts = new ArrayList<>();
        amounts.add(15);
        amounts.add(3);
        return amounts;
    }

    @Override
    public List<Class<? extends Building>> getInputClasses() {
        List<Class<? extends Building>> classes = new ArrayList<>();
        classes.add(Runestone1.class);
        classes.add(GoldNugget.class);
        return classes;
    }

}
